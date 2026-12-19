<?php $__env->startSection('header', 'Social Feed & Story Moderation'); ?>
<?php $__env->startSection('content'); ?>
<div class="grid lg:grid-cols-2 gap-6">
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
        <h2 class="font-bold text-white">Posts</h2>
        <?php $__empty_1 = true; $__currentLoopData = $posts; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $post): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
            <div class="py-3 border-b border-white/5 flex justify-between gap-3">
                <div class="min-w-0">
                    <div class="text-xs font-semibold text-[#FF334F]"><?php echo e($post->user?->name); ?></div>
                    <p class="text-sm text-zinc-200 truncate"><?php echo e($post->body); ?></p>
                </div>
                <form method="POST" action="<?php echo e(route('admin.posts.delete', $post->id)); ?>"><?php echo csrf_field(); ?> <?php echo method_field('DELETE'); ?><button class="text-xs text-red-400">Delete</button></form>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
            <p class="text-sm text-zinc-400">No posts.</p>
        <?php endif; ?>
    </div>
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-3">
        <h2 class="font-bold text-white">Stories</h2>
        <?php $__empty_1 = true; $__currentLoopData = $stories; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $story): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
            <div class="py-3 border-b border-white/5 flex justify-between gap-3">
                <div class="min-w-0">
                    <div class="text-xs font-semibold text-white"><?php echo e($story->user?->name); ?> · <?php echo e($story->media_type); ?></div>
                    <p class="text-sm text-zinc-400 truncate"><?php echo e($story->caption); ?></p>
                </div>
                <form method="POST" action="<?php echo e(route('admin.stories.delete', $story->id)); ?>"><?php echo csrf_field(); ?> <?php echo method_field('DELETE'); ?><button class="text-xs text-red-400">Remove</button></form>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
            <p class="text-sm text-zinc-400">No active stories.</p>
        <?php endif; ?>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/social.blade.php ENDPATH**/ ?>