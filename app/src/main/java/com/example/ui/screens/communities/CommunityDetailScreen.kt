package com.example.ui.screens.communities

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Student
import com.example.ui.components.InterestTagChip
import com.example.ui.components.PostCard
import com.example.ui.components.StudentAvatar
import com.example.ui.components.UniCard
import com.example.ui.components.UniImage
import com.example.ui.components.UniSubScreenTopBar
import com.example.ui.state.UniViewModel
import com.example.ui.theme.UniTangerine
import com.example.ui.theme.UniTangerineSoft

@Composable
fun CommunityDetailScreen(
    communityId: String,
    viewModel: UniViewModel,
    onBack: () -> Unit,
    onOpenStudent: (Student) -> Unit,
) {
    val communities by viewModel.communities.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val community = communities.find { it.id == communityId } ?: communities.first()

    var section by remember { mutableStateOf("Feed") }
    val communityPosts = remember(posts, community.id) {
        posts.filter { it.communityId == community.id }.ifEmpty { posts.take(2) }
    }

    Scaffold(
        topBar = {
            UniSubScreenTopBar(
                title = community.name,
                subtitle = "${community.memberCount} members · ${if (community.isPrivate) "Private" else "Public"}",
                onBack = onBack,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                UniCard {
                    Column {
                        if (community.coverRes != null) {
                            UniImage(
                                resId = community.coverRes,
                                contentDescription = community.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(2.4f / 1f)
                                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                            )
                        }
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(community.description, style = MaterialTheme.typography.bodyMedium)
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { viewModel.toggleJoinCommunity(community.id) },
                                colors = if (community.isJoined) {
                                    ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    )
                                } else ButtonDefaults.buttonColors(),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(if (community.isJoined) "Joined Community" else "Join Community")
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Feed", "Announcements", "Members", "Rules").forEach { tab ->
                        InterestTagChip(label = tab, selected = section == tab, onClick = { section = tab })
                    }
                }
            }

            when (section) {
                "Feed" -> items(communityPosts, key = { it.id }) { post ->
                    PostCard(
                        post = post,
                        onAuthorClick = onOpenStudent,
                        onLike = { viewModel.toggleLikePost(post.id) },
                        onComment = { viewModel.showToast("Opened discussion thread") },
                        onRepost = { viewModel.toggleRepost(post.id) },
                        onSave = { viewModel.toggleSavePost(post.id) },
                        onVotePoll = { viewModel.votePoll(post.id, it) },
                        onReport = { viewModel.openReportSheet("post in ${community.name}") },
                        onBlock = { viewModel.blockUser(post.author) },
                    )
                }
                "Announcements" -> {
                    if (community.announcements.isEmpty()) {
                        item {
                            UniCard {
                                Text(
                                    "No pinned announcements right now. Check back soon!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }
                    } else {
                        items(community.announcements) { ann ->
                            UniCard(containerColor = UniTangerineSoft) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.Top,
                                ) {
                                    Icon(Icons.Outlined.Campaign, null, tint = UniTangerine)
                                    Spacer(Modifier.width(10.dp))
                                    Text(ann, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
                "Members" -> items(students, key = { it.id }) { member ->
                    UniCard(onClick = { onOpenStudent(member) }) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            StudentAvatar(member.initials, member.avatarColorIndex, size = 42.dp, isOnline = member.isOnline)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(member.displayName, style = MaterialTheme.typography.titleSmall)
                                Text("${member.faculty} · ${member.department}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                else -> item {
                    UniCard {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Shield, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Text("Moderation & Guidelines", style = MaterialTheme.typography.titleMedium)
                            }
                            community.rules.forEachIndexed { idx, rule ->
                                Text("${idx + 1}. $rule", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
