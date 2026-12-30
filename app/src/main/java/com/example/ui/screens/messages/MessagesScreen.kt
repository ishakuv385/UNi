package com.example.ui.screens.messages

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.Conversation
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.InterestTagChip
import com.example.ui.components.StudentAvatar
import com.example.ui.components.UniCard
import com.example.ui.state.UniViewModel
import com.example.ui.theme.UniRose
import com.example.ui.theme.UniRoseSoft

@Composable
fun MessagesScreen(
    viewModel: UniViewModel,
    onOpenChat: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val conversations by viewModel.conversations.collectAsStateWithLifecycle()
    val blockedIds by viewModel.blockedUserIds.collectAsStateWithLifecycle()
    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("Inbox") }

    val unblocked = remember(conversations, blockedIds) {
        conversations.filterNot { blockedIds.contains(it.peer.id) }
    }
    val requestCount = remember(unblocked) { unblocked.count { it.isRequest } }
    val filtered = remember(unblocked, tab, query) {
        unblocked
            .filter { if (tab == "Requests") it.isRequest else !it.isRequest }
            .filter {
                query.isBlank() || it.peer.displayName.contains(query, ignoreCase = true) ||
                    it.messages.any { m -> m.text.contains(query, ignoreCase = true) }
            }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text("Messages", style = MaterialTheme.typography.headlineLarge)
                Spacer(Modifier.height(2.dp))
                Text(
                    "Verified student chats and mutual dating matches.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search conversations") },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true,
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InterestTagChip(label = "Inbox", selected = tab == "Inbox", onClick = { tab = "Inbox" })
                InterestTagChip(
                    label = if (requestCount > 0) "Requests ($requestCount)" else "Requests",
                    selected = tab == "Requests",
                    onClick = { tab = "Requests" },
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStatePanel(
                    icon = Icons.Outlined.ChatBubbleOutline,
                    title = if (tab == "Requests") "No message requests" else "No conversations yet",
                    subtitle = if (tab == "Requests") "New student message requests appear here for your approval."
                    else "Connect with classmates in Discover to start a conversation.",
                )
            }
        } else {
            items(filtered, key = { it.id }) { conv ->
                ConversationRow(
                    conversation = conv,
                    onClick = {
                        viewModel.markConversationRead(conv.id)
                        onOpenChat(conv.id)
                    },
                    onAccept = { viewModel.acceptMessageRequest(conv.id) },
                    onDecline = { viewModel.declineMessageRequest(conv.id) },
                )
            }
        }
    }
}

@Composable
private fun ConversationRow(
    conversation: Conversation,
    onClick: () -> Unit,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
) {
    val lastMsg = conversation.messages.lastOrNull()?.text ?: "Start the conversation"
    UniCard(onClick = onClick, modifier = Modifier.testTag("conversation_${conversation.id}")) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                StudentAvatar(
                    initials = conversation.peer.initials,
                    colorIndex = conversation.peer.avatarColorIndex,
                    size = 48.dp,
                    isOnline = conversation.peer.isOnline,
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = conversation.peer.displayName,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        if (conversation.isDatingMatch) {
                            Spacer(Modifier.width(6.dp))
                            Surface(shape = RoundedCornerShape(6.dp), color = UniRoseSoft) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Outlined.Favorite, null, tint = UniRose, modifier = Modifier.size(11.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("Match", style = MaterialTheme.typography.labelSmall, color = UniRose)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = lastMsg,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (conversation.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                        ),
                        color = if (conversation.unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = conversation.lastUpdated,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (conversation.unreadCount > 0) {
                        Spacer(Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${conversation.unreadCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                    }
                }
            }
            if (conversation.isRequest) {
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onAccept, modifier = Modifier.weight(1f)) {
                        Text("Accept")
                    }
                    OutlinedButton(onClick = onDecline, modifier = Modifier.weight(1f)) {
                        Text("Decline")
                    }
                }
            }
        }
    }
}
