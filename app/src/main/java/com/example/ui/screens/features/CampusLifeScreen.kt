package com.example.ui.screens.features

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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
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
import com.example.data.CampusEvent
import com.example.ui.components.InterestTagChip
import com.example.ui.components.UniCard
import com.example.ui.components.UniImage
import com.example.ui.components.UniSubScreenTopBar
import com.example.ui.state.UniViewModel
import com.example.ui.theme.UniTangerine
import com.example.ui.theme.UniTangerineSoft

@Composable
fun CampusLifeScreen(
    viewModel: UniViewModel,
    onBack: () -> Unit,
) {
    val events by viewModel.events.collectAsStateWithLifecycle()
    var tab by remember { mutableStateOf("Events") }
    var showCreateEvent by remember { mutableStateOf(false) }

    val displayedEvents = when (tab) {
        "Saved" -> events.filter { it.isSaved }
        else -> events
    }

    Scaffold(
        topBar = {
            UniSubScreenTopBar(
                title = "Campus Life",
                subtitle = "Events, activities & official announcements",
                onBack = onBack,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateEvent = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Create event")
            }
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
                    listOf("Events", "Saved", "Announcements").forEach { t ->
                        InterestTagChip(label = t, selected = tab == t, onClick = { tab = t })
                    }
                }
            }

            if (tab == "Announcements") {
                items(viewModel.announcements, key = { it.id }) { ann ->
                    UniCard(containerColor = if (ann.isPinned) UniTangerineSoft.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Campaign, null, tint = UniTangerine, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${ann.department} · ${ann.timestamp}", style = MaterialTheme.typography.labelSmall, color = UniTangerine)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(ann.title, style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.height(4.dp))
                            Text(ann.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                items(displayedEvents, key = { it.id }) { ev ->
                    EventCard(
                        event = ev,
                        onToggleAttend = { viewModel.toggleEventAttending(ev.id) },
                        onToggleSave = { viewModel.toggleEventSaved(ev.id) },
                    )
                }
            }
        }
    }

    if (showCreateEvent) {
        CreateEventSheet(
            onDismiss = { showCreateEvent = false },
            onCreate = { title, date, time, loc, desc ->
                viewModel.createEvent(title, date, time, loc, "Campus", desc)
                showCreateEvent = false
            },
        )
    }
}

@Composable
private fun EventCard(
    event: CampusEvent,
    onToggleAttend: () -> Unit,
    onToggleSave: () -> Unit,
) {
    UniCard {
        Column {
            if (event.bannerRes != null) {
                UniImage(
                    resId = event.bannerRes,
                    contentDescription = event.title,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                )
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${event.category.uppercase()} · ${event.organizer}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    IconButton(onClick = onToggleSave) {
                        Icon(
                            imageVector = if (event.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Save event",
                            tint = if (event.isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(event.title, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                Text(event.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Event, null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(5.dp))
                    Text("${event.dateLabel} · ${event.timeLabel}", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Place, null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(5.dp))
                    Text("${event.location} · ${event.attendeeCount} going", style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onToggleAttend,
                    colors = if (event.isAttending) {
                        ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    } else ButtonDefaults.buttonColors(),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (event.isAttending) "Going ✓" else "RSVP to Event")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateEventSheet(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, String) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("Thu, Nov 7") }
    var time by remember { mutableStateOf("5:30 PM") }
    var location by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Create Campus Event", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Event Title") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") }, modifier = Modifier.weight(1f), singleLine = true)
                OutlinedTextField(value = time, onValueChange = { time = it }, label = { Text("Time") }, modifier = Modifier.weight(1f), singleLine = true)
            }
            OutlinedTextField(value = location, onValueChange = { location = it }, label = { Text("Campus Location") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Details") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Button(
                onClick = { onCreate(title, date, time, location, desc) },
                enabled = title.isNotBlank() && location.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
            ) {
                Text("Publish Event")
            }
        }
    }
}
