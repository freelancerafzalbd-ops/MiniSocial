<?php $__env->startSection('header', 'Payment Methods'); ?>
<?php $__env->startSection('content'); ?>
<div class="grid md:grid-cols-2 gap-4">
    <?php $__currentLoopData = $methods; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $m): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
        <form method="POST" action="<?php echo e(route('admin.payments.update', $m->id)); ?>" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3 text-xs">
            <?php echo csrf_field(); ?>
            <div class="flex items-center justify-between">
                <span class="text-base font-bold text-white"><?php echo e($m->name); ?></span>
                <label class="flex items-center gap-1.5"><input type="checkbox" name="enabled" value="1" <?php echo e($m->enabled ? 'checked' : ''); ?>> Enabled</label>
            </div>
            <div class="grid grid-cols-2 gap-2">
                <label>Min Deposit<input name="min_deposit" type="number" step="0.01" value="<?php echo e($m->min_deposit); ?>" class="mt-1 w-full rounded-lg bg-[#101114] border border-white/10 px-2.5 py-1.5"></label>
                <label>Max Deposit<input name="max_deposit" type="number" step="0.01" value="<?php echo e($m->max_deposit); ?>" class="mt-1 w-full rounded-lg bg-[#101114] border border-white/10 px-2.5 py-1.5"></label>
                <label>Min Withdraw<input name="min_withdraw" type="number" step="0.01" value="<?php echo e($m->min_withdraw); ?>" class="mt-1 w-full rounded-lg bg-[#101114] border border-white/10 px-2.5 py-1.5"></label>
                <label>Max Withdraw<input name="max_withdraw" type="number" step="0.01" value="<?php echo e($m->max_withdraw); ?>" class="mt-1 w-full rounded-lg bg-[#101114] border border-white/10 px-2.5 py-1.5"></label>
            </div>
            <textarea name="instructions" rows="2" class="w-full rounded-lg bg-[#101114] border border-white/10 px-2.5 py-1.5"><?php echo e($m->instructions); ?></textarea>
            <button class="px-4 py-2 rounded-lg bg-[#FF334F] text-white font-semibold">Save <?php echo e($m->name); ?></button>
        </form>
    <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/payments.blade.php ENDPATH**/ ?>