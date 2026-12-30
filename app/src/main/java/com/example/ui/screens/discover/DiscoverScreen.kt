package com.example.ui.screens.discover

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Student
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.InterestTagChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.StudentAvatar
import com.example.ui.components.UniCard
import com.example.ui.components.VerifiedBadge
import com.example.ui.state.UniViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiscoverScreen(
    viewModel: UniViewModel,
    onOpenStudent: (Student) -> Unit,
    onOpenCommunity: (String) -> Unit,
    onOpenCampusLife: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val students by viewModel.students.collectAsStateWithLifecycle()
    val communities by viewModel.communities.collectAsStateWithLifecycle()
    val events by viewModel.events.collectAsStateWithLifecycle()
    val blockedIds by viewModel.blockedUserIds.collectAsStateWithLifecycle()

    var query by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Students", "Interests", "Faculty", "Level", "Communities")

    val filteredStudents = remember(students, query, activeFilter, blockedIds) {
        students.filterNot { blockedIds.contains(it.id) }.filter { s ->
            if (query.isBlank()) true
            else s.displayName.contains(query, ignoreCase = true) ||
                s.username.contains(query, ignoreCase = true) ||
                s.faculty.contains(query, ignoreCase = true) ||
                s.department.contains(query, ignoreCase = true) ||
                s.academicLevel.contains(query, ignoreCase = true) ||
                s.interests.any { it.contains(query, ignoreCase = true) }
        }
    }

    val filteredCommunities = remember(communities, query) {
        if (query.isBlank()) communities
        else communities.filter {
            it.name.contains(query, ignoreCase = true) || it.category.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text("Discover", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(2.dp))
                Text(
                    "Find students, clubs, and trending conversations across campus.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search people, faculties, interests...") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("discover_search_input"),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filters) { f ->
                    InterestTagChip(
                        label = f,
                        selected = activeFilter == f,
                        onClick = { activeFilter = f },
                    )
                }
            }
        }

        if (activeFilter == "All" || activeFilter == "Interests") {
            item {
                SectionHeader("Trending Campus Topics")
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    viewModel.trendingTopics.forEach { topic ->
                        InterestTagChip(
                            label = topic,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.primary,
                            onClick = { query = topic.removePrefix("#") },
                        )
                    }
                }
            }
        }

        if (activeFilter == "Faculty") {
            item {
                SectionHeader("Browse by Faculty")
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    viewModel.faculties.forEach { fac ->
                        InterestTagChip(label = fac, onClick = { query = fac })
                    }
                }
            }
        }

        if (activeFilter == "Level") {
            item {
                SectionHeader("Browse by Academic Level")
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    viewModel.academicLevels.forEach { lvl ->
                        InterestTagChip(label = lvl, onClick = { query = lvl.substringBefore(" ") })
                    }
                }
            }
        }

        if (activeFilter != "Communities") {
            item { SectionHeader("Recommended Students") }
            if (filteredStudents.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Outlined.Search,
                        title = "No students match",
                        subtitle = "Try clearing your search or exploring a faculty tag.",
                        actionLabel = "Clear Search",
                        onAction = { query = "" },
                    )
                }
            } else {
                items(filteredStudents, key = { it.id }) { student ->
                    StudentRecommendationCard(
                        student = student,
                        onOpen = { onOpenStudent(student) },
                        onToggleFollow = { viewModel.toggleFollowStudent(student.id) },
                    )
                }
            }
        }

        if (activeFilter == "All" || activeFilter == "Communities") {
            item { SectionHeader("Discover Communities") }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(filteredCommunities.take(5), key = { it.id }) { com ->
                        UniCard(
                            onClick = { onOpenCommunity(com.id) },
                            modifier = Modifier.width(220.dp),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(com.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text(com.name, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(4.dp))
                                Text("${com.memberCount} members", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        if (activeFilter == "All" && events.isNotEmpty()) {
            item {
                SectionHeader("Campus Activities", actionLabel = "See All", onAction = onOpenCampusLife)
                Spacer(Modifier.height(8.dp))
                UniCard(onClick = onOpenCampusLife) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(events.first().title, style = MaterialTheme.typography.titleSmall)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "${events.first().dateLabel} · ${events.first().location} · ${events.first().attendeeCount} going",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudentRecommendationCard(
    student: Student,
    onOpen: () -> Unit,
    onToggleFollow: () -> Unit,
) {
    UniCard(onClick = onOpen, modifier = Modifier.testTag("student_card_${student.id}")) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StudentAvatar(
                    initials = student.initials,
                    colorIndex = student.avatarColorIndex,
                    size = 48.dp,
                    isOnline = student.isOnline,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(student.displayName, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (student.isVerified) {
                            Spacer(Modifier.width(4.dp))
                            VerifiedBadge(size = 14.dp)
                        }
                    }
                    Text(
                        "${student.faculty} · ${student.academicLevel.substringBefore(" /")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "${student.mutualCount} mutual connections",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Button(
                    onClick = onToggleFollow,
                    colors = if (student.isFollowing) {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    } else ButtonDefaults.buttonColors(),
                    shape = RoundedCornerShape(50),
                ) {
                    Text(if (student.isFollowing) "Connected" else "Connect", style = MaterialTheme.typography.labelMedium)
                }
            }
            if (student.interests.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    student.interests.take(3).forEach { tag ->
                        InterestTagChip(label = tag)
                    }
                }
            }
        }
    }
}
