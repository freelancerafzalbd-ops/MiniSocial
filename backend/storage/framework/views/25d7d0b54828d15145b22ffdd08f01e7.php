<?php $__env->startSection('title', 'Membership Plans — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-6xl mx-auto px-4 py-12">
    <h1 class="text-3xl font-extrabold text-white">Membership Levels</h1>
    <p class="text-zinc-400 mt-2">Level up organically by staying active across daily check-ins, micro jobs, and referrals.</p>
    <div class="grid md:grid-cols-3 gap-6 mt-8">
        <?php $__currentLoopData = [
            ['name' => 'Starter (Lv 1)', 'price' => 'Free', 'perks' => ['Access core earning channels', 'Daily check-in streak rewards', 'Standard payout queue']],
            ['name' => 'Creator (Lv 2)', 'price' => 'Activity Unlock', 'perks' => ['App Offerwall & Cashback Deals', 'Paid Reviews & Creator Bonus', 'Higher daily task limits']],
            ['name' => 'VIP Partner (Lv 3)', 'price' => 'Milestone Unlock', 'perks' => ['All 15 income channels unlocked', 'Level milestone bonuses', 'Priority payout verification']],
        ]; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $plan): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
            <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-6">
                <h2 class="text-xl font-bold text-white"><?php echo e($plan['name']); ?></h2>
                <div class="text-2xl font-extrabold text-[#FF334F] mt-2"><?php echo e($plan['price']); ?></div>
                <ul class="mt-5 space-y-2.5 text-sm text-zinc-300">
                    <?php $__currentLoopData = $plan['perks']; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $perk): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
                        <li>• <?php echo e($perk); ?></li>
                    <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
                </ul>
            </div>
        <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/plans.blade.php ENDPATH**/ ?>