<?php

namespace App\Http\Controllers\Web;

use App\Http\Controllers\Controller;
use App\Models\AdminSetting;
use App\Models\User;
use App\Models\UserProfile;
use App\Models\Wallet;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\RedirectResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\Artisan;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Storage;
use Illuminate\Support\Str;
use Illuminate\View\View;
use PDO;

class InstallerController extends Controller
{
    private function isInstalled(): bool
    {
        return Storage::disk('local')->exists('installed.lock');
    }

    public function index(): View|RedirectResponse
    {
        if ($this->isInstalled()) {
            return redirect()->route('home')->with('status', 'MiniSocial is already installed.');
        }

        $requirements = [
            'PHP >= 8.2' => version_compare(PHP_VERSION, '8.2.0', '>='),
            'PDO MySQL' => extension_loaded('pdo_mysql'),
            'OpenSSL' => extension_loaded('openssl'),
            'Mbstring' => extension_loaded('mbstring'),
            'BCMath' => extension_loaded('bcmath'),
            'Fileinfo' => extension_loaded('fileinfo'),
            'Writable storage/' => is_writable(storage_path()),
            'Writable bootstrap/cache/' => is_writable(base_path('bootstrap/cache')),
        ];

        return view('install.wizard', [
            'requirements' => $requirements,
            'allPassed' => !in_array(false, $requirements, true),
        ]);
    }

    public function testDatabase(Request $request): JsonResponse
    {
        if ($this->isInstalled()) {
            return response()->json(['ok' => false, 'message' => 'Already installed.'], 403);
        }

        $data = $request->validate([
            'db_host' => ['required', 'string'],
            'db_port' => ['required', 'integer'],
            'db_name' => ['required', 'string'],
            'db_user' => ['required', 'string'],
            'db_pass' => ['nullable', 'string'],
        ]);

        try {
            $dsn = "mysql:host={$data['db_host']};port={$data['db_port']};dbname={$data['db_name']};charset=utf8mb4";
            new PDO($dsn, $data['db_user'], $data['db_pass'] ?? '', [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION]);
            return response()->json(['ok' => true, 'message' => 'Database connection successful.']);
        } catch (\Throwable $e) {
            return response()->json(['ok' => false, 'message' => $e->getMessage()], 422);
        }
    }

    public function install(Request $request): RedirectResponse
    {
        if ($this->isInstalled()) {
            abort(403, 'Installer is permanently locked after installation.');
        }

        $data = $request->validate([
            'app_name' => ['required', 'string', 'max:60'],
            'app_url' => ['required', 'url'],
            'db_host' => ['required', 'string'],
            'db_port' => ['required', 'integer'],
            'db_name' => ['required', 'string'],
            'db_user' => ['required', 'string'],
            'db_pass' => ['nullable', 'string'],
            'admin_name' => ['required', 'string', 'max:100'],
            'admin_email' => ['required', 'email'],
            'admin_password' => ['required', 'string', 'min:8', 'confirmed'],
            'google_client_id' => ['nullable', 'string'],
            'google_client_secret' => ['nullable', 'string'],
        ]);

        $this->writeEnv($data);

        config([
            'database.connections.mysql.host' => $data['db_host'],
            'database.connections.mysql.port' => $data['db_port'],
            'database.connections.mysql.database' => $data['db_name'],
            'database.connections.mysql.username' => $data['db_user'],
            'database.connections.mysql.password' => $data['db_pass'] ?? '',
        ]);
        DB::purge('mysql');
        DB::reconnect('mysql');

        Artisan::call('key:generate', ['--force' => true]);
        Artisan::call('migrate', ['--force' => true]);
        Artisan::call('db:seed', ['--force' => true]);
        try {
            Artisan::call('storage:link');
        } catch (\Throwable) {
            // Shared hosting may disable symlink(); handled via README fallback.
        }

        DB::transaction(function () use ($data) {
            $admin = User::firstOrCreate(
                ['email' => strtolower($data['admin_email'])],
                [
                    'name' => $data['admin_name'],
                    'password' => Hash::make($data['admin_password']),
                    'referral_code' => 'MSADMIN' . strtoupper(Str::random(3)),
                    'role' => 'SUPER_ADMIN',
                    'status' => 'ACTIVE',
                    'email_verified_at' => now(),
                ]
            );
            $admin->update(['role' => 'SUPER_ADMIN', 'status' => 'ACTIVE']);
            UserProfile::firstOrCreate(['user_id' => $admin->id], ['is_verified' => true]);
            Wallet::firstOrCreate(['user_id' => $admin->id]);
            AdminSetting::setValue('site_name', $data['app_name'], 'website');
        });

        Storage::disk('local')->put('installed.lock', now()->toIso8601String());

        return redirect()->route('admin.login')->with('status', 'Installation complete! Sign in to the Super Admin Panel.');
    }

    private function writeEnv(array $data): void
    {
        $envPath = base_path('.env');
        $content = file_exists($envPath)
            ? file_get_contents($envPath)
            : file_get_contents(base_path('.env.example'));

        $replacements = [
            'APP_NAME' => '"' . addslashes($data['app_name']) . '"',
            'APP_ENV' => 'production',
            'APP_DEBUG' => 'false',
            'APP_URL' => $data['app_url'],
            'DB_HOST' => $data['db_host'],
            'DB_PORT' => $data['db_port'],
            'DB_DATABASE' => $data['db_name'],
            'DB_USERNAME' => $data['db_user'],
            'DB_PASSWORD' => '"' . addslashes((string) ($data['db_pass'] ?? '')) . '"',
            'GOOGLE_CLIENT_ID' => (string) ($data['google_client_id'] ?? ''),
            'GOOGLE_CLIENT_SECRET' => (string) ($data['google_client_secret'] ?? ''),
            'GOOGLE_REDIRECT_URI' => rtrim($data['app_url'], '/') . '/auth/google/callback',
        ];

        foreach ($replacements as $key => $value) {
            if (preg_match("/^{$key}=.*/m", $content)) {
                $content = preg_replace("/^{$key}=.*/m", "{$key}={$value}", $content);
            } else {
                $content .= "\n{$key}={$value}";
            }
        }

        file_put_contents($envPath, $content);
    }
}
