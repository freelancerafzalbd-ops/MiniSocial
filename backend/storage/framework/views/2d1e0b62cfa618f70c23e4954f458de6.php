<?php $__env->startSection('title', 'Dashboard — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-7xl mx-auto px-4 py-10 space-y-8">
    <div class="flex flex-wrap items-center justify-between gap-4">
        <div>
            <h1 class="text-2xl font-bold text-white">Welcome back, <?php echo e($user->name); ?></h1>
            <p class="text-sm text-zinc-400">Referral code: <span class="text-[#FF334F] font-mono font-semibold"><?php echo e($user->referral_code); ?></span> · Level <?php echo e($user->account_level); ?></p>
        </div>
        <div class="flex items-center gap-3">
            <a href="<?php echo e(route('wallet')); ?>" class="px-4 py-2 rounded-xl bg-[#FF334F] text-white text-sm font-semibold">Wallet</a>
            <form method="POST" action="<?php echo e(route('logout')); ?>"><?php echo csrf_field(); ?><button class="px-4 py-2 rounded-xl bg-[#1B1D23] border border-white/10 text-sm">Sign Out</button></form>
        </div>
    </div>

    <div class="grid sm:grid-cols-2 lg:grid-cols-4 gap-4">
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase">Available Balance</div>
            <div class="text-2xl font-bold text-white mt-2">$<?php echo e(number_format($user->wallet?->available_balance ?? 0, 2)); ?></div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase">Today's Earnings</div>
            <div class="text-2xl font-bold text-emerald-400 mt-2">$<?php echo e(number_format($user->wallet?->today_earnings ?? 0, 2)); ?></div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase">Lifetime Earnings</div>
            <div class="text-2xl font-bold text-white mt-2">$<?php echo e(number_format($user->wallet?->total_earnings ?? 0, 2)); ?></div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase">Referrals</div>
            <div class="text-2xl font-bold text-[#FF334F] mt-2"><?php echo e($referralCount); ?></div>
        </div>
    </div>

    <div class="grid lg:grid-cols-2 gap-6">
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6">
            <h2 class="font-bold text-white mb-4">Recent Ledger Transactions</h2>
            <div class="space-y-3 text-sm">
                <?php $__empty_1 = true; $__currentLoopData = $transactions; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $tx): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
                    <div class="flex items-center justify-between py-2 border-b border-white/5">
                        <div>
                            <div class="font-medium text-white"><?php echo e($tx->title); ?></div>
                            <div class="text-xs text-zinc-400"><?php echo e($tx->created_at->diffForHumans()); ?> · <?php echo e($tx->status); ?></div>
                        </div>
                        <span class="font-semibold <?php echo e($tx->direction === 'CREDIT' ? 'text-emerald-400' : 'text-[#FF334F]'); ?>">
                            <?php echo e($tx->direction === 'CREDIT' ? '+' : '-'); ?>$<?php echo e(number_format($tx->amount, 2)); ?>

                        </span>
                    </div>
                <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
                    <p class="text-zinc-400">No transactions yet. Start earning from any of the 15 channels.</p>
                <?php endif; ?>
            </div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6">
            <h2 class="font-bold text-white mb-4">Quick Earning Shortcuts</h2>
            <div class="grid sm:grid-cols-2 gap-3">
                <?php $__currentLoopData = $channels; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $ch): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
                    <a href="<?php echo e(route('earn-hub')); ?>" class="rounded-xl bg-[#101114] border border-white/5 p-3.5 hover:border-[#FF334F]/50 transition">
                        <div class="font-semibold text-white text-sm"><?php echo e($ch->title); ?></div>
                        <div class="text-xs text-emerald-400 mt-1">$<?php echo e(number_format($ch->reward_amount, 2)); ?> / task</div>
                    </a>
                <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
            </div>
        </div>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/dashboard.blade.php ENDPATH**/ ?>