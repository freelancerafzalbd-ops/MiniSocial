<!DOCTYPE html>
<html lang="en" class="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><?php echo $__env->yieldContent('title', 'Super Admin — MiniSocial'); ?></title>
    <script src="https://cdn.tailwindcss.com"></script>
</head>
<body class="bg-[#101114] text-zinc-100 min-h-screen flex">
    <aside class="w-64 shrink-0 bg-[#1B1D23] border-r border-white/10 hidden md:flex flex-col">
        <div class="h-16 px-5 flex items-center gap-3 border-b border-white/10">
            <span class="w-8 h-8 rounded-xl bg-[#FF334F] flex items-center justify-center font-black text-white">M</span>
            <div>
                <div class="font-bold text-sm">MiniSocial</div>
                <div class="text-[11px] text-[#FF334F] uppercase tracking-wider font-semibold">Super Admin</div>
            </div>
        </div>
        <nav class="flex-1 p-3 space-y-1 text-sm overflow-y-auto">
            <?php
                $nav = [
                    ['route' => 'admin.dashboard', 'label' => 'Dashboard'],
                    ['route' => 'admin.users', 'label' => 'Users & Balances'],
                    ['route' => 'admin.channels', 'label' => '15 Income Channels'],
                    ['route' => 'admin.jobs', 'label' => 'Micro Jobs & Proofs'],
                    ['route' => 'admin.ptc', 'label' => 'PTC Advertisements'],
                    ['route' => 'admin.short-links', 'label' => 'Short Links'],
                    ['route' => 'admin.surveys', 'label' => 'Surveys'],
                    ['route' => 'admin.social', 'label' => 'Social Moderation'],
                    ['route' => 'admin.wallet', 'label' => 'Deposits & Withdrawals'],
                    ['route' => 'admin.payments', 'label' => 'Payment Methods'],
                    ['route' => 'admin.announcements', 'label' => 'Announcements'],
                    ['route' => 'admin.tickets', 'label' => 'Support Tickets'],
                    ['route' => 'admin.settings', 'label' => 'System Settings'],
                    ['route' => 'admin.audit-logs', 'label' => 'Audit Logs'],
                ];
            ?>
            <?php $__currentLoopData = $nav; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $item): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
                <a href="<?php echo e(route($item['route'])); ?>"
                   class="block px-3.5 py-2.5 rounded-xl transition <?php echo e(request()->routeIs($item['route']) ? 'bg-[#FF334F] text-white font-semibold' : 'text-zinc-300 hover:bg-white/5 hover:text-white'); ?>">
                    <?php echo e($item['label']); ?>

                </a>
            <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
        </nav>
        <div class="p-3 border-t border-white/10">
            <form method="POST" action="<?php echo e(route('admin.logout')); ?>">
                <?php echo csrf_field(); ?>
                <button type="submit" class="w-full py-2.5 rounded-xl bg-white/5 hover:bg-white/10 text-sm text-zinc-300">Sign Out</button>
            </form>
        </div>
    </aside>

    <div class="flex-1 min-w-0 flex flex-col">
        <header class="h-16 border-b border-white/10 bg-[#101114] px-6 flex items-center justify-between">
            <h1 class="font-semibold text-lg"><?php echo $__env->yieldContent('header', 'Control Panel'); ?></h1>
            <a href="<?php echo e(route('home')); ?>" class="text-xs text-zinc-400 hover:text-white">View Live Site →</a>
        </header>
        <main class="p-6 flex-1 space-y-6">
            <?php if(session('status')): ?>
                <div class="rounded-xl border border-emerald-500/30 bg-emerald-500/10 text-emerald-300 px-4 py-3 text-sm">
                    <?php echo e(session('status')); ?>

                </div>
            <?php endif; ?>
            <?php if($errors->any()): ?>
                <div class="rounded-xl border border-red-500/30 bg-red-500/10 text-red-300 px-4 py-3 text-sm">
                    <?php echo e($errors->first()); ?>

                </div>
            <?php endif; ?>
            <?php echo $__env->yieldContent('content'); ?>
        </main>
    </div>
</body>
</html>
<?php /**PATH /app/applet/backend/resources/views/layouts/admin.blade.php ENDPATH**/ ?>