package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.ThumbUpOffAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.PostComment
import com.example.data.PublicProfile
import com.example.data.SocialPost
import com.example.data.Story
import com.example.ui.MiniSocialViewModel
import com.example.ui.components.AvatarCircle
import com.example.ui.components.EmptyStateView
import com.example.ui.components.MediaVideoPlayer
import com.example.ui.components.MiniSocialMediaImage
import com.example.ui.components.formatRelativeTime
import com.example.ui.theme.CardElevated
import com.example.ui.theme.CardSurface
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonLight
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SkyInfo
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialScreen(viewModel: MiniSocialViewModel) {
    val account by viewModel.userAccount.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val profiles by viewModel.publicProfiles.collectAsStateWithLifecycle()
    val following by viewModel.followingIds.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Feed, 1 = Discover
    var showCreatePost by remember { mutableStateOf(false) }
    var showCreateStory by remember { mutableStateOf(false) }
    var viewingStory by remember { mutableStateOf<Story?>(null) }
    var commentPost by remember { mutableStateOf<SocialPost?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    if (viewingStory != null) {
        BackHandler { viewingStory = null }
        StoryViewerOverlay(
            story = viewingStory!!,
            isOwner = viewingStory!!.authorId == viewModel.currentUserId || viewModel.isAdmin,
            onView = { viewModel.recordStoryView(viewingStory!!.id) },
            onReact = { viewModel.reactStory(viewingStory!!.id) },
            onDelete = {
                viewModel.deleteStory(viewingStory!!.id)
                viewingStory = null
            },
            onClose = { viewingStory = null }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
        ) {
            // Social Top Bar & Tabs
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianBg)
                    .padding(top = 12.dp, start = 16.dp, end = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Social", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Button(
                        onClick = { showCreatePost = true },
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        modifier = Modifier.height(48.dp).testTag("social_create_post_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Post", style = MaterialTheme.typography.labelLarge)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = ObsidianBg,
                    contentColor = CrimsonPrimary,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = CrimsonPrimary
                        )
                    },
                    divider = { HorizontalDivider(color = SurfaceStroke) }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("News Feed", color = if (selectedTab == 0) TextPrimary else TextSecondary) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Discover (${profiles.size})", color = if (selectedTab == 1) TextPrimary else TextSecondary) }
                    )
                }
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Stories Strip
                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item {
                                AddStoryCard(
                                    name = account?.displayName ?: "You",
                                    photoUrl = account?.photoUrl,
                                    onClick = { showCreateStory = true }
                                )
                            }
                            items(stories, key = { it.id }) { story ->
                                StoryThumbCard(story = story, onClick = { viewingStory = story })
                            }
                        }
                    }

                    // Composer Shortcut Card
                    item {
                        Surface(
                            onClick = { showCreatePost = true },
                            modifier = Modifier.fillMaxWidth().testTag("social_composer_card"),
                            shape = RoundedCornerShape(18.dp),
                            color = CardSurface,
                            border = BorderStroke(1.dp, SurfaceStroke)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AvatarCircle(account?.displayName ?: "You", account?.photoUrl, size = 40.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(50))
                                            .background(CardElevated)
                                            .padding(horizontal = 16.dp, vertical = 11.dp)
                                    ) {
                                        Text("Share a photo, video, or update...", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                                    }
                                }
                                HorizontalDivider(color = SurfaceStroke)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    ComposerQuickAction(Icons.Rounded.Image, "Photos", Color(0xFF22C55E)) { showCreatePost = true }
                                    ComposerQuickAction(Icons.Rounded.Videocam, "Video", CrimsonPrimary) { showCreatePost = true }
                                    ComposerQuickAction(Icons.Rounded.Add, "Story", SkyInfo) { showCreateStory = true }
                                }
                            }
                        }
                    }

                    // Feed Posts
                    if (posts.isEmpty()) {
                        item {
                            EmptyStateView(
                                icon = Icons.Rounded.Groups,
                                title = "Feed is quiet",
                                subtitle = "Publish the first text, multi-photo, or video post to kick off the community!"
                            )
                        }
                    } else {
                        items(posts, key = { it.id }) { post ->
                            PostCard(
                                post = post,
                                viewModel = viewModel,
                                canDelete = post.authorId == viewModel.currentUserId || viewModel.isAdmin,
                                onOpenComments = { commentPost = post }
                            )
                        }
                    }

                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }
            } else {
                // Discover Members
                val filteredMembers = profiles.filter {
                    searchQuery.isBlank() || it.displayName.contains(searchQuery, ignoreCase = true)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search creators & members...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            singleLine = true,
                            colors = outlinedFieldColors()
                        )
                    }
                    items(filteredMembers, key = { it.id }) { member ->
                        val isMe = member.userId == viewModel.currentUserId
                        val isFollowing = following.contains(member.userId)
                        MemberCard(
                            member = member,
                            isMe = isMe,
                            isFollowing = isFollowing,
                            onToggleFollow = { viewModel.toggleFollow(member.userId) }
                        )
                    }
                }
            }
        }
    }

    if (showCreatePost) {
        CreatePostDialog(viewModel = viewModel, onDismiss = { showCreatePost = false })
    }

    if (showCreateStory) {
        CreateStoryDialog(viewModel = viewModel, onDismiss = { showCreateStory = false })
    }

    commentPost?.let { post ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { commentPost = null },
            sheetState = sheetState,
            containerColor = CardSurface
        ) {
            CommentsSheetContent(post = post, viewModel = viewModel, onClose = { commentPost = null })
        }
    }
}

@Composable
private fun ComposerQuickAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
    }
}

@Composable
private fun AddStoryCard(name: String, photoUrl: String?, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.width(104.dp).height(162.dp).testTag("add_story_card"),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SurfaceStroke)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            AvatarCircle(name = name, photoUrl = photoUrl, size = 56.dp)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(CrimsonPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create Story", tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Text("Add Story", style = MaterialTheme.typography.labelMedium, color = TextPrimary, maxLines = 1)
        }
    }
}

@Composable
private fun StoryThumbCard(story: Story, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.width(104.dp).height(162.dp),
        shape = RoundedCornerShape(18.dp),
        color = CardElevated,
        border = BorderStroke(2.dp, Brush.linearGradient(listOf(CrimsonPrimary, CrimsonLight)))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (!story.mediaUri.isNullOrBlank()) {
                MiniSocialMediaImage(
                    mediaUri = story.mediaUri,
                    contentDescription = "${story.authorName}'s story",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF31141E), ObsidianBg)))
                        .padding(10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        story.caption.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color(0x44000000), Color.Transparent, Color(0xBB000000))))
            )
            Box(modifier = Modifier.padding(8.dp).align(Alignment.TopStart)) {
                AvatarCircle(story.authorName, story.authorPhotoUrl, size = 32.dp, ringColor = CrimsonPrimary)
            }
            Text(
                text = story.authorName.substringBefore(" "),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
            )
        }
    }
}

@Composable
private fun StoryViewerOverlay(
    story: Story,
    isOwner: Boolean,
    onView: () -> Unit,
    onReact: () -> Unit,
    onDelete: () -> Unit,
    onClose: () -> Unit
) {
    LaunchedEffect(story.id) { onView() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        when {
            story.mediaType == "VIDEO" && !story.mediaUri.isNullOrBlank() -> {
                MediaVideoPlayer(videoUri = story.mediaUri, modifier = Modifier.fillMaxSize())
            }
            !story.mediaUri.isNullOrBlank() -> {
                MiniSocialMediaImage(
                    mediaUri = story.mediaUri,
                    contentDescription = "${story.authorName}'s story media",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Brush.verticalGradient(listOf(Color(0xFF3A121D), ObsidianBg)))
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xAA000000), Color.Transparent, Color(0xCC000000))))
        )
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AvatarCircle(story.authorName, story.authorPhotoUrl, size = 40.dp, ringColor = CrimsonPrimary)
                Column {
                    Text(story.authorName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text("24h story • ${formatRelativeTime(story.createdAt)}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                }
            }
            Row {
                if (isOwner) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete story", tint = Color.White)
                    }
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close story", tint = Color.White)
                }
            }
        }
        // Bottom caption & actions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!story.caption.isNullOrBlank()) {
                Text(story.caption, style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Rounded.Visibility, contentDescription = null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
                    Text("${story.viewsCount} views • ${story.reactionsCount} reactions", style = MaterialTheme.typography.bodySmall, color = Color.White)
                }
                Button(
                    onClick = onReact,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("React")
                }
            }
        }
    }
}

@Composable
private fun PostCard(
    post: SocialPost,
    viewModel: MiniSocialViewModel,
    canDelete: Boolean,
    onOpenComments: () -> Unit
) {
    val likedFlow = remember(post.id) { viewModel.observePostLiked(post.id) }
    val liked by likedFlow.collectAsStateWithLifecycle(initialValue = false)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = CardSurface,
        border = BorderStroke(1.dp, SurfaceStroke)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Author Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                    AvatarCircle(post.authorName, post.authorPhotoUrl, size = 42.dp)
                    Column {
                        Text(post.authorName, style = MaterialTheme.typography.titleMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text(formatRelativeTime(post.createdAt), style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
                if (canDelete) {
                    IconButton(onClick = { viewModel.deletePost(post.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete post", tint = TextMuted)
                    }
                }
            }

            // Post Text
            if (post.text.isNotBlank()) {
                Text(
                    text = post.text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }

            // REAL Uploaded Media (Images or Video Player)
            if (post.mediaUris.isNotEmpty()) {
                when (post.mediaType) {
                    "VIDEO" -> {
                        MediaVideoPlayer(
                            videoUri = post.mediaUris.first(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(250.dp)
                                .padding(horizontal = 12.dp)
                        )
                    }
                    else -> {
                        if (post.mediaUris.size == 1) {
                            MiniSocialMediaImage(
                                mediaUri = post.mediaUris.first(),
                                contentDescription = "Post image by ${post.authorName}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(250.dp)
                            )
                        } else {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(post.mediaUris) { uri ->
                                    MiniSocialMediaImage(
                                        mediaUri = uri,
                                        contentDescription = "Post gallery image",
                                        modifier = Modifier
                                            .width(230.dp)
                                            .height(200.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Counters Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("${post.likesCount} Likes", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Text("${post.commentsCount} Comments • ${post.sharesCount} Shares", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }

            HorizontalDivider(color = SurfaceStroke, modifier = Modifier.padding(horizontal = 14.dp))

            // Actions Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PostActionBtn(
                    icon = if (liked) Icons.Rounded.ThumbUp else Icons.Rounded.ThumbUpOffAlt,
                    label = if (liked) "Liked" else "Like",
                    tint = if (liked) CrimsonPrimary else TextSecondary,
                    onClick = { viewModel.toggleLikePost(post.id) }
                )
                PostActionBtn(
                    icon = Icons.Rounded.ChatBubbleOutline,
                    label = "Comment",
                    tint = TextSecondary,
                    onClick = onOpenComments
                )
                PostActionBtn(
                    icon = Icons.Rounded.Share,
                    label = "Share",
                    tint = TextSecondary,
                    onClick = { viewModel.sharePost(post.id) }
                )
            }
        }
    }
}

@Composable
private fun PostActionBtn(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(19.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = tint)
    }
}

@Composable
private fun CreatePostDialog(viewModel: MiniSocialViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    var imageUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var videoUri by remember { mutableStateOf<Uri?>(null) }
    var uploadProgress by remember { mutableFloatStateOf(0f) }
    var uploading by remember { mutableStateOf(false) }

    val multiImagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(6)) { uris ->
        if (uris.isNotEmpty()) {
            videoUri = null
            imageUris = (imageUris + uris).distinct().take(6)
        }
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            imageUris = emptyList()
            videoUri = uri
        }
    }

    AlertDialog(
        onDismissRequest = { if (!uploading) onDismiss() },
        containerColor = CardSurface,
        title = { Text("Create Post", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("What's on your mind?") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    colors = outlinedFieldColors()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { multiImagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Photos")
                    }
                    OutlinedButton(
                        onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Video")
                    }
                }
                if (imageUris.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(imageUris) { uri ->
                            Box(modifier = Modifier.size(76.dp)) {
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Selected post photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                                )
                                IconButton(
                                    onClick = { imageUris = imageUris - uri },
                                    modifier = Modifier.align(Alignment.TopEnd).background(Color.Black.copy(alpha = 0.6f), CircleShape)
                                ) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove image", tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
                videoUri?.let { vUri ->
                    Box(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                        MediaVideoPlayer(vUri.toString(), Modifier.fillMaxSize())
                        IconButton(
                            onClick = { videoUri = null },
                            modifier = Modifier.align(Alignment.TopStart).background(Color.Black.copy(alpha = 0.6f), CircleShape)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove video", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                if (uploading) {
                    LinearProgressIndicator(
                        progress = { uploadProgress },
                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                        color = CrimsonPrimary,
                        trackColor = CardElevated
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    uploading = true
                    viewModel.createPostWithMedia(
                        context = context,
                        text = text.trim(),
                        imageUris = imageUris,
                        videoUri = videoUri,
                        onProgress = { uploadProgress = it },
                        onDone = { uploading = false; onDismiss() }
                    )
                },
                enabled = !uploading && (text.isNotBlank() || imageUris.isNotEmpty() || videoUri != null),
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) { Text("Publish") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !uploading) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun CreateStoryDialog(viewModel: MiniSocialViewModel, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var caption by remember { mutableStateOf("") }
    var mediaUri by remember { mutableStateOf<Uri?>(null) }
    var mediaType by remember { mutableStateOf("TEXT") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) { mediaUri = uri; mediaType = "IMAGE" }
    }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) { mediaUri = uri; mediaType = "VIDEO" }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Create 24h Story", color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Story caption") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = outlinedFieldColors()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { imagePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Image") }
                    OutlinedButton(
                        onClick = { videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("Video") }
                }
                if (mediaUri != null && mediaType == "IMAGE") {
                    AsyncImage(model = mediaUri, contentDescription = "Story image preview", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(12.dp)))
                } else if (mediaUri != null && mediaType == "VIDEO") {
                    MediaVideoPlayer(mediaUri.toString(), Modifier.fillMaxWidth().height(150.dp))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.createStoryWithMedia(context, caption.trim(), mediaUri, mediaType, "#1B1D23") { onDismiss() }
                },
                enabled = caption.isNotBlank() || mediaUri != null,
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) { Text("Share Story") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

@Composable
private fun CommentsSheetContent(post: SocialPost, viewModel: MiniSocialViewModel, onClose: () -> Unit) {
    val commentsFlow = remember(post.id) { viewModel.observeComments(post.id) }
    val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    var text by remember { mutableStateOf("") }
    var replyingTo by remember { mutableStateOf<PostComment?>(null) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Comments (${comments.size})", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TextSecondary) }
        }

        if (comments.isEmpty()) {
            Text("No comments yet. Start the conversation!", style = MaterialTheme.typography.bodySmall, color = TextMuted, modifier = Modifier.padding(vertical = 20.dp))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(260.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(comments, key = { it.id }) { comment ->
                    val isReply = !comment.parentCommentId.isNullOrBlank()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = if (isReply) 28.dp else 0.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AvatarCircle(comment.authorName, comment.authorPhotoUrl, size = 34.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(CardElevated)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(comment.authorName, style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            Text(comment.text, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text(
                                    "Like (${comment.likesCount})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CrimsonPrimary,
                                    modifier = Modifier.clickable { viewModel.likeComment(post.id, comment.id) }
                                )
                                Text(
                                    "Reply",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SkyInfo,
                                    modifier = Modifier.clickable { replyingTo = comment }
                                )
                                if (comment.authorId == viewModel.currentUserId || viewModel.isAdmin) {
                                    Text(
                                        "Delete",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextMuted,
                                        modifier = Modifier.clickable { viewModel.deleteComment(post.id, comment.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        replyingTo?.let { target ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.Reply, contentDescription = null, tint = SkyInfo, modifier = Modifier.size(16.dp))
                Text("Replying to ${target.authorName}", style = MaterialTheme.typography.labelSmall, color = SkyInfo)
                Spacer(modifier = Modifier.weight(1f))
                Text("Cancel", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.clickable { replyingTo = null })
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("Write a comment...") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = outlinedFieldColors()
            )
            IconButton(
                onClick = {
                    val body = text.trim()
                    if (body.isNotEmpty()) {
                        viewModel.addComment(post.id, body, replyingTo?.id) {
                            text = ""
                            replyingTo = null
                        }
                    }
                },
                modifier = Modifier.size(48.dp).background(CrimsonPrimary, CircleShape)
            ) {
                Icon(Icons.Rounded.Send, contentDescription = "Send comment", tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun MemberCard(member: PublicProfile, isMe: Boolean, isFollowing: Boolean, onToggleFollow: () -> Unit) {
    Surface(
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
            AvatarCircle(member.displayName, member.photoUrl, size = 46.dp, ringColor = if (member.verified) SkyInfo else null)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(member.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    if (member.verified) {
                        Icon(Icons.Rounded.Verified, contentDescription = "Verified", tint = SkyInfo, modifier = Modifier.size(16.dp))
                    }
                }
                Text("Lv.${member.accountLevel} • ${member.followersCount} followers", style = MaterialTheme.typography.bodySmall, color = TextMuted)
            }
            if (!isMe) {
                Button(
                    onClick = onToggleFollow,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFollowing) CardElevated else CrimsonPrimary,
                        contentColor = TextPrimary
                    ),
                    modifier = Modifier.height(48.dp)
                ) {
                    Text(if (isFollowing) "Following" else "Follow", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}
