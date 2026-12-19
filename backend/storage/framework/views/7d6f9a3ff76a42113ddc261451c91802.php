<?php $__env->startSection('title', 'FAQ — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-4xl mx-auto px-4 py-12 space-y-4">
    <h1 class="text-3xl font-extrabold text-white mb-6">Frequently Asked Questions</h1>
    <?php $__currentLoopData = [
        ['q' => 'How do PTC timers prevent cheating?', 'a' => 'Every PTC session records a server-side timestamp and unique token. Rewards are only issued when the elapsed server time meets or exceeds the ad duration.'],
        ['q' => 'Which payout methods are supported?', 'a' => 'bKash, Nagad, PayPal, and USDT BEP20, with minimums configurable directly from the Super Admin panel.'],
        ['q' => 'Do the mobile app and website share balances?', 'a' => 'Yes. Both connect to the same Laravel REST API and MySQL ledger database.'],
    ]; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $item): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6">
            <h2 class="font-bold text-white"><?php echo e($item['q']); ?></h2>
            <p class="text-sm text-zinc-400 mt-2"><?php echo e($item['a']); ?></p>
        </div>
    <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/faq.blade.php ENDPATH**/ ?>