<?php $__env->startSection('title', $page['title'] . ' — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-4xl mx-auto px-4 py-12">
    <h1 class="text-3xl font-extrabold text-white"><?php echo e($page['title']); ?></h1>
    <p class="text-zinc-400 mt-2 text-lg"><?php echo e($page['subtitle']); ?></p>
    <div class="mt-8 space-y-5">
        <?php $__currentLoopData = $page['sections']; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $section): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6">
                <h2 class="text-lg font-bold text-white"><?php echo e($section['heading']); ?></h2>
                <p class="text-zinc-300 mt-2 leading-relaxed"><?php echo e($section['body']); ?></p>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/info.blade.php ENDPATH**/ ?>