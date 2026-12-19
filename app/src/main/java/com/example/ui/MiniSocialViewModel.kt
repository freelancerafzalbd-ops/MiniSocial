package com.example.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Announcement
import com.example.data.AuditLog
import com.example.data.DailyCheckIn
import com.example.data.DepositWithdrawalRequest
import com.example.data.EarningChannel
import com.example.data.MicroJob
import com.example.data.MiniSocialRepository
import com.example.data.NotificationItem
import com.example.data.PlatformDefaults
import com.example.data.PostComment
import com.example.data.PtcAd
import com.example.data.PublicProfile
import com.example.data.ReferralRecord
import com.example.data.ShortLinkTask
import com.example.data.SocialMediaTask
import com.example.data.SocialPost
import com.example.data.Story
import com.example.data.SupportTicket
import com.example.data.SurveyTask
import com.example.data.TaskSubmission
import com.example.data.UserAccount
import com.example.data.Wallet
import com.example.data.WalletTransaction
import com.example.data.PaymentMethodConfig
import com.example.data.unwrapFirestoreError
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.Firebase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ToastEvent(val message: String, val isError: Boolean = false)

class MiniSocialViewModel(
    val repository: MiniSocialRepository,
    val currentUserId: String
) : ViewModel() {

    private val auth: FirebaseAuth = Firebase.auth

    val isAdmin: Boolean =
        auth.currentUser?.let { it.isEmailVerified && it.email.equals(PlatformDefaults.ADMIN_EMAIL, ignoreCase = true) } == true

    private val _toast = MutableSharedFlow<ToastEvent>(extraBufferCapacity = 4)
    val toast = _toast.asSharedFlow()

    private val _bootstrapping = MutableStateFlow(true)
    val bootstrapping: StateFlow<Boolean> = _bootstrapping.asStateFlow()

    private fun <T> Flow<T>.safeState(initial: T): StateFlow<T> =
        this.catch { error ->
            val root = error.unwrapFirestoreError()
            if (error is CancellationException && root === error) throw error
            emit(initial)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), initial)

    val userAccount: StateFlow<UserAccount?> =
        repository.observeUserAccount(currentUserId).safeState(null)

    val wallet: StateFlow<Wallet> =
        repository.observeWallet(currentUserId).safeState(Wallet(userId = currentUserId))

    val transactions: StateFlow<List<WalletTransaction>> =
        repository.observeTransactions(currentUserId).safeState(emptyList())

    val deposits: StateFlow<List<DepositWithdrawalRequest>> =
        repository.observeDeposits(currentUserId).safeState(emptyList())

    val withdrawals: StateFlow<List<DepositWithdrawalRequest>> =
        repository.observeWithdrawals(currentUserId).safeState(emptyList())

    val checkIns: StateFlow<List<DailyCheckIn>> =
        repository.observeCheckIns(currentUserId).safeState(emptyList())

    val notifications: StateFlow<List<NotificationItem>> =
        repository.observeNotifications(currentUserId).safeState(emptyList())

    val followingIds: StateFlow<Set<String>> =
        repository.observeFollows(currentUserId).safeState(emptySet())

    val channels: StateFlow<List<EarningChannel>> =
        repository.observeChannels(currentUserId).safeState(PlatformDefaults.defaultChannels)

    val microJobs: StateFlow<List<MicroJob>> =
        repository.observeMicroJobs(currentUserId).safeState(PlatformDefaults.defaultMicroJobs)

    val ptcAds: StateFlow<List<PtcAd>> =
        repository.observePtcAds(currentUserId).safeState(PlatformDefaults.defaultPtcAds)

    val shortLinks: StateFlow<List<ShortLinkTask>> =
        repository.observeShortLinks(currentUserId).safeState(PlatformDefaults.defaultShortLinks)

    val surveys: StateFlow<List<SurveyTask>> =
        repository.observeSurveys(currentUserId).safeState(PlatformDefaults.defaultSurveys)

    val socialTasks: StateFlow<List<SocialMediaTask>> =
        repository.observeSocialTasks(currentUserId).safeState(PlatformDefaults.defaultSocialTasks)

    val paymentMethods: StateFlow<List<PaymentMethodConfig>> =
        repository.observePaymentMethods(currentUserId).safeState(PlatformDefaults.defaultPaymentMethods)

    val announcements: StateFlow<List<Announcement>> =
        repository.observeAnnouncements(currentUserId).safeState(PlatformDefaults.defaultAnnouncements)

    val posts: StateFlow<List<SocialPost>> =
        repository.observePosts(currentUserId).safeState(emptyList())

    val stories: StateFlow<List<Story>> =
        repository.observeStories(currentUserId).safeState(emptyList())

    val publicProfiles: StateFlow<List<PublicProfile>> =
        repository.observePublicProfiles(currentUserId).safeState(emptyList())

    val submissions: StateFlow<List<TaskSubmission>> =
        repository.observeSubmissions(currentUserId, isAdmin).safeState(emptyList())

    val tickets: StateFlow<List<SupportTicket>> =
        repository.observeTickets(currentUserId, isAdmin).safeState(emptyList())

    val referrals: StateFlow<List<ReferralRecord>> =
        repository.observeReferrals(currentUserId).safeState(emptyList())

    val auditLogs: StateFlow<List<AuditLog>> =
        if (isAdmin) repository.observeAuditLogs(currentUserId).safeState(emptyList())
        else MutableStateFlow(emptyList())

    init {
        viewModelScope.launch {
            _bootstrapping.value = true
            val res = repository.ensureUserProvisioned()
            if (res.isFailure) {
                emitToast(res.exceptionOrNull()?.localizedMessage ?: "Cloud sync warning", isError = true)
            }
            _bootstrapping.value = false
        }
    }

    fun emitToast(message: String, isError: Boolean = false) {
        _toast.tryEmit(ToastEvent(message, isError))
    }

    fun todayKey(): String = repository.todayKey()

    fun isCheckedInToday(): Boolean {
        val today = todayKey()
        return checkIns.value.any { it.dateKey == today } || userAccount.value?.lastCheckInDate == today
    }

    fun claimDailyCheckIn() {
        viewModelScope.launch {
            val streak = userAccount.value?.checkInStreak ?: 0L
            repository.claimDailyCheckIn(streak)
                .onSuccess { reward ->
                    emitToast("Daily bonus claimed: +$${"%.2f".format(reward)}")
                }
                .onFailure {
                    emitToast(it.localizedMessage ?: "Unable to claim bonus", isError = true)
                }
        }
    }

    fun completeInstantTask(category: String, targetId: String, title: String, reward: Double, channelId: String) {
        viewModelScope.launch {
            repository.completeInstantTask(category, targetId, title, reward, channelId)
                .onSuccess {
                    emitToast("Verified! +$${"%.2f".format(it)} added to your wallet")
                }
                .onFailure {
                    emitToast(it.localizedMessage ?: "Task already claimed or failed", isError = true)
                }
        }
    }

    fun submitTaskProofWithUri(
        context: Context,
        category: String,
        targetId: String,
        targetTitle: String,
        proofText: String,
        proofUri: Uri?,
        rewardAmount: Double,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val storedUri = if (proofUri != null) {
                repository.copyUriToInternalMedia(context, proofUri, "proof").getOrNull()
            } else null
            val name = userAccount.value?.displayName ?: auth.currentUser?.displayName ?: "Member"
            repository.submitTaskProof(name, category, targetId, targetTitle, proofText, storedUri, rewardAmount)
                .onSuccess {
                    emitToast("Proof submitted! Pending review for +$${"%.2f".format(rewardAmount)}")
                    onDone()
                }
                .onFailure {
                    emitToast(it.localizedMessage ?: "Submission failed", isError = true)
                }
        }
    }

    fun requestDeposit(method: String, accountRef: String, amount: Double, txRef: String, note: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.requestDeposit(method, accountRef, amount, txRef, note)
                .onSuccess {
                    emitToast("Deposit request submitted for verification")
                    onDone()
                }
                .onFailure {
                    emitToast(it.localizedMessage ?: "Deposit request failed", isError = true)
                }
        }
    }

    fun requestWithdrawal(method: String, accountRef: String, amount: Double, note: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.requestWithdrawal(method, accountRef, amount, note)
                .onSuccess {
                    emitToast("Withdrawal request placed in review queue")
                    onDone()
                }
                .onFailure {
                    emitToast(it.localizedMessage ?: "Withdrawal failed", isError = true)
                }
        }
    }

    fun createPostWithMedia(
        context: Context,
        text: String,
        imageUris: List<Uri>,
        videoUri: Uri?,
        onProgress: (Float) -> Unit,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val storedMedia = mutableListOf<String>()
            val mediaType: String
            if (videoUri != null) {
                onProgress(0.35f)
                val saved = repository.copyUriToInternalMedia(context, videoUri, "vid").getOrNull()
                if (saved != null) storedMedia.add(saved)
                mediaType = if (storedMedia.isNotEmpty()) "VIDEO" else "NONE"
                onProgress(0.75f)
            } else if (imageUris.isNotEmpty()) {
                imageUris.take(6).forEachIndexed { idx, uri ->
                    val saved = repository.copyUriToInternalMedia(context, uri, "img").getOrNull()
                    if (saved != null) storedMedia.add(saved)
                    onProgress((idx + 1).toFloat() / imageUris.size.coerceAtLeast(1) * 0.8f)
                }
                mediaType = if (storedMedia.isNotEmpty()) "IMAGE" else "NONE"
            } else {
                mediaType = "NONE"
                onProgress(0.6f)
            }

            val name = userAccount.value?.displayName ?: auth.currentUser?.displayName ?: "Member"
            val photo = userAccount.value?.photoUrl ?: auth.currentUser?.photoUrl?.toString()
            repository.createPost(name, photo, text, storedMedia, mediaType)
                .onSuccess {
                    onProgress(1f)
                    emitToast("Post published to feed!")
                    onDone()
                }
                .onFailure {
                    emitToast(it.localizedMessage ?: "Failed to publish post", isError = true)
                }
        }
    }

    fun createStoryWithMedia(
        context: Context,
        caption: String,
        mediaUri: Uri?,
        mediaType: String,
        bgHex: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            val storedUri = if (mediaUri != null) {
                repository.copyUriToInternalMedia(context, mediaUri, if (mediaType == "VIDEO") "svid" else "simg").getOrNull()
            } else null
            val name = userAccount.value?.displayName ?: auth.currentUser?.displayName ?: "Member"
            val photo = userAccount.value?.photoUrl ?: auth.currentUser?.photoUrl?.toString()
            repository.createStory(name, photo, caption, mediaType, storedUri, bgHex)
                .onSuccess {
                    emitToast("24-hour story published!")
                    onDone()
                }
                .onFailure {
                    emitToast(it.localizedMessage ?: "Story publish failed", isError = true)
                }
        }
    }

    fun toggleLikePost(postId: String) {
        viewModelScope.launch {
            repository.toggleLikePost(postId)
                .onFailure { emitToast("Could not update reaction", isError = true) }
        }
    }

    fun sharePost(postId: String) {
        viewModelScope.launch {
            repository.sharePostIncrement(postId)
            emitToast("Post share count updated")
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
                .onSuccess { emitToast("Post deleted") }
                .onFailure { emitToast("Unable to delete post", isError = true) }
        }
    }

    fun observeComments(postId: String): Flow<List<PostComment>> =
        repository.observePostComments(postId)

    fun observePostLiked(postId: String): Flow<Boolean> =
        repository.observePostLikedByMe(postId, currentUserId)

    fun addComment(postId: String, text: String, parentCommentId: String? = null, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val name = userAccount.value?.displayName ?: auth.currentUser?.displayName ?: "Member"
            val photo = userAccount.value?.photoUrl ?: auth.currentUser?.photoUrl?.toString()
            repository.addComment(postId, name, photo, text, parentCommentId)
                .onSuccess { onDone() }
                .onFailure { emitToast("Could not send comment", isError = true) }
        }
    }

    fun deleteComment(postId: String, commentId: String) {
        viewModelScope.launch { repository.deleteComment(postId, commentId) }
    }

    fun likeComment(postId: String, commentId: String) {
        viewModelScope.launch { repository.likeComment(postId, commentId) }
    }

    fun reactStory(storyId: String) {
        viewModelScope.launch {
            repository.viewOrReactStory(storyId, isReaction = true)
            emitToast("Sent reaction to story")
        }
    }

    fun recordStoryView(storyId: String) {
        viewModelScope.launch { repository.viewOrReactStory(storyId, isReaction = false) }
    }

    fun deleteStory(storyId: String) {
        viewModelScope.launch {
            repository.deleteStory(storyId)
                .onSuccess { emitToast("Story removed") }
        }
    }

    fun toggleFollow(targetUid: String) {
        viewModelScope.launch {
            val following = followingIds.value.contains(targetUid)
            repository.toggleFollowMember(targetUid, following)
                .onSuccess { emitToast(if (following) "Unfollowed member" else "Following member!") }
                .onFailure { emitToast("Could not update follow status", isError = true) }
        }
    }

    fun updateProfile(context: Context, displayName: String, bio: String, avatarUri: Uri?, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val stored = if (avatarUri != null) repository.copyUriToInternalMedia(context, avatarUri, "avatar").getOrNull() else null
            repository.updateProfile(displayName, bio, stored)
                .onSuccess {
                    emitToast("Profile updated!")
                    onDone()
                }
                .onFailure {
                    emitToast(it.localizedMessage ?: "Profile update failed", isError = true)
                }
        }
    }

    fun createSupportTicket(subject: String, message: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            val name = userAccount.value?.displayName ?: auth.currentUser?.displayName ?: "Member"
            repository.createSupportTicket(name, subject, message)
                .onSuccess {
                    emitToast("Support ticket created")
                    onDone()
                }
                .onFailure {
                    emitToast(it.localizedMessage ?: "Could not create ticket", isError = true)
                }
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch { repository.markNotificationRead(notifId) }
    }

    fun submitPtcCampaign(title: String, advertiser: String, description: String, url: String, reward: Double, duration: Long, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.submitPtcCampaign(title, advertiser, description, url, reward, duration)
                .onSuccess {
                    emitToast("PTC campaign submitted!")
                    onDone()
                }
                .onFailure { emitToast(it.localizedMessage ?: "Campaign error", isError = true) }
        }
    }

    // --- ADMIN ACTIONS ---
    fun adminUpdateChannel(channel: EarningChannel) {
        viewModelScope.launch {
            repository.adminUpdateChannel(channel)
                .onSuccess { emitToast("Updated ${channel.title}") }
                .onFailure { emitToast("Admin update failed", isError = true) }
        }
    }

    fun adminReviewSubmission(submission: TaskSubmission, approve: Boolean, note: String = "") {
        viewModelScope.launch {
            repository.adminReviewSubmission(submission, approve, note)
                .onSuccess { emitToast(if (approve) "Submission approved & credited" else "Submission rejected") }
                .onFailure { emitToast("Review action failed", isError = true) }
        }
    }

    fun adminCreateAnnouncement(title: String, message: String, badge: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.adminCreateAnnouncement(title, message, badge)
                .onSuccess {
                    emitToast("Announcement published!")
                    onDone()
                }
                .onFailure { emitToast("Publish failed", isError = true) }
        }
    }

    fun adminCreateMicroJob(title: String, instructions: String, reward: Double, category: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.adminCreateMicroJob(title, instructions, reward, category)
                .onSuccess {
                    emitToast("Micro job added!")
                    onDone()
                }
                .onFailure { emitToast("Create job failed", isError = true) }
        }
    }

    fun adminReplyTicket(ticketId: String, reply: String, close: Boolean) {
        viewModelScope.launch {
            repository.adminReplyTicket(ticketId, reply, close)
                .onSuccess { emitToast("Reply sent") }
                .onFailure { emitToast("Reply failed", isError = true) }
        }
    }
}
