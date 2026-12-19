package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdsClick
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.EarningChannel
import com.example.data.MicroJob
import com.example.data.PlatformDefaults
import com.example.data.PtcAd
import com.example.data.ShortLinkTask
import com.example.data.SocialMediaTask
import com.example.data.SurveyTask
import com.example.ui.MiniSocialViewModel
import com.example.ui.components.EmptyStateView
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusBadge
import com.example.ui.components.formatUsd
import com.example.ui.theme.AmberContainer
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
import com.example.ui.theme.TealAccent
import com.example.ui.theme.TealContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VioletAccent
import com.example.ui.theme.VioletContainer
import kotlinx.coroutines.delay

@Composable
fun EarnScreen(
    viewModel: MiniSocialViewModel,
    initialChannelId: String? = null,
    onClearInitialChannel: () -> Unit = {}
) {
    val channels by viewModel.channels.collectAsStateWithLifecycle()
    val account by viewModel.userAccount.collectAsStateWithLifecycle()
    var activeModuleId by remember { mutableStateOf<String?>(initialChannelId) }
    var selectedCategory by remember { mutableStateOf("ALL") }

    LaunchedEffect(initialChannelId) {
        if (initialChannelId != null) {
            activeModuleId = initialChannelId
            onClearInitialChannel()
        }
    }

    if (activeModuleId != null) {
        BackHandler { activeModuleId = null }
        when (activeModuleId) {
            "micro_jobs" -> MicroJobsSubScreen(viewModel) { activeModuleId = null }
            "ptc_ads" -> PtcAdsSubScreen(viewModel) { activeModuleId = null }
            "short_links" -> ShortLinksSubScreen(viewModel) { activeModuleId = null }
            "surveys" -> SurveysSubScreen(viewModel) { activeModuleId = null }
            "daily_checkin" -> DailyCheckInSubScreen(viewModel) { activeModuleId = null }
            "social_tasks" -> SocialTasksSubScreen(viewModel) { activeModuleId = null }
            else -> {
                val channel = channels.firstOrNull { it.id == activeModuleId }
                if (channel != null) {
                    GenericChannelSubScreen(viewModel, channel) { activeModuleId = null }
                } else {
                    activeModuleId = null
                }
            }
        }
        return
    }

    val categories = listOf("ALL", "TASKS", "ADS", "LINKS", "SURVEYS", "SOCIAL", "BONUS")
    val filtered = channels.filter { selectedCategory == "ALL" || it.category == selectedCategory }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Multi-Income Hub", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(
                        "${channels.count { it.enabled }} of ${channels.size} dynamic earning channels active • Live cloud config",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, style = MaterialTheme.typography.labelMedium) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonPrimary,
                                selectedLabelColor = Color.White,
                                containerColor = CardSurface,
                                labelColor = TextSecondary
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedCategory == cat,
                                borderColor = SurfaceStroke,
                                selectedBorderColor = CrimsonPrimary
                            )
                        )
                    }
                }
            }

            items(filtered, key = { it.id }) { channel ->
                val userLevel = account?.accountLevel ?: 1L
                val locked = userLevel < channel.minLevel
                EarningChannelCard(
                    channel = channel,
                    locked = locked,
                    onClick = {
                        if (!channel.enabled) {
                            viewModel.emitToast("${channel.title} is currently paused by admin.", isError = true)
                        } else if (locked) {
                            viewModel.emitToast("Reach Level ${channel.minLevel} to unlock ${channel.title}.", isError = true)
                        } else {
                            activeModuleId = channel.id
                        }
                    }
                )
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun SubScreenHeader(title: String, subtitle: String, onBack: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_button")) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = TextPrimary)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
        trailing?.invoke()
    }
}

