package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.AppEntryState
import com.example.ui.components.ReportBottomSheet
import com.example.ui.screens.auth.OnboardingFlowScreen
import com.example.ui.screens.communities.CommunitiesScreen
import com.example.ui.screens.communities.CommunityDetailScreen
import com.example.ui.screens.discover.DiscoverScreen
import com.example.ui.screens.features.AcademicsScreen
import com.example.ui.screens.features.CampusLifeScreen
import com.example.ui.screens.features.DatingScreen
import com.example.ui.screens.features.NotificationsScreen
import com.example.ui.screens.features.StreaksScreen
import com.example.ui.screens.home.CreatePostScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.messages.ChatScreen
import com.example.ui.screens.messages.MessagesScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.profile.SettingsScreen
import com.example.ui.screens.profile.StudentDetailScreen
import com.example.ui.state.UniViewModel

object UniRoutes {
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val COMMUNITIES = "communities"
    const val MESSAGES = "messages"
    const val PROFILE = "profile"

    const val CREATE_POST = "create_post"
    const val COMMUNITY_DETAIL = "community/{communityId}"
    const val CHAT = "chat/{conversationId}"
    const val STUDENT_DETAIL = "student/{studentId}"
    const val SETTINGS = "settings"
    const val DATING = "dating"
    const val ACADEMICS = "academics"
    const val CAMPUS_LIFE = "campus_life"
    const val STREAKS = "streaks"
    const val NOTIFICATIONS = "notifications"

    fun communityDetail(id: String) = "community/$id"
    fun chat(id: String) = "chat/$id"
    fun studentDetail(id: String) = "student/$id"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val bottomTabs = listOf(
    BottomTab(UniRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BottomTab(UniRoutes.DISCOVER, "Discover", Icons.Filled.Explore, Icons.Outlined.Explore, "nav_discover"),
    BottomTab(UniRoutes.COMMUNITIES, "Clubs", Icons.Filled.Groups, Icons.Outlined.Groups, "nav_communities"),
    BottomTab(UniRoutes.MESSAGES, "Messages", Icons.Filled.ChatBubble, Icons.Outlined.ChatBubbleOutline, "nav_messages"),
    BottomTab(UniRoutes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
)

@Composable
fun UniAppRoot(viewModel: UniViewModel) {
    val entryState by viewModel.entryState.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()
    val reportTarget by viewModel.activeReportTarget.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMsg) {
        snackbarMsg?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        when (entryState) {
            AppEntryState.ONBOARDING -> {
                OnboardingFlowScreen(
                    viewModel = viewModel,
                    onFinishOnboarding = { viewModel.completeOnboarding() },
                )
            }
            AppEntryState.AUTHENTICATED -> {
                UniMainShell(
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState,
                )
            }
        }

        reportTarget?.let { target ->
            ReportBottomSheet(
                targetName = target,
                onDismiss = { viewModel.dismissReportSheet() },
                onSubmit = { reason -> viewModel.submitReport(target, reason) },
            )
        }
    }
}

@Composable
private fun UniMainShell(
    viewModel: UniViewModel,
    snackbarHostState: SnackbarHostState,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val unreadMessages = remember(conversations) { conversations.sumOf { it.unreadCount } }

    val topLevelRoutes = remember { bottomTabs.map { it.route }.toSet() }
    val showBottomChrome = currentRoute in topLevelRoutes

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(UniRoutes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (showBottomChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 0.dp,
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    if (tab.route == UniRoutes.MESSAGES && unreadMessages > 0) {
                                        BadgedBox(badge = { Badge { Text("$unreadMessages") } }) {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label,
                                            )
                                        }
                                    } else {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    }
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showBottomChrome && useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        bottomTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = UniRoutes.HOME,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                    ) {
                        composable(UniRoutes.HOME) {
                            HomeScreen(
                                viewModel = viewModel,
                                onCreatePost = { navController.navigate(UniRoutes.CREATE_POST) },
                                onOpenNotifications = { navController.navigate(UniRoutes.NOTIFICATIONS) },
                                onOpenAcademics = { navController.navigate(UniRoutes.ACADEMICS) },
                                onOpenCampusLife = { navController.navigate(UniRoutes.CAMPUS_LIFE) },
                                onOpenDating = { navController.navigate(UniRoutes.DATING) },
                                onOpenStreaks = { navController.navigate(UniRoutes.STREAKS) },
                                onOpenStudent = { navController.navigate(UniRoutes.studentDetail(it.id)) },
                                onOpenCommunity = { navController.navigate(UniRoutes.communityDetail(it)) },
                            )
                        }
                        composable(UniRoutes.DISCOVER) {
                            DiscoverScreen(
                                viewModel = viewModel,
                                onOpenStudent = { navController.navigate(UniRoutes.studentDetail(it.id)) },
                                onOpenCommunity = { navController.navigate(UniRoutes.communityDetail(it)) },
                                onOpenCampusLife = { navController.navigate(UniRoutes.CAMPUS_LIFE) },
                            )
                        }
                        composable(UniRoutes.COMMUNITIES) {
                            CommunitiesScreen(
                                viewModel = viewModel,
                                onOpenCommunity = { navController.navigate(UniRoutes.communityDetail(it)) },
                            )
                        }
                        composable(UniRoutes.MESSAGES) {
                            MessagesScreen(
                                viewModel = viewModel,
                                onOpenChat = { navController.navigate(UniRoutes.chat(it)) },
                            )
                        }
                        composable(UniRoutes.PROFILE) {
                            ProfileScreen(
                                viewModel = viewModel,
                                onOpenSettings = { navController.navigate(UniRoutes.SETTINGS) },
                                onOpenDating = { navController.navigate(UniRoutes.DATING) },
                                onOpenStreaks = { navController.navigate(UniRoutes.STREAKS) },
                                onOpenCommunity = { navController.navigate(UniRoutes.communityDetail(it)) },
                            )
                        }
                        composable(UniRoutes.CREATE_POST) {
                            CreatePostScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onPublished = { navController.popBackStack() },
                            )
                        }
                        composable(
                            route = UniRoutes.COMMUNITY_DETAIL,
                            arguments = listOf(navArgument("communityId") { type = NavType.StringType }),
                        ) { entry ->
                            val id = entry.arguments?.getString("communityId").orEmpty()
                            CommunityDetailScreen(
                                communityId = id,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenStudent = { navController.navigate(UniRoutes.studentDetail(it.id)) },
                            )
                        }
                        composable(
                            route = UniRoutes.CHAT,
                            arguments = listOf(navArgument("conversationId") { type = NavType.StringType }),
                        ) { entry ->
                            val id = entry.arguments?.getString("conversationId").orEmpty()
                            ChatScreen(
                                conversationId = id,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenStudent = { navController.navigate(UniRoutes.studentDetail(it.id)) },
                            )
                        }
                        composable(
                            route = UniRoutes.STUDENT_DETAIL,
                            arguments = listOf(navArgument("studentId") { type = NavType.StringType }),
                        ) { entry ->
                            val id = entry.arguments?.getString("studentId").orEmpty()
                            StudentDetailScreen(
                                studentId = id,
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onMessage = { convId -> navController.navigate(UniRoutes.chat(convId)) },
                            )
                        }
                        composable(UniRoutes.SETTINGS) {
                            SettingsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onSignOut = { viewModel.signOut() },
                            )
                        }
                        composable(UniRoutes.DATING) {
                            DatingScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenChat = { convId -> navController.navigate(UniRoutes.chat(convId)) },
                            )
                        }
                        composable(UniRoutes.ACADEMICS) {
                            AcademicsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                                onOpenChat = { convId -> navController.navigate(UniRoutes.chat(convId)) },
                                onOpenStudent = { navController.navigate(UniRoutes.studentDetail(it.id)) },
                            )
                        }
                        composable(UniRoutes.CAMPUS_LIFE) {
                            CampusLifeScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable(UniRoutes.STREAKS) {
                            StreaksScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }
                        composable(UniRoutes.NOTIFICATIONS) {
                            NotificationsScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}
