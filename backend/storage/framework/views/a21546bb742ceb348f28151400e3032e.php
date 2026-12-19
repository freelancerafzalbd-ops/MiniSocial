<?php $__env->startSection('header', 'Deposits & Withdrawals Queue'); ?>
<?php $__env->startSection('content'); ?>
<div class="space-y-6">
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
        <h2 class="font-bold text-white">Deposits</h2>
        <?php $__empty_1 = true; $__currentLoopData = $deposits; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $d): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
            <div class="py-3 border-b border-white/5 flex flex-wrap items-center justify-between gap-3 text-sm">
                <div>
                    <div class="text-white font-medium"><?php echo e($d->user?->name); ?> · $<?php echo e(number_format($d->amount, 2)); ?> via <?php echo e($d->paymentMethod?->name); ?></div>
                    <div class="text-xs text-zinc-400">Ref: <?php echo e($d->tx_reference); ?> · Sender: <?php echo e($d->sender_account); ?> · <?php echo e($d->status); ?></div>
                </div>
                <?php if($d->status === 'PENDING'): ?>
                    <form method="POST" action="<?php echo e(route('admin.deposits.review', $d->id)); ?>" class="flex gap-2">
                        <?php echo csrf_field(); ?>
                        <button name="decision" value="APPROVED" class="px-3 py-1.5 rounded-lg bg-emerald-600 text-white text-xs font-semibold">Approve</button>
                        <button name="decision" value="REJECTED" class="px-3 py-1.5 rounded-lg bg-red-600 text-white text-xs font-semibold">Reject</button>
                    </form>
                <?php endif; ?>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
            <p class="text-sm text-zinc-400">No deposits found.</p>
        <?php endif; ?>
    </div>

    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
        <h2 class="font-bold text-white">Withdrawals</h2>
        <?php $__empty_1 = true; $__currentLoopData = $withdrawals; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $w): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
            <div class="py-3 border-b border-white/5 flex flex-wrap items-center justify-between gap-3 text-sm">
                <div>
                    <div class="text-white font-medium"><?php echo e($w->user?->name); ?> · $<?php echo e(number_format($w->amount, 2)); ?> via <?php echo e($w->paymentMethod?->name); ?></div>
                    <div class="text-xs text-zinc-400">To: <?php echo e($w->destination_account); ?> · <?php echo e($w->status); ?></div>
                </div>
                <?php if($w->status === 'PENDING'): ?>
                    <form method="POST" action="<?php echo e(route('admin.withdrawals.review', $w->id)); ?>" class="flex gap-2">
                        <?php echo csrf_field(); ?>
                        <input name="payout_tx_reference" placeholder="Payout TrxID" class="w-32 rounded-lg bg-[#101114] border border-white/10 px-2 py-1 text-xs">
                        <button name="decision" value="APPROVED" class="px-3 py-1.5 rounded-lg bg-emerald-600 text-white text-xs font-semibold">Approve</button>
                        <button name="decision" value="REJECTED" class="px-3 py-1.5 rounded-lg bg-red-600 text-white text-xs font-semibold">Reject & Refund</button>
                    </form>
                <?php endif; ?>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
            <p class="text-sm text-zinc-400">No withdrawals found.</p>
        <?php endif; ?>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/wallet.blade.php ENDPATH**/ ?>