<?php $__env->startSection('title', 'MiniSocial — Earn Across 15 Channels'); ?>
<?php $__env->startSection('content'); ?>
<section class="max-w-7xl mx-auto px-4 pt-16 pb-12 grid lg:grid-cols-2 gap-10 items-center">
    <div>
        <span class="inline-flex items-center px-3 py-1 rounded-full bg-[#FF334F]/15 text-[#FF334F] text-xs font-semibold uppercase tracking-wider mb-5">
            One Platform · Web + Mobile PWA
        </span>
        <h1 class="text-4xl md:text-5xl font-extrabold tracking-tight text-white leading-tight">
            Social Earning Built for Real Payouts.
        </h1>
        <p class="mt-4 text-zinc-400 text-lg max-w-xl">
            Complete micro jobs, server-verified PTC ads, short links, and surveys, share moments in the social feed, and withdraw via bKash, Nagad, PayPal, or USDT BEP20.
        </p>
        <div class="mt-8 flex flex-wrap gap-3">
            <a href="<?php echo e(route('register')); ?>" class="px-6 py-3 rounded-xl bg-[#FF334F] hover:bg-[#ff4963] text-white font-semibold transition">Start Earning</a>
            <a href="<?php echo e(route('earn-hub')); ?>" class="px-6 py-3 rounded-xl bg-[#1B1D23] hover:bg-zinc-800 border border-white/10 text-zinc-100 font-medium transition">Explore 15 Channels</a>
        </div>
    </div>
    <div class="grid grid-cols-2 gap-4">
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase tracking-wider">Members</div>
            <div class="text-3xl font-bold text-white mt-2"><?php echo e(number_format($stats['users'])); ?></div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase tracking-wider">Active Channels</div>
            <div class="text-3xl font-bold text-[#FF334F] mt-2"><?php echo e($stats['channels']); ?></div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase tracking-wider">Total Paid Out</div>
            <div class="text-3xl font-bold text-emerald-400 mt-2">$<?php echo e(number_format($stats['paid_out'], 2)); ?></div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase tracking-wider">Open Micro Jobs</div>
            <div class="text-3xl font-bold text-white mt-2"><?php echo e(number_format($stats['jobs'])); ?></div>
        </div>
    </div>
</section>

<section class="max-w-7xl mx-auto px-4 py-10">
    <div class="flex items-center justify-between mb-6">
        <h2 class="text-2xl font-bold text-white">Multi-Income Hub</h2>
        <a href="<?php echo e(route('earn-hub')); ?>" class="text-sm text-[#FF334F] font-semibold hover:underline">View all 15 →</a>
    </div>
    <div class="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <?php $__currentLoopData = $channels; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $ch): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 flex flex-col justify-between">
                <div>
                    <div class="text-xs text-[#FF334F] font-semibold uppercase"><?php echo e($ch->category); ?></div>
                    <h3 class="font-bold text-white mt-1"><?php echo e($ch->title); ?></h3>
                    <p class="text-sm text-zinc-400 mt-1.5"><?php echo e($ch->description); ?></p>
                </div>
                <div class="mt-4 pt-3 border-t border-white/5 flex items-center justify-between text-xs">
                    <span class="text-emerald-400 font-semibold">$<?php echo e(number_format($ch->reward_amount, 2)); ?> / task</span>
                    <span class="text-zinc-400">Limit: <?php echo e($ch->daily_limit); ?>/day</span>
                </div>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
    </div>
</section>

<?php if($announcements->isNotEmpty()): ?>
<section class="max-w-7xl mx-auto px-4 py-8">
    <h2 class="text-xl font-bold text-white mb-4">Latest Announcements</h2>
    <div class="grid md:grid-cols-3 gap-4">
        <?php $__currentLoopData = $announcements; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $a): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
                <span class="text-[11px] font-bold uppercase px-2 py-0.5 rounded bg-[#FF334F]/15 text-[#FF334F]"><?php echo e($a->badge); ?></span>
                <h3 class="font-semibold text-white mt-2"><?php echo e($a->title); ?></h3>
                <p class="text-sm text-zinc-400 mt-1"><?php echo e($a->message); ?></p>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
    </div>
</section>
<?php endif; ?>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/home.blade.php ENDPATH**/ ?>