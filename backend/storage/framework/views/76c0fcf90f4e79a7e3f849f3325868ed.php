<?php $__env->startSection('header', 'Surveys'); ?>
<?php $__env->startSection('content'); ?>
<form method="POST" action="<?php echo e(route('admin.surveys.store')); ?>" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 grid md:grid-cols-2 gap-3">
    <?php echo csrf_field(); ?>
    <input name="title" placeholder="Survey Title" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="topic" placeholder="Topic" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="estimated_minutes" type="number" value="3" placeholder="Minutes" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="reward_amount" type="number" step="0.05" value="0.65" placeholder="Reward ($)" required class="rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <input name="question_prompt" placeholder="First survey question prompt" required class="md:col-span-2 rounded-xl bg-[#101114] border border-white/10 px-3 py-2 text-sm">
    <button class="md:col-span-2 py-2.5 rounded-xl bg-[#FF334F] text-white font-semibold text-sm">Create Survey</button>
</form>
<div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5 space-y-2 text-sm">
    <?php $__currentLoopData = $surveys; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $s): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
        <div class="flex justify-between py-2 border-b border-white/5">
            <span class="text-white font-medium"><?php echo e($s->title); ?> <span class="text-zinc-400">· <?php echo e($s->estimated_minutes); ?> min</span></span>
            <span class="text-emerald-400 font-semibold">$<?php echo e(number_format($s->reward_amount, 2)); ?></span>
        </div>
    <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/surveys.blade.php ENDPATH**/ ?>