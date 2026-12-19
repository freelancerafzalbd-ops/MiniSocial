<?php $__env->startSection('header', 'Announcements'); ?>
<?php $__env->startSection('content'); ?>
<form method="POST" action="<?php echo e(route('admin.announcements.store')); ?>" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
    <?php echo csrf_field(); ?>
    <div class="grid md:grid-cols-3 gap-3">
        <input name="title" placeholder="Announcement title" required class="md:col-span-2 rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
        <input name="badge" value="UPDATE" placeholder="Badge" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    </div>
    <textarea name="message" rows="3" placeholder="Message body..." required class="w-full rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm"></textarea>
    <button class="px-5 py-2 rounded-xl bg-[#FF334F] text-white text-sm font-semibold">Publish</button>
</form>
<div class="space-y-3">
    <?php $__currentLoopData = $announcements; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $a): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-4">
            <span class="text-[11px] font-bold uppercase text-[#FF334F]"><?php echo e($a->badge); ?></span>
            <h3 class="font-semibold text-white mt-1"><?php echo e($a->title); ?></h3>
            <p class="text-sm text-zinc-400 mt-1"><?php echo e($a->message); ?></p>
        </div>
    <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/announcements.blade.php ENDPATH**/ ?>