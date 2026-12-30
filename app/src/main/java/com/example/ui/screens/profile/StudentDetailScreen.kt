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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.InterestTagChip
import com.example.ui.components.PostCard
import com.example.ui.components.StudentAvatar
import com.example.ui.components.UniCard
import com.example.ui.components.UniSubScreenTopBar
import com.example.ui.components.VerifiedBadge
import com.example.ui.state.UniViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentDetailScreen(
    studentId: String,
    viewModel: UniViewModel,
    onBack: () -> Unit,
    onMessage: (String) -> Unit,
) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val student = students.find { it.id == studentId } ?: viewModel.currentUser.value
    val theirPosts = posts.filter { it.author.id == student.id }

    Scaffold(
        topBar = {
            UniSubScreenTopBar(
                title = "@${student.username}",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { viewModel.openReportSheet("@${student.username}") }) {
                        Icon(Icons.Outlined.Flag, contentDescription = "Report user", tint = MaterialTheme.colorScheme.error)
                    }
                    IconButton(onClick = {
                        viewModel.blockUser(student)
                        onBack()
                    }) {
                        Icon(Icons.Outlined.Block, contentDescription = "Block user")
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                UniCard {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StudentAvatar(student.initials, student.avatarColorIndex, size = 64.dp, isOnline = student.isOnline)
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(student.displayName, style = MaterialTheme.typography.titleLarge)
                                    if (student.isVerified) {
                                        Spacer(Modifier.width(6.dp))
                                        VerifiedBadge(size = 18.dp)
                                    }
                                }
                                Text(student.universityName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text("${student.faculty} · ${student.department}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${student.mutualCount} mutual connections", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(student.bio, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(12.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            student.interests.forEach { InterestTagChip(label = it) }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { viewModel.toggleFollowStudent(student.id) },
                                colors = if (student.isFollowing) {
                                    ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    )
                                } else ButtonDefaults.buttonColors(),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text(if (student.isFollowing) "Connected" else "Connect")
                            }
                            OutlinedButton(
                                onClick = {
                                    val convId = viewModel.startChatWith(student)
                                    onMessage(convId)
                                },
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(Icons.Outlined.ChatBubbleOutline, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Message")
                            }
                        }
                    }
                }
            }
            item { Text("Recent Posts", style = MaterialTheme.typography.titleMedium) }
            items(theirPosts, key = { it.id }) { p ->
                PostCard(
                    post = p,
                    onAuthorClick = {},
                    onLike = { viewModel.toggleLikePost(p.id) },
                    onComment = {},
                    onRepost = { viewModel.toggleRepost(p.id) },
                    onSave = { viewModel.toggleSavePost(p.id) },
                    onVotePoll = { viewModel.votePoll(p.id, it) },
                    onReport = { viewModel.openReportSheet("post by @${p.author.username}") },
                    onBlock = {
                        viewModel.blockUser(p.author)
                        onBack()
                    },
                )
            }
        }
    }
}
