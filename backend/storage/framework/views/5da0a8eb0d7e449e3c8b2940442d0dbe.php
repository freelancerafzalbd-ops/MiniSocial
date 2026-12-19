<?php $__env->startSection('header', 'System Settings'); ?>
<?php $__env->startSection('content'); ?>
<form method="POST" action="<?php echo e(route('admin.settings.update')); ?>" class="max-w-2xl bg-[#1B1D23] border border-white/10 rounded-2xl p-6 space-y-4 text-sm">
    <?php echo csrf_field(); ?>
    <label class="block">Site Name<input name="site_name" value="<?php echo e($settings['site_name'] ?? 'MiniSocial'); ?>" class="mt-1 w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5"></label>
    <label class="block">Primary Accent Hex<input name="site_theme_primary" value="<?php echo e($settings['site_theme_primary'] ?? '#FF334F'); ?>" class="mt-1 w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5"></label>
    <label class="block">Referral Commission ($)<input name="referral_commission" type="number" step="0.01" value="<?php echo e($settings['referral_commission'] ?? '0.50'); ?>" class="mt-1 w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5"></label>
    <label class="block">App Version<input name="app_version" value="<?php echo e($settings['app_version'] ?? '1.0.0'); ?>" class="mt-1 w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5"></label>
    <label class="block">Maintenance Mode
        <select name="maintenance_mode" class="mt-1 w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-2.5">
            <option value="0" <?php echo e(($settings['maintenance_mode'] ?? '0') === '0' ? 'selected' : ''); ?>>Off (Live)</option>
            <option value="1" <?php echo e(($settings['maintenance_mode'] ?? '0') === '1' ? 'selected' : ''); ?>>On (Maintenance)</option>
        </select>
    </label>
    <button class="px-6 py-2.5 rounded-xl bg-[#FF334F] text-white font-semibold">Save Settings</button>
</form>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.admin', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/admin/settings.blade.php ENDPATH**/ ?>