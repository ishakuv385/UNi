package com.example.ui.screens.home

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CampusStory
import com.example.data.Post
import com.example.data.Student
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.PostCard
import com.example.ui.components.StudentAvatar
import com.example.ui.components.UniCard
import com.example.ui.components.UniWordmark
import com.example.ui.state.UniViewModel
import com.example.ui.theme.UniRose
import com.example.ui.theme.UniRoseSoft
import com.example.ui.theme.UniTangerine
import com.example.ui.theme.UniTangerineSoft
import com.example.ui.theme.UniTeal
import com.example.ui.theme.UniTealSoft

@Composable
fun HomeScreen(
    viewModel: UniViewModel,
    onCreatePost: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAcademics: () -> Unit,
    onOpenCampusLife: () -> Unit,
    onOpenDating: () -> Unit,
    onOpenStreaks: () -> Unit,
    onOpenStudent: (Student) -> Unit,
    onOpenCommunity: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val stories by viewModel.stories.collectAsStateWithLifecycle()
    val streak by viewModel.streakCount.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val blockedIds by viewModel.blockedUserIds.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()

    var selectedFeedTab by remember { mutableStateOf("For You") }
    var activeCommentPostId by remember { mutableStateOf<String?>(null) }
    var activeStory by remember { mutableStateOf<CampusStory?>(null) }
    var campusMenuExpanded by remember { mutableStateOf(false) }

    val unreadNotifCount = remember(notifications) { notifications.count { it.isUnread } }
    val visiblePosts = remember(posts, blockedIds, selectedFeedTab) {
        val unblocked = posts.filterNot { blockedIds.contains(it.author.id) }
        if (selectedFeedTab == "For You") {
            unblocked.sortedByDescending { post ->
                val interestMatch = post.tags.count { user.interests.contains(it) } * 20
                interestMatch + post.likeCount
            }
        } else {
            unblocked
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header Bar
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UniWordmark()
                    Spacer(Modifier.width(10.dp))
                    Box {
                        Surface(
                            onClick = { campusMenuExpanded = true },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.minimumInteractiveComponentSize(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Outlined.School,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = viewModel.universities.find { it.id == user.universityId }?.shortName ?: "Campus",
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        DropdownMenu(
                            expanded = campusMenuExpanded,
                            onDismissRequest = { campusMenuExpanded = false },
                        ) {
                            viewModel.universities.forEach { uni ->
                                DropdownMenuItem(
                                    text = { Text(uni.name) },
                                    onClick = {
                                        viewModel.updateProfile(university = uni)
                                        campusMenuExpanded = false
                                        viewModel.showToast("Switched campus view to ${uni.shortName}")
                                    },
                                )
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        onClick = onOpenStreaks,
                        shape = RoundedCornerShape(50),
                        color = UniTangerineSoft,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("home_streak_pill"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Filled.LocalFireDepartment,
                                contentDescription = "Daily streak",
                                tint = UniTangerine,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(
                                text = "$streak",
                                style = MaterialTheme.typography.labelLarge,
                                color = UniTangerine,
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("home_notifications_button"),
                    ) {
                        BadgedBox(
                            badge = {
                                if (unreadNotifCount > 0) {
                                    Badge { Text("$unreadNotifCount") }
                                }
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifications",
                            )
                        }
                    }
                }
            }
        }

        // Quick Contextual Hubs Row
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item {
                    QuickHubChip(
                        label = "Academics",
                        icon = Icons.Outlined.MenuBook,
                        bgColor = UniTealSoft,
                        tint = UniTeal,
                        testTag = "hub_academics",
                        onClick = onOpenAcademics,
                    )
                }
                item {
                    QuickHubChip(
                        label = "Campus Life",
                        icon = Icons.Outlined.Celebration,
                        bgColor = UniTangerineSoft,
                        tint = UniTangerine,
                        testTag = "hub_campus_life",
                        onClick = onOpenCampusLife,
                    )
                }
                item {
                    QuickHubChip(
                        label = "Dating 18+",
                        icon = Icons.Outlined.FavoriteBorder,
                        bgColor = UniRoseSoft,
                        tint = UniRose,
                        testTag = "hub_dating",
                        onClick = onOpenDating,
                    )
                }
                item {
                    QuickHubChip(
                        label = "Streaks",
                        icon = Icons.Filled.LocalFireDepartment,
                        bgColor = MaterialTheme.colorScheme.primaryContainer,
                        tint = MaterialTheme.colorScheme.primary,
                        testTag = "hub_streaks",
                        onClick = onOpenStreaks,
                    )
                }
            }
        }

        // Campus Activity / Stories strip
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(68.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onCreatePost)
                            .padding(vertical = 4.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer)
                                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "Share campus update", tint = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(5.dp))
                        Text("Share", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    }
                }
                items(stories, key = { it.id }) { story ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(68.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                viewModel.markStorySeen(story.id)
                                activeStory = story
                            }
                            .padding(vertical = 4.dp),
                    ) {
                        StudentAvatar(
                            initials = story.student.initials,
                            colorIndex = story.student.avatarColorIndex,
                            size = 56.dp,
                            showRing = true,
                            ringColor = when {
                                story.isLive -> UniTangerine
                                !story.isSeen -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.outlineVariant
                            },
                        )
                        Spacer(Modifier.height(5.dp))
                        Text(
                            text = story.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Composer Entry Bar
        item {
            UniCard(
                onClick = onCreatePost,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .testTag("home_create_post_bar"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StudentAvatar(
                        initials = user.initials,
                        colorIndex = user.avatarColorIndex,
                        size = 38.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "What's happening on campus, ${user.displayName.substringBefore(" ")}?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                    ) {
                        Text(
                            text = "Post",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }

        // Feed Filter: For You / Latest
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("For You", "Latest").forEach { tab ->
                    val selected = tab == selectedFeedTab
                    Surface(
                        onClick = { selectedFeedTab = tab },
                        shape = RoundedCornerShape(50),
                        color = if (selected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.surface,
                        border = if (selected) null else androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                }
            }
        }

        // First 2 Posts
        items(visiblePosts.take(2), key = { it.id }) { post ->
            PostCard(
                post = post,
                onAuthorClick = onOpenStudent,
                onLike = { viewModel.toggleLikePost(post.id) },
                onComment = { activeCommentPostId = post.id },
                onRepost = { viewModel.toggleRepost(post.id) },
                onSave = { viewModel.toggleSavePost(post.id) },
                onVotePoll = { optId -> viewModel.votePoll(post.id, optId) },
                onReport = { viewModel.openReportSheet("post by @${post.author.username}") },
                onBlock = { viewModel.blockUser(post.author) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        // Featured Upcoming Campus Event inline highlight
        events.firstOrNull()?.let { featured ->
            item {
                UniCard(
                    onClick = onOpenCampusLife,
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.Celebration, null, tint = MaterialTheme.colorScheme.onPrimary)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "UPCOMING · ${featured.dateLabel}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = featured.title,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${featured.location} · ${featured.attendeeCount} going",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Remaining Posts
        items(visiblePosts.drop(2), key = { it.id }) { post ->
            PostCard(
                post = post,
                onAuthorClick = onOpenStudent,
                onLike = { viewModel.toggleLikePost(post.id) },
                onComment = { activeCommentPostId = post.id },
                onRepost = { viewModel.toggleRepost(post.id) },
                onSave = { viewModel.toggleSavePost(post.id) },
                onVotePoll = { optId -> viewModel.votePoll(post.id, optId) },
                onReport = { viewModel.openReportSheet("post by @${post.author.username}") },
                onBlock = { viewModel.blockUser(post.author) },
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }
    }

    val commentPost = posts.find { it.id == activeCommentPostId }
    if (commentPost != null) {
        CommentsBottomSheet(
            post = commentPost,
            onDismiss = { activeCommentPostId = null },
            onAddComment = { viewModel.addComment(commentPost.id, it) },
        )
    }

    activeStory?.let { story ->
        AlertDialog(
            onDismissRequest = { activeStory = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StudentAvatar(story.student.initials, story.student.avatarColorIndex, size = 34.dp)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(story.student.displayName, style = MaterialTheme.typography.titleMedium)
                        Text(story.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            text = { Text(story.previewText, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = {
                    val s = story.student
                    activeStory = null
                    onOpenStudent(s)
                }) { Text("View Profile") }
            },
            dismissButton = {
                TextButton(onClick = { activeStory = null }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun QuickHubChip(
    label: String,
    icon: ImageVector,
    bgColor: Color,
    tint: Color,
    testTag: String,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = tint,
                maxLines = 1,
            )
        }
    }
}
