<?php $__env->startSection('header', 'Audit Logs'); ?>
<?php $__env->startSection('content'); ?>
<div class="bg-[#1B1D23] border border-white/10 rounded-2xl overflow-x-auto">
    <table class="w-full text-sm text-left">
        <thead class="text-xs uppercase text-zinc-400 border-b border-white/10">
            <tr><th class="p-4">Action</th><th class="p-4">Actor</th><th class="p-4">Detail</th><th class="p-4">IP</th><th class="p-4">Time</th></tr>
        </thead>
        <tbody class="divide-y divide-white/5">
            <?php $__currentLoopData = $logs; $__env->addLoop($__currentLoopData); foreach($__currentLoopData as $log): $__env->incrementLoopIndices(); $loop = $__env->getLastLoop(); ?>
                <tr>
                    <td class="p-4 font-mono text-xs text-[#FF334F]"><?php echo e($log->action); ?></td>
                    <td class="p-4 text-zinc-300"><?php echo e($log->actor?->name ?? 'System'); ?></td>
                    <td class="p-4 text-zinc-300"><?php echo e($log->detail); ?></td>
                    <td class="p-4 text-xs text-zinc-500"><?php echo e($log->ip_address); ?></td>
                    <td class="p-4 text-xs text-zinc-500"><?php echo e($log->created_at->diffForHumans()); ?></td>
                </tr>
            <?php endforeach; $__env->popLoop(); $loop = $__env->getLastLoop(); ?>
        </tbody>
    </table>
</div>
<div><?php echo e($logs->links()); ?></div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/audit-logs.blade.php ENDPATH**/ ?>