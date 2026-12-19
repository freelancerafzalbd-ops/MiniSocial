<?php $__env->startSection('header', 'PTC Advertisements'); ?>
<?php $__env->startSection('content'); ?>
<form method="POST" action="<?php echo e(route('admin.ptc.store')); ?>" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 grid md:grid-cols-3 gap-3">
    <?php echo csrf_field(); ?>
    <input name="title" placeholder="Ad Title" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="advertiser_name" placeholder="Advertiser" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="target_url" type="url" placeholder="https://..." required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="duration_seconds" type="number" min="5" value="10" placeholder="Seconds" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="reward_amount" type="number" step="0.005" value="0.05" placeholder="Reward ($)" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="description" placeholder="Short description" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <button class="md:col-span-3 py-2.5 rounded-xl bg-[#FF334F] text-white font-semibold text-sm">Publish PTC Campaign</button>
</form>
<div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-2 text-sm">
    <?php $__currentLoopData = $ads; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $ad): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
        <div class="flex items-center justify-between py-2 border-b border-white/5">
            <div><strong class="text-white"><?php echo e($ad->title); ?></strong> <span class="text-zinc-400">· <?php echo e($ad->duration_seconds); ?>s · $<?php echo e(number_format($ad->reward_amount, 3)); ?></span></div>
            <div class="text-xs text-zinc-400"><?php echo e($ad->impressions); ?> impr · <?php echo e($ad->clicks); ?> clicks · <?php echo e($ad->status); ?></div>
        </div>
    <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/ptc.blade.php ENDPATH**/ ?>