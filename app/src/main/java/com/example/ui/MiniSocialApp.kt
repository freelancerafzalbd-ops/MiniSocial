package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Paid
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Paid
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.components.ToastBanner
import com.example.ui.screens.EarnScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.SocialScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.NavBarSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceStroke
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.delay

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val bottomTabs = listOf(
    NavTab("Home", Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
    NavTab("Earn", Icons.Rounded.Paid, Icons.Outlined.Paid, "nav_earn"),
    NavTab("Social", Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_social"),
    NavTab("Wallet", Icons.Rounded.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "nav_wallet"),
    NavTab("More", Icons.Rounded.Menu, Icons.Outlined.Menu, "nav_more")
)

@Composable
fun MiniSocialApp(
    viewModel: MiniSocialViewModel,
    onSignOut: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var pendingEarnChannel by remember { mutableStateOf<String?>(null) }
    var pendingWalletAction by remember { mutableStateOf<String?>(null) }
    var pendingMoreSubRoute by remember { mutableStateOf<String?>(null) }
    var activeToast by remember { mutableStateOf<ToastEvent?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.toast.collect { event ->
            activeToast = event
            delay(2800L)
            if (activeToast == event) activeToast = null
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets.statusBars,
            bottomBar = {
                androidx.compose.foundation.layout.Column(
                    modifier = Modifier
                        .background(NavBarSurface)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    HorizontalDivider(color = SurfaceStroke, thickness = 1.dp)
                    NavigationBar(
                        containerColor = NavBarSurface,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets(0.dp)
                    ) {
                        bottomTabs.forEachIndexed { index, tab ->
                            val selected = selectedTab == index
                            NavigationBarItem(
                                selected = selected,
                                onClick = { selectedTab = index },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = CrimsonPrimary,
                                    selectedTextColor = CrimsonPrimary,
                                    indicatorColor = CrimsonContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> HomeScreen(
                        viewModel = viewModel,
                        onNavigateEarn = { channelId ->
                            pendingEarnChannel = channelId
                            selectedTab = 1
                        },
                        onNavigateWallet = { action ->
                            pendingWalletAction = action
                            selectedTab = 3
                        },
                        onNavigateSocial = { selectedTab = 2 },
                        onOpenNotifications = {
                            pendingMoreSubRoute = "notifications"
                            selectedTab = 4
                        },
                        onOpenAdmin = {
                            pendingMoreSubRoute = "admin"
                            selectedTab = 4
                        },
                        onOpenReferrals = {
                            pendingMoreSubRoute = "referrals"
                            selectedTab = 4
                        }
                    )
                    1 -> EarnScreen(
                        viewModel = viewModel,
                        initialChannelId = pendingEarnChannel,
                        onClearInitialChannel = { pendingEarnChannel = null }
                    )
                    2 -> SocialScreen(viewModel = viewModel)
                    3 -> WalletScreen(
                        viewModel = viewModel,
                        initialAction = pendingWalletAction,
                        onClearInitialAction = { pendingWalletAction = null }
                    )
                    4 -> MoreScreen(
                        viewModel = viewModel,
                        initialSubRoute = pendingMoreSubRoute,
                        onClearSubRoute = { pendingMoreSubRoute = null },
                        onSignOut = onSignOut
                    )
                }
            }
        }

        // Animated floating toast notification
        AnimatedVisibility(
            visible = activeToast != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 12.dp)
        ) {
            activeToast?.let { toast ->
                ToastBanner(message = toast.message, isError = toast.isError)
            }
        }
    }
}
