<!DOCTYPE html>
<html lang="en" class="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>MiniSocial — Web Installer</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-[#101114] text-zinc-100 min-h-screen py-12 px-4">
    <div class="max-w-2xl mx-auto">
        <div class="flex items-center gap-3 mb-8">
            <span class="w-10 h-10 rounded-xl bg-[#FF334F] flex items-center justify-center font-black text-white text-lg">M</span>
            <div>
                <h1 class="text-2xl font-bold">MiniSocial One-Time Installer</h1>
                <p class="text-xs text-zinc-400">Automatically locked once installation completes.</p>
            </div>
        </div>

        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6 mb-6">
            <h2 class="font-semibold text-white mb-3">1. Server Requirements</h2>
            <div class="grid sm:grid-cols-2 gap-2.5 text-sm">
                <?php $__currentLoopData = $requirements; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $label => $ok): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
                    <div class="flex items-center justify-between px-3 py-2 rounded-lg bg-[#101114]">
                        <span><?php echo e($label); ?></span>
                        <span class="font-semibold <?php echo e($ok ? 'text-emerald-400' : 'text-red-400'); ?>"><?php echo e($ok ? 'OK' : 'MISSING'); ?></span>
                    </div>
                <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
            </div>
        </div>

        <?php if($errors->any()): ?>
            <div class="mb-5 rounded-xl bg-red-500/10 border border-red-500/30 text-red-300 px-4 py-3 text-sm">
                <?php echo e($errors->first()); ?>

            </div>
        <?php endif; ?>

        <form method="POST" action="<?php echo e(route('install.run')); ?>" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6 space-y-5">
            <?php echo csrf_field(); ?>
            <h2 class="font-semibold text-white">2. Application & Database</h2>
            <div class="grid sm:grid-cols-2 gap-4">
                <input name="app_name" value="<?php echo e(old('app_name', 'MiniSocial')); ?>" placeholder="App Name" required class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
                <input name="app_url" value="<?php echo e(old('app_url', url('/'))); ?>" placeholder="https://yourdomain.com" required class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
                <input name="db_host" value="<?php echo e(old('db_host', '127.0.0.1')); ?>" placeholder="DB Host" required class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
                <input name="db_port" value="<?php echo e(old('db_port', '3306')); ?>" placeholder="DB Port" required class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
                <input name="db_name" value="<?php echo e(old('db_name')); ?>" placeholder="MySQL Database Name" required class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
                <input name="db_user" value="<?php echo e(old('db_user')); ?>" placeholder="MySQL Username" required class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
                <input name="db_pass" type="password" placeholder="MySQL Password" class="sm:col-span-2 rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
            </div>

            <h2 class="font-semibold text-white pt-2">3. Super Admin Account</h2>
            <div class="grid sm:grid-cols-2 gap-4">
                <input name="admin_name" value="<?php echo e(old('admin_name')); ?>" placeholder="Admin Name" required class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
                <input name="admin_email" type="email" value="<?php echo e(old('admin_email')); ?>" placeholder="Admin Email" required class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
                <input name="admin_password" type="password" placeholder="Admin Password (min 8)" required class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
                <input name="admin_password_confirmation" type="password" placeholder="Confirm Password" required class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
            </div>

            <h2 class="font-semibold text-white pt-2">4. Google OAuth (Optional)</h2>
            <div class="grid sm:grid-cols-2 gap-4">
                <input name="google_client_id" placeholder="Google Client ID" class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
                <input name="google_client_secret" placeholder="Google Client Secret" class="rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5 text-sm">
            </div>

            <button type="submit" <?php echo e($allPassed ? '' : 'disabled'); ?> class="w-full py-3 rounded-xl bg-[#FF334F] hover:bg-[#ff4963] disabled:opacity-40 text-white font-semibold">
                Run Migrations, Seed Channels & Install
            </button>
        </form>
    </div>
</body>
</html>
<?php /**PATH /app/applet/backend/resources/views/install/wizard.blade.php ENDPATH**/ ?>