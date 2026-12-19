<?php $__env->startSection('title', 'Multi-Income Hub — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-7xl mx-auto px-4 py-12">
    <h1 class="text-3xl font-extrabold text-white">Multi-Income Hub</h1>
    <p class="text-zinc-400 mt-2">All 15 configurable earning channels loaded dynamically from the database.</p>
    <div class="grid sm:grid-cols-2 lg:grid-cols-3 gap-5 mt-8">
        <?php $__currentLoopData = $channels; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $ch): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
                <div class="flex items-center justify-between">
                    <span class="text-xs font-semibold uppercase text-[#FF334F]"><?php echo e($ch->category); ?></span>
                    <span class="text-xs px-2.5 py-0.5 rounded-full <?php echo e($ch->enabled ? 'bg-emerald-500/15 text-emerald-400' : 'bg-zinc-700 text-zinc-300'); ?>">
                        <?php echo e($ch->enabled ? 'Active' : 'Paused'); ?>

                    </span>
                </div>
                <h2 class="text-lg font-bold text-white mt-2"><?php echo e($ch->title); ?></h2>
                <p class="text-sm text-zinc-400 mt-1"><?php echo e($ch->description); ?></p>
                <div class="mt-4 pt-3 border-t border-white/5 flex flex-wrap gap-3 text-xs text-zinc-300">
                    <span class="text-emerald-400 font-semibold">$<?php echo e(number_format($ch->reward_amount, 2)); ?></span>
                    <span>Daily limit: <?php echo e($ch->daily_limit); ?></span>
                    <span>Min level: <?php echo e($ch->min_level); ?></span>
                    <span><?php echo e($ch->requires_approval ? 'Admin Review' : 'Instant Credit'); ?></span>
                </div>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/earn-hub.blade.php ENDPATH**/ ?>