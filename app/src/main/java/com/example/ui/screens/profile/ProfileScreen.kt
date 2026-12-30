package com.example.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.InterestTagChip
import com.example.ui.components.PostCard
import com.example.ui.components.StudentAvatar
import com.example.ui.components.UniCard
import com.example.ui.components.VerifiedBadge
import com.example.ui.state.UniViewModel
import com.example.ui.theme.UniRose
import com.example.ui.theme.UniTangerine

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    viewModel: UniViewModel,
    onOpenSettings: () -> Unit,
    onOpenDating: () -> Unit,
    onOpenStreaks: () -> Unit,
    onOpenCommunity: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val communities by viewModel.communities.collectAsStateWithLifecycle()
    val streak by viewModel.streakCount.collectAsStateWithLifecycle()

    var tab by remember { mutableStateOf("Posts") }
    var showEditSheet by remember { mutableStateOf(false) }

    val myPosts = remember(posts, user.id) { posts.filter { it.author.id == user.id } }
    val savedPosts = remember(posts) { posts.filter { it.isSaved } }
    val myCommunities = remember(communities) { communities.filter { it.isJoined } }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Profile", style = MaterialTheme.typography.headlineLarge)
                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("open_settings_button"),
                ) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings and safety")
                }
            }
        }

        // Expressive Student Card
        item {
            UniCard {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StudentAvatar(
                            initials = user.initials,
                            colorIndex = user.avatarColorIndex,
                            size = 68.dp,
                            showRing = true,
                            ringColor = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(user.displayName, style = MaterialTheme.typography.titleLarge)
                                if (user.isVerified) {
                                    Spacer(Modifier.width(6.dp))
                                    VerifiedBadge(size = 18.dp)
                                }
                            }
                            Text(
                                "@${user.username}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                user.universityName,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                "${user.faculty} · ${user.academicLevel.substringBefore(" /")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(user.bio, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        StatColumn("${user.followersCount}", "Followers")
                        StatColumn("${user.followingCount}", "Following")
                        StatColumn("$streak d", "Streak")
                    }
                    Spacer(Modifier.height(14.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        user.interests.forEach { tag ->
                            InterestTagChip(
                                label = tag,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showEditSheet = true },
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Outlined.Edit, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Edit Profile")
                        }
                        OutlinedButton(
                            onClick = onOpenDating,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(Icons.Outlined.FavoriteBorder, null, tint = UniRose)
                            Spacer(Modifier.width(6.dp))
                            Text("Dating", color = UniRose)
                        }
                    }
                }
            }
        }

        // Quick Streak Status Tile
        item {
            UniCard(onClick = onOpenStreaks) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Outlined.LocalFireDepartment, null, tint = UniTangerine)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("$streak-Day Meaningful Streak", style = MaterialTheme.typography.titleSmall)
                        Text("Tap to view challenges & campus calendar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Posts", "Communities", "Saved").forEach { t ->
                    InterestTagChip(label = t, selected = tab == t, onClick = { tab = t })
                }
            }
        }

        when (tab) {
            "Posts" -> {
                if (myPosts.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Outlined.Edit,
                            title = "Share your first campus post",
                            subtitle = "Your posts, questions, and polls will show up here.",
                        )
                    }
                } else {
                    items(myPosts, key = { it.id }) { p ->
                        PostCard(
                            post = p,
                            onAuthorClick = {},
                            onLike = { viewModel.toggleLikePost(p.id) },
                            onComment = {},
                            onRepost = { viewModel.toggleRepost(p.id) },
                            onSave = { viewModel.toggleSavePost(p.id) },
                            onVotePoll = { viewModel.votePoll(p.id, it) },
                            onReport = {},
                            onBlock = {},
                        )
                    }
                }
            }
            "Communities" -> items(myCommunities, key = { it.id }) { com ->
                UniCard(onClick = { onOpenCommunity(com.id) }) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(com.name, style = MaterialTheme.typography.titleSmall)
                        Text("${com.category} · ${com.memberCount} members", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            else -> {
                if (savedPosts.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            icon = Icons.Outlined.BookmarkBorder,
                            title = "Nothing saved yet",
                            subtitle = "Bookmark posts on your feed to revisit them before exams or events.",
                        )
                    }
                } else {
                    items(savedPosts, key = { it.id }) { p ->
                        PostCard(
                            post = p,
                            onAuthorClick = {},
                            onLike = { viewModel.toggleLikePost(p.id) },
                            onComment = {},
                            onRepost = { viewModel.toggleRepost(p.id) },
                            onSave = { viewModel.toggleSavePost(p.id) },
                            onVotePoll = { viewModel.votePoll(p.id, it) },
                            onReport = { viewModel.openReportSheet("post by @${p.author.username}") },
                            onBlock = { viewModel.blockUser(p.author) },
                        )
                    }
                }
            }
        }
    }

    if (showEditSheet) {
        EditProfileSheet(
            initialName = user.displayName,
            initialBio = user.bio,
            onDismiss = { showEditSheet = false },
            onSave = { name, bio ->
                viewModel.updateProfile(displayName = name, bio = bio)
                showEditSheet = false
                viewModel.showToast("Profile updated")
            },
        )
    }
}

@Composable
private fun StatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditProfileSheet(
    initialName: String,
    initialBio: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var bio by remember { mutableStateOf(initialBio) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Edit Profile", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Display Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                minLines = 3,
            )
            Button(
                onClick = { onSave(name, bio) },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text("Save Changes")
            }
        }
    }
}
