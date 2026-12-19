<!DOCTYPE html>
<html lang="en" class="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Sign In — MiniSocial</title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-[#101114] text-zinc-100 min-h-screen flex items-center justify-center p-4">
    <div class="w-full max-w-md bg-[#1B1D23] border border-white/10 rounded-2xl p-8">
        <div class="flex items-center gap-3 mb-6">
            <span class="w-10 h-10 rounded-xl bg-[#FF334F] flex items-center justify-center font-black text-white">M</span>
            <div>
                <h1 class="text-xl font-bold text-white">Super Admin Portal</h1>
                <p class="text-xs text-zinc-400">Authorized administrators only</p>
            </div>
        </div>
        <?php if($errors->any()): ?>
            <div class="mb-4 rounded-xl bg-red-500/10 border border-red-500/30 text-red-300 px-3.5 py-2.5 text-sm"><?php echo e($errors->first()); ?></div>
        <?php endif; ?>
        <?php if(session('status')): ?>
            <div class="mb-4 rounded-xl bg-emerald-500/10 border border-emerald-500/30 text-emerald-300 px-3.5 py-2.5 text-sm"><?php echo e(session('status')); ?></div>
        <?php endif; ?>
        <form method="POST" action="<?php echo e(route('admin.login.submit')); ?>" class="space-y-4">
            <?php echo csrf_field(); ?>
            <input name="email" type="email" value="<?php echo e(old('email')); ?>" placeholder="Admin email" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
            <input name="password" type="password" placeholder="Password" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
            <button type="submit" class="w-full py-3 rounded-xl bg-[#FF334F] hover:bg-[#ff4963] text-white font-semibold">Sign In to /admin</button>
        </form>
    </div>
</body>
</html>
<?php /**PATH /app/applet/backend/resources/views/admin/login.blade.php ENDPATH**/ ?>