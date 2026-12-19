<?php $__env->startSection('title', 'Wallet — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-6xl mx-auto px-4 py-10 space-y-6">
    <div class="grid sm:grid-cols-3 gap-4">
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase">Available</div>
            <div class="text-2xl font-bold text-white mt-1">$<?php echo e(number_format($wallet?->available_balance ?? 0, 2)); ?></div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase">Pending</div>
            <div class="text-2xl font-bold text-amber-400 mt-1">$<?php echo e(number_format($wallet?->pending_balance ?? 0, 2)); ?></div>
        </div>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
            <div class="text-xs text-zinc-400 uppercase">Total Withdrawn</div>
            <div class="text-2xl font-bold text-emerald-400 mt-1">$<?php echo e(number_format($wallet?->total_withdrawn ?? 0, 2)); ?></div>
        </div>
    </div>

    <div class="grid md:grid-cols-4 gap-3">
        <?php $__currentLoopData = $methods; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $m): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
            <div class="bg-[#1B1D23] border border-white/10 rounded-xl p-4 text-sm">
                <div class="font-bold text-white"><?php echo e($m->name); ?></div>
                <div class="text-xs text-zinc-400 mt-1"><?php echo e($m->network_label); ?></div>
                <div class="text-xs text-zinc-300 mt-2">Min withdraw: $<?php echo e(number_format($m->min_withdraw, 2)); ?></div>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
    </div>

    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6">
        <h2 class="font-bold text-white mb-4">Ledger History</h2>
        <div class="overflow-x-auto">
            <table class="w-full text-sm text-left">
                <thead class="text-xs uppercase text-zinc-400 border-b border-white/10">
                    <tr><th class="py-2">Title</th><th class="py-2">Type</th><th class="py-2">Status</th><th class="py-2 text-right">Amount</th></tr>
                </thead>
                <tbody class="divide-y divide-white/5">
                    <?php $__empty_1 = true; $__currentLoopData = $transactions; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $tx): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
                        <tr>
                            <td class="py-3 text-white"><?php echo e($tx->title); ?></td>
                            <td class="py-3 text-zinc-400"><?php echo e($tx->type); ?></td>
                            <td class="py-3 text-zinc-300"><?php echo e($tx->status); ?></td>
                            <td class="py-3 text-right font-semibold <?php echo e($tx->direction === 'CREDIT' ? 'text-emerald-400' : 'text-[#FF334F]'); ?>">
                                <?php echo e($tx->direction === 'CREDIT' ? '+' : '-'); ?>$<?php echo e(number_format($tx->amount, 2)); ?>

                            </td>
                        </tr>
                    <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
                        <tr><td colspan="4" class="py-6 text-center text-zinc-400">No ledger entries yet.</td></tr>
                    <?php endif; ?>
                </tbody>
            </table>
        </div>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/wallet.blade.php ENDPATH**/ ?>