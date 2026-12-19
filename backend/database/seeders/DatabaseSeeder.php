<?php

namespace Database\Seeders;

use Illuminate\Database\Seeder;
use Illuminate\Support\Facades\DB;

class DatabaseSeeder extends Seeder
{
    public function run(): void
    {
        $channels = [
            ['slug' => 'micro_jobs', 'title' => 'Micro Jobs', 'description' => 'Verified screenshot-proof micro tasks', 'category' => 'TASKS', 'reward_amount' => 0.35, 'daily_limit' => 10, 'min_level' => 1, 'requires_approval' => true, 'sort_order' => 1],
            ['slug' => 'ptc_ads', 'title' => 'PTC Ads', 'description' => 'Watch sponsor ads with server-verified timer', 'category' => 'ADS', 'reward_amount' => 0.05, 'daily_limit' => 25, 'min_level' => 1, 'requires_approval' => false, 'sort_order' => 2],
            ['slug' => 'short_links', 'title' => 'Short Links', 'description' => 'Complete anti-bot verified short links', 'category' => 'LINKS', 'reward_amount' => 0.08, 'daily_limit' => 15, 'min_level' => 1, 'requires_approval' => false, 'sort_order' => 3],
            ['slug' => 'surveys', 'title' => 'Surveys', 'description' => 'Product and market research surveys', 'category' => 'SURVEYS', 'reward_amount' => 0.65, 'daily_limit' => 5, 'min_level' => 1, 'requires_approval' => false, 'sort_order' => 4],
            ['slug' => 'daily_checkin', 'title' => 'Daily Check-In', 'description' => 'Consecutive login streak rewards', 'category' => 'BONUS', 'reward_amount' => 0.10, 'daily_limit' => 1, 'min_level' => 1, 'requires_approval' => false, 'sort_order' => 5],
            ['slug' => 'social_tasks', 'title' => 'Social Tasks', 'description' => 'Facebook, YouTube, Instagram & TikTok tasks', 'category' => 'SOCIAL', 'reward_amount' => 0.18, 'daily_limit' => 12, 'min_level' => 1, 'requires_approval' => true, 'sort_order' => 6],
            ['slug' => 'referrals', 'title' => 'Referral Bonus', 'description' => 'Instant commission on invited members', 'category' => 'SOCIAL', 'reward_amount' => 0.50, 'daily_limit' => 50, 'min_level' => 1, 'requires_approval' => false, 'sort_order' => 7],
            ['slug' => 'video_rewards', 'title' => 'Watch Videos', 'description' => 'Earn coins watching creator reels', 'category' => 'ADS', 'reward_amount' => 0.07, 'daily_limit' => 20, 'min_level' => 1, 'requires_approval' => false, 'sort_order' => 8],
            ['slug' => 'app_offers', 'title' => 'App Offerwall', 'description' => 'Partner app install & review tasks', 'category' => 'TASKS', 'reward_amount' => 0.90, 'daily_limit' => 5, 'min_level' => 2, 'requires_approval' => true, 'sort_order' => 9],
            ['slug' => 'quiz_trivia', 'title' => 'Quiz & Trivia', 'description' => 'Daily knowledge & literacy quizzes', 'category' => 'SURVEYS', 'reward_amount' => 0.12, 'daily_limit' => 5, 'min_level' => 1, 'requires_approval' => false, 'sort_order' => 10],
            ['slug' => 'content_creator', 'title' => 'Creator Bonus', 'description' => 'Engagement bonus for original posts', 'category' => 'SOCIAL', 'reward_amount' => 0.40, 'daily_limit' => 3, 'min_level' => 2, 'requires_approval' => true, 'sort_order' => 11],
            ['slug' => 'cashback_deals', 'title' => 'Cashback Offers', 'description' => 'Verified merchant purchase cashback', 'category' => 'BONUS', 'reward_amount' => 1.25, 'daily_limit' => 5, 'min_level' => 2, 'requires_approval' => true, 'sort_order' => 12],
            ['slug' => 'product_reviews', 'title' => 'Paid Reviews', 'description' => 'Authentic reviews with proof', 'category' => 'TASKS', 'reward_amount' => 0.55, 'daily_limit' => 4, 'min_level' => 2, 'requires_approval' => true, 'sort_order' => 13],
            ['slug' => 'data_labeling', 'title' => 'Data Labeling', 'description' => 'Tag images and validate datasets', 'category' => 'TASKS', 'reward_amount' => 0.22, 'daily_limit' => 20, 'min_level' => 1, 'requires_approval' => true, 'sort_order' => 14],
            ['slug' => 'vip_staking', 'title' => 'Level Milestones', 'description' => 'Streak & tier progression rewards', 'category' => 'BONUS', 'reward_amount' => 1.50, 'daily_limit' => 1, 'min_level' => 3, 'requires_approval' => false, 'sort_order' => 15],
        ];

        foreach ($channels as $ch) {
            DB::table('earning_channels')->updateOrInsert(['slug' => $ch['slug']], array_merge($ch, ['enabled' => true, 'created_at' => now(), 'updated_at' => now()]));
        }

        $methods = [
            ['slug' => 'bkash', 'name' => 'bKash', 'network_label' => 'Mobile Banking (BD)', 'min_deposit' => 1, 'max_deposit' => 1000, 'min_withdraw' => 2, 'max_withdraw' => 500, 'account_hint' => '01XXXXXXXXX', 'instructions' => 'Send exact amount and submit TrxID for admin verification.'],
            ['slug' => 'nagad', 'name' => 'Nagad', 'network_label' => 'Mobile Banking (BD)', 'min_deposit' => 1, 'max_deposit' => 1000, 'min_withdraw' => 2, 'max_withdraw' => 500, 'account_hint' => '01XXXXXXXXX', 'instructions' => 'Include valid Nagad TrxID for review.'],
            ['slug' => 'paypal', 'name' => 'PayPal', 'network_label' => 'Global Email', 'min_deposit' => 5, 'max_deposit' => 5000, 'min_withdraw' => 5, 'max_withdraw' => 2000, 'account_hint' => 'you@email.com', 'instructions' => 'Submit invoice or transaction reference ID.'],
            ['slug' => 'usdt_bep20', 'name' => 'USDT BEP20', 'network_label' => 'BNB Smart Chain (BEP20)', 'min_deposit' => 10, 'max_deposit' => 10000, 'min_withdraw' => 10, 'max_withdraw' => 5000, 'account_hint' => '0x... BEP20 Address', 'instructions' => 'Confirm BEP20 network only and paste full TxHash for manual verification.'],
        ];

        foreach ($methods as $m) {
            DB::table('payment_methods')->updateOrInsert(['slug' => $m['slug']], array_merge($m, ['enabled' => true, 'created_at' => now(), 'updated_at' => now()]));
        }

        $settings = [
            ['key' => 'site_name', 'value' => 'MiniSocial', 'group' => 'website'],
            ['key' => 'site_theme_primary', 'value' => '#FF334F', 'group' => 'app'],
            ['key' => 'referral_commission', 'value' => '0.50', 'group' => 'referral'],
            ['key' => 'maintenance_mode', 'value' => '0', 'group' => 'website'],
            ['key' => 'app_version', 'value' => '1.0.0', 'group' => 'app'],
        ];
        foreach ($settings as $s) {
            DB::table('admin_settings')->updateOrInsert(['key' => $s['key']], array_merge($s, ['created_at' => now(), 'updated_at' => now()]));
        }
    }
}
