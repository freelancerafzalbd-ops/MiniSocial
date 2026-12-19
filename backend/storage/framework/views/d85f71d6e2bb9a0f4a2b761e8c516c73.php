<?php $__env->startSection('header', 'Short Links'); ?>
<?php $__env->startSection('content'); ?>
<form method="POST" action="<?php echo e(route('admin.short-links.store')); ?>" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 grid md:grid-cols-3 gap-3">
    <?php echo csrf_field(); ?>
    <input name="title" placeholder="Title" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="publisher" placeholder="Provider / Publisher" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="destination_url" type="url" placeholder="https://..." required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="reward_amount" type="number" step="0.005" value="0.08" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="daily_limit" type="number" value="5" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <button class="rounded-xl bg-[#FF334F] text-white font-semibold text-sm">Add Short Link</button>
</form>
<div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-2 text-sm">
    <?php $__currentLoopData = $links; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $l): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
        <div class="flex justify-between py-2 border-b border-white/5">
            <span class="text-white font-medium"><?php echo e($l->title); ?> <span class="text-zinc-400">(<?php echo e($l->publisher); ?>)</span></span>
            <span class="text-emerald-400 font-semibold">$<?php echo e(number_format($l->reward_amount, 3)); ?></span>
        </div>
    <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/short-links.blade.php ENDPATH**/ ?>