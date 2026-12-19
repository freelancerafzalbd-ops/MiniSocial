<?php

namespace App\Http\Controllers\Web;

use App\Http\Controllers\Controller;
use App\Models\AdminSetting;
use App\Models\Announcement;
use App\Models\AuditLog;
use App\Models\Deposit;
use App\Models\EarningChannel;
use App\Models\MicroJob;
use App\Models\Notification;
use App\Models\PaymentMethod;
use App\Models\Post;
use App\Models\PtcAd;
use App\Models\Referral;
use App\Models\ShortLink;
use App\Models\SocialTask;
use App\Models\Story;
use App\Models\SupportTicket;
use App\Models\Survey;
use App\Models\User;
use App\Models\UserProfile;
use App\Models\Wallet;
use App\Models\WalletTransaction;
use App\Models\Withdrawal;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Auth;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Str;
use Illuminate\View\View;
use Laravel\Socialite\Facades\Socialite;

class SiteController extends Controller
{
    public function home(): View
    {
        return view('home', [
            'channels' => EarningChannel::where('enabled', true)->orderBy('sort_order')->limit(8)->get(),
            'announcements' => Announcement::where('active', true)->latest()->limit(3)->get(),
            'stats' => [
                'users' => User::count(),
                'channels' => EarningChannel::where('enabled', true)->count(),
                'paid_out' => (float) Withdrawal::where('status', 'APPROVED')->sum('amount'),
                'jobs' => MicroJob::where('enabled', true)->count(),
            ],
        ]);
    }

    public function page(string $slug): View
    {
        $pages = [
            'about' => [
                'title' => 'About MiniSocial',
                'subtitle' => 'A transparent social earning ecosystem built for creators, advertisers, and everyday earners.',
                'sections' => [
                    ['heading' => 'One Backend, Web & Mobile', 'body' => 'Every task, wallet balance, referral commission, and social post is synchronized in real time across the MiniSocial website and mobile app using a single MySQL database and Laravel REST API.'],
                    ['heading' => 'Verified Earning Integrity', 'body' => 'PTC ad durations are verified server-side, deposits require unique transaction references, and withdrawals use locked database transactions with full audit logging.'],
                ],
            ],
            'how-it-works' => [
                'title' => 'How MiniSocial Works',
                'subtitle' => 'Start earning from 15 configurable income streams in four simple steps.',
                'sections' => [
                    ['heading' => '1. Create Your Account', 'body' => 'Sign up with email or Google OAuth and receive your unique referral code immediately.'],
                    ['heading' => '2. Complete Verified Tasks', 'body' => 'Browse micro jobs, watch server-verified PTC ads, complete short links, answer surveys, and claim daily check-in streaks.'],
                    ['heading' => '3. Engage on the Social Feed', 'body' => 'Post updates, photos, and videos, share 24-hour stories, follow creators, and grow your community.'],
                    ['heading' => '4. Withdraw Securely', 'body' => 'Cash out via bKash, Nagad, PayPal, or USDT BEP20 with complete transaction ledger transparency.'],
                ],
            ],
            'terms' => [
                'title' => 'Terms and Conditions',
                'subtitle' => 'Fair-use guidelines and platform rules for all MiniSocial members.',
                'sections' => [
                    ['heading' => 'Account Integrity', 'body' => 'Each member may hold one verified account. Automated bots, fake screenshot proofs, and duplicate referrals result in suspension.'],
                    ['heading' => 'Payouts & Verification', 'body' => 'Withdrawals and manual deposits are reviewed by administrators against immutable ledger records and unique transaction references.'],
                ],
            ],
            'privacy' => [
                'title' => 'Privacy Policy',
                'subtitle' => 'How MiniSocial protects your identity, media, and financial history.',
                'sections' => [
                    ['heading' => 'Data Security', 'body' => 'Passwords are hashed using bcrypt/Argon2, OAuth tokens are verified server-side with Google, and private keys remain strictly in environment variables.'],
                    ['heading' => 'Media Storage', 'body' => 'Uploaded avatars, post media, and proof screenshots are validated by MIME type and file size before storage.'],
                ],
            ],
        ];

        abort_unless(isset($pages[$slug]), 404);
        return view('pages.info', ['page' => $pages[$slug]]);
    }

    public function earnHub(): View
    {
        return view('pages.earn-hub', [
            'channels' => EarningChannel::orderBy('sort_order')->get(),
        ]);
    }

    public function microJobs(): View
    {
        return view('pages.tasks-list', [
            'title' => 'Micro Jobs',
            'subtitle' => 'Complete verified tasks and submit screenshot proofs for automatic approval rewards.',
            'kind' => 'jobs',
            'items' => MicroJob::where('enabled', true)->latest()->get(),
        ]);
    }

    public function ptc(): View
    {
        return view('pages.tasks-list', [
            'title' => 'PTC Advertisements',
            'subtitle' => 'Server-verified sponsor views with anti-fraud timer enforcement.',
            'kind' => 'ptc',
            'items' => PtcAd::where('status', 'ACTIVE')->latest()->get(),
        ]);
    }

    public function shortLinks(): View
    {
        return view('pages.tasks-list', [
            'title' => 'Short Link Tasks',
            'subtitle' => 'Daily short links with duplicate completion and anti-bot checks.',
            'kind' => 'short-links',
            'items' => ShortLink::where('enabled', true)->latest()->get(),
        ]);
    }

    public function surveys(): View
    {
        return view('pages.tasks-list', [
            'title' => 'Surveys',
            'subtitle' => 'Share product feedback and unlock instant survey rewards.',
            'kind' => 'surveys',
            'items' => Survey::where('enabled', true)->latest()->get(),
        ]);
    }

    public function socialTasks(): View
    {
        return view('pages.tasks-list', [
            'title' => 'Social Media Tasks',
            'subtitle' => 'Support partner channels across Facebook, YouTube, Instagram, and TikTok.',
            'kind' => 'social-tasks',
            'items' => SocialTask::where('enabled', true)->latest()->get(),
        ]);
    }

    public function referrals(): View
    {
        return view('pages.info', [
            'page' => [
                'title' => 'Referral Program',
                'subtitle' => 'Earn $' . AdminSetting::getValue('referral_commission', '0.50') . ' instantly for every verified friend who joins with your code.',
                'sections' => [
                    ['heading' => 'Share Your Invite Link', 'body' => Auth::check() ? 'Your referral code is: ' . Auth::user()->referral_code : 'Sign in to view and copy your personal referral code and invite link.'],
                    ['heading' => 'Automatic Ledger Payouts', 'body' => 'Commissions are credited atomically inside a database transaction the moment your referral registers.'],
                ],
            ],
        ]);
    }

    public function plans(): View
    {
        return view('pages.plans');
    }

    public function leaderboard(): View
    {
        $leaders = Wallet::with('user:id,name,account_level')
            ->orderByDesc('total_earnings')
            ->limit(25)
            ->get();

        return view('pages.leaderboard', ['leaders' => $leaders]);
    }

    public function blog(): View
    {
        return view('pages.info', [
            'page' => [
                'title' => 'News & Announcements',
                'subtitle' => 'Latest platform releases, earning boosts, and payout updates.',
                'sections' => Announcement::where('active', true)->latest()->get()->map(fn ($a) => [
                    'heading' => "[{$a->badge}] {$a->title}",
                    'body' => $a->message,
                ])->all() ?: [['heading' => 'Welcome to MiniSocial', 'body' => 'Check back here for official announcements and campaign launches.']],
            ],
        ]);
    }

    public function contact(): View
    {
        return view('pages.contact');
    }

    public function submitContact(Request $request): RedirectResponse
    {
        $data = $request->validate([
            'subject' => ['required', 'string', 'max:140'],
            'message' => ['required', 'string', 'max:2000'],
        ]);

        if (Auth::check()) {
            SupportTicket::create([
                'user_id' => Auth::id(),
                'subject' => $data['subject'],
                'message' => $data['message'],
                'status' => 'OPEN',
            ]);
            return back()->with('status', 'Your support ticket has been submitted.');
        }

        return back()->with('status', 'Thanks for reaching out! Sign in to track replies inside Support Tickets.');
    }

    public function faq(): View
    {
        return view('pages.faq');
    }

    public function showLogin(): View
    {
        return view('pages.auth', ['mode' => 'login']);
    }

    public function login(Request $request): RedirectResponse
    {
        $credentials = $request->validate([
            'email' => ['required', 'email'],
            'password' => ['required', 'string'],
        ]);

        if (!Auth::attempt($credentials, $request->boolean('remember'))) {
            return back()->withErrors(['email' => 'Invalid email or password.'])->onlyInput('email');
        }

        if (Auth::user()->status !== 'ACTIVE') {
            Auth::logout();
            return back()->withErrors(['email' => 'Your account is suspended or banned.']);
        }

        $request->session()->regenerate();
        AuditLog::record(Auth::id(), 'WEB_LOGIN', 'Member web sign-in');

        return redirect()->intended(route('dashboard'));
    }

    public function showRegister(): View
    {
        return view('pages.auth', ['mode' => 'register']);
    }

    public function register(Request $request): RedirectResponse
    {
        $data = $request->validate([
            'name' => ['required', 'string', 'max:100'],
            'email' => ['required', 'email', 'max:255', 'unique:users,email'],
            'password' => ['required', 'string', 'min:8', 'confirmed'],
            'referral_code' => ['nullable', 'string', 'max:24'],
        ]);

        $user = DB::transaction(function () use ($data) {
            do {
                $code = 'MS' . strtoupper(Str::random(6));
            } while (User::where('referral_code', $code)->exists());

            $referrer = !empty($data['referral_code'])
                ? User::where('referral_code', strtoupper($data['referral_code']))->first()
                : null;

            $user = User::create([
                'name' => $data['name'],
                'email' => strtolower($data['email']),
                'password' => Hash::make($data['password']),
                'referral_code' => $code,
                'referred_by' => $referrer?->id,
                'role' => 'USER',
                'status' => 'ACTIVE',
            ]);
            UserProfile::create(['user_id' => $user->id]);
            Wallet::create(['user_id' => $user->id]);
            return $user;
        });

        Auth::login($user);
        $request->session()->regenerate();

        return redirect()->route('dashboard');
    }

    public function showForgot(): View
    {
        return view('pages.auth', ['mode' => 'forgot']);
    }

    public function redirectToGoogle(): RedirectResponse
    {
        return Socialite::driver('google')->redirect();
    }

    public function handleGoogleCallback(Request $request): RedirectResponse
    {
        $googleUser = Socialite::driver('google')->user();
        $email = strtolower($googleUser->getEmail());

        $user = User::where('google_id', $googleUser->getId())->orWhere('email', $email)->first();
        if (!$user) {
            $user = DB::transaction(function () use ($googleUser, $email) {
                do {
                    $code = 'MS' . strtoupper(Str::random(6));
                } while (User::where('referral_code', $code)->exists());

                $u = User::create([
                    'name' => $googleUser->getName() ?: explode('@', $email)[0],
                    'email' => $email,
                    'email_verified_at' => now(),
                    'google_id' => $googleUser->getId(),
                    'referral_code' => $code,
                    'role' => 'USER',
                    'status' => 'ACTIVE',
                ]);
                UserProfile::create(['user_id' => $u->id, 'avatar_path' => $googleUser->getAvatar()]);
                Wallet::create(['user_id' => $u->id]);
                return $u;
            });
        } elseif ($user->status !== 'ACTIVE') {
            return redirect()->route('login')->withErrors(['email' => 'Account is suspended.']);
        }

        Auth::login($user);
        $request->session()->regenerate();
        return redirect()->route('dashboard');
    }

    public function logout(Request $request): RedirectResponse
    {
        Auth::logout();
        $request->session()->invalidate();
        $request->session()->regenerateToken();
        return redirect()->route('home');
    }

    public function dashboard(): View
    {
        $user = Auth::user()->load(['wallet', 'profile']);
        return view('pages.dashboard', [
            'user' => $user,
            'transactions' => WalletTransaction::where('user_id', $user->id)->latest()->limit(8)->get(),
            'channels' => EarningChannel::where('enabled', true)->orderBy('sort_order')->limit(6)->get(),
            'referralCount' => Referral::where('referrer_id', $user->id)->count(),
            'announcements' => Announcement::where('active', true)->latest()->limit(3)->get(),
        ]);
    }

    public function socialFeed(): View
    {
        return view('pages.social', [
            'stories' => Story::with('user:id,name')->where('expires_at', '>', now())->latest()->limit(15)->get(),
            'posts' => Post::with(['user:id,name,account_level', 'media'])->latest()->paginate(15),
        ]);
    }

    public function profile(): View
    {
        return view('pages.dashboard', [
            'user' => Auth::user()->load(['wallet', 'profile']),
            'transactions' => WalletTransaction::where('user_id', Auth::id())->latest()->limit(5)->get(),
            'channels' => EarningChannel::where('enabled', true)->orderBy('sort_order')->limit(6)->get(),
            'referralCount' => Referral::where('referrer_id', Auth::id())->count(),
            'announcements' => Announcement::where('active', true)->latest()->limit(2)->get(),
        ]);
    }

    public function wallet(string $tab = 'ledger'): View
    {
        $user = Auth::user()->load('wallet');
        return view('pages.wallet', [
            'tab' => $tab,
            'wallet' => $user->wallet,
            'methods' => PaymentMethod::where('enabled', true)->get(),
            'transactions' => WalletTransaction::where('user_id', $user->id)->latest()->limit(30)->get(),
            'deposits' => Deposit::with('paymentMethod')->where('user_id', $user->id)->latest()->get(),
            'withdrawals' => Withdrawal::with('paymentMethod')->where('user_id', $user->id)->latest()->get(),
        ]);
    }

    public function notifications(): View
    {
        return view('pages.info', [
            'page' => [
                'title' => 'Notifications',
                'subtitle' => 'Account activity, payout updates, and admin alerts.',
                'sections' => Notification::where('user_id', Auth::id())->latest()->limit(30)->get()
                    ->map(fn ($n) => ['heading' => $n->title, 'body' => $n->body])->all()
                    ?: [['heading' => 'All caught up', 'body' => 'You have no unread notifications right now.']],
            ],
        ]);
    }

    public function support(): View
    {
        return view('pages.support', [
            'tickets' => SupportTicket::where('user_id', Auth::id())->latest()->get(),
        ]);
    }
}
