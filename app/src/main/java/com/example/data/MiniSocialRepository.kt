package com.example.data

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MiniSocialRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val dateFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayKey(): String = dateFormatter.format(Date())

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun isCurrentUserAdminEmail(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(PlatformDefaults.ADMIN_EMAIL, ignoreCase = true)
    }

    suspend fun copyUriToInternalMedia(context: Context, uri: Uri, prefix: String = "media"): Result<String> =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val mime = resolver.getType(uri) ?: ""
                val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)
                    ?: if (mime.startsWith("video")) "mp4" else "jpg"
                val mediaDir = File(context.filesDir, "minisocial_media").apply { mkdirs() }
                val destFile = File(mediaDir, "${prefix}_${UUID.randomUUID().toString().take(8)}.$ext")
                resolver.openInputStream(uri)?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext Result.failure(IllegalStateException("Unable to read selected media."))
                Result.success(Uri.fromFile(destFile).toString())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    // --- BOOTSTRAP ---
    suspend fun ensureUserProvisioned(): Result<Boolean> {
        val user = auth.currentUser ?: return Result.failure(IllegalStateException("Not authenticated"))
        val uid = user.uid
        val isAdmin = isCurrentUserAdminEmail()
        return try {
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val displayName = user.displayName?.takeIf { it.isNotBlank() }
                ?: user.email?.substringBefore("@")
                ?: "Creator"
            val email = user.email?.takeIf { it.isNotBlank() } ?: "$uid@users.minisocial"
            val photoUrl = user.photoUrl?.toString()
            val refCode = "MS${uid.take(6).uppercase(Locale.US)}"

            if (!snap.exists()) {
                val batch = db.batch()
                val userPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to displayName.take(80),
                    "email" to email.take(120),
                    "referralCode" to refCode,
                    "accountLevel" to 1L,
                    "role" to if (isAdmin) "ADMIN" else "USER",
                    "checkInStreak" to 0L,
                    "followersCount" to 0L,
                    "followingCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!photoUrl.isNullOrBlank()) userPayload["photoUrl"] = photoUrl.take(1000)
                batch.set(userRef, userPayload)

                val publicPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "displayName" to displayName.take(80),
                    "accountLevel" to 1L,
                    "followersCount" to 0L,
                    "followingCount" to 0L,
                    "verified" to isAdmin,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!photoUrl.isNullOrBlank()) publicPayload["photoUrl"] = photoUrl.take(1000)
                batch.set(db.collection("public_profiles").document(uid), publicPayload)

                val walletRef = userRef.collection("wallet").document("main")
                batch.set(
                    walletRef,
                    mapOf(
                        "userId" to uid,
                        "availableBalance" to 0.0,
                        "pendingBalance" to 0.0,
                        "totalEarnings" to 0.0,
                        "todayEarnings" to 0.0,
                        "totalWithdrawn" to 0.0,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                val welcomeNotif = userRef.collection("notifications").document("welcome")
                batch.set(
                    welcomeNotif,
                    mapOf(
                        "userId" to uid,
                        "title" to "Welcome to MiniSocial",
                        "body" to "Claim your Day 1 check-in bonus and explore all 15 earning channels.",
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            } else {
                // Ensure wallet doc exists
                val walletRef = userRef.collection("wallet").document("main")
                if (!walletRef.get().await().exists()) {
                    walletRef.set(
                        mapOf(
                            "userId" to uid,
                            "availableBalance" to 0.0,
                            "pendingBalance" to 0.0,
                            "totalEarnings" to 0.0,
                            "todayEarnings" to 0.0,
                            "totalWithdrawn" to 0.0,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            if (isAdmin) {
                seedDefaultsIfAdmin()
            }
            seedStarterSocialIfEmpty(uid, displayName, photoUrl)
            Result.success(isAdmin)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid")
            Result.failure(e)
        }
    }

    private suspend fun seedDefaultsIfAdmin() {
        try {
            val chSnap = db.collection("earning_channels").limit(1).get().await()
            if (chSnap.isEmpty) {
                val batch = db.batch()
                PlatformDefaults.defaultChannels.forEach { ch ->
                    batch.set(
                        db.collection("earning_channels").document(ch.id),
                        mapOf(
                            "title" to ch.title,
                            "description" to ch.description,
                            "category" to ch.category,
                            "enabled" to ch.enabled,
                            "rewardAmount" to ch.rewardAmount,
                            "dailyLimit" to ch.dailyLimit,
                            "minLevel" to ch.minLevel,
                            "requiresApproval" to ch.requiresApproval,
                            "sortOrder" to ch.sortOrder,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                PlatformDefaults.defaultMicroJobs.forEach { job ->
                    batch.set(
                        db.collection("micro_jobs").document(job.id),
                        mapOf(
                            "title" to job.title,
                            "description" to job.description,
                            "instructions" to job.instructions,
                            "category" to job.category,
                            "rewardAmount" to job.rewardAmount,
                            "dailyLimit" to job.dailyLimit,
                            "remainingSlots" to job.remainingSlots,
                            "enabled" to job.enabled
                        )
                    )
                }
                PlatformDefaults.defaultPtcAds.forEach { ad ->
                    batch.set(
                        db.collection("ptc_ads").document(ad.id),
                        mapOf(
                            "title" to ad.title,
                            "advertiserName" to ad.advertiserName,
                            "advertiserId" to ad.advertiserId,
                            "description" to ad.description,
                            "targetUrl" to ad.targetUrl,
                            "durationSeconds" to ad.durationSeconds,
                            "rewardAmount" to ad.rewardAmount,
                            "impressions" to ad.impressions,
                            "clicks" to ad.clicks,
                            "status" to ad.status
                        )
                    )
                }
                PlatformDefaults.defaultShortLinks.forEach { link ->
                    batch.set(
                        db.collection("short_links").document(link.id),
                        mapOf(
                            "title" to link.title,
                            "publisher" to link.publisher,
                            "destinationUrl" to link.destinationUrl,
                            "steps" to link.steps,
                            "rewardAmount" to link.rewardAmount,
                            "dailyLimit" to link.dailyLimit,
                            "enabled" to link.enabled
                        )
                    )
                }
                PlatformDefaults.defaultSurveys.forEach { survey ->
                    batch.set(
                        db.collection("surveys").document(survey.id),
                        mapOf(
                            "title" to survey.title,
                            "topic" to survey.topic,
                            "estimatedMinutes" to survey.estimatedMinutes,
                            "minLevel" to survey.minLevel,
                            "rewardAmount" to survey.rewardAmount,
                            "questions" to survey.questions,
                            "enabled" to survey.enabled
                        )
                    )
                }
                PlatformDefaults.defaultSocialTasks.forEach { task ->
                    batch.set(
                        db.collection("social_tasks").document(task.id),
                        mapOf(
                            "platform" to task.platform,
                            "title" to task.title,
                            "instructions" to task.instructions,
                            "actionUrl" to task.actionUrl,
                            "rewardAmount" to task.rewardAmount,
                            "dailyLimit" to task.dailyLimit,
                            "enabled" to task.enabled
                        )
                    )
                }
                PlatformDefaults.defaultPaymentMethods.forEach { pm ->
                    batch.set(
                        db.collection("payment_methods").document(pm.id),
                        mapOf(
                            "name" to pm.name,
                            "code" to pm.code,
                            "networkLabel" to pm.networkLabel,
                            "minDeposit" to pm.minDeposit,
                            "maxDeposit" to pm.maxDeposit,
                            "minWithdraw" to pm.minWithdraw,
                            "maxWithdraw" to pm.maxWithdraw,
                            "accountHint" to pm.accountHint,
                            "instructions" to pm.instructions,
                            "enabled" to pm.enabled
                        )
                    )
                }
                PlatformDefaults.defaultAnnouncements.forEach { ann ->
                    batch.set(
                        db.collection("announcements").document(ann.id),
                        mapOf(
                            "title" to ann.title,
                            "message" to ann.message,
                            "badge" to ann.badge,
                            "active" to ann.active
                        )
                    )
                }
                batch.commit().await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "earning_channels")
        }
    }

    private suspend fun seedStarterSocialIfEmpty(uid: String, displayName: String, photoUrl: String?) {
        try {
            val postSnap = db.collection("posts").limit(1).get().await()
            if (postSnap.isEmpty) {
                val p1 = db.collection("posts").document("welcome_workspace")
                val payload1 = mutableMapOf<String, Any>(
                    "authorId" to uid,
                    "authorName" to displayName.take(80),
                    "text" to "Just set up my dark studio desk for MiniSocial! Sharing daily creator tips, micro-job proofs, and community wins right here. Drop a comment on what earning channel works best for you.",
                    "mediaUris" to listOf("res://img_post_workspace"),
                    "mediaType" to "IMAGE",
                    "likesCount" to 0L,
                    "commentsCount" to 0L,
                    "sharesCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!photoUrl.isNullOrBlank()) payload1["authorPhotoUrl"] = photoUrl.take(1000)

                val p2 = db.collection("posts").document("creator_spotlight")
                val payload2 = mutableMapOf<String, Any>(
                    "authorId" to uid,
                    "authorName" to displayName.take(80),
                    "text" to "Shooting short reels for the Creator Bonus channel tonight. Real photos, real stories, and real wallet tracking — all synced live!",
                    "mediaUris" to listOf("res://img_post_creator"),
                    "mediaType" to "IMAGE",
                    "likesCount" to 0L,
                    "commentsCount" to 0L,
                    "sharesCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!photoUrl.isNullOrBlank()) payload2["authorPhotoUrl"] = photoUrl.take(1000)

                val s1 = db.collection("stories").document("story_daily_bonus")
                val expires = Timestamp(Date(System.currentTimeMillis() + 24L * 60 * 60 * 1000))
                val storyPayload = mutableMapOf<String, Any>(
                    "authorId" to uid,
                    "authorName" to displayName.take(80),
                    "caption" to "7-Day Check-In Streak is live! Claim Day 1 bonus today.",
                    "mediaType" to "IMAGE",
                    "mediaUri" to "res://img_story_reward",
                    "bgHex" to "#1B1D23",
                    "viewsCount" to 0L,
                    "reactionsCount" to 0L,
                    "expiresAt" to expires,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (!photoUrl.isNullOrBlank()) storyPayload["authorPhotoUrl"] = photoUrl.take(1000)

                val batch = db.batch()
                batch.set(p1, payload1)
                batch.set(p2, payload2)
                batch.set(s1, storyPayload)
                batch.commit().await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Non-blocking starter showcase
        }
    }

    // --- REALTIME STREAMS ---
    private fun <T> Flow<T>.logAndRethrow(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val fsError = error.unwrapFirestoreError() as? FirebaseFirestoreException
            if (fsError == null && error is CancellationException) throw error
            if (auth.currentUser?.uid == uid) {
                handleFirestoreError(fsError ?: error, op, path)
            }
            throw error
        }

    fun observeUserAccount(userId: String): Flow<UserAccount?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { it.toObject(UserAccount::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(userId, OperationType.GET, path)
        )
    }

    fun observeWallet(userId: String): Flow<Wallet> = flow {
        val path = "users/$userId/wallet/main"
        emitAll(
            db.collection("users").document(userId).collection("wallet").document("main")
                .snapshots()
                .map { it.toObject(Wallet::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: Wallet(userId = userId) }
                .logAndRethrow(userId, OperationType.GET, path)
        )
    }

    fun observeTransactions(userId: String): Flow<List<WalletTransaction>> = flow {
        val path = "users/$userId/transactions"
        emitAll(
            db.collection("users").document(userId).collection("transactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { it.toObjects(WalletTransaction::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeDeposits(userId: String): Flow<List<DepositWithdrawalRequest>> = flow {
        val path = "users/$userId/deposits"
        emitAll(
            db.collection("users").document(userId).collection("deposits")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { it.toObjects(DepositWithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeWithdrawals(userId: String): Flow<List<DepositWithdrawalRequest>> = flow {
        val path = "users/$userId/withdrawals"
        emitAll(
            db.collection("users").document(userId).collection("withdrawals")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { it.toObjects(DepositWithdrawalRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeCheckIns(userId: String): Flow<List<DailyCheckIn>> = flow {
        val path = "users/$userId/checkins"
        emitAll(
            db.collection("users").document(userId).collection("checkins")
                .limit(31)
                .snapshots()
                .map { it.toObjects(DailyCheckIn::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeNotifications(userId: String): Flow<List<NotificationItem>> = flow {
        val path = "users/$userId/notifications"
        emitAll(
            db.collection("users").document(userId).collection("notifications")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(40)
                .snapshots()
                .map { it.toObjects(NotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeFollows(userId: String): Flow<Set<String>> = flow {
        val path = "users/$userId/follows"
        emitAll(
            db.collection("users").document(userId).collection("follows")
                .snapshots()
                .map { snap -> snap.documents.map { it.id }.toSet() }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeChannels(userId: String): Flow<List<EarningChannel>> = flow {
        emitAll(
            db.collection("earning_channels")
                .snapshots()
                .map { snap ->
                    val list = snap.toObjects(EarningChannel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    if (list.isEmpty()) PlatformDefaults.defaultChannels else list.sortedBy { it.sortOrder }
                }
                .logAndRethrow(userId, OperationType.LIST, "earning_channels")
        )
    }

    fun observeMicroJobs(userId: String): Flow<List<MicroJob>> = flow {
        emitAll(
            db.collection("micro_jobs").snapshots().map { snap ->
                val list = snap.toObjects(MicroJob::class.java)
                if (list.isEmpty()) PlatformDefaults.defaultMicroJobs else list
            }.logAndRethrow(userId, OperationType.LIST, "micro_jobs")
        )
    }

    fun observePtcAds(userId: String): Flow<List<PtcAd>> = flow {
        emitAll(
            db.collection("ptc_ads").snapshots().map { snap ->
                val list = snap.toObjects(PtcAd::class.java)
                if (list.isEmpty()) PlatformDefaults.defaultPtcAds else list
            }.logAndRethrow(userId, OperationType.LIST, "ptc_ads")
        )
    }

    fun observeShortLinks(userId: String): Flow<List<ShortLinkTask>> = flow {
        emitAll(
            db.collection("short_links").snapshots().map { snap ->
                val list = snap.toObjects(ShortLinkTask::class.java)
                if (list.isEmpty()) PlatformDefaults.defaultShortLinks else list
            }.logAndRethrow(userId, OperationType.LIST, "short_links")
        )
    }

    fun observeSurveys(userId: String): Flow<List<SurveyTask>> = flow {
        emitAll(
            db.collection("surveys").snapshots().map { snap ->
                val list = snap.toObjects(SurveyTask::class.java)
                if (list.isEmpty()) PlatformDefaults.defaultSurveys else list
            }.logAndRethrow(userId, OperationType.LIST, "surveys")
        )
    }

    fun observeSocialTasks(userId: String): Flow<List<SocialMediaTask>> = flow {
        emitAll(
            db.collection("social_tasks").snapshots().map { snap ->
                val list = snap.toObjects(SocialMediaTask::class.java)
                if (list.isEmpty()) PlatformDefaults.defaultSocialTasks else list
            }.logAndRethrow(userId, OperationType.LIST, "social_tasks")
        )
    }

    fun observePaymentMethods(userId: String): Flow<List<PaymentMethodConfig>> = flow {
        emitAll(
            db.collection("payment_methods").snapshots().map { snap ->
                val list = snap.toObjects(PaymentMethodConfig::class.java)
                if (list.isEmpty()) PlatformDefaults.defaultPaymentMethods else list
            }.logAndRethrow(userId, OperationType.LIST, "payment_methods")
        )
    }

    fun observeAnnouncements(userId: String): Flow<List<Announcement>> = flow {
        emitAll(
            db.collection("announcements").snapshots().map { snap ->
                val list = snap.toObjects(Announcement::class.java)
                if (list.isEmpty()) PlatformDefaults.defaultAnnouncements else list.filter { it.active }
            }.logAndRethrow(userId, OperationType.LIST, "announcements")
        )
    }

    fun observePosts(userId: String): Flow<List<SocialPost>> = flow {
        emitAll(
            db.collection("posts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .snapshots()
                .map { it.toObjects(SocialPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(userId, OperationType.LIST, "posts")
        )
    }

    fun observeStories(userId: String): Flow<List<Story>> = flow {
        emitAll(
            db.collection("stories")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(30)
                .snapshots()
                .map { snap ->
                    val nowMs = System.currentTimeMillis()
                    snap.toObjects(Story::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { (it.expiresAt?.toDate()?.time ?: (nowMs + 1000)) > nowMs }
                }
                .logAndRethrow(userId, OperationType.LIST, "stories")
        )
    }

    fun observePostComments(postId: String): Flow<List<PostComment>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection("posts").document(postId).collection("comments")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(100)
                .snapshots()
                .map { it.toObjects(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, "posts/$postId/comments")
        )
    }

    fun observePostLikedByMe(postId: String, userId: String): Flow<Boolean> = flow {
        emitAll(
            db.collection("posts").document(postId).collection("likes").document(userId)
                .snapshots()
                .map { it.exists() }
                .logAndRethrow(userId, OperationType.GET, "posts/$postId/likes/$userId")
        )
    }

    fun observePublicProfiles(userId: String): Flow<List<PublicProfile>> = flow {
        emitAll(
            db.collection("public_profiles")
                .limit(50)
                .snapshots()
                .map { it.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(userId, OperationType.LIST, "public_profiles")
        )
    }

    fun observeSubmissions(userId: String, isAdmin: Boolean): Flow<List<TaskSubmission>> = flow {
        val query = if (isAdmin) {
            db.collection("submissions").orderBy("createdAt", Query.Direction.DESCENDING).limit(80)
        } else {
            db.collection("submissions").whereEqualTo("userId", userId).limit(50)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(TaskSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(userId, OperationType.LIST, "submissions")
        )
    }

    fun observeTickets(userId: String, isAdmin: Boolean): Flow<List<SupportTicket>> = flow {
        val query = if (isAdmin) {
            db.collection("support_tickets").orderBy("createdAt", Query.Direction.DESCENDING).limit(60)
        } else {
            db.collection("support_tickets").whereEqualTo("userId", userId).limit(40)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(SupportTicket::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .logAndRethrow(userId, OperationType.LIST, "support_tickets")
        )
    }

    fun observeReferrals(userId: String): Flow<List<ReferralRecord>> = flow {
        emitAll(
            db.collection("referrals")
                .whereEqualTo("referrerId", userId)
                .limit(50)
                .snapshots()
                .map { it.toObjects(ReferralRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(userId, OperationType.LIST, "referrals")
        )
    }

    fun observeAuditLogs(userId: String): Flow<List<AuditLog>> = flow {
        emitAll(
            db.collection("audit_logs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(60)
                .snapshots()
                .map { it.toObjects(AuditLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(userId, OperationType.LIST, "audit_logs")
        )
    }

    // --- EARNING MUTATIONS ---
    suspend fun claimDailyCheckIn(currentStreak: Long): Result<Double> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val dateKey = todayKey()
        val checkInRef = db.collection("users").document(uid).collection("checkins").document(dateKey)
        return try {
            if (checkInRef.get().await().exists()) {
                return Result.failure(IllegalStateException("Today's bonus is already claimed!"))
            }
            val nextDay = ((currentStreak % 7L) + 1L)
            val reward = PlatformDefaults.checkInSchedule[(nextDay - 1).toInt().coerceIn(0, 6)]
            val txRef = db.collection("users").document(uid).collection("transactions").document()
            val userRef = db.collection("users").document(uid)
            val walletRef = userRef.collection("wallet").document("main")
            val walletSnap = walletRef.get().await()
            val avail = walletSnap.getDouble("availableBalance") ?: 0.0
            val pending = walletSnap.getDouble("pendingBalance") ?: 0.0
            val total = walletSnap.getDouble("totalEarnings") ?: 0.0
            val today = walletSnap.getDouble("todayEarnings") ?: 0.0
            val withdrawn = walletSnap.getDouble("totalWithdrawn") ?: 0.0

            val batch = db.batch()
            batch.set(
                checkInRef,
                mapOf(
                    "userId" to uid,
                    "dateKey" to dateKey,
                    "dayNumber" to nextDay,
                    "rewardAmount" to reward,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                walletRef,
                mapOf(
                    "userId" to uid,
                    "availableBalance" to (avail + reward),
                    "pendingBalance" to pending,
                    "totalEarnings" to (total + reward),
                    "todayEarnings" to (today + reward),
                    "totalWithdrawn" to withdrawn,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "CHECKIN",
                    "direction" to "CREDIT",
                    "amount" to reward,
                    "status" to "COMPLETED",
                    "title" to "Daily Check-In Bonus (Day $nextDay)",
                    "channelId" to "daily_checkin",
                    "referenceId" to dateKey,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userRef,
                mapOf(
                    "checkInStreak" to (currentStreak + 1L),
                    "lastCheckInDate" to dateKey,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(reward)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, checkInRef.path)
            Result.failure(e)
        }
    }

    suspend fun completeInstantTask(
        category: String,
        targetId: String,
        title: String,
        rewardAmount: Double,
        channelId: String
    ): Result<Double> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val dateKey = todayKey()
        val completionId = "${category}_${targetId}_$dateKey".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val completionRef = db.collection("users").document(uid).collection("task_completions").document(completionId)
        return try {
            if (completionRef.get().await().exists()) {
                return Result.failure(IllegalStateException("You already completed this task today."))
            }
            val userRef = db.collection("users").document(uid)
            val walletRef = userRef.collection("wallet").document("main")
            val txRef = userRef.collection("transactions").document()
            val walletSnap = walletRef.get().await()
            val avail = walletSnap.getDouble("availableBalance") ?: 0.0
            val pending = walletSnap.getDouble("pendingBalance") ?: 0.0
            val total = walletSnap.getDouble("totalEarnings") ?: 0.0
            val today = walletSnap.getDouble("todayEarnings") ?: 0.0
            val withdrawn = walletSnap.getDouble("totalWithdrawn") ?: 0.0

            val batch = db.batch()
            batch.set(
                completionRef,
                mapOf(
                    "userId" to uid,
                    "category" to category,
                    "targetId" to targetId,
                    "dateKey" to dateKey,
                    "rewardAmount" to rewardAmount,
                    "status" to "APPROVED",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                walletRef,
                mapOf(
                    "userId" to uid,
                    "availableBalance" to (avail + rewardAmount),
                    "pendingBalance" to pending,
                    "totalEarnings" to (total + rewardAmount),
                    "todayEarnings" to (today + rewardAmount),
                    "totalWithdrawn" to withdrawn,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to category,
                    "direction" to "CREDIT",
                    "amount" to rewardAmount,
                    "status" to "COMPLETED",
                    "title" to title.take(140),
                    "channelId" to channelId,
                    "referenceId" to completionId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(rewardAmount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, completionRef.path)
            Result.failure(e)
        }
    }

    suspend fun submitTaskProof(
        userName: String,
        category: String,
        targetId: String,
        targetTitle: String,
        proofText: String,
        proofUri: String?,
        rewardAmount: Double
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val subRef = db.collection("submissions").document()
        return try {
            val userRef = db.collection("users").document(uid)
            val walletRef = userRef.collection("wallet").document("main")
            val txRef = userRef.collection("transactions").document()
            val walletSnap = walletRef.get().await()
            val avail = walletSnap.getDouble("availableBalance") ?: 0.0
            val pending = walletSnap.getDouble("pendingBalance") ?: 0.0
            val total = walletSnap.getDouble("totalEarnings") ?: 0.0
            val today = walletSnap.getDouble("todayEarnings") ?: 0.0
            val withdrawn = walletSnap.getDouble("totalWithdrawn") ?: 0.0

            val subPayload = mutableMapOf<String, Any>(
                "userId" to uid,
                "userName" to userName.ifBlank { "Member" }.take(80),
                "category" to category.take(40),
                "targetId" to targetId.take(128),
                "targetTitle" to targetTitle.take(120),
                "proofText" to proofText.take(1000),
                "rewardAmount" to rewardAmount,
                "status" to "PENDING",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!proofUri.isNullOrBlank()) subPayload["proofUri"] = proofUri.take(1500)

            val batch = db.batch()
            batch.set(subRef, subPayload)
            batch.set(
                walletRef,
                mapOf(
                    "userId" to uid,
                    "availableBalance" to avail,
                    "pendingBalance" to (pending + rewardAmount),
                    "totalEarnings" to total,
                    "todayEarnings" to today,
                    "totalWithdrawn" to withdrawn,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to category,
                    "direction" to "CREDIT",
                    "amount" to rewardAmount,
                    "status" to "PENDING",
                    "title" to "Submitted: ${targetTitle.take(100)}",
                    "referenceId" to subRef.id,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, subRef.path)
            Result.failure(e)
        }
    }

    // --- WALLET ---
    suspend fun requestDeposit(
        method: String,
        accountRef: String,
        amount: Double,
        txReference: String,
        note: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val depRef = db.collection("users").document(uid).collection("deposits").document()
        return try {
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "method" to method.take(40),
                "accountRef" to accountRef.take(160),
                "amount" to amount,
                "status" to "PENDING",
                "txReference" to txReference.take(160),
                "note" to note.take(300),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val txRef = db.collection("users").document(uid).collection("transactions").document()
            val batch = db.batch()
            batch.set(depRef, payload)
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "DEPOSIT",
                    "direction" to "CREDIT",
                    "amount" to amount,
                    "status" to "PENDING",
                    "title" to "Deposit via $method ($txReference)".take(140),
                    "referenceId" to depRef.id,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, depRef.path)
            Result.failure(e)
        }
    }

    suspend fun requestWithdrawal(
        method: String,
        accountRef: String,
        amount: Double,
        note: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val wRef = db.collection("users").document(uid).collection("withdrawals").document()
        return try {
            val walletRef = db.collection("users").document(uid).collection("wallet").document("main")
            val walletSnap = walletRef.get().await()
            val avail = walletSnap.getDouble("availableBalance") ?: 0.0
            if (amount > avail) {
                return Result.failure(IllegalStateException("Insufficient available balance."))
            }
            val pending = walletSnap.getDouble("pendingBalance") ?: 0.0
            val total = walletSnap.getDouble("totalEarnings") ?: 0.0
            val today = walletSnap.getDouble("todayEarnings") ?: 0.0
            val withdrawn = walletSnap.getDouble("totalWithdrawn") ?: 0.0

            val txRef = db.collection("users").document(uid).collection("transactions").document()
            val batch = db.batch()
            batch.set(
                wRef,
                mapOf(
                    "userId" to uid,
                    "method" to method.take(40),
                    "accountRef" to accountRef.take(160),
                    "amount" to amount,
                    "status" to "PENDING",
                    "note" to note.take(300),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                walletRef,
                mapOf(
                    "userId" to uid,
                    "availableBalance" to (avail - amount).coerceAtLeast(0.0),
                    "pendingBalance" to pending,
                    "totalEarnings" to total,
                    "todayEarnings" to today,
                    "totalWithdrawn" to (withdrawn + amount),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                txRef,
                mapOf(
                    "userId" to uid,
                    "type" to "WITHDRAWAL",
                    "direction" to "DEBIT",
                    "amount" to amount,
                    "status" to "PENDING",
                    "title" to "Withdrawal to $method".take(140),
                    "referenceId" to wRef.id,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, wRef.path)
            Result.failure(e)
        }
    }

    // --- SOCIAL ---
    suspend fun createPost(
        authorName: String,
        authorPhotoUrl: String?,
        text: String,
        mediaUris: List<String>,
        mediaType: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val postRef = db.collection("posts").document()
        return try {
            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to authorName.ifBlank { "Member" }.take(80),
                "text" to text.take(2000),
                "mediaUris" to mediaUris.take(6),
                "mediaType" to mediaType,
                "likesCount" to 0L,
                "commentsCount" to 0L,
                "sharesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!authorPhotoUrl.isNullOrBlank()) payload["authorPhotoUrl"] = authorPhotoUrl.take(1000)
            postRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, postRef.path)
            Result.failure(e)
        }
    }

    suspend fun toggleLikePost(postId: String): Result<Boolean> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val postRef = db.collection("posts").document(postId)
        val likeRef = postRef.collection("likes").document(uid)
        return try {
            val liked = likeRef.get().await().exists()
            val batch = db.batch()
            if (liked) {
                batch.delete(likeRef)
                batch.update(postRef, mapOf("likesCount" to FieldValue.increment(-1L), "updatedAt" to FieldValue.serverTimestamp()))
            } else {
                batch.set(likeRef, mapOf("userId" to uid, "createdAt" to FieldValue.serverTimestamp()))
                batch.update(postRef, mapOf("likesCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()))
            }
            batch.commit().await()
            Result.success(!liked)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, likeRef.path)
            Result.failure(e)
        }
    }

    suspend fun sharePostIncrement(postId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("posts").document(postId)
                .update(mapOf("sharesCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "posts/$postId")
            Result.failure(e)
        }
    }

    suspend fun deletePost(postId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "posts/$postId")
            Result.failure(e)
        }
    }

    suspend fun addComment(
        postId: String,
        authorName: String,
        authorPhotoUrl: String?,
        text: String,
        parentCommentId: String? = null
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val postRef = db.collection("posts").document(postId)
        val commentRef = postRef.collection("comments").document()
        return try {
            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to authorName.ifBlank { "Member" }.take(80),
                "text" to text.trim().take(800),
                "likesCount" to 0L,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (!authorPhotoUrl.isNullOrBlank()) payload["authorPhotoUrl"] = authorPhotoUrl.take(1000)
            if (!parentCommentId.isNullOrBlank()) payload["parentCommentId"] = parentCommentId.take(128)

            val batch = db.batch()
            batch.set(commentRef, payload)
            batch.update(postRef, mapOf("commentsCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, commentRef.path)
            Result.failure(e)
        }
    }

    suspend fun deleteComment(postId: String, commentId: String): Result<Unit> {
        return try {
            requireUserId()
            val postRef = db.collection("posts").document(postId)
            val batch = db.batch()
            batch.delete(postRef.collection("comments").document(commentId))
            batch.update(postRef, mapOf("commentsCount" to FieldValue.increment(-1L), "updatedAt" to FieldValue.serverTimestamp()))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "posts/$postId/comments/$commentId")
            Result.failure(e)
        }
    }

    suspend fun likeComment(postId: String, commentId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("posts").document(postId).collection("comments").document(commentId)
                .update("likesCount", FieldValue.increment(1L)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createStory(
        authorName: String,
        authorPhotoUrl: String?,
        caption: String,
        mediaType: String,
        mediaUri: String?,
        bgHex: String
    ): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val ref = db.collection("stories").document()
        return try {
            val expires = Timestamp(Date(System.currentTimeMillis() + 24L * 60 * 60 * 1000))
            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to authorName.ifBlank { "Member" }.take(80),
                "caption" to caption.take(300),
                "mediaType" to mediaType,
                "bgHex" to bgHex,
                "viewsCount" to 0L,
                "reactionsCount" to 0L,
                "expiresAt" to expires,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!authorPhotoUrl.isNullOrBlank()) payload["authorPhotoUrl"] = authorPhotoUrl.take(1000)
            if (!mediaUri.isNullOrBlank()) payload["mediaUri"] = mediaUri.take(1500)
            ref.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun viewOrReactStory(storyId: String, isReaction: Boolean): Result<Unit> {
        return try {
            requireUserId()
            val field = if (isReaction) "reactionsCount" else "viewsCount"
            db.collection("stories").document(storyId)
                .update(mapOf(field to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteStory(storyId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("stories").document(storyId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleFollowMember(targetUid: String, currentlyFollowing: Boolean): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        if (targetUid == uid) return Result.failure(IllegalArgumentException("Cannot follow yourself"))
        return try {
            val followRef = db.collection("users").document(uid).collection("follows").document(targetUid)
            val batch = db.batch()
            if (currentlyFollowing) {
                batch.delete(followRef)
                batch.update(db.collection("users").document(uid), mapOf("followingCount" to FieldValue.increment(-1L), "updatedAt" to FieldValue.serverTimestamp()))
                batch.update(db.collection("public_profiles").document(targetUid), mapOf("followersCount" to FieldValue.increment(-1L), "updatedAt" to FieldValue.serverTimestamp()))
            } else {
                batch.set(followRef, mapOf("followerId" to uid, "targetUid" to targetUid, "createdAt" to FieldValue.serverTimestamp()))
                batch.update(db.collection("users").document(uid), mapOf("followingCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()))
                batch.update(db.collection("public_profiles").document(targetUid), mapOf("followersCount" to FieldValue.increment(1L), "updatedAt" to FieldValue.serverTimestamp()))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/$uid/follows/$targetUid")
            Result.failure(e)
        }
    }

    // --- PROFILE, REFERRAL, SUPPORT ---
    suspend fun updateProfile(displayName: String, bio: String, photoUrl: String?): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        return try {
            val userUpdates = mutableMapOf<String, Any>(
                "displayName" to displayName.trim().take(80),
                "bio" to bio.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!photoUrl.isNullOrBlank()) userUpdates["photoUrl"] = photoUrl.take(1000)
            val batch = db.batch()
            batch.update(db.collection("users").document(uid), userUpdates)
            batch.update(db.collection("public_profiles").document(uid), userUpdates)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/$uid")
            Result.failure(e)
        }
    }

    suspend fun createSupportTicket(userName: String, subject: String, message: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        val ref = db.collection("support_tickets").document()
        return try {
            ref.set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.ifBlank { "Member" }.take(80),
                    "subject" to subject.trim().take(120),
                    "message" to message.trim().take(1500),
                    "status" to "OPEN",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, ref.path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        return try {
            db.collection("users").document(uid).collection("notifications").document(notifId)
                .update("read", true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logAudit(action: String, detail: String) {
        val uid = auth.currentUser?.uid ?: return
        try {
            db.collection("audit_logs").document().set(
                mapOf(
                    "actorId" to uid,
                    "action" to action.take(120),
                    "detail" to detail.take(400),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (_: Exception) {
        }
    }

    // --- ADMIN CONTROLS ---
    suspend fun adminUpdateChannel(channel: EarningChannel): Result<Unit> {
        return try {
            requireUserId()
            db.collection("earning_channels").document(channel.id).set(
                mapOf(
                    "title" to channel.title.take(80),
                    "description" to channel.description.take(300),
                    "category" to channel.category.take(40),
                    "enabled" to channel.enabled,
                    "rewardAmount" to channel.rewardAmount.coerceAtLeast(0.0),
                    "dailyLimit" to channel.dailyLimit.coerceAtLeast(0L),
                    "minLevel" to channel.minLevel.coerceIn(1L, 100L),
                    "requiresApproval" to channel.requiresApproval,
                    "sortOrder" to channel.sortOrder,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAudit("CHANNEL_UPDATED", "${channel.title} -> enabled=${channel.enabled}, reward=${channel.rewardAmount}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "earning_channels/${channel.id}")
            Result.failure(e)
        }
    }

    suspend fun adminReviewSubmission(submission: TaskSubmission, approve: Boolean, note: String): Result<Unit> {
        return try {
            requireUserId()
            val newStatus = if (approve) "APPROVED" else "REJECTED"
            val subRef = db.collection("submissions").document(submission.id)
            val walletRef = db.collection("users").document(submission.userId).collection("wallet").document("main")
            val walletSnap = walletRef.get().await()
            val avail = walletSnap.getDouble("availableBalance") ?: 0.0
            val pending = walletSnap.getDouble("pendingBalance") ?: 0.0
            val total = walletSnap.getDouble("totalEarnings") ?: 0.0
            val today = walletSnap.getDouble("todayEarnings") ?: 0.0
            val withdrawn = walletSnap.getDouble("totalWithdrawn") ?: 0.0

            val batch = db.batch()
            batch.update(
                subRef,
                mapOf(
                    "status" to newStatus,
                    "adminNote" to note.take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val newPending = (pending - submission.rewardAmount).coerceAtLeast(0.0)
            if (approve) {
                batch.set(
                    walletRef,
                    mapOf(
                        "userId" to submission.userId,
                        "availableBalance" to (avail + submission.rewardAmount),
                        "pendingBalance" to newPending,
                        "totalEarnings" to (total + submission.rewardAmount),
                        "todayEarnings" to (today + submission.rewardAmount),
                        "totalWithdrawn" to withdrawn,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.set(
                    walletRef,
                    mapOf(
                        "userId" to submission.userId,
                        "availableBalance" to avail,
                        "pendingBalance" to newPending,
                        "totalEarnings" to total,
                        "todayEarnings" to today,
                        "totalWithdrawn" to withdrawn,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            val notifRef = db.collection("users").document(submission.userId).collection("notifications").document()
            batch.set(
                notifRef,
                mapOf(
                    "userId" to submission.userId,
                    "title" to "Submission $newStatus",
                    "body" to "${submission.targetTitle} (${if (approve) "+$${"%.2f".format(submission.rewardAmount)} credited" else "Rejected"}). $note".take(290),
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            logAudit("SUBMISSION_$newStatus", "${submission.targetTitle} for ${submission.userName}")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "submissions/${submission.id}")
            Result.failure(e)
        }
    }

    suspend fun adminCreateAnnouncement(title: String, message: String, badge: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("announcements").document().set(
                mapOf(
                    "title" to title.trim().take(100),
                    "message" to message.trim().take(300),
                    "badge" to badge.trim().uppercase(Locale.US).take(20),
                    "active" to true
                )
            ).await()
            logAudit("ANNOUNCEMENT_CREATED", title)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "announcements")
            Result.failure(e)
        }
    }

    suspend fun adminCreateMicroJob(title: String, instructions: String, reward: Double, category: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("micro_jobs").document().set(
                mapOf(
                    "title" to title.trim().take(120),
                    "description" to instructions.trim().take(180),
                    "instructions" to instructions.trim().take(800),
                    "category" to category.trim().take(40),
                    "rewardAmount" to reward.coerceAtLeast(0.01),
                    "dailyLimit" to 5L,
                    "remainingSlots" to 100L,
                    "enabled" to true
                )
            ).await()
            logAudit("MICRO_JOB_CREATED", "$title ($$reward)")
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "micro_jobs")
            Result.failure(e)
        }
    }

    suspend fun adminReplyTicket(ticketId: String, reply: String, closeTicket: Boolean): Result<Unit> {
        return try {
            requireUserId()
            db.collection("support_tickets").document(ticketId).update(
                mapOf(
                    "adminReply" to reply.trim().take(1000),
                    "status" to if (closeTicket) "CLOSED" else "ANSWERED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            logAudit("TICKET_REPLIED", ticketId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "support_tickets/$ticketId")
            Result.failure(e)
        }
    }

    suspend fun submitPtcCampaign(title: String, advertiserName: String, description: String, url: String, reward: Double, duration: Long): Result<Unit> {
        val uid = try { requireUserId() } catch (e: Exception) { return Result.failure(e) }
        return try {
            db.collection("ptc_ads").document().set(
                mapOf(
                    "title" to title.trim().take(120),
                    "advertiserName" to advertiserName.trim().take(80),
                    "advertiserId" to uid,
                    "description" to description.trim().take(240),
                    "targetUrl" to url.trim().take(300),
                    "durationSeconds" to duration.coerceIn(5L, 60L),
                    "rewardAmount" to reward.coerceAtLeast(0.01),
                    "impressions" to 0L,
                    "clicks" to 0L,
                    "status" to if (isCurrentUserAdminEmail()) "ACTIVE" else "PENDING"
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "ptc_ads")
            Result.failure(e)
        }
    }
}