@Composable
private fun EarningChannelCard(channel: EarningChannel, locked: Boolean, onClick: () -> Unit) {
    val (icon, tint, bg) = channelVisuals(channel.category)
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("channel_${channel.id}"),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, if (channel.enabled && !locked) SurfaceStroke else SurfaceStroke.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (channel.enabled) bg else CardElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (locked) Icons.Rounded.Lock else icon,
                    contentDescription = channel.title,
                    tint = if (channel.enabled && !locked) tint else TextMuted,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = channel.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (channel.enabled) TextPrimary else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!channel.enabled) {
                        StatusBadge("DISABLED")
                    } else if (locked) {
                        StatusBadge("LV.${channel.minLevel}+")
                    }
                }
                Text(
                    text = channel.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Limit ${channel.dailyLimit}/day",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Text(
                        text = if (channel.requiresApproval) "• Manual review" else "• Instant verify",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (channel.requiresApproval) AmberPending else EmeraldSuccess
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = formatUsd(channel.rewardAmount),
                    style = MaterialTheme.typography.titleMedium,
                    color = EmeraldSuccess,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

private fun channelVisuals(category: String): Triple<ImageVector, Color, Color> = when (category) {
    "TASKS" -> Triple(Icons.Rounded.WorkOutline, CrimsonPrimary, CrimsonContainer)
    "ADS" -> Triple(Icons.Rounded.AdsClick, SkyInfo, SkyContainer)
    "LINKS" -> Triple(Icons.Rounded.Link, TealAccent, TealContainer)
    "SURVEYS" -> Triple(Icons.Rounded.Poll, VioletAccent, VioletContainer)
    "SOCIAL" -> Triple(Icons.Rounded.Share, EmeraldSuccess, EmeraldContainer)
    else -> Triple(Icons.Rounded.MonetizationOn, AmberPending, AmberContainer)
}

// --- MICRO JOBS ---
@Composable
private fun MicroJobsSubScreen(viewModel: MiniSocialViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val jobs by viewModel.microJobs.collectAsStateWithLifecycle()
    val submissions by viewModel.submissions.collectAsStateWithLifecycle()
    var selectedJob by remember { mutableStateOf<MicroJob?>(null) }
    var proofText by remember { mutableStateOf("") }
    var proofUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) proofUri = uri
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader("Micro Jobs", "Upload screenshot proof for admin approval", onBack) }
        items(jobs.filter { it.enabled }, key = { it.id }) { job ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(job.category)
                        Text(formatUsd(job.rewardAmount), style = MaterialTheme.typography.titleMedium, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    }
                    Text(job.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(job.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text("Slots left: ${job.remainingSlots} • Daily limit: ${job.dailyLimit}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Button(
                        onClick = {
                            selectedJob = job
                            proofText = ""
                            proofUri = null
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) {
                        Text("Submit Proof", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        val myJobSubs = submissions.filter { it.category == "MICRO_JOB" }
        if (myJobSubs.isNotEmpty()) {
            item { SectionHeader("Submission History") }
            items(myJobSubs.take(10), key = { it.id }) { sub ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = CardSurface,
                    border = BorderStroke(1.dp, SurfaceStroke)
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sub.targetTitle, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(formatUsd(sub.rewardAmount), style = MaterialTheme.typography.bodySmall, color = EmeraldSuccess)
                        }
                        StatusBadge(sub.status)
                    }
                }
            }
        }
    }

    selectedJob?.let { job ->
        AlertDialog(
            onDismissRequest = { selectedJob = null },
            containerColor = CardSurface,
            title = { Text(job.title, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(job.instructions, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    OutlinedTextField(
                        value = proofText,
                        onValueChange = { proofText = it },
                        label = { Text("Proof Notes / Username") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedFieldColors()
                    )
                    OutlinedButton(
                        onClick = {
                            imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (proofUri != null) "Screenshot Attached" else "Attach Screenshot Proof")
                    }
                    if (proofUri != null) {
                        AsyncImage(
                            model = proofUri,
                            contentDescription = "Selected proof screenshot",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(12.dp))
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitTaskProofWithUri(
                            context = context,
                            category = "MICRO_JOB",
                            targetId = job.id,
                            targetTitle = job.title,
                            proofText = proofText.ifBlank { "Screenshot uploaded" },
                            proofUri = proofUri,
                            rewardAmount = job.rewardAmount
                        ) { selectedJob = null }
                    },
                    enabled = proofText.isNotBlank() || proofUri != null,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) { Text("Submit") }
            },
            dismissButton = {
                TextButton(onClick = { selectedJob = null }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}

// --- PTC ADS ---
@Composable
private fun PtcAdsSubScreen(viewModel: MiniSocialViewModel, onBack: () -> Unit) {
    val ads by viewModel.ptcAds.collectAsStateWithLifecycle()
    var activeAd by remember { mutableStateOf<PtcAd?>(null) }
    var remainingSec by remember { mutableIntStateOf(0) }
    var showCreateCampaign by remember { mutableStateOf(false) }

    LaunchedEffect(activeAd) {
        val ad = activeAd ?: return@LaunchedEffect
        remainingSec = ad.durationSeconds.toInt().coerceAtLeast(3)
        while (remainingSec > 0) {
            delay(1000L)
            remainingSec -= 1
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SubScreenHeader(
                title = "PTC Advertisements",
                subtitle = "Verified countdown viewer & advertiser hub",
                onBack = onBack,
                trailing = {
                    IconButton(onClick = { showCreateCampaign = true }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Create PTC Campaign", tint = CrimsonPrimary)
                    }
                }
            )
        }
        items(ads.filter { it.status == "ACTIVE" }, key = { it.id }) { ad ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(ad.advertiserName, style = MaterialTheme.typography.labelMedium, color = SkyInfo)
                        Text(formatUsd(ad.rewardAmount), style = MaterialTheme.typography.titleMedium, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    }
                    Text(ad.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(ad.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("${ad.durationSeconds}s timer", style = MaterialTheme.typography.labelSmall, color = AmberPending)
                        Text("${ad.impressions} views • ${ad.clicks} clicks", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    Button(
                        onClick = { activeAd = ad },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("View Ad (${ad.durationSeconds}s)")
                    }
                }
            }
        }
    }

    activeAd?.let { ad ->
        val total = ad.durationSeconds.toInt().coerceAtLeast(3)
        val progress = ((total - remainingSec).toFloat() / total.toFloat()).coerceIn(0f, 1f)
        AlertDialog(
            onDismissRequest = { if (remainingSec == 0) activeAd = null },
            containerColor = CardSurface,
            title = { Text(ad.title, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("SPONSORED • ${ad.advertiserName}", style = MaterialTheme.typography.labelSmall, color = SkyInfo)
                            Text(ad.description, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text(ad.targetUrl, style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily), color = TextMuted)
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = if (remainingSec == 0) EmeraldSuccess else CrimsonPrimary,
                        trackColor = CardElevated
                    )
                    Text(
                        if (remainingSec > 0) "Stay on ad to verify view: ${remainingSec}s remaining" else "Timer verified! Claim your reward.",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (remainingSec == 0) EmeraldSuccess else TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.completeInstantTask("PTC", ad.id, "PTC View: ${ad.title}", ad.rewardAmount, "ptc_ads")
                        activeAd = null
                    },
                    enabled = remainingSec == 0,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBg)
                ) { Text("Verify & Claim ${formatUsd(ad.rewardAmount)}") }
            },
            dismissButton = {
                TextButton(onClick = { activeAd = null }) { Text("Close", color = TextSecondary) }
            }
        )
    }

    if (showCreateCampaign) {
        var title by remember { mutableStateOf("") }
        var advertiser by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("https://") }
        AlertDialog(
            onDismissRequest = { showCreateCampaign = false },
            containerColor = CardSurface,
            title = { Text("New PTC Campaign", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Campaign Title") }, colors = outlinedFieldColors())
                    OutlinedTextField(advertiser, { advertiser = it }, label = { Text("Brand / Advertiser") }, colors = outlinedFieldColors())
                    OutlinedTextField(desc, { desc = it }, label = { Text("Ad Copy") }, colors = outlinedFieldColors())
                    OutlinedTextField(url, { url = it }, label = { Text("Destination URL") }, colors = outlinedFieldColors())
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitPtcCampaign(title, advertiser, desc, url, 0.05, 10L) { showCreateCampaign = false }
                    },
                    enabled = title.isNotBlank() && advertiser.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showCreateCampaign = false }) { Text("Cancel", color = TextSecondary) } }
        )
    }
}

// --- SHORT LINKS ---
@Composable
private fun ShortLinksSubScreen(viewModel: MiniSocialViewModel, onBack: () -> Unit) {
    val links by viewModel.shortLinks.collectAsStateWithLifecycle()
    var activeLink by remember { mutableStateOf<ShortLinkTask?>(null) }
    var step by remember { mutableIntStateOf(1) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader("Short Links", "Multi-step anti-bot verified link rewards", onBack) }
        items(links.filter { it.enabled }, key = { it.id }) { link ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(link.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text("${link.publisher} • ${link.steps} verification steps • ${link.dailyLimit}/day", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Button(
                        onClick = { activeLink = link; step = 1 },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) { Text(formatUsd(link.rewardAmount)) }
                }
            }
        }
    }

    activeLink?.let { link ->
        AlertDialog(
            onDismissRequest = { activeLink = null },
            containerColor = CardSurface,
            title = { Text("Verify Short Link", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(link.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("Step $step of ${link.steps}: Confirm human verification token to prevent duplicate claims.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    LinearProgressIndicator(
                        progress = { step.toFloat() / link.steps.coerceAtLeast(1L).toFloat() },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                        color = TealAccent,
                        trackColor = CardElevated
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (step < link.steps) {
                            step += 1
                        } else {
                            viewModel.completeInstantTask("SHORT_LINK", link.id, "Short Link: ${link.title}", link.rewardAmount, "short_links")
                            activeLink = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) { Text(if (step < link.steps) "Next Step" else "Claim ${formatUsd(link.rewardAmount)}") }
            },
            dismissButton = { TextButton(onClick = { activeLink = null }) { Text("Cancel", color = TextSecondary) } }
        )
    }
}

// --- SURVEYS ---
@Composable
private fun SurveysSubScreen(viewModel: MiniSocialViewModel, onBack: () -> Unit) {
    val surveys by viewModel.surveys.collectAsStateWithLifecycle()
    var activeSurvey by remember { mutableStateOf<SurveyTask?>(null) }
    var answerText by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader("Surveys", "Share opinions & earn top-tier payouts", onBack) }
        items(surveys.filter { it.enabled }, key = { it.id }) { survey ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(survey.topic)
                        Text(formatUsd(survey.rewardAmount), style = MaterialTheme.typography.titleMedium, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    }
                    Text(survey.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("${survey.estimatedMinutes} min • ${survey.questions.size} questions • Lv.${survey.minLevel}+", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Button(
                        onClick = { activeSurvey = survey; answerText = "" },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) { Text("Start Survey") }
                }
            }
        }
    }

    activeSurvey?.let { survey ->
        AlertDialog(
            onDismissRequest = { activeSurvey = null },
            containerColor = CardSurface,
            title = { Text(survey.title, color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    survey.questions.forEachIndexed { i, q ->
                        Text("${i + 1}. $q", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    OutlinedTextField(
                        value = answerText,
                        onValueChange = { answerText = it },
                        label = { Text("Your concise answers") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth(),
                        colors = outlinedFieldColors()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.completeInstantTask("SURVEY", survey.id, "Survey: ${survey.title}", survey.rewardAmount, "surveys")
                        activeSurvey = null
                    },
                    enabled = answerText.trim().length >= 5,
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSuccess, contentColor = ObsidianBg)
                ) { Text("Submit & Earn") }
            },
            dismissButton = { TextButton(onClick = { activeSurvey = null }) { Text("Cancel", color = TextSecondary) } }
        )
    }
}

// --- DAILY CHECK-IN ---
@Composable
private fun DailyCheckInSubScreen(viewModel: MiniSocialViewModel, onBack: () -> Unit) {
    val account by viewModel.userAccount.collectAsStateWithLifecycle()
    val checkIns by viewModel.checkIns.collectAsStateWithLifecycle()
    val today = viewModel.todayKey()
    val claimedToday = checkIns.any { it.dateKey == today } || account?.lastCheckInDate == today
    val streak = account?.checkInStreak ?: 0L

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { SubScreenHeader("Daily Check-In", "Consecutive streak reward calendar", onBack) }
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, CrimsonPrimary.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(40.dp))
                    Text("$streak Day Streak", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text("Server-side date key lock prevents duplicate claims on $today.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Button(
                        onClick = { viewModel.claimDailyCheckIn() },
                        enabled = !claimedToday,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary, disabledContainerColor = EmeraldContainer, disabledContentColor = EmeraldSuccess)
                    ) {
                        Text(if (claimedToday) "Already Claimed Today" else "Claim Today's Bonus")
                    }
                }
            }
        }
        items(PlatformDefaults.checkInSchedule.mapIndexed { i, amt -> (i + 1) to amt }) { (day, amt) ->
            val completed = day <= (streak % 7L).toInt()
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = if (completed) EmeraldContainer else CardSurface,
                border = BorderStroke(1.dp, if (completed) EmeraldSuccess.copy(alpha = 0.5f) else SurfaceStroke)
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(if (completed) Icons.Rounded.CheckCircle else Icons.Rounded.CalendarMonth, contentDescription = null, tint = if (completed) EmeraldSuccess else TextMuted)
                        Text("Day $day Reward", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    Text(formatUsd(amt), style = MaterialTheme.typography.titleMedium, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// --- SOCIAL MEDIA TASKS ---
@Composable
private fun SocialTasksSubScreen(viewModel: MiniSocialViewModel, onBack: () -> Unit) {
    val context = LocalContext.current
    val tasks by viewModel.socialTasks.collectAsStateWithLifecycle()
    var selectedTask by remember { mutableStateOf<SocialMediaTask?>(null) }
    var proofText by remember { mutableStateOf("") }
    var proofUri by remember { mutableStateOf<Uri?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) proofUri = uri
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(ObsidianBg),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item { SubScreenHeader("Social Media Tasks", "Evidence-verified Facebook, YouTube, Instagram & TikTok tasks", onBack) }
        items(tasks.filter { it.enabled }, key = { it.id }) { task ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SurfaceStroke)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatusBadge(task.platform)
                        Text(formatUsd(task.rewardAmount), style = MaterialTheme.typography.titleMedium, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                    }
                    Text(task.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text(task.instructions, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Button(
                        onClick = { selectedTask = task; proofText = ""; proofUri = null },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                    ) { Text("Upload Evidence Proof") }
                }
            }
        }
    }

    selectedTask?.let { task ->
        AlertDialog(
            onDismissRequest = { selectedTask = null },
            containerColor = CardSurface,
            title = { Text("${task.platform} Task Proof", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(task.instructions, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    OutlinedTextField(proofText, { proofText = it }, label = { Text("Profile handle / link proof") }, colors = outlinedFieldColors())
                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (proofUri != null) "Screenshot Selected" else "Pick Screenshot")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.submitTaskProofWithUri(context, "SOCIAL_TASK", task.id, "${task.platform}: ${task.title}", proofText.ifBlank { "Screenshot attached" }, proofUri, task.rewardAmount) { selectedTask = null }
                    },
                    enabled = proofText.isNotBlank() || proofUri != null,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { selectedTask = null }) { Text("Cancel", color = TextSecondary) } }
        )
    }
}

@Composable
private fun GenericChannelSubScreen(viewModel: MiniSocialViewModel, channel: EarningChannel, onBack: () -> Unit) {
    val context = LocalContext.current
    var note by remember { mutableStateOf("") }
    var proofUri by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) proofUri = uri
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SubScreenHeader(channel.title, "Reward ${formatUsd(channel.rewardAmount)} • Limit ${channel.dailyLimit}/day", onBack)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = CardSurface,
            border = BorderStroke(1.dp, SurfaceStroke)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusBadge(channel.category)
                Text(channel.description, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Min Level: ${channel.minLevel}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Text(if (channel.requiresApproval) "• Admin verification required" else "• Instant claim eligible", style = MaterialTheme.typography.bodySmall, color = AmberPending)
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (channel.requiresApproval) "Evidence notes / reference" else "Confirmation message") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = outlinedFieldColors()
                )
                if (channel.requiresApproval) {
                    OutlinedButton(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (proofUri != null) "Evidence Attached" else "Attach Proof Screenshot")
                    }
                }
                Button(
                    onClick = {
                        if (channel.requiresApproval) {
                            viewModel.submitTaskProofWithUri(context, channel.category, channel.id, channel.title, note.ifBlank { "Task completed" }, proofUri, channel.rewardAmount) { onBack() }
                        } else {
                            viewModel.completeInstantTask(channel.category, channel.id, channel.title, channel.rewardAmount, channel.id)
                            onBack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    Text(if (channel.requiresApproval) "Submit for Review" else "Verify & Claim ${formatUsd(channel.rewardAmount)}")
                }
            }
        }
    }
}

@Composable
fun outlinedFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CrimsonPrimary,
    unfocusedBorderColor = SurfaceStroke,
    focusedLabelColor = CrimsonPrimary,
    unfocusedLabelColor = TextSecondary,
    focusedTextColor = TextPrimary,
    unfocusedTextColor = TextPrimary,
    cursorColor = CrimsonPrimary,
    focusedContainerColor = CardElevated,
    unfocusedContainerColor = CardElevated
)
