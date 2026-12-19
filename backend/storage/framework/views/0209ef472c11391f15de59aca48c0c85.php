<?php $__env->startSection('title', 'Leaderboard — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-4xl mx-auto px-4 py-12">
    <h1 class="text-3xl font-extrabold text-white">Top Earners Leaderboard</h1>
    <div class="mt-8 bg-[#1B1D23] border border-white/10 rounded-2xl overflow-hidden">
        <table class="w-full text-sm text-left">
            <thead class="text-xs uppercase text-zinc-400 bg-white/5">
                <tr><th class="px-5 py-3">Rank</th><th class="px-5 py-3">Member</th><th class="px-5 py-3">Level</th><th class="px-5 py-3 text-right">Total Earned</th></tr>
            </thead>
            <tbody class="divide-y divide-white/5">
                <?php $__empty_1 = true; $__currentLoopData = $leaders; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $i => $row): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
                    <tr>
                        <td class="px-5 py-3 font-bold <?php echo e($i < 3 ? 'text-[#FF334F]' : 'text-zinc-400'); ?>">#<?php echo e($i + 1); ?></td>
                        <td class="px-5 py-3 text-white font-medium"><?php echo e($row->user?->name); ?></td>
                        <td class="px-5 py-3 text-zinc-400">Lv <?php echo e($row->user?->account_level); ?></td>
                        <td class="px-5 py-3 text-right text-emerald-400 font-semibold">$<?php echo e(number_format($row->total_earnings, 2)); ?></td>
                    </tr>
                <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
                    <tr><td colspan="4" class="px-5 py-8 text-center text-zinc-400">Leaderboard updates automatically as members earn.</td></tr>
                <?php endif; ?>
            </tbody>
        </table>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/leaderboard.blade.php ENDPATH**/ ?>