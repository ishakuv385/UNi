package com.example.ui.screens.features

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.NotificationType
import com.example.ui.components.InterestTagChip
import com.example.ui.components.UniCard
import com.example.ui.components.UniSubScreenTopBar
import com.example.ui.state.UniViewModel
import com.example.ui.theme.UniRose
import com.example.ui.theme.UniRoseSoft
import com.example.ui.theme.UniTangerine
import com.example.ui.theme.UniTangerineSoft

@Composable
fun NotificationsScreen(
    viewModel: UniViewModel,
    onBack: () -> Unit,
) {
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    var filter by remember { mutableStateOf("All") }
    val filters = listOf("All", "Social", "Communities", "Campus", "Dating", "Streaks")

    val filtered = remember(notifications, filter) {
        if (filter == "All") notifications else notifications.filter { it.type.label == filter }
    }
    val today = filtered.filter { it.groupLabel == "Today" }
    val earlier = filtered.filter { it.groupLabel != "Today" }

    Scaffold(
        topBar = {
            UniSubScreenTopBar(
                title = "Notifications",
                onBack = onBack,
                actions = {
                    TextButton(onClick = { viewModel.markAllNotificationsRead() }) {
                        Text("Mark all read")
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
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filters) { f ->
                        InterestTagChip(label = f, selected = filter == f, onClick = { filter = f })
                    }
                }
            }

            if (today.isNotEmpty()) {
                item { Text("Today", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 6.dp)) }
                items(today, key = { it.id }) { n -> NotificationItemCard(n) }
            }

            if (earlier.isNotEmpty()) {
                item { Text("Earlier", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 6.dp)) }
                items(earlier, key = { it.id }) { n -> NotificationItemCard(n) }
            }
        }
    }
}

@Composable
private fun NotificationItemCard(n: com.example.data.UniNotification) {
    val (icon, bg, tint) = when (n.type) {
        NotificationType.DATING -> Triple(Icons.Outlined.FavoriteBorder, UniRoseSoft, UniRose)
        NotificationType.STREAK -> Triple(Icons.Outlined.LocalFireDepartment, UniTangerineSoft, UniTangerine)
        NotificationType.COMMUNITY -> Triple(Icons.Outlined.Groups, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
        NotificationType.EVENT -> Triple(Icons.Outlined.Celebration, UniTangerineSoft, UniTangerine)
        else -> Triple(Icons.Outlined.Notifications, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary)
    }

    UniCard(
        containerColor = if (n.isUnread) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(n.title, style = MaterialTheme.typography.titleSmall)
                Text(n.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(n.timestamp, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (n.isUnread) {
                    Spacer(Modifier.size(4.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                    )
                }
            }
        }
    }
}
