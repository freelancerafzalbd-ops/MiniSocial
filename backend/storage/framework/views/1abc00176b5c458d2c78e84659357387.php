<?php $__env->startSection('title', ucfirst($mode) . ' — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-md mx-auto px-4 py-14">
    <div class="bg-[#1B1D23] border border-white/10 rounded-2xl p-7">
        <h1 class="text-2xl font-bold text-white">
            <?php echo e($mode === 'login' ? 'Sign In' : ($mode === 'register' ? 'Create Account' : 'Reset Password')); ?>

        </h1>
        <?php if($errors->any()): ?>
            <div class="mt-4 rounded-xl bg-red-500/10 border border-red-500/30 text-red-300 text-sm px-3.5 py-2.5">
                <?php echo e($errors->first()); ?>

            </div>
        <?php endif; ?>

        <?php if($mode === 'login'): ?>
            <form method="POST" action="<?php echo e(route('login.submit')); ?>" class="mt-5 space-y-4">
                <?php echo csrf_field(); ?>
                <input name="email" type="email" value="<?php echo e(old('email')); ?>" placeholder="Email address" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <input name="password" type="password" placeholder="Password" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <button type="submit" class="w-full py-3 rounded-xl bg-[#FF334F] hover:bg-[#ff4963] text-white font-semibold">Sign In</button>
            </form>
            <div class="mt-4 text-center">
                <a href="<?php echo e(route('auth.google')); ?>" class="block w-full py-3 rounded-xl bg-white/5 hover:bg-white/10 border border-white/10 text-sm font-medium">Continue with Google</a>
            </div>
            <p class="mt-5 text-xs text-zinc-400 text-center">No account? <a href="<?php echo e(route('register')); ?>" class="text-[#FF334F] font-semibold">Register</a></p>
        <?php elseif($mode === 'register'): ?>
            <form method="POST" action="<?php echo e(route('register.submit')); ?>" class="mt-5 space-y-4">
                <?php echo csrf_field(); ?>
                <input name="name" value="<?php echo e(old('name')); ?>" placeholder="Full name" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <input name="email" type="email" value="<?php echo e(old('email')); ?>" placeholder="Email address" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <input name="password" type="password" placeholder="Password (min 8 chars)" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <input name="password_confirmation" type="password" placeholder="Confirm password" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <input name="referral_code" value="<?php echo e(old('referral_code', request('ref'))); ?>" placeholder="Referral code (optional)" class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
                <button type="submit" class="w-full py-3 rounded-xl bg-[#FF334F] hover:bg-[#ff4963] text-white font-semibold">Create Account</button>
            </form>
            <p class="mt-5 text-xs text-zinc-400 text-center">Already registered? <a href="<?php echo e(route('login')); ?>" class="text-[#FF334F] font-semibold">Sign In</a></p>
        <?php else: ?>
            <p class="text-sm text-zinc-400 mt-3">Contact platform support or configure SMTP mail in <code class="text-zinc-200">.env</code> to enable password reset emails.</p>
            <a href="<?php echo e(route('login')); ?>" class="mt-5 block text-center py-3 rounded-xl bg-[#FF334F] text-white font-semibold">Back to Sign In</a>
        <?php endif; ?>
    </div>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/auth.blade.php ENDPATH**/ ?>