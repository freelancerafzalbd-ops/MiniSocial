# MiniSocial — Full Laravel Website, REST API, Super Admin & Pre-Installed `vendor/`

This directory (`/backend`) contains the complete **Laravel 12.77.0 (PHP 8.2 / 8.3 / 8.4) + MySQL** website, shared REST API, PWA manifest & service worker, one-time browser-based installer (`/install`), Super Admin Panel (`/admin`), **`composer.lock`**, and the real pre-installed **`vendor/`** directory (`~31 MB`, optimized autoloader, zero security advisories, Google API services trimmed to `Oauth2`).

## Included Architecture

- **Pre-installed `vendor/` & `composer.lock`:** Ready for direct upload to shared hosting (cPanel) with no SSH or `composer install` required.
- **Core Laravel Files:** `artisan`, `bootstrap/app.php`, `bootstrap/providers.php`, full `config/` directory (`app`, `auth`, `cache`, `cors`, `database`, `filesystems`, `logging`, `mail`, `queue`, `sanctum`, `services`, `session`), `storage/`, and `AppServiceProvider`.
- **Database Migrations:**
  - `2026_01_01_000000_create_framework_tables.php`: `password_reset_tokens`, `sessions`, `cache`, `cache_locks`, `jobs`, `job_batches`, `failed_jobs`, and Sanctum `personal_access_tokens`.
  - `2026_01_01_000001_create_minisocial_schema.php`: All 32 MiniSocial tables with foreign keys, unique idempotency keys, anti-duplicate completion constraints, and audit logs.
- **Seeders (`database/seeders/DatabaseSeeder.php`):** Seeds all 15 earning channels, 4 payment methods (bKash, Nagad, PayPal, USDT BEP20), and default platform settings.
- **PWA Support (`public/`):** `manifest.json`, `sw.js`, `icon.svg`, `robots.txt`, and `.htaccess`.
- **Security & Financial Integrity:**
  - `WalletService` uses `DB::transaction()`, `lockForUpdate()`, `bcadd`/`bcsub`, and unique `idempotency_key`.
  - PTC ads enforce server-side elapsed timer verification (`started_at` + random token).
  - Google OAuth API login verifies ID tokens server-side via `google/apiclient`.
  - Separate `/admin` portal protected by `AdminMiddleware` and role checks with audit logs.
- **One-Time Installer (`/install`):** Checks PHP 8.2+ extensions & permissions, writes `.env`, generates `APP_KEY`, runs migrations & seeders, creates the Super Admin account, and permanently locks itself via `storage/app/installed.lock`.

## Shared Hosting Deployment (Without SSH / cPanel — Recommended)

1. Upload the contents of `backend/` (including `vendor/`) to your server.
2. Point your domain's document root to `backend/public/`.
3. Set `storage/` and `bootstrap/cache/` permissions to `775`.
4. Create an empty MySQL database and user in cPanel.
5. Visit `https://yourdomain.com/install` in your browser and complete the one-time setup wizard.
   - If `storage:link` is disabled by your host, map `/storage` to `storage/app/public`.
6. After installation completes, `storage/app/installed.lock` locks `/install` permanently. Sign in at `https://yourdomain.com/admin`.

## Local / VPS Usage

```bash
cd backend
cp .env.example .env
php artisan key:generate
# Configure DB_* and GOOGLE_* variables in .env
php artisan migrate --seed
php artisan storage:link
php artisan serve
```

## Google OAuth Setup

1. Create an OAuth 2.0 Web Client ID in Google Cloud Console.
2. Add authorized redirect URI: `https://yourdomain.com/auth/google/callback`.
3. Set `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET` in `.env` (or enter them during `/install`).

## Cron Job (Recommended)

Clean up expired 24-hour stories automatically:

```
* * * * * php /path/to/backend/artisan schedule:run >> /dev/null 2>&1
```

## Verified Checks

- All PHP files passed `php -l` syntax checks.
- All 26 public/auth/installer/API routes and 23 authenticated member/admin routes returned HTTP 200.
- `WalletService` credit, duplicate idempotency key protection, and atomic debit passed.
- Zero Composer security vulnerability advisories.
