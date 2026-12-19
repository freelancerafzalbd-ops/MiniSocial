<?php $__env->startSection('header', '15 Earning Channels Configuration'); ?>
<?php $__env->startSection('content'); ?>
<div class="grid md:grid-cols-2 gap-4">
    <?php $__currentLoopData = $channels; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $ch): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
        <form method="POST" action="<?php echo e(route('admin.channels.update', $ch->id)); ?>" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
            <?php echo csrf_field(); ?>
            <div class="flex items-center justify-between">
                <span class="text-xs font-mono text-[#FF334F]"><?php echo e($ch->slug); ?></span>
                <label class="flex items-center gap-2 text-xs text-zinc-300">
                    <input type="checkbox" name="enabled" value="1" <?php echo e($ch->enabled ? 'checked' : ''); ?>> Enabled
                </label>
            </div>
            <input name="title" value="<?php echo e($ch->title); ?>" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
            <div class="grid grid-cols-3 gap-2 text-xs">
                <label>Reward ($)<input name="reward_amount" type="number" step="0.0001" value="<?php echo e($ch->reward_amount); ?>" class="mt-1 w-full rounded-lg bg-[#101114] border border-white/10 px-2 py-1.5"></label>
                <label>Daily Limit<input name="daily_limit" type="number" value="<?php echo e($ch->daily_limit); ?>" class="mt-1 w-full rounded-lg bg-[#101114] border border-white/10 px-2 py-1.5"></label>
                <label>Min Level<input name="min_level" type="number" value="<?php echo e($ch->min_level); ?>" class="mt-1 w-full rounded-lg bg-[#101114] border border-white/10 px-2 py-1.5"></label>
            </div>
            <div class="flex items-center justify-between pt-1">
                <label class="flex items-center gap-2 text-xs text-zinc-400">
                    <input type="checkbox" name="requires_approval" value="1" <?php echo e($ch->requires_approval ? 'checked' : ''); ?>> Requires Approval
                </label>
                <button class="px-4 py-1.5 rounded-lg bg-[#FF334F] text-white text-xs font-semibold">Save</button>
            </div>
        </form>
    <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/channels.blade.php ENDPATH**/ ?>