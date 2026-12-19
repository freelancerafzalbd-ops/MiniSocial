<?php $__env->startSection('header', 'Executive Dashboard'); ?>
<?php $__env->startSection('content'); ?>
<div class="grid grid-cols-2 lg:grid-cols-4 gap-4">
    <?php $__currentLoopData = [
        ['label' => 'Total Users', 'val' => number_format($stats['total_users']), 'cls' => 'text-white'],
        ['label' => 'Active Users', 'val' => number_format($stats['active_users']), 'cls' => 'text-emerald-400'],
        ['label' => 'Banned / Suspended', 'val' => number_format($stats['banned_users']), 'cls' => 'text-red-400'],
        ['label' => 'Today Registrations', 'val' => number_format($stats['today_registrations']), 'cls' => 'text-white'],
        ['label' => 'Approved Deposits', 'val' => '$' . number_format($stats['total_deposits'], 2), 'cls' => 'text-emerald-400'],
        ['label' => 'Approved Withdrawals', 'val' => '$' . number_format($stats['total_withdrawals'], 2), 'cls' => 'text-[#FF334F]'],
        ['label' => 'Pending Withdrawals', 'val' => number_format($stats['pending_withdrawals']), 'cls' => 'text-amber-400'],
        ['label' => 'Pending Submissions', 'val' => number_format($stats['pending_submissions']), 'cls' => 'text-amber-400'],
        ['label' => 'Total User Earnings', 'val' => '$' . number_format($stats['total_user_earnings'], 2), 'cls' => 'text-white'],
        ['label' => 'Today Transactions', 'val' => number_format($stats['today_transactions']), 'cls' => 'text-white'],
        ['label' => 'Pending Deposits', 'val' => number_format($stats['pending_deposits']), 'cls' => 'text-amber-400'],
        ['label' => 'Open Support Tickets', 'val' => number_format($stats['open_tickets']), 'cls' => 'text-[#FF334F]'],
    ]; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $kpi): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
        <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-4">
            <div class="text-xs text-zinc-400 uppercase tracking-wider"><?php echo e($kpi['label']); ?></div>
            <div class="text-2xl font-bold mt-2 <?php echo e($kpi['cls']); ?>"><?php echo e($kpi['val']); ?></div>
        </div>
    <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
</div>

<div class="grid lg:grid-cols-2 gap-6">
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
        <h2 class="font-bold text-white mb-4">Recent Members</h2>
        <div class="space-y-3 text-sm">
            <?php $__empty_1 = true; $__currentLoopData = $recentUsers; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $u): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
                <div class="flex items-center justify-between py-2 border-b border-white/5">
                    <div>
                        <div class="font-medium text-white"><?php echo e($u->name); ?></div>
                        <div class="text-xs text-zinc-400"><?php echo e($u->email); ?> · <?php echo e($u->status); ?></div>
                    </div>
                    <div class="text-emerald-400 font-semibold">$<?php echo e(number_format($u->wallet?->available_balance ?? 0, 2)); ?></div>
                </div>
            <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
                <p class="text-zinc-400">No members yet.</p>
            <?php endif; ?>
        </div>
    </div>
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-5">
        <h2 class="font-bold text-white mb-4">Recent Audit Logs</h2>
        <div class="space-y-3 text-sm">
            <?php $__empty_1 = true; $__currentLoopData = $recentLogs; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $log): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); $__empty_1 = false; ?>
                <div class="py-2 border-b border-white/5">
                    <div class="flex justify-between">
                        <span class="font-mono text-xs text-[#FF334F]"><?php echo e($log->action); ?></span>
                        <span class="text-xs text-zinc-500"><?php echo e($log->created_at->diffForHumans()); ?></span>
                    </div>
                    <div class="text-zinc-300 text-xs mt-1"><?php echo e($log->detail); ?></div>
                </div>
            <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); if ($__empty_1): ?>
                <p class="text-zinc-400">No audit records yet.</p>
            <?php endif; ?>
        </div>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/dashboard.blade.php ENDPATH**/ ?>