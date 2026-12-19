MiniSocial Automated Build (APK + Laravel vendor/)
====================================================
Why app-debug.apk and backend/vendor/ are not directly in GitHub:
Google AI Studio's GitHub sync and ZIP export automatically skip large
binary files (.apk) and dependency/build folders (vendor/, .build-outputs/).

How to download BOTH real files directly from GitHub:
1. Sync/push this project to GitHub (Afzalbdshoping/MiniSocial) from AI Studio.
2. Open your repo on GitHub.
   - If `.github/workflows/build-apk-and-laravel.yml` synced automatically:
     Go to the **Actions** tab -> "Build MiniSocial APK & Laravel Vendor ZIP"
     -> click "Run workflow" (or wait for the automatic push build).
   - If `.github/` was skipped by AI Studio sync:
     On GitHub click **Add file -> Create new file**, name it:
     `.github/workflows/build-apk-and-laravel.yml`
     and paste the exact contents of `APK_DOWNLOAD/build-apk-and-laravel.yml`,
     then click **Commit changes**.
3. Wait 3-5 minutes for GitHub Actions to finish.
4. Download BOTH ready files from GitHub:
   - **Releases** -> `latest`:
     * `app-debug.apk` (real installable signed debug APK, > 1 MB)
     * `minisocial-laravel-with-vendor.zip` (complete Laravel site + real `vendor/`)
   - Or from the completed workflow run under **Artifacts**.
