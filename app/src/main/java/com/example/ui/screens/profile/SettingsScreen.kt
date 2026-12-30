package com.example.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Logout
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.UniCard
import com.example.ui.components.UniSubScreenTopBar
import com.example.ui.state.UniViewModel
import com.example.ui.theme.UniTeal

@Composable
fun SettingsScreen(
    viewModel: UniViewModel,
    onBack: () -> Unit,
    onSignOut: () -> Unit,
) {
    val prefs by viewModel.privacyPrefs.collectAsStateWithLifecycle()
    val user by viewModel.currentUser.collectAsStateWithLifecycle()
    val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
    val blockedIds by viewModel.blockedUserIds.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()

    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { UniSubScreenTopBar("Settings & Safety", onBack = onBack) },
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
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SettingsSectionHeader(Icons.Outlined.Verified, "Verification Status")
                        Text("${user.universityName} · Verified Student", style = MaterialTheme.typography.titleSmall, color = UniTeal)
                        Text("Faculty: ${user.faculty} · ${user.academicLevel}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                UniCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsSectionHeader(Icons.Outlined.DarkMode, "Appearance")
                        ToggleRow("Dark Mode", "Use darker surfaces for late-night studying", darkMode) {
                            viewModel.toggleDarkMode()
                        }
                    }
                }
            }

            item {
                UniCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsSectionHeader(Icons.Outlined.Security, "Privacy & Controls")
                        ToggleRow("Allow Message Requests", "Peers outside your connections can send requests", prefs.allowMessageRequests) { v ->
                            viewModel.updatePrivacy { it.copy(allowMessageRequests = v) }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ToggleRow("Show Online Status", "Let connected classmates see when you're active", prefs.showOnlineStatus) { v ->
                            viewModel.updatePrivacy { it.copy(showOnlineStatus = v) }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ToggleRow("Read Receipts", "Show when messages have been read", prefs.showReadReceipts) { v ->
                            viewModel.updatePrivacy { it.copy(showReadReceipts = v) }
                        }
                    }
                }
            }

            item {
                UniCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsSectionHeader(Icons.Outlined.FavoriteBorder, "Dating Safety (18+)")
                        ToggleRow("Enable Campus Dating", "Separate opt-in space restricted to verified 18+ students", prefs.datingEnabled) { v ->
                            viewModel.updatePrivacy { it.copy(datingEnabled = v, datingAgeVerified18Plus = v || it.datingAgeVerified18Plus) }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ToggleRow("Same Campus Only", "Only show dating profiles from your university", prefs.datingSameCampusOnly) { v ->
                            viewModel.updatePrivacy { it.copy(datingSameCampusOnly = v) }
                        }
                    }
                }
            }

            item {
                UniCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsSectionHeader(Icons.Outlined.Notifications, "Notifications")
                        ToggleRow("Likes & Comments", "Activity on your campus posts", prefs.pushLikesComments) { v ->
                            viewModel.updatePrivacy { it.copy(pushLikesComments = v) }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ToggleRow("Campus Events & Communities", "Reminders for RSVPs and group updates", prefs.pushCampusEvents) { v ->
                            viewModel.updatePrivacy { it.copy(pushCampusEvents = v) }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        ToggleRow("Healthy Streak Reminders", "Gentle prompts for meaningful participation", prefs.pushStreakReminders) { v ->
                            viewModel.updatePrivacy { it.copy(pushStreakReminders = v) }
                        }
                    }
                }
            }

            item {
                UniCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SettingsSectionHeader(Icons.Outlined.Shield, "Safety Center")
                        Text("Blocked Users (${blockedIds.size})", style = MaterialTheme.typography.titleSmall)
                        if (blockedIds.isEmpty()) {
                            Text("You haven't blocked anyone.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            blockedIds.forEach { id ->
                                val s = students.find { it.id == id }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(s?.displayName ?: id, style = MaterialTheme.typography.bodyMedium)
                                    TextButton(onClick = { viewModel.unblockUser(id) }) { Text("Unblock") }
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Text("Report Center (${reports.size})", style = MaterialTheme.typography.titleSmall)
                        if (reports.isEmpty()) {
                            Text("No active reports submitted.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            reports.forEach { r ->
                                Text("${r.targetName} · ${r.reason} (${r.status})", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Icon(Icons.Outlined.Logout, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Sign Out")
                    }
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                    ) {
                        Icon(Icons.Outlined.DeleteOutline, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Deactivate or Delete Account")
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete Account?") },
            text = { Text("This action permanently removes your verified UNI profile, posts, and messages. This confirmation is a demo preview.") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.showToast("Account deletion request cancelled in preview mode")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SettingsSectionHeader(icon: ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 4.dp)) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
