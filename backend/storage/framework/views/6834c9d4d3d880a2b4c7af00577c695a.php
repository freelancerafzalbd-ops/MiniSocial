<!DOCTYPE html>
<html lang="en" class="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="theme-color" content="#101114">
    <link rel="manifest" href="/manifest.json">
    <link rel="icon" type="image/svg+xml" href="/icon.svg">
    <title><?php echo $__env->yieldContent('title', 'MiniSocial — Social Earning Platform'); ?></title>
    <script src="https://cdn.tailwindcss.com"></script>
    <script>
        tailwind.config = {
            darkMode: 'class',
            theme: {
                extend: {
                    colors: {
                        obsidian: '#101114',
                        card: '#1B1D23',
                        crimson: '#FF334F',
                    }
                }
            }
        }
    </script>
</head>
<body class="bg-[#101114] text-zinc-100 min-h-screen flex flex-col antialiased">
    <header class="sticky top-0 z-40 border-b border-white/10 bg-[#101114]/90 backdrop-blur">
        <div class="max-w-7xl mx-auto px-4 h-16 flex items-center justify-between gap-4">
            <a href="<?php echo e(route('home')); ?>" class="flex items-center gap-2.5 font-bold text-lg tracking-tight">
                <span class="w-8 h-8 rounded-xl bg-[#FF334F] flex items-center justify-center text-white text-sm font-black">M</span>
                <span>MiniSocial</span>
            </a>
            <nav class="hidden md:flex items-center gap-6 text-sm text-zinc-300">
                <a href="<?php echo e(route('earn-hub')); ?>" class="hover:text-white transition">Earn Hub</a>
                <a href="<?php echo e(route('micro-jobs')); ?>" class="hover:text-white transition">Micro Jobs</a>
                <a href="<?php echo e(route('ptc')); ?>" class="hover:text-white transition">PTC Ads</a>
                <a href="<?php echo e(route('leaderboard')); ?>" class="hover:text-white transition">Leaderboard</a>
                <a href="<?php echo e(route('plans')); ?>" class="hover:text-white transition">Plans</a>
                <a href="<?php echo e(route('faq')); ?>" class="hover:text-white transition">FAQ</a>
            </nav>
            <div class="flex items-center gap-2.5">
                <?php if(auth()->guard()->check()): ?>
                    <a href="<?php echo e(route('dashboard')); ?>" class="px-4 py-2 rounded-xl bg-[#1B1D23] hover:bg-zinc-800 text-sm font-medium transition">Dashboard</a>
                    <?php if(auth()->user()->isAdmin()): ?>
                        <a href="<?php echo e(route('admin.dashboard')); ?>" class="px-4 py-2 rounded-xl bg-[#FF334F] hover:bg-[#ff4963] text-white text-sm font-semibold transition">Admin</a>
                    <?php endif; ?>
                <?php else: ?>
                    <a href="<?php echo e(route('login')); ?>" class="px-4 py-2 rounded-xl text-sm text-zinc-300 hover:text-white transition">Sign In</a>
                    <a href="<?php echo e(route('register')); ?>" class="px-4 py-2 rounded-xl bg-[#FF334F] hover:bg-[#ff4963] text-white text-sm font-semibold transition">Get Started</a>
                <?php endif; ?>
            </div>
        </div>
    </header>

    <main class="flex-1">
        <?php if(session('status')): ?>
            <div class="max-w-7xl mx-auto px-4 pt-4">
                <div class="rounded-xl border border-emerald-500/30 bg-emerald-500/10 text-emerald-300 px-4 py-3 text-sm">
                    <?php echo e(session('status')); ?>

                </div>
            </div>
        <?php endif; ?>
        <?php echo $__env->yieldContent('content'); ?>
    </main>

    <footer class="border-t border-white/10 bg-[#1B1D23]/60 mt-16">
        <div class="max-w-7xl mx-auto px-4 py-10 grid grid-cols-2 md:grid-cols-4 gap-8 text-sm">
            <div>
                <div class="font-bold text-white mb-3">MiniSocial</div>
                <p class="text-zinc-400">Unified social earning platform powering web, PWA, and mobile from one secure backend.</p>
            </div>
            <div class="space-y-2">
                <div class="font-semibold text-zinc-200 mb-2">Earn</div>
                <a href="<?php echo e(route('earn-hub')); ?>" class="block text-zinc-400 hover:text-white">Multi-Income Hub</a>
                <a href="<?php echo e(route('micro-jobs')); ?>" class="block text-zinc-400 hover:text-white">Micro Jobs</a>
                <a href="<?php echo e(route('ptc')); ?>" class="block text-zinc-400 hover:text-white">PTC Ads</a>
                <a href="<?php echo e(route('short-links')); ?>" class="block text-zinc-400 hover:text-white">Short Links</a>
            </div>
            <div class="space-y-2">
                <div class="font-semibold text-zinc-200 mb-2">Community</div>
                <a href="<?php echo e(route('surveys')); ?>" class="block text-zinc-400 hover:text-white">Surveys</a>
                <a href="<?php echo e(route('social-tasks')); ?>" class="block text-zinc-400 hover:text-white">Social Tasks</a>
                <a href="<?php echo e(route('referrals')); ?>" class="block text-zinc-400 hover:text-white">Referral Program</a>
                <a href="<?php echo e(route('blog')); ?>" class="block text-zinc-400 hover:text-white">Blog & News</a>
            </div>
            <div class="space-y-2">
                <div class="font-semibold text-zinc-200 mb-2">Company</div>
                <a href="<?php echo e(route('about')); ?>" class="block text-zinc-400 hover:text-white">About Us</a>
                <a href="<?php echo e(route('how')); ?>" class="block text-zinc-400 hover:text-white">How It Works</a>
                <a href="<?php echo e(route('contact')); ?>" class="block text-zinc-400 hover:text-white">Contact</a>
                <a href="<?php echo e(route('terms')); ?>" class="block text-zinc-400 hover:text-white">Terms & Privacy</a>
            </div>
        </div>
    </footer>
    <script>
        if ('serviceWorker' in navigator) {
            navigator.serviceWorker.register('/sw.js').catch(() => {});
        }
    </script>
</body>
</html>
<?php /**PATH /app/applet/backend/resources/views/layouts/app.blade.php ENDPATH**/ ?>