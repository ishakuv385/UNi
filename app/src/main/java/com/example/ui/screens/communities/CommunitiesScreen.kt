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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Community
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.InterestTagChip
import com.example.ui.components.UniCard
import com.example.ui.components.UniImage
import com.example.ui.state.UniViewModel

@Composable
fun CommunitiesScreen(
    viewModel: UniViewModel,
    onOpenCommunity: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val communities by viewModel.communities.collectAsStateWithLifecycle()
    var tab by remember { mutableStateOf("Recommended") }
    var query by remember { mutableStateOf("") }
    var showCreateSheet by remember { mutableStateOf(false) }

    val filtered = remember(communities, tab, query) {
        communities
            .filter { if (tab == "My Communities") it.isJoined else true }
            .filter {
                query.isBlank() || it.name.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true)
            }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateSheet = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("create_community_fab"),
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create community")
            }
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text("Communities", style = MaterialTheme.typography.headlineLarge)
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Clubs, study circles, and campus groups built around what you love.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search communities or clubs") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Recommended", "My Communities").forEach { t ->
                        InterestTagChip(label = t, selected = tab == t, onClick = { tab = t })
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStatePanel(
                        icon = Icons.Outlined.Search,
                        title = "No communities found",
                        subtitle = "Start your own campus group with the + button below.",
                        actionLabel = "Create Community",
                        onAction = { showCreateSheet = true },
                    )
                }
            } else {
                items(filtered, key = { it.id }) { com ->
                    CommunityCard(
                        community = com,
                        onOpen = { onOpenCommunity(com.id) },
                        onToggleJoin = { viewModel.toggleJoinCommunity(com.id) },
                    )
                }
            }
        }
    }

    if (showCreateSheet) {
        CreateCommunitySheet(
            onDismiss = { showCreateSheet = false },
            onCreate = { name, cat, desc, isPriv ->
                viewModel.createCommunity(name, cat, desc, isPriv, listOf(cat))
                showCreateSheet = false
            },
        )
    }
}

@Composable
private fun CommunityCard(
    community: Community,
    onOpen: () -> Unit,
    onToggleJoin: () -> Unit,
) {
    UniCard(onClick = onOpen, modifier = Modifier.testTag("community_card_${community.id}")) {
        Column {
            if (community.coverRes != null) {
                UniImage(
                    resId = community.coverRes,
                    contentDescription = community.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(2.6f / 1f)
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                )
            }
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (community.isPrivate) Icons.Outlined.Lock else Icons.Outlined.Public,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${community.category} · ${if (community.isPrivate) "Private" else "Public"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Text(
                        text = "${community.activePostsToday} active today",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(community.name, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    community.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        "${community.memberCount} members",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = onToggleJoin,
                        colors = if (community.isJoined) {
                            ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            )
                        } else ButtonDefaults.buttonColors(),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text(if (community.isJoined) "Joined" else "Join")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateCommunitySheet(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, Boolean) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Technology") }
    var desc by remember { mutableStateOf("") }
    var isPrivate by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Create Community", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Community Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                singleLine = true,
            )
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("What is this community about?") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                minLines = 2,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Technology", "Academics", "Business", "Arts").forEach { cat ->
                    InterestTagChip(label = cat, selected = category == cat, onClick = { category = cat })
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Private Community", style = MaterialTheme.typography.titleSmall)
                    Text("Require approval to join", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = isPrivate, onCheckedChange = { isPrivate = it })
            }
            Button(
                onClick = { onCreate(name, category, desc, isPrivate) },
                enabled = name.isNotBlank() && desc.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text("Launch Community")
            }
        }
    }
}
