<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('users', function (Blueprint $table) {
            $table->id();
            $table->string('name', 100);
            $table->string('email')->unique();
            $table->timestamp('email_verified_at')->nullable();
            $table->string('password')->nullable();
            $table->string('google_id')->nullable()->unique();
            $table->string('referral_code', 24)->unique();
            $table->foreignId('referred_by')->nullable()->constrained('users')->nullOnDelete();
            $table->unsignedInteger('account_level')->default(1);
            $table->enum('role', ['USER', 'MODERATOR', 'ADMIN', 'SUPER_ADMIN'])->default('USER');
            $table->enum('status', ['ACTIVE', 'SUSPENDED', 'BANNED'])->default('ACTIVE');
            $table->unsignedInteger('check_in_streak')->default(0);
            $table->date('last_check_in_date')->nullable();
            $table->rememberToken();
            $table->timestamps();
            $table->index(['role', 'status']);
        });

        Schema::create('user_profiles', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->unique()->constrained()->cascadeOnDelete();
            $table->string('avatar_path')->nullable();
            $table->text('bio')->nullable();
            $table->string('phone', 32)->nullable();
            $table->string('country', 64)->nullable();
            $table->unsignedInteger('followers_count')->default(0);
            $table->unsignedInteger('following_count')->default(0);
            $table->boolean('is_verified')->default(false);
            $table->timestamps();
        });

        Schema::create('wallets', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->unique()->constrained()->cascadeOnDelete();
            $table->decimal('available_balance', 14, 4)->default(0);
            $table->decimal('pending_balance', 14, 4)->default(0);
            $table->decimal('total_earnings', 14, 4)->default(0);
            $table->decimal('today_earnings', 14, 4)->default(0);
            $table->decimal('total_withdrawn', 14, 4)->default(0);
            $table->timestamps();
        });

        Schema::create('wallet_transactions', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->string('idempotency_key', 96)->unique();
            $table->string('type', 40);
            $table->enum('direction', ['CREDIT', 'DEBIT']);
            $table->decimal('amount', 14, 4);
            $table->decimal('balance_after', 14, 4);
            $table->enum('status', ['COMPLETED', 'PENDING', 'REJECTED'])->default('COMPLETED');
            $table->string('title', 160);
            $table->string('channel_slug', 64)->nullable();
            $table->string('reference_id', 128)->nullable();
            $table->timestamps();
            $table->index(['user_id', 'type', 'created_at']);
        });

        Schema::create('payment_methods', function (Blueprint $table) {
            $table->id();
            $table->string('slug', 40)->unique();
            $table->string('name', 60);
            $table->string('network_label', 80)->nullable();
            $table->decimal('min_deposit', 12, 2)->default(1);
            $table->decimal('max_deposit', 12, 2)->default(5000);
            $table->decimal('min_withdraw', 12, 2)->default(2);
            $table->decimal('max_withdraw', 12, 2)->default(2000);
            $table->string('account_hint', 120)->nullable();
            $table->text('instructions')->nullable();
            $table->boolean('enabled')->default(true);
            $table->timestamps();
        });

        Schema::create('deposits', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->foreignId('payment_method_id')->constrained()->restrictOnDelete();
            $table->decimal('amount', 14, 2);
            $table->string('sender_account', 160);
            $table->string('tx_reference', 160)->unique();
            $table->string('proof_path')->nullable();
            $table->enum('status', ['PENDING', 'APPROVED', 'REJECTED'])->default('PENDING');
            $table->text('admin_note')->nullable();
            $table->timestamp('reviewed_at')->nullable();
            $table->timestamps();
        });

        Schema::create('withdrawals', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->foreignId('payment_method_id')->constrained()->restrictOnDelete();
            $table->decimal('amount', 14, 2);
            $table->string('destination_account', 160);
            $table->string('payout_tx_reference', 160)->nullable();
            $table->enum('status', ['PENDING', 'APPROVED', 'REJECTED'])->default('PENDING');
            $table->text('admin_note')->nullable();
            $table->timestamp('reviewed_at')->nullable();
            $table->timestamps();
        });

        Schema::create('earning_channels', function (Blueprint $table) {
            $table->id();
            $table->string('slug', 64)->unique();
            $table->string('title', 80);
            $table->string('description', 300);
            $table->string('category', 40);
            $table->decimal('reward_amount', 10, 4)->default(0.10);
            $table->unsignedInteger('daily_limit')->default(10);
            $table->unsignedInteger('min_level')->default(1);
            $table->boolean('requires_approval')->default(false);
            $table->boolean('enabled')->default(true);
            $table->date('starts_at')->nullable();
            $table->date('ends_at')->nullable();
            $table->unsignedInteger('sort_order')->default(0);
            $table->timestamps();
        });

        Schema::create('micro_jobs', function (Blueprint $table) {
            $table->id();
            $table->string('title', 140);
            $table->string('category', 60);
            $table->text('description');
            $table->text('instructions');
            $table->decimal('reward_amount', 10, 4);
            $table->unsignedInteger('daily_limit')->default(5);
            $table->unsignedInteger('remaining_slots')->default(100);
            $table->boolean('enabled')->default(true);
            $table->timestamps();
        });

        Schema::create('job_submissions', function (Blueprint $table) {
            $table->id();
            $table->foreignId('micro_job_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->text('proof_text')->nullable();
            $table->string('proof_image_path')->nullable();
            $table->decimal('reward_amount', 10, 4);
            $table->enum('status', ['PENDING', 'APPROVED', 'REJECTED'])->default('PENDING');
            $table->text('admin_note')->nullable();
            $table->timestamps();
        });

        Schema::create('ptc_ads', function (Blueprint $table) {
            $table->id();
            $table->foreignId('advertiser_id')->nullable()->constrained('users')->nullOnDelete();
            $table->string('title', 140);
            $table->string('advertiser_name', 80);
            $table->text('description');
            $table->string('target_url', 300);
            $table->unsignedInteger('duration_seconds')->default(10);
            $table->decimal('reward_amount', 10, 4);
            $table->unsignedInteger('daily_limit')->default(1);
            $table->unsignedBigInteger('impressions')->default(0);
            $table->unsignedBigInteger('clicks')->default(0);
            $table->enum('status', ['PENDING', 'ACTIVE', 'PAUSED'])->default('ACTIVE');
            $table->timestamps();
        });

        Schema::create('ptc_views', function (Blueprint $table) {
            $table->id();
            $table->foreignId('ptc_ad_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->string('verification_token', 64)->unique();
            $table->date('view_date');
            $table->timestamp('started_at');
            $table->timestamp('completed_at')->nullable();
            $table->boolean('rewarded')->default(false);
            $table->timestamps();
            $table->unique(['ptc_ad_id', 'user_id', 'view_date']);
        });

        Schema::create('short_links', function (Blueprint $table) {
            $table->id();
            $table->string('title', 120);
            $table->string('publisher', 80);
            $table->string('destination_url', 300);
            $table->decimal('reward_amount', 10, 4);
            $table->unsignedInteger('daily_limit')->default(5);
            $table->boolean('enabled')->default(true);
            $table->timestamps();
        });

        Schema::create('short_link_completions', function (Blueprint $table) {
            $table->id();
            $table->foreignId('short_link_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->date('completion_date');
            $table->string('ip_hash', 64)->nullable();
            $table->timestamps();
            $table->unique(['short_link_id', 'user_id', 'completion_date']);
        });

        Schema::create('surveys', function (Blueprint $table) {
            $table->id();
            $table->string('title', 140);
            $table->string('topic', 60);
            $table->unsignedInteger('estimated_minutes')->default(3);
            $table->unsignedInteger('min_level')->default(1);
            $table->decimal('reward_amount', 10, 4);
            $table->json('questions');
            $table->boolean('enabled')->default(true);
            $table->timestamps();
        });

        Schema::create('survey_submissions', function (Blueprint $table) {
            $table->id();
            $table->foreignId('survey_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->json('answers');
            $table->decimal('reward_amount', 10, 4);
            $table->enum('status', ['APPROVED', 'PENDING', 'REJECTED'])->default('APPROVED');
            $table->timestamps();
            $table->unique(['survey_id', 'user_id']);
        });

        Schema::create('daily_checkins', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->date('checkin_date');
            $table->unsignedInteger('day_number');
            $table->decimal('reward_amount', 10, 4);
            $table->timestamps();
            $table->unique(['user_id', 'checkin_date']);
        });

        Schema::create('social_tasks', function (Blueprint $table) {
            $table->id();
            $table->string('platform', 40);
            $table->string('title', 140);
            $table->text('instructions');
            $table->string('action_url', 300);
            $table->decimal('reward_amount', 10, 4);
            $table->unsignedInteger('daily_limit')->default(4);
            $table->boolean('enabled')->default(true);
            $table->timestamps();
        });

        Schema::create('posts', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->text('body')->nullable();
            $table->enum('media_type', ['NONE', 'IMAGE', 'VIDEO'])->default('NONE');
            $table->unsignedInteger('likes_count')->default(0);
            $table->unsignedInteger('comments_count')->default(0);
            $table->unsignedInteger('shares_count')->default(0);
            $table->timestamps();
            $table->index('created_at');
        });

        Schema::create('post_media', function (Blueprint $table) {
            $table->id();
            $table->foreignId('post_id')->constrained()->cascadeOnDelete();
            $table->enum('type', ['IMAGE', 'VIDEO']);
            $table->string('storage_path');
            $table->string('mime_type', 80);
            $table->unsignedBigInteger('file_size')->default(0);
            $table->unsignedInteger('sort_order')->default(0);
            $table->timestamps();
        });

        Schema::create('stories', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->enum('media_type', ['TEXT', 'IMAGE', 'VIDEO'])->default('TEXT');
            $table->string('storage_path')->nullable();
            $table->string('caption', 300)->nullable();
            $table->string('bg_hex', 16)->default('#1B1D23');
            $table->unsignedInteger('views_count')->default(0);
            $table->unsignedInteger('reactions_count')->default(0);
            $table->timestamp('expires_at');
            $table->timestamps();
            $table->index('expires_at');
        });

        Schema::create('story_views', function (Blueprint $table) {
            $table->id();
            $table->foreignId('story_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->boolean('reacted')->default(false);
            $table->timestamps();
            $table->unique(['story_id', 'user_id']);
        });

        Schema::create('likes', function (Blueprint $table) {
            $table->id();
            $table->foreignId('post_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->timestamps();
            $table->unique(['post_id', 'user_id']);
        });

        Schema::create('comments', function (Blueprint $table) {
            $table->id();
            $table->foreignId('post_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->foreignId('parent_id')->nullable()->constrained('comments')->cascadeOnDelete();
            $table->text('body');
            $table->unsignedInteger('likes_count')->default(0);
            $table->timestamps();
        });

        Schema::create('shares', function (Blueprint $table) {
            $table->id();
            $table->foreignId('post_id')->constrained()->cascadeOnDelete();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->timestamps();
        });

        Schema::create('follows', function (Blueprint $table) {
            $table->id();
            $table->foreignId('follower_id')->constrained('users')->cascadeOnDelete();
            $table->foreignId('following_id')->constrained('users')->cascadeOnDelete();
            $table->timestamps();
            $table->unique(['follower_id', 'following_id']);
        });

        Schema::create('referrals', function (Blueprint $table) {
            $table->id();
            $table->foreignId('referrer_id')->constrained('users')->cascadeOnDelete();
            $table->foreignId('referred_user_id')->unique()->constrained('users')->cascadeOnDelete();
            $table->decimal('commission_amount', 10, 4)->default(0.50);
            $table->timestamps();
        });

        Schema::create('notifications', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->string('title', 120);
            $table->string('body', 350);
            $table->boolean('is_read')->default(false);
            $table->timestamps();
        });

        Schema::create('announcements', function (Blueprint $table) {
            $table->id();
            $table->string('title', 120);
            $table->string('message', 400);
            $table->string('badge', 24)->default('UPDATE');
            $table->boolean('active')->default(true);
            $table->timestamps();
        });

        Schema::create('support_tickets', function (Blueprint $table) {
            $table->id();
            $table->foreignId('user_id')->constrained()->cascadeOnDelete();
            $table->string('subject', 140);
            $table->text('message');
            $table->enum('status', ['OPEN', 'ANSWERED', 'CLOSED'])->default('OPEN');
            $table->text('admin_reply')->nullable();
            $table->timestamps();
        });

        Schema::create('admin_settings', function (Blueprint $table) {
            $table->string('key', 80)->primary();
            $table->text('value')->nullable();
            $table->string('group', 40)->default('general');
            $table->timestamps();
        });

        Schema::create('audit_logs', function (Blueprint $table) {
            $table->id();
            $table->foreignId('actor_id')->nullable()->constrained('users')->nullOnDelete();
            $table->string('action', 120);
            $table->text('detail')->nullable();
            $table->string('ip_address', 45)->nullable();
            $table->timestamps();
            $table->index(['action', 'created_at']);
        });
    }

    public function down(): void
    {
        foreach ([
            'audit_logs', 'admin_settings', 'support_tickets', 'announcements', 'notifications',
            'referrals', 'follows', 'shares', 'comments', 'likes', 'story_views', 'stories',
            'post_media', 'posts', 'social_tasks', 'daily_checkins', 'survey_submissions',
            'surveys', 'short_link_completions', 'short_links', 'ptc_views', 'ptc_ads',
            'job_submissions', 'micro_jobs', 'earning_channels', 'withdrawals', 'deposits',
            'payment_methods', 'wallet_transactions', 'wallets', 'user_profiles', 'users'
        ] as $table) {
            Schema::dropIfExists($table);
        }
    }
};
