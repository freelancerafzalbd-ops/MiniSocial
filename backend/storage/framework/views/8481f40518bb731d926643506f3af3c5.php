<?php $__env->startSection('title', 'Support Tickets — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-4xl mx-auto px-4 py-10 space-y-6">
    <h1 class="text-2xl font-bold text-white">Support Tickets</h1>
    <form method="POST" action="<?php echo e(route('contact.submit')); ?>" class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6 space-y-4">
        <?php echo csrf_field(); ?>
        <input name="subject" placeholder="Subject" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
        <textarea name="message" rows="4" placeholder="Describe your question or payout inquiry..." required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white"></textarea>
        <button class="px-5 py-2.5 rounded-xl bg-[#FF334F] text-white font-semibold text-sm">Submit Ticket</button>
    </form>
    <div class="space-y-3">
        <?php $__empty_1 = true; $__currentLoopData = $tickets; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $t): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
                <div class="flex items-center justify-between">
                    <div class="font-semibold text-white"><?php echo e($t->subject); ?></div>
                    <span class="text-xs px-2.5 py-0.5 rounded-full bg-white/10 text-zinc-200"><?php echo e($t->status); ?></span>
                </div>
                <p class="text-sm text-zinc-400 mt-2"><?php echo e($t->message); ?></p>
                <?php if($t->admin_reply): ?>
                    <div class="mt-3 p-3 rounded-xl bg-emerald-500/10 border border-emerald-500/20 text-sm text-emerald-200">
                        <strong>Admin:</strong> <?php echo e($t->admin_reply); ?>

                    </div>
                <?php endif; ?>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
            <p class="text-zinc-400 text-sm">No support tickets yet.</p>
        <?php endif; ?>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/support.blade.php ENDPATH**/ ?>