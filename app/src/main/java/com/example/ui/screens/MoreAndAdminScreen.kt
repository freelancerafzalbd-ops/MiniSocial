package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.EarningChannel
import com.example.ui.MiniSocialViewModel
import com.example.ui.components.AvatarCircle
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MiniStatTile
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatRelativeTime
import com.example.ui.components.formatUsd
import com.example.ui.theme.AmberPending
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun MoreScreen(
    viewModel: MiniSocialViewModel,
    initialSubRoute: String? = null,
    onClearSubRoute: () -> Unit = {},
    onSignOut: () -> Unit
) {
    val account by viewModel.userAccount.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    var activeSub by remember { mutableStateOf<String?>(initialSubRoute) }
    var showEditProfile by remember { mutableStateOf(false) }

    LaunchedEffect(initialSubRoute) {
        if (initialSubRoute != null) {
            activeSub = initialSubRoute
            onClearSubRoute()
        }
    }

    if (activeSub != null) {
        BackHandler { activeSub = null }
        when (activeSub) {
            "referrals" -> ReferralsSubScreen(viewModel) { activeSub = null }
            "notifications" -> NotificationsSubScreen(viewModel) { activeSub = null }
            "support" -> SupportSubScreen(viewModel) { activeSub = null }
            "admin" -> AdminDashboardSubScreen(viewModel) { activeSub = null }
            else -> activeSub = null
        }
        return
    }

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
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("More & Account", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
            }

            // Profile Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SurfaceStroke)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AvatarCircle(account?.displayName ?: "Member", account?.photoUrl, size = 60.dp, ringColor = CrimsonPrimary)
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(account?.displayName?.ifBlank { "Creator" } ?: "Creator", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                            Text(account?.email ?: "", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusBadge(if (viewModel.isAdmin) "ADMIN" else "LV.${account?.accountLevel ?: 1}")
                                StatusBadge("${account?.followersCount ?: 0} followers")
                            }
                        }
                        IconButton(onClick = { showEditProfile = true }, modifier = Modifier.testTag("edit_profile_button")) {
                            Icon(Icons.Rounded.Edit, contentDescription = "Edit profile", tint = CrimsonPrimary)
                        }
                    }
                }
            }

            if (viewModel.isAdmin) {
                item {
                    MoreMenuRow(
                        icon = Icons.Rounded.AdminPanelSettings,
                        title = "Super Admin Panel",
                        subtitle = "Configure 15 channels, review proofs, announcements & audit logs",
                        tint = CrimsonPrimary,
                        bg = CrimsonContainer,
                        onClick = { activeSub = "admin" }
                    )
                }
            }

            item {
                MoreMenuRow(
                    icon = Icons.Rounded.Groups,
                    title = "Referral Program",
                    subtitle = "Share your unique code and track referral commissions",
                    tint = EmeraldSuccess,
                    bg = EmeraldContainer,
                    onClick = { activeSub = "referrals" }
                )
            }
            item {
                val unread = notifications.count { !it.read }
                MoreMenuRow(
                    icon = Icons.Rounded.Notifications,
                    title = "Notifications",
                    subtitle = if (unread > 0) "$unread unread alerts" else "All caught up",
                    tint = SkyInfo,
                    bg = SkyContainer,
                    onClick = { activeSub = "notifications" }
                )
            }
            item {
                MoreMenuRow(
                    icon = Icons.Rounded.SupportAgent,
                    title = "Support Tickets",
                    subtitle = "Contact platform team & track ticket replies",
                    tint = AmberPending,
                    bg = Color(0xFF2D210E),
                    onClick = { activeSub = "support" }
                )
            }
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SurfaceStroke)
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = EmeraldSuccess)
                        Column {
                            Text("Google OAuth & Zero-Trust Rules", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("Wallet balances & task claims are guarded by Cloud Firestore security rules.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("sign_out_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CrimsonPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out", color = CrimsonPrimary, style = MaterialTheme.typography.labelLarge)
                }
            }
            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }

    if (showEditProfile) {
        val context = LocalContext.current
        var name by remember { mutableStateOf(account?.displayName ?: "") }
        var bio by remember { mutableStateOf(account?.bio ?: "") }
        var avatarUri by remember { mutableStateOf<Uri?>(null) }
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) avatarUri = uri
        }
        AlertDialog(
            onDismissRequest = { showEditProfile = false },
            containerColor = CardSurface,
            title = { Text("Edit Profile", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    AvatarCircle(name.ifBlank { "M" }, avatarUri?.toString() ?: account?.photoUrl, size = 72.dp, ringColor = CrimsonPrimary)
                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.height(48.dp)
                    ) { Text("Change Photo") }
                    OutlinedTextField(name, { name = it }, label = { Text("Display Name") }, singleLine = true, colors = outlinedFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(bio, { bio = it }, label = { Text("Bio") }, maxLines = 3, colors = outlinedFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.updateProfile(context, name, bio, avatarUri) { showEditProfile = false }
                    },
                    enabled = name.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditProfile = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }
}

@Composable
private fun MoreMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SurfaceStroke)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(44.dp).background(bg, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
        }
    }
}

@Composable
private fun SubHeader(title: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary) }
        Text(title, style = MaterialTheme.typography.headlineSmall, color = TextPrimary, modifier = Modifier.weight(1f))
        trailing?.invoke()
    }
}

@Composable
private fun ReferralsSubScreen(viewModel: MiniSocialViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val account by viewModel.userAccount.collectAsStateWithLifecycle()
    val referrals by viewModel.referrals.collectAsStateWithLifecycle()
    val code = account?.referralCode ?: "MSMEMBER"
    val link = "https://minisocial.app/r/$code"

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubHeader("Referral Program", onBack) }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Your Unique Referral Code", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(code, style = MaterialTheme.typography.headlineLarge.copy(fontFamily = JetBrainsMonoFontFamily), color = CrimsonPrimary)
                    Text(link, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily), color = TextMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("MiniSocial Link", link))
                                viewModel.emitToast("Copied referral link!")
                            },
                            modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Copy Link")
                        }
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    putExtra(Intent.EXTRA_TEXT, "Join me on MiniSocial and earn daily rewards: $link")
                                    type = "text/plain"
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Share Referral Link"))
                            },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Share")
                        }
                    }
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                MiniStatTile("Total Invited", referrals.size.toString(), TextPrimary, Modifier.weight(1f))
                MiniStatTile("Earned", formatUsd(referrals.sumOf { it.commissionAmount }), EmeraldSuccess, Modifier.weight(1f))
            }
        }
        if (referrals.isEmpty()) {
            item { EmptyStateView(Icons.Rounded.Groups, "No referrals yet", "Share your link with friends to earn instant referral bonuses.") }
        } else {
            items(referrals, key = { it.id }) { ref ->
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = CardSurface, border = BorderStroke(1.dp, SurfaceStroke)) {
                    Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Member ${ref.referredUserId.take(8)}...", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("+${formatUsd(ref.commissionAmount)}", style = MaterialTheme.typography.titleSmall, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationsSubScreen(viewModel: MiniSocialViewModel, onBack: () -> Unit) {
    val items by viewModel.notifications.collectAsStateWithLifecycle()
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SubHeader("Notifications", onBack) }
        if (items.isEmpty()) {
            item { EmptyStateView(Icons.Rounded.Notifications, "No notifications", "Task approvals, bonuses, and system announcements appear here.") }
        } else {
            items(items, key = { it.id }) { n ->
                Surface(
                    onClick = { if (!n.read) viewModel.markNotificationRead(n.id) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(15.dp),
                    color = if (n.read) CardSurface else CardElevated,
                    border = BorderStroke(1.dp, if (n.read) SurfaceStroke else CrimsonPrimary.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(n.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Text(formatRelativeTime(n.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                        Text(n.body, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun SupportSubScreen(viewModel: MiniSocialViewModel, onBack: () -> Unit) {
    val tickets by viewModel.tickets.collectAsStateWithLifecycle()
    var showNew by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SubHeader("Support Tickets", onBack) {
                IconButton(onClick = { showNew = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = "New ticket", tint = CrimsonPrimary)
                }
            }
        }
        if (tickets.isEmpty()) {
            item { EmptyStateView(Icons.Rounded.SupportAgent, "Need help?", "Tap + to open a support ticket with the MiniSocial team.") }
        } else {
            items(tickets, key = { it.id }) { t ->
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = CardSurface, border = BorderStroke(1.dp, SurfaceStroke)) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(t.subject, style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                            StatusBadge(t.status)
                        }
                        Text(t.message, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        if (!t.adminReply.isNullOrBlank()) {
                            Surface(shape = RoundedCornerShape(10.dp), color = EmeraldContainer, modifier = Modifier.fillMaxWidth()) {
                                Text("Admin: ${t.adminReply}", style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNew) {
        var subject by remember { mutableStateOf("") }
        var message by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNew = false },
            containerColor = CardSurface,
            title = { Text("New Support Ticket", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(subject, { subject = it }, label = { Text("Subject") }, colors = outlinedFieldColors(), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(message, { message = it }, label = { Text("Describe your issue") }, minLines = 3, colors = outlinedFieldColors(), modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.createSupportTicket(subject, message) { showNew = false } },
                    enabled = subject.length >= 2 && message.length >= 5,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showNew = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }
}

// --- SUPER ADMIN DASHBOARD ---
@Composable
private fun AdminDashboardSubScreen(viewModel: MiniSocialViewModel, onBack: () -> Unit) {
    val channels by viewModel.channels.collectAsStateWithLifecycle()
    val submissions by viewModel.submissions.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val tickets by viewModel.tickets.collectAsStateWithLifecycle()

    var adminTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Channels", "Reviews", "Moderate", "Broadcast", "Logs")
    var editingChannel by remember { mutableStateOf<EarningChannel?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubHeader("Super Admin Panel", onBack) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                MiniStatTile("Channels", "${channels.count { it.enabled }}/${channels.size}", EmeraldSuccess, Modifier.weight(1f))
                MiniStatTile("Pending", "${submissions.count { it.status == "PENDING" }}", AmberPending, Modifier.weight(1f))
                MiniStatTile("Tickets", "${tickets.count { it.status == "OPEN" }}", SkyInfo, Modifier.weight(1f))
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(tabs.mapIndexed { i, label -> i to label }) { (idx, label) ->
                    Surface(
                        onClick = { adminTab = idx },
                        shape = RoundedCornerShape(50),
                        color = if (adminTab == idx) CrimsonPrimary else CardSurface,
                        border = BorderStroke(1.dp, if (adminTab == idx) CrimsonPrimary else SurfaceStroke),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(label, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        }
                    }
                }
            }
        }

        when (adminTab) {
            0 -> {
                items(channels, key = { it.id }) { ch ->
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = CardSurface, border = BorderStroke(1.dp, SurfaceStroke)) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ch.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("Reward ${formatUsd(ch.rewardAmount)} • Limit ${ch.dailyLimit}/day • Lv.${ch.minLevel}+", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            IconButton(onClick = { editingChannel = ch }) {
                                Icon(Icons.Rounded.Edit, contentDescription = "Edit channel", tint = SkyInfo)
                            }
                            Switch(
                                checked = ch.enabled,
                                onCheckedChange = { viewModel.adminUpdateChannel(ch.copy(enabled = it)) },
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = EmeraldSuccess)
                            )
                        }
                    }
                }
            }
            1 -> {
                if (submissions.isEmpty()) {
                    item { EmptyStateView(Icons.Rounded.Check, "Queue Clear", "No pending task proofs to review right now.") }
                } else {
                    items(submissions, key = { it.id }) { sub ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = CardSurface, border = BorderStroke(1.dp, SurfaceStroke)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(sub.targetTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary, modifier = Modifier.weight(1f))
                                    StatusBadge(sub.status)
                                }
                                Text("${sub.userName} • ${formatUsd(sub.rewardAmount)}", style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess)
                                if (!sub.proofText.isNullOrBlank()) Text("Proof: ${sub.proofText}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                if (sub.status == "PENDING") {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { viewModel.adminReviewSubmission(sub, true, "Verified by admin") },
                                            modifier = Modifier.weight(1f).height(48.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBg)
                                        ) { Text("Approve") }
                                        OutlinedButton(
                                            onClick = { viewModel.adminReviewSubmission(sub, false, "Proof incomplete") },
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) { Text("Reject", color = CrimsonPrimary) }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            2 -> {
                items(posts, key = { it.id }) { p ->
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp), color = CardSurface, border = BorderStroke(1.dp, SurfaceStroke)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.authorName, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text(p.text.take(90), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            IconButton(onClick = { viewModel.deletePost(p.id) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove post", tint = CrimsonPrimary)
                            }
                        }
                    }
                }
            }
            3 -> {
                item {
                    var title by remember { mutableStateOf("") }
                    var message by remember { mutableStateOf("") }
                    var badge by remember { mutableStateOf("UPDATE") }
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = CardSurface, border = BorderStroke(1.dp, SurfaceStroke)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Campaign, contentDescription = null, tint = CrimsonPrimary)
                                Text("Publish Announcement", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            }
                            OutlinedTextField(title, { title = it }, label = { Text("Headline") }, colors = outlinedFieldColors(), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(message, { message = it }, label = { Text("Message") }, minLines = 2, colors = outlinedFieldColors(), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(badge, { badge = it }, label = { Text("Badge (LIVE / BONUS)") }, colors = outlinedFieldColors(), modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    viewModel.adminCreateAnnouncement(title, message, badge) { title = ""; message = "" }
                                },
                                enabled = title.isNotBlank() && message.isNotBlank(),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                            ) { Text("Broadcast") }
                        }
                    }
                }
                item {
                    var jobTitle by remember { mutableStateOf("") }
                    var jobInstr by remember { mutableStateOf("") }
                    var jobReward by remember { mutableStateOf("0.40") }
                    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = CardSurface, border = BorderStroke(1.dp, SurfaceStroke)) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Create Micro Job", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            OutlinedTextField(jobTitle, { jobTitle = it }, label = { Text("Job Title") }, colors = outlinedFieldColors(), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(jobInstr, { jobInstr = it }, label = { Text("Instructions") }, minLines = 2, colors = outlinedFieldColors(), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(jobReward, { jobReward = it }, label = { Text("Reward (USD)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = outlinedFieldColors(), modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = {
                                    val r = jobReward.toDoubleOrNull() ?: 0.25
                                    viewModel.adminCreateMicroJob(jobTitle, jobInstr, r, "Custom") { jobTitle = ""; jobInstr = "" }
                                },
                                enabled = jobTitle.isNotBlank() && jobInstr.isNotBlank(),
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SkyInfo)
                            ) { Text("Add Micro Job") }
                        }
                    }
                }
            }
            4 -> {
                if (auditLogs.isEmpty()) {
                    item { EmptyStateView(Icons.Rounded.History, "No Audit Logs", "Admin changes and approvals are permanently logged here.") }
                } else {
                    items(auditLogs, key = { it.id }) { log ->
                        Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), color = CardSurface, border = BorderStroke(1.dp, SurfaceStroke)) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(log.action, style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily), color = CrimsonPrimary)
                                if (!log.detail.isNullOrBlank()) Text(log.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                Text(formatRelativeTime(log.createdAt), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }
    }

    editingChannel?.let { ch ->
        var reward by remember { mutableStateOf(ch.rewardAmount.toString()) }
        var limit by remember { mutableStateOf(ch.dailyLimit.toString()) }
        var minLv by remember { mutableStateOf(ch.minLevel.toString()) }
        AlertDialog(
            onDismissRequest = { editingChannel = null },
            containerColor = CardSurface,
            title = { Text("Configure ${ch.title}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(reward, { reward = it }, label = { Text("Reward (USD)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), colors = outlinedFieldColors())
                    OutlinedTextField(limit, { limit = it }, label = { Text("Daily Limit") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = outlinedFieldColors())
                    OutlinedTextField(minLv, { minLv = it }, label = { Text("Min Level") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), colors = outlinedFieldColors())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.adminUpdateChannel(
                            ch.copy(
                                rewardAmount = reward.toDoubleOrNull() ?: ch.rewardAmount,
                                dailyLimit = limit.toLongOrNull() ?: ch.dailyLimit,
                                minLevel = minLv.toLongOrNull() ?: ch.minLevel
                            )
                        )
                        editingChannel = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingChannel = null }) { Text("Cancel", color = TextSecondary) } }
        )
    }
}
