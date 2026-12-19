<?php $__env->startSection('header', 'Support Tickets'); ?>
<?php $__env->startSection('content'); ?>
<div class="space-y-4">
    <?php $__empty_1 = true; $__currentLoopData = $tickets; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $t): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
            <div class="flex justify-between">
                <div>
                    <div class="font-bold text-white"><?php echo e($t->subject); ?></div>
                    <div class="text-xs text-zinc-400"><?php echo e($t->user?->name); ?> (<?php echo e($t->user?->email); ?>) · <?php echo e($t->status); ?></div>
                </div>
            </div>
            <p class="text-sm text-zinc-300"><?php echo e($t->message); ?></p>
            <form method="POST" action="<?php echo e(route('admin.tickets.reply', $t->id)); ?>" class="flex flex-wrap gap-2">
                <?php echo csrf_field(); ?>
                <input name="admin_reply" value="<?php echo e($t->admin_reply); ?>" placeholder="Write admin reply..." required class="flex-1 min-w-[220px] rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
                <select name="status" class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
                    <option value="ANSWERED">ANSWERED</option>
                    <option value="CLOSED">CLOSED</option>
                </select>
                <button class="px-4 py-2 rounded-xl bg-[#FF334F] text-white text-sm font-semibold">Send Reply</button>
            </form>
        </div>
    <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
        <p class="text-zinc-400 text-sm">No support tickets yet.</p>
    <?php endif; ?>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/tickets.blade.php ENDPATH**/ ?>