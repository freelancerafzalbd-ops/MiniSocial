package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val bio: String? = null,
    val referralCode: String = "",
    val referredBy: String? = null,
    val accountLevel: Long = 1L,
    val role: String = "USER",
    val checkInStreak: Long = 0L,
    val lastCheckInDate: String? = null,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val bio: String? = null,
    val accountLevel: Long = 1L,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val verified: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Wallet(
    @DocumentId val id: String = "",
    val userId: String = "",
    val availableBalance: Double = 0.0,
    val pendingBalance: Double = 0.0,
    val totalEarnings: Double = 0.0,
    val todayEarnings: Double = 0.0,
    val totalWithdrawn: Double = 0.0,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WalletTransaction(
    @DocumentId val id: String = "",
    val userId: String = "",
    val type: String = "EARN",
    val direction: String = "CREDIT",
    val amount: Double = 0.0,
    val status: String = "COMPLETED",
    val title: String = "",
    val channelId: String? = null,
    val referenceId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DepositWithdrawalRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val method: String = "bKash",
    val accountRef: String = "",
    val amount: Double = 0.0,
    val status: String = "PENDING",
    val txReference: String? = null,
    val note: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyCheckIn(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val dayNumber: Long = 1L,
    val rewardAmount: Double = 0.10,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class EarningChannel(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "TASKS",
    val enabled: Boolean = true,
    val rewardAmount: Double = 0.10,
    val dailyLimit: Long = 10L,
    val minLevel: Long = 1L,
    val requiresApproval: Boolean = false,
    val sortOrder: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MicroJob(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val instructions: String = "",
    val category: String = "App Review",
    val rewardAmount: Double = 0.35,
    val dailyLimit: Long = 5L,
    val remainingSlots: Long = 100L,
    val enabled: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class PtcAd(
    @DocumentId val id: String = "",
    val title: String = "",
    val advertiserName: String = "",
    val advertiserId: String = "system",
    val description: String = "",
    val targetUrl: String = "https://minisocial.app",
    val durationSeconds: Long = 10L,
    val rewardAmount: Double = 0.05,
    val impressions: Long = 0L,
    val clicks: Long = 0L,
    val status: String = "ACTIVE"
)

@Keep
@IgnoreExtraProperties
data class ShortLinkTask(
    @DocumentId val id: String = "",
    val title: String = "",
    val publisher: String = "",
    val destinationUrl: String = "https://minisocial.app",
    val steps: Long = 2L,
    val rewardAmount: Double = 0.08,
    val dailyLimit: Long = 8L,
    val enabled: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class SurveyTask(
    @DocumentId val id: String = "",
    val title: String = "",
    val topic: String = "Consumer Tech",
    val estimatedMinutes: Long = 3L,
    val minLevel: Long = 1L,
    val rewardAmount: Double = 0.65,
    val questions: List<String> = emptyList(),
    val enabled: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class SocialMediaTask(
    @DocumentId val id: String = "",
    val platform: String = "YouTube",
    val title: String = "",
    val instructions: String = "",
    val actionUrl: String = "",
    val rewardAmount: Double = 0.15,
    val dailyLimit: Long = 5L,
    val enabled: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class PaymentMethodConfig(
    @DocumentId val id: String = "",
    val name: String = "",
    val code: String = "",
    val networkLabel: String = "",
    val minDeposit: Double = 1.0,
    val maxDeposit: Double = 5000.0,
    val minWithdraw: Double = 2.0,
    val maxWithdraw: Double = 2000.0,
    val accountHint: String = "",
    val instructions: String = "",
    val enabled: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val badge: String = "UPDATE",
    val active: Boolean = true
)

@Keep
@IgnoreExtraProperties
data class TaskSubmission(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val category: String = "MICRO_JOB",
    val targetId: String = "",
    val targetTitle: String = "",
    val proofText: String? = null,
    val proofUri: String? = null,
    val rewardAmount: Double = 0.0,
    val status: String = "PENDING",
    val adminNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ReferralRecord(
    @DocumentId val id: String = "",
    val referrerId: String = "",
    val referredUserId: String = "",
    val referralCode: String = "",
    val commissionAmount: Double = 0.50,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SocialPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val text: String = "",
    val mediaUris: List<String> = emptyList(),
    val mediaType: String = "NONE", // NONE, IMAGE, VIDEO
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val sharesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val text: String = "",
    val parentCommentId: String? = null,
    val likesCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Story(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String? = null,
    val caption: String? = null,
    val mediaType: String = "TEXT", // IMAGE, VIDEO, TEXT
    val mediaUri: String? = null,
    val bgHex: String? = null,
    val viewsCount: Long = 0L,
    val reactionsCount: Long = 0L,
    val expiresAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportTicket(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val subject: String = "",
    val message: String = "",
    val status: String = "OPEN",
    val adminReply: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AuditLog(
    @DocumentId val id: String = "",
    val actorId: String = "",
    val action: String = "",
    val detail: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

object PlatformDefaults {
    const val ADMIN_EMAIL = "afzalbd181@gmail.com"
    const val REFERRAL_COMMISSION_DEFAULT = 0.50

    val checkInSchedule = listOf(0.05, 0.08, 0.12, 0.15, 0.20, 0.30, 0.50)

    val defaultChannels: List<EarningChannel> = listOf(
        EarningChannel("micro_jobs", "Micro Jobs", "Complete verified screenshot-proof micro tasks from partners", "TASKS", true, 0.35, 10, 1, true, 1),
        EarningChannel("ptc_ads", "PTC Ads", "Watch sponsored campaigns with verified countdown timer", "ADS", true, 0.05, 25, 1, false, 2),
        EarningChannel("short_links", "Short Links", "Visit verified short links with anti-bot protection", "LINKS", true, 0.08, 15, 1, false, 3),
        EarningChannel("surveys", "Surveys", "Share your opinion on product & market research surveys", "SURVEYS", true, 0.65, 5, 1, false, 4),
        EarningChannel("daily_checkin", "Daily Check-In", "Claim escalating rewards for consecutive daily logins", "BONUS", true, 0.10, 1, 1, false, 5),
        EarningChannel("social_tasks", "Social Tasks", "Submit proof for Facebook, YouTube, Instagram & TikTok tasks", "SOCIAL", true, 0.18, 12, 1, true, 6),
        EarningChannel("referrals", "Referral Bonus", "Earn instant commission on every active invited member", "SOCIAL", true, 0.50, 50, 1, false, 7),
        EarningChannel("video_rewards", "Watch Videos", "Earn coins watching short creator & sponsor reels", "ADS", true, 0.07, 20, 1, false, 8),
        EarningChannel("app_offers", "App Offerwall", "Try partner apps and upload installation verification", "TASKS", true, 0.90, 5, 2, true, 9),
        EarningChannel("quiz_trivia", "Quiz & Trivia", "Answer daily knowledge & crypto literacy quizzes", "SURVEYS", true, 0.12, 5, 1, false, 10),
        EarningChannel("content_creator", "Creator Bonus", "Earn engagement rewards for popular original posts", "SOCIAL", true, 0.40, 3, 2, true, 11),
        EarningChannel("cashback_deals", "Cashback Offers", "Verified merchant cashback rebates on eligible orders", "BONUS", true, 1.25, 5, 2, true, 12),
        EarningChannel("product_reviews", "Paid Reviews", "Write authentic reviews with screenshot evidence", "TASKS", true, 0.55, 4, 2, true, 13),
        EarningChannel("data_labeling", "Data Labeling", "Tag images & validate structured datasets accurately", "TASKS", true, 0.22, 20, 1, true, 14),
        EarningChannel("vip_staking", "Level Milestones", "Unlock streak & tier bonuses as your level grows", "BONUS", true, 1.50, 1, 3, false, 15)
    )

    val defaultMicroJobs: List<MicroJob> = listOf(
        MicroJob("job_play_review", "Test & Review Finance App", "Install demo utility & share usability feedback", "1. Open app preview\n2. Capture home dashboard screenshot\n3. Write 2 concise sentences on UX", "App Review", 0.45, 5, 84, true),
        MicroJob("job_blog_feedback", "Read Article & Verify Footer", "Read creator monetization article for 45 seconds", "1. Visit article link\n2. Scroll to footer code\n3. Upload screenshot proof", "Website Task", 0.30, 5, 140, true),
        MicroJob("job_brand_poll", "Design Preference Screenshot", "Vote between two dark mobile card layouts", "1. Open poll form\n2. Submit vote\n3. Capture confirmation banner", "Feedback", 0.25, 8, 220, true),
        MicroJob("job_newsletter", "Subscribe to Weekly Digest", "Join creator economy newsletter with confirmation", "1. Submit email\n2. Screenshot welcome confirmation\n3. Wait for admin review", "Signup", 0.60, 2, 46, true)
    )

    val defaultPtcAds: List<PtcAd> = listOf(
        PtcAd("ptc_cloud_host", "CloudPanel Hosting Deals", "CloudPanel", "system", "Fast PHP 8.3 & MySQL NVMe hosting built for creators.", "https://minisocial.app/promo/cloud", 8, 0.05, 1840, 612, "ACTIVE"),
        PtcAd("ptc_studio_mic", "ProCreator Studio Audio", "WaveGear", "system", "Compact wireless lavalier microphones for mobile vlogs.", "https://minisocial.app/promo/audio", 10, 0.07, 1320, 490, "ACTIVE"),
        PtcAd("ptc_wallet_sec", "ZeroTrust Hardware Keys", "VaultKey", "system", "Protect your creator payout wallets with phishing-proof MFA.", "https://minisocial.app/promo/security", 12, 0.09, 980, 310, "ACTIVE"),
        PtcAd("ptc_design_kit", "Obsidian UI Kit v4", "PixelForge", "system", "Dark mobile component kit for rapid Compose prototyping.", "https://minisocial.app/promo/uikit", 6, 0.04, 2410, 905, "ACTIVE")
    )

    val defaultShortLinks: List<ShortLinkTask> = listOf(
        ShortLinkTask("link_guide_1", "Creator Monetization Playbook", "MiniHub", "https://minisocial.app/links/playbook", 2, 0.08, 5, true),
        ShortLinkTask("link_tools_2", "Top 10 Mobile Editing Tools", "EditFlow", "https://minisocial.app/links/tools", 2, 0.09, 5, true),
        ShortLinkTask("link_payout_3", "Global Payout Methods FAQ", "PayGuide", "https://minisocial.app/links/payout", 3, 0.12, 3, true)
    )

    val defaultSurveys: List<SurveyTask> = listOf(
        SurveyTask(
            id = "survey_mobile_2026",
            title = "Mobile Social Habits Pulse",
            topic = "Social Media",
            estimatedMinutes = 2,
            minLevel = 1,
            rewardAmount = 0.65,
            questions = listOf(
                "How many hours per day do you browse social feeds?",
                "Which content format do you enjoy most (Images, Video, Stories)?",
                "What feature matters most in a rewards platform?"
            ),
            enabled = true
        ),
        SurveyTask(
            id = "survey_payout_pref",
            title = "Preferred Payout Experience",
            topic = "Fintech",
            estimatedMinutes = 3,
            minLevel = 1,
            rewardAmount = 0.80,
            questions = listOf(
                "Which withdrawal method do you use most frequently?",
                "How important is payout speed vs lower minimum threshold?",
                "Would you invite friends for tiered commission bonuses?"
            ),
            enabled = true
        )
    )

    val defaultSocialTasks: List<SocialMediaTask> = listOf(
        SocialMediaTask("soc_yt_sub", "YouTube", "Subscribe & Watch Intro Reel", "Watch at least 60 seconds, take a screenshot showing subscription, and upload proof for review.", "https://youtube.com", 0.22, 3, true),
        SocialMediaTask("soc_fb_share", "Facebook", "Share Community Post", "Share our weekly announcement to your public feed and submit screenshot proof for verification.", "https://facebook.com", 0.18, 4, true),
        SocialMediaTask("soc_ig_follow", "Instagram", "Engage With Creator Highlight", "Like and comment on the featured creator post, then upload screenshot evidence.", "https://instagram.com", 0.16, 4, true),
        SocialMediaTask("soc_tt_clip", "TikTok", "Watch & Save Tutorial Clip", "Save the MiniSocial creator tip video and attach verification screenshot.", "https://tiktok.com", 0.20, 4, true)
    )

    val defaultPaymentMethods: List<PaymentMethodConfig> = listOf(
        PaymentMethodConfig("bkash", "bKash", "BKASH", "Mobile Banking (BD)", 1.0, 1000.0, 2.0, 500.0, "01XXXXXXXXX (Personal/Agent)", "Send exact amount and submit Transaction ID (TrxID) for admin verification.", true),
        PaymentMethodConfig("nagad", "Nagad", "NAGAD", "Mobile Banking (BD)", 1.0, 1000.0, 2.0, 500.0, "01XXXXXXXXX (Personal)", "Verify receiver number carefully and include Nagad TrxID.", true),
        PaymentMethodConfig("paypal", "PayPal", "PAYPAL", "Instant Global Email", 5.0, 5000.0, 5.0, 2000.0, "you@email.com", "Use Goods & Services or verified invoice reference ID.", true),
        PaymentMethodConfig("usdt_bep20", "USDT BEP20", "USDT", "BNB Smart Chain (BEP20)", 10.0, 10000.0, 10.0, 5000.0, "0x... BEP20 Wallet Address", "Confirm network is BEP20 only. Always paste the full TxHash for manual verification.", true)
    )

    val defaultAnnouncements: List<Announcement> = listOf(
        Announcement("ann_launch", "15 Earning Channels Live", "Daily check-ins, Micro Jobs, PTC ads, Short Links, Surveys, and Social Tasks are now unified in one live ledger.", "LIVE", true),
        Announcement("ann_streak", "7-Day Streak Multiplier", "Check in every day consecutively to unlock escalating bonuses up to $0.50 on Day 7.", "BONUS", true)
    )
}
