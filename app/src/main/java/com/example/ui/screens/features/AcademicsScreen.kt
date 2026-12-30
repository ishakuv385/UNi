package com.example.ui.screens.features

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.PostType
import com.example.data.Student
import com.example.ui.components.InterestTagChip
import com.example.ui.components.PostCard
import com.example.ui.components.StudentAvatar
import com.example.ui.components.UniCard
import com.example.ui.components.UniSubScreenTopBar
import com.example.ui.components.VerifiedBadge
import com.example.ui.state.UniViewModel
import com.example.ui.theme.UniTangerine
import com.example.ui.theme.UniTeal
import com.example.ui.theme.UniTealSoft

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcademicsScreen(
    viewModel: UniViewModel,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenStudent: (Student) -> Unit,
) {
    val tutors by viewModel.tutors.collectAsStateWithLifecycle()
    val groups by viewModel.studyGroups.collectAsStateWithLifecycle()
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    var tab by remember { mutableStateOf("Tutors") }

    Scaffold(
        topBar = {
            UniSubScreenTopBar(
                title = "Academics",
                subtitle = "Peer tutors, study circles & coursework Q&A",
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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Tutors", "Study Groups", "Q&A").forEach { t ->
                        InterestTagChip(
                            label = t,
                            selected = tab == t,
                            containerColor = if (tab == t) UniTeal else MaterialTheme.colorScheme.surfaceVariant,
                            onClick = { tab = t },
                        )
                    }
                }
            }

            when (tab) {
                "Tutors" -> items(tutors, key = { it.id }) { tutor ->
                    UniCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StudentAvatar(tutor.student.initials, tutor.student.avatarColorIndex, size = 48.dp, isOnline = tutor.student.isOnline)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(tutor.student.displayName, style = MaterialTheme.typography.titleSmall)
                                        Spacer(Modifier.width(4.dp))
                                        VerifiedBadge(size = 14.dp)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Star, null, tint = UniTangerine, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text(
                                            "${tutor.rating} · ${tutor.sessionsCompleted} sessions",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Surface(shape = RoundedCornerShape(8.dp), color = UniTealSoft) {
                                    Text(
                                        tutor.rateLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = UniTeal,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(tutor.bio, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                tutor.subjects.forEach { InterestTagChip(label = it) }
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Schedule, null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.width(4.dp))
                                    Text(tutor.availability, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Button(
                                    onClick = {
                                        val convId = viewModel.startChatWith(tutor.student)
                                        onOpenChat(convId)
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = UniTeal),
                                ) {
                                    Text("Request Help")
                                }
                            }
                        }
                    }
                }
                "Study Groups" -> items(groups, key = { it.id }) { g ->
                    UniCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(g.courseCode, style = MaterialTheme.typography.labelSmall, color = UniTeal)
                            Spacer(Modifier.height(4.dp))
                            Text(g.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Place, null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(4.dp))
                                Text("${g.location} · ${g.schedule}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("${g.memberCount}/${g.maxMembers} seats filled", style = MaterialTheme.typography.labelMedium)
                                Button(
                                    onClick = { viewModel.toggleJoinStudyGroup(g.id) },
                                    colors = if (g.isJoined) {
                                        ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                            contentColor = MaterialTheme.colorScheme.onSurface,
                                        )
                                    } else ButtonDefaults.buttonColors(containerColor = UniTeal),
                                ) {
                                    Text(if (g.isJoined) "Joined" else "Join Group")
                                }
                            }
                        }
                    }
                }
                else -> {
                    val qPosts = posts.filter { it.type == PostType.ACADEMIC_REQUEST || it.type == PostType.QUESTION }
                    items(qPosts, key = { it.id }) { p ->
                        PostCard(
                            post = p,
                            onAuthorClick = onOpenStudent,
                            onLike = { viewModel.toggleLikePost(p.id) },
                            onComment = { viewModel.showToast("Opened academic discussion") },
                            onRepost = { viewModel.toggleRepost(p.id) },
                            onSave = { viewModel.toggleSavePost(p.id) },
                            onVotePoll = { viewModel.votePoll(p.id, it) },
                            onReport = { viewModel.openReportSheet("academic post") },
                            onBlock = { viewModel.blockUser(p.author) },
                        )
                    }
                }
            }
        }
    }
}
