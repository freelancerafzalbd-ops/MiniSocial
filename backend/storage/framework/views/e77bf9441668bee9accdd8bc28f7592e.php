<?php $__env->startSection('header', 'Micro Jobs & Proof Submissions'); ?>
<?php $__env->startSection('content'); ?>
<form method="POST" action="<?php echo e(route('admin.jobs.store')); ?>" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 grid md:grid-cols-3 gap-3">
    <?php echo csrf_field(); ?>
    <input name="title" placeholder="Job title" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="category" placeholder="Category (e.g. Social)" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="reward_amount" type="number" step="0.01" placeholder="Reward ($)" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="daily_limit" type="number" value="5" placeholder="Daily limit" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="remaining_slots" type="number" value="100" placeholder="Slots" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="description" placeholder="Short description" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <textarea name="instructions" placeholder="Step-by-step instructions" required class="md:col-span-2 rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm"></textarea>
    <button class="rounded-xl bg-[#FF334F] text-white font-semibold text-sm">Create Micro Job</button>
</form>

<div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
    <h2 class="font-bold text-white mb-4">Active Jobs</h2>
    <div class="space-y-2 text-sm">
        <?php $__currentLoopData = $jobs; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $job): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
            <div class="flex items-center justify-between py-2 border-b border-white/5">
                <div><strong class="text-white"><?php echo e($job->title); ?></strong> <span class="text-zinc-400">· $<?php echo e(number_format($job->reward_amount, 2)); ?> · <?php echo e($job->remaining_slots); ?> slots</span></div>
                <form method="POST" action="<?php echo e(route('admin.jobs.delete', $job->id)); ?>"><?php echo csrf_field(); ?> <?php echo method_field('DELETE'); ?><button class="text-xs text-red-400 hover:underline">Delete</button></form>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
    </div>
</div>

<div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
    <h2 class="font-bold text-white mb-4">Submissions Queue</h2>
    <div class="space-y-3 text-sm">
        <?php $__empty_1 = true; $__currentLoopData = $submissions; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $sub): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
            <div class="flex flex-wrap items-center justify-between gap-3 py-3 border-b border-white/5">
                <div>
                    <div class="font-semibold text-white"><?php echo e($sub->microJob?->title); ?> — <?php echo e($sub->user?->name); ?></div>
                    <div class="text-xs text-zinc-400"><?php echo e($sub->proof_text); ?> · Status: <?php echo e($sub->status); ?> · $<?php echo e(number_format($sub->reward_amount, 2)); ?></div>
                </div>
                <?php if($sub->status === 'PENDING'): ?>
                    <form method="POST" action="<?php echo e(route('admin.submissions.review', $sub->id)); ?>" class="flex gap-2">
                        <?php echo csrf_field(); ?>
                        <button name="decision" value="APPROVED" class="px-3 py-1.5 rounded-lg bg-emerald-600 text-white text-xs font-semibold">Approve & Credit</button>
                        <button name="decision" value="REJECTED" class="px-3 py-1.5 rounded-lg bg-red-600 text-white text-xs font-semibold">Reject</button>
                    </form>
                <?php endif; ?>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
            <p class="text-zinc-400">No submissions in queue.</p>
        <?php endif; ?>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/jobs.blade.php ENDPATH**/ ?>