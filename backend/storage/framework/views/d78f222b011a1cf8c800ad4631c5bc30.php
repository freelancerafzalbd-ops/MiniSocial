<?php $__env->startSection('title', $title . ' — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-7xl mx-auto px-4 py-12">
    <h1 class="text-3xl font-extrabold text-white"><?php echo e($title); ?></h1>
    <p class="text-zinc-400 mt-2"><?php echo e($subtitle); ?></p>
    <div class="grid md:grid-cols-2 lg:grid-cols-3 gap-5 mt-8">
        <?php $__empty_1 = true; $__currentLoopData = $items; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $item): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 flex flex-col justify-between">
                <div>
                    <h2 class="font-bold text-white text-lg"><?php echo e($item->title); ?></h2>
                    <p class="text-sm text-zinc-400 mt-1.5"><?php echo e($item->description ?? $item->instructions ?? $item->publisher ?? $item->topic ?? ''); ?></p>
                </div>
                <div class="mt-4 pt-3 border-t border-white/5 flex items-center justify-between text-xs">
                    <span class="text-emerald-400 font-bold text-sm">$<?php echo e(number_format($item->reward_amount, 2)); ?></span>
                    <a href="<?php echo e(auth()->check() ? route('dashboard') : route('login')); ?>" class="px-3 py-1.5 rounded-lg bg-[#FF334F] text-white font-semibold">Start</a>
                </div>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
            <div class="col-span-full bg-[#1B1D23] border border-white/10 rounded-2xl p-8 text-center text-zinc-400">
                No active items published yet. Administrators can add new campaigns from <span class="text-white">/admin</span>.
            </div>
        <?php endif; ?>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/tasks-list.blade.php ENDPATH**/ ?>