package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AdsClick
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SouthWest
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Announcement
import com.example.data.PlatformDefaults
import com.example.data.WalletTransaction
import com.example.ui.MiniSocialViewModel
import com.example.ui.components.AvatarCircle
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MiniStatTile
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.formatUsd
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonDark
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.VioletContainer

@Composable
fun HomeScreen(
    viewModel: MiniSocialViewModel,
    onNavigateEarn: (String?) -> Unit,
    onNavigateWallet: (String?) -> Unit,
    onNavigateSocial: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenReferrals: () -> Unit
) {
    val context = LocalContext.current
    val account by viewModel.userAccount.collectAsStateWithLifecycle()
    val wallet by viewModel.wallet.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val announcements by viewModel.announcements.collectAsStateWithLifecycle()
    val referrals by viewModel.referrals.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val checkIns by viewModel.checkIns.collectAsStateWithLifecycle()

    val unreadCount = notifications.count { !it.read }
    val todayKey = viewModel.todayKey()
    val checkedInToday = checkIns.any { it.dateKey == todayKey } || account?.lastCheckInDate == todayKey
    val streak = account?.checkInStreak ?: 0L
    val totalBalance = wallet.availableBalance + wallet.pendingBalance

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Greeting Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        AvatarCircle(
                            name = account?.displayName ?: "Member",
                            photoUrl = account?.photoUrl,
                            size = 46.dp,
                            ringColor = CrimsonPrimary
                        )
                        Column {
                            Text(
                                text = "Welcome back,",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = account?.displayName?.ifBlank { "Creator" } ?: "Creator",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CrimsonContainer
                                ) {
                                    Text(
                                        text = "LV.${account?.accountLevel ?: 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CrimsonPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (viewModel.isAdmin) {
                            IconButton(
                                onClick = onOpenAdmin,
                                modifier = Modifier.testTag("home_admin_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = "Open Admin Panel",
                                    tint = CrimsonPrimary
                                )
                            }
                        }
                        Box {
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("home_notifications_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = "Notifications",
                                    tint = TextPrimary
                                )
                            }
                            if (unreadCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .align(Alignment.TopEnd)
                                        .padding(top = 0.dp, end = 0.dp)
                                        .clip(CircleShape)
                                        .background(CrimsonPrimary)
                                )
                            }
                        }
                    }
                }
            }

            // Total Balance Hero Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_balance_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.35f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0xFF28131A),
                                        CardSurface,
                                        Color(0xFF171920)
                                    )
                                )
                            )
                            .padding(20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    Text(
                                        text = "TOTAL BALANCE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = formatUsd(totalBalance),
                                        style = MaterialTheme.typography.displayLarge,
                                        color = TextPrimary
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = EmeraldContainer
                                ) {
                                    Text(
                                        text = "+${formatUsd(wallet.todayEarnings)} today",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldSuccess,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                MiniStatTile("Available", formatUsd(wallet.availableBalance), EmeraldSuccess, Modifier.weight(1f))
                                MiniStatTile("Pending", formatUsd(wallet.pendingBalance), AmberPending, Modifier.weight(1f))
                                MiniStatTile("Lifetime", formatUsd(wallet.totalEarnings), TextPrimary, Modifier.weight(1f))
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { onNavigateWallet("deposit") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_deposit_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CrimsonPrimary,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Icon(Icons.Rounded.SouthWest, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Deposit", style = MaterialTheme.typography.labelLarge)
                                }
                                Surface(
                                    onClick = { onNavigateWallet("withdraw") },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("home_withdraw_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = CardElevated,
                                    border = BorderStroke(1.dp, SurfaceStroke)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(Icons.Rounded.NorthEast, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Withdraw", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Daily Check-In Bonus Card
            item {
                val nextDay = ((streak % 7L) + 1L).toInt()
                val nextReward = PlatformDefaults.checkInSchedule[(nextDay - 1).coerceIn(0, 6)]
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SurfaceStroke)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(CrimsonContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CalendarMonth,
                                        contentDescription = null,
                                        tint = CrimsonPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Daily Check-In Streak",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "$streak day streak • Next bonus ${formatUsd(nextReward)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Button(
                                onClick = { viewModel.claimDailyCheckIn() },
                                enabled = !checkedInToday,
                                modifier = Modifier.testTag("home_checkin_claim_button"),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonPrimary,
                                    disabledContainerColor = EmeraldContainer,
                                    disabledContentColor = EmeraldSuccess
                                )
                            ) {
                                if (checkedInToday) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Claimed", style = MaterialTheme.typography.labelMedium)
                                } else {
                                    Text("Claim", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PlatformDefaults.checkInSchedule.forEachIndexed { index, amt ->
                                val dayNum = index + 1
                                val filled = dayNum <= (streak % 7L).toInt() || (checkedInToday && streak > 0 && (streak % 7L).toInt() == 0)
                                val isCurrent = !checkedInToday && dayNum == nextDay
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            when {
                                                filled -> EmeraldContainer
                                                isCurrent -> CrimsonContainer
                                                else -> CardElevated
                                            }
                                        )
                                        .border(
                                            1.dp,
                                            when {
                                                filled -> EmeraldSuccess.copy(alpha = 0.45f)
                                                isCurrent -> CrimsonPrimary.copy(alpha = 0.7f)
                                                else -> SurfaceStroke
                                            },
                                            RoundedCornerShape(10.dp)
                                        )
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "D$dayNum",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (filled) EmeraldSuccess else if (isCurrent) CrimsonPrimary else TextMuted
                                    )
                                    Text(
                                        text = "$${"%.2f".format(amt)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Earning Shortcuts
            item {
                SectionHeader(
                    title = "Quick Earn",
                    actionLabel = "All 15 channels",
                    onAction = { onNavigateEarn(null) }
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ShortcutTile("Micro Jobs", "Proof tasks", Icons.Rounded.WorkOutline, CrimsonPrimary, CrimsonContainer, Modifier.weight(1f)) { onNavigateEarn("micro_jobs") }
                        ShortcutTile("PTC Ads", "Watch & earn", Icons.Rounded.AdsClick, SkyInfo, SkyContainer, Modifier.weight(1f)) { onNavigateEarn("ptc_ads") }
                        ShortcutTile("Short Links", "Quick verify", Icons.Rounded.Link, TealAccent, TealContainer, Modifier.weight(1f)) { onNavigateEarn("short_links") }
                        ShortcutTile("Surveys", "Top rewards", Icons.Rounded.Poll, VioletAccent, VioletContainer, Modifier.weight(1f)) { onNavigateEarn("surveys") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        ShortcutTile("Social", "Feed & stories", Icons.Rounded.Groups, EmeraldSuccess, EmeraldContainer, Modifier.weight(1f)) { onNavigateSocial() }
                        ShortcutTile("Social Tasks", "YT / FB / IG", Icons.Rounded.Share, CrimsonPrimary, CrimsonContainer, Modifier.weight(1f)) { onNavigateEarn("social_tasks") }
                        ShortcutTile("Check-In", "Daily bonus", Icons.Rounded.CalendarMonth, AmberPending, Color(0xFF2D210E), Modifier.weight(1f)) { onNavigateEarn("daily_checkin") }
                        ShortcutTile("Referrals", "Earn 10%", Icons.Rounded.AccountBalanceWallet, SkyInfo, SkyContainer, Modifier.weight(1f)) { onOpenReferrals() }
                    }
                }
            }

            // Referral Banner
            item {
                val refCode = account?.referralCode?.ifBlank { "MS..." } ?: "MS..."
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SurfaceStroke),
                    onClick = onOpenReferrals
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Invite & Earn Commission",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${referrals.size} invited • Code: $refCode",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = CrimsonPrimary
                            )
                        }
                        Surface(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("MiniSocial Referral", refCode))
                                viewModel.emitToast("Copied referral code: $refCode")
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = CrimsonContainer,
                            modifier = Modifier.height(48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy referral code", tint = CrimsonPrimary, modifier = Modifier.size(16.dp))
                                Text("Copy", style = MaterialTheme.typography.labelMedium, color = CrimsonPrimary)
                            }
                        }
                    }
                }
            }

            // Announcements
            if (announcements.isNotEmpty()) {
                item {
                    SectionHeader(title = "Announcements")
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(announcements, key = { it.id }) { ann ->
                            AnnouncementCard(ann)
                        }
                    }
                }
            }

            // Recent Transactions
            item {
                SectionHeader(
                    title = "Recent Activity",
                    actionLabel = "View Wallet",
                    onAction = { onNavigateWallet(null) }
                )
            }
            if (transactions.isEmpty()) {
                item {
                    EmptyStateView(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        title = "No transactions yet",
                        subtitle = "Claim your Daily Check-In or finish a PTC ad to record your first immutable ledger entry."
                    )
                }
            } else {
                items(transactions.take(6), key = { it.id }) { tx ->
                    TransactionRow(tx)
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun ShortcutTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SurfaceStroke)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = tint, modifier = Modifier.size(20.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AnnouncementCard(announcement: Announcement) {
    Surface(
        modifier = Modifier.width(270.dp),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SurfaceStroke)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(18.dp))
                StatusBadge(announcement.badge)
            }
            Text(
                text = announcement.title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = announcement.message,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TransactionRow(tx: WalletTransaction) {
    val isCredit = tx.direction.equals("CREDIT", ignoreCase = true)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SurfaceStroke)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isCredit) EmeraldContainer else CrimsonContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isCredit) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast,
                    contentDescription = null,
                    tint = if (isCredit) EmeraldSuccess else CrimsonPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = formatRelativeTime(tx.createdAt),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    StatusBadge(tx.status)
                }
            }
            Text(
                text = "${if (isCredit) "+" else "-"}${formatUsd(tx.amount)}",
                style = MaterialTheme.typography.titleMedium,
                color = if (isCredit) EmeraldSuccess else CrimsonPrimary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
