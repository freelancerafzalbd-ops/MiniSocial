<?php $__env->startSection('title', 'Social Feed — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-3xl mx-auto px-4 py-10 space-y-6">
    <h1 class="text-2xl font-bold text-white">Community Feed & 24h Stories</h1>
    <div class="flex gap-3 overflow-x-auto pb-2">
        <?php $__empty_1 = true; $__currentLoopData = $stories; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $story): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
            <div class="shrink-0 w-28 h-40 rounded-2xl border border-white/10 p-3 flex flex-col justify-end" style="background: <?php echo e($story->bg_hex); ?>">
                <div class="text-xs font-semibold text-white truncate"><?php echo e($story->user?->name); ?></div>
                <div class="text-[11px] text-zinc-300 truncate"><?php echo e($story->caption); ?></div>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
            <div class="text-sm text-zinc-400">No active 24h stories right now.</div>
        <?php endif; ?>
    </div>

    <div class="space-y-4">
        <?php $__empty_1 = true; $__currentLoopData = $posts; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $post): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
            <article class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
                <div class="flex items-center justify-between">
                    <div class="font-semibold text-white"><?php echo e($post->user?->name); ?></div>
                    <div class="text-xs text-zinc-400"><?php echo e($post->created_at->diffForHumans()); ?></div>
                </div>
                <p class="text-zinc-200 mt-3 whitespace-pre-line"><?php echo e($post->body); ?></p>
                <div class="mt-4 pt-3 border-t border-white/5 flex gap-6 text-xs text-zinc-400">
                    <span><?php echo e($post->likes_count); ?> Likes</span>
                    <span><?php echo e($post->comments_count); ?> Comments</span>
                    <span><?php echo e($post->shares_count); ?> Shares</span>
                </div>
            </article>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-8 text-center text-zinc-400">No posts published yet.</div>
        <?php endif; ?>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/social.blade.php ENDPATH**/ ?>