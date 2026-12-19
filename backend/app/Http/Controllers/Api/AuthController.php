<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Models\AdminSetting;
use App\Models\AuditLog;
use App\Models\Referral;
use App\Models\User;
use App\Models\UserProfile;
use App\Models\Wallet;
use App\Services\WalletService;
use Google\Client as GoogleClient;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Str;

class AuthController extends Controller
{
    public function __construct(private WalletService $walletService) {}

    public function register(Request $request): JsonResponse
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:100'],
            'email' => ['required', 'email', 'max:255', 'unique:users,email'],
            'password' => ['required', 'string', 'min:8', 'confirmed'],
            'referral_code' => ['nullable', 'string', 'max:24'],
        ]);

        $user = DB::transaction(function () use ($data) {
            $referrer = null;
            if (!empty($data['referral_code'])) {
                $referrer = User::where('referral_code', strtoupper($data['referral_code']))->first();
            }

            $user = User::create([
                'name' => $data['name'],
                'email' => strtolower($data['email']),
                'password' => Hash::make($data['password']),
                'referral_code' => $this->generateReferralCode(),
                'referred_by' => $referrer?->id,
                'role' => 'USER',
                'status' => 'ACTIVE',
            ]);

            UserProfile::create(['user_id' => $user->id]);
            Wallet::create(['user_id' => $user->id]);

            if ($referrer) {
                $commission = (float) AdminSetting::getValue('referral_commission', '0.50');
                Referral::create([
                    'referrer_id' => $referrer->id,
                    'referred_user_id' => $user->id,
                    'commission_amount' => $commission,
                ]);
                if ($commission > 0) {
                    $this->walletService->credit(
                        $referrer->id,
                        $commission,
                        'REFERRAL',
                        "Referral bonus from {$user->name}",
                        'referrals',
                        (string) $user->id,
                        "ref_{$referrer->id}_{$user->id}"
                    );
                }
            }

            return $user;
        });

        $token = $user->createToken('minisocial-client')->plainTextToken;
        AuditLog::record($user->id, 'USER_REGISTER', 'Email registration');

        return response()->json([
            'token' => $token,
            'user' => $user->load(['profile', 'wallet']),
        ], 201);
    }

    public function login(Request $request): JsonResponse
    {
        $data = $request->validate([
            'email' => ['required', 'email'],
            'password' => ['required', 'string'],
        ]);

        $user = User::where('email', strtolower($data['email']))->first();
        if (!$user || !$user->password || !Hash::check($data['password'], $user->password)) {
            return response()->json(['message' => 'Invalid email or password.'], 401);
        }

        if ($user->status !== 'ACTIVE') {
            return response()->json(['message' => 'Account is suspended or banned.'], 403);
        }

        $token = $user->createToken('minisocial-client')->plainTextToken;
        AuditLog::record($user->id, 'USER_LOGIN', 'Email login');

        return response()->json([
            'token' => $token,
            'user' => $user->load(['profile', 'wallet']),
        ]);
    }

    public function googleLogin(Request $request): JsonResponse
    {
        $data = $request->validate([
            'id_token' => ['required', 'string'],
            'referral_code' => ['nullable', 'string', 'max:24'],
        ]);

        $payload = $this->verifyGoogleIdToken($data['id_token']);
        if (!$payload || empty($payload['sub']) || empty($payload['email'])) {
            return response()->json(['message' => 'Invalid Google ID token.'], 401);
        }

        $googleId = (string) $payload['sub'];
        $email = strtolower((string) $payload['email']);
        $name = (string) ($payload['name'] ?? explode('@', $email)[0]);
        $picture = $payload['picture'] ?? null;

        $user = User::where('google_id', $googleId)->orWhere('email', $email)->first();

        if (!$user) {
            $user = DB::transaction(function () use ($googleId, $email, $name, $picture, $data) {
                $referrer = !empty($data['referral_code'])
                    ? User::where('referral_code', strtoupper($data['referral_code']))->first()
                    : null;

                $u = User::create([
                    'name' => mb_substr($name, 0, 100),
                    'email' => $email,
                    'email_verified_at' => now(),
                    'google_id' => $googleId,
                    'referral_code' => $this->generateReferralCode(),
                    'referred_by' => $referrer?->id,
                    'role' => 'USER',
                    'status' => 'ACTIVE',
                ]);

                UserProfile::create([
                    'user_id' => $u->id,
                    'avatar_path' => $picture,
                ]);
                Wallet::create(['user_id' => $u->id]);

                if ($referrer) {
                    $commission = (float) AdminSetting::getValue('referral_commission', '0.50');
                    Referral::create([
                        'referrer_id' => $referrer->id,
                        'referred_user_id' => $u->id,
                        'commission_amount' => $commission,
                    ]);
                    if ($commission > 0) {
                        $this->walletService->credit(
                            $referrer->id,
                            $commission,
                            'REFERRAL',
                            "Referral bonus from {$u->name}",
                            'referrals',
                            (string) $u->id,
                            "ref_{$referrer->id}_{$u->id}"
                        );
                    }
                }
                return $u;
            });
            AuditLog::record($user->id, 'USER_REGISTER_GOOGLE', 'Google OAuth registration');
        } else {
            if ($user->status !== 'ACTIVE') {
                return response()->json(['message' => 'Account is suspended or banned.'], 403);
            }
            if (!$user->google_id) {
                $user->google_id = $googleId;
                $user->email_verified_at = $user->email_verified_at ?: now();
                $user->save();
            }
        }

        $token = $user->createToken('minisocial-google')->plainTextToken;
        return response()->json([
            'token' => $token,
            'user' => $user->load(['profile', 'wallet']),
        ]);
    }

    public function linkGoogle(Request $request): JsonResponse
    {
        $data = $request->validate(['id_token' => ['required', 'string']]);
        $payload = $this->verifyGoogleIdToken($data['id_token']);
        if (!$payload || empty($payload['sub'])) {
            return response()->json(['message' => 'Invalid Google ID token.'], 401);
        }

        $googleId = (string) $payload['sub'];
        if (User::where('google_id', $googleId)->where('id', '!=', $request->user()->id)->exists()) {
            return response()->json(['message' => 'Google account is already linked to another user.'], 409);
        }

        $request->user()->update(['google_id' => $googleId]);
        AuditLog::record($request->user()->id, 'GOOGLE_LINKED', 'Linked Google account');

        return response()->json(['message' => 'Google account linked successfully.']);
    }

    public function logout(Request $request): JsonResponse
    {
        $request->user()->currentAccessToken()?->delete();
        return response()->json(['message' => 'Signed out successfully.']);
    }

    public function profile(Request $request): JsonResponse
    {
        return response()->json([
            'user' => $request->user()->load(['profile', 'wallet']),
        ]);
    }

    public function updateProfile(Request $request): JsonResponse
    {
        $data = $request->validate([
            'name' => ['sometimes', 'string', 'max:100'],
            'bio' => ['nullable', 'string', 'max:500'],
            'phone' => ['nullable', 'string', 'max:32'],
            'country' => ['nullable', 'string', 'max:64'],
            'avatar' => ['nullable', 'image', 'mimes:jpg,jpeg,png,webp', 'max:3072'],
        ]);

        $user = $request->user();
        if (isset($data['name'])) {
            $user->update(['name' => $data['name']]);
        }

        $profile = UserProfile::firstOrCreate(['user_id' => $user->id]);
        $profileData = array_intersect_key($data, array_flip(['bio', 'phone', 'country']));

        if ($request->hasFile('avatar')) {
            $profileData['avatar_path'] = $request->file('avatar')->store('avatars', 'public');
        }

        $profile->update($profileData);

        return response()->json([
            'message' => 'Profile updated.',
            'user' => $user->fresh(['profile', 'wallet']),
        ]);
    }

    private function verifyGoogleIdToken(string $idToken): ?array
    {
        $clientId = config('services.google.client_id') ?: env('GOOGLE_CLIENT_ID');
        if (!$clientId) {
            return null;
        }
        try {
            $client = new GoogleClient(['client_id' => $clientId]);
            $payload = $client->verifyIdToken($idToken);
            return is_array($payload) && !empty($payload['email_verified']) ? $payload : null;
        } catch (\Throwable) {
            return null;
        }
    }

    private function generateReferralCode(): string
    {
        do {
            $code = 'MS' . strtoupper(Str::random(6));
        } while (User::where('referral_code', $code)->exists());

        return $code;
    }
}
