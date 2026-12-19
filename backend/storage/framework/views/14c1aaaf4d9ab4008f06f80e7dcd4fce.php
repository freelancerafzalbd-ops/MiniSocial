<?php $__env->startSection('title', 'Contact Us — MiniSocial'); ?>
<?php $__env->startSection('content'); ?>
<div class="max-w-2xl mx-auto px-4 py-12">
    <h1 class="text-3xl font-extrabold text-white">Contact Support</h1>
    <p class="text-zinc-400 mt-2">Send us a message regarding payouts, advertising campaigns, or account support.</p>
    <form method="POST" action="<?php echo e(route('contact.submit')); ?>" class="mt-6 bg-[#1B1D23] border border-white/10 rounded-2xl p-6 space-y-4">
        <?php echo csrf_field(); ?>
        <input name="subject" placeholder="Subject" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white">
        <textarea name="message" rows="5" placeholder="How can we help?" required class="w-full rounded-xl bg-[#101114] border border-white/10 px-4 py-3 text-sm text-white"></textarea>
        <button class="w-full py-3 rounded-xl bg-[#FF334F] hover:bg-[#ff4963] text-white font-semibold">Send Message</button>
    </form>
</div>
<?php $__env->stopSection(); ?>

<?php echo $__env->make('layouts.app', array_diff_key(get_defined_vars(), ['__data' => 1, '__path' => 1]))->render(); ?><?php /**PATH /app/applet/backend/resources/views/pages/contact.blade.php ENDPATH**/ ?>