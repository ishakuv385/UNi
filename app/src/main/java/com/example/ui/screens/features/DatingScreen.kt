package com.example.ui.screens.features

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.InterestTagChip
import com.example.ui.components.StudentAvatar
import com.example.ui.components.UniCard
import com.example.ui.components.UniImage
import com.example.ui.components.UniSubScreenTopBar
import com.example.ui.components.VerifiedBadge
import com.example.ui.state.UniViewModel
import com.example.ui.theme.UniRose
import com.example.ui.theme.UniRoseSoft
import com.example.ui.theme.UniTangerine

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DatingScreen(
    viewModel: UniViewModel,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
) {
    val prefs by viewModel.privacyPrefs.collectAsStateWithLifecycle()
    val profiles by viewModel.datingProfiles.collectAsStateWithLifecycle()
    val matchedDialog by viewModel.matchedDatingProfile.collectAsStateWithLifecycle()

    var section by remember { mutableStateOf("Discover") }
    var showSettings by remember { mutableStateOf(false) }

    val activeProfile = profiles.firstOrNull { !it.isMatched }
    val matches = profiles.filter { it.isMatched }

    Scaffold(
        topBar = {
            UniSubScreenTopBar(
                title = "Campus Dating",
                subtitle = "Verified 18+ · Separate from campus feed",
                onBack = onBack,
                actions = {
                    if (prefs.datingAgeVerified18Plus) {
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Outlined.Settings, contentDescription = "Dating settings")
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        if (!prefs.datingAgeVerified18Plus) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(innerPadding)
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(UniRoseSoft),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Favorite, contentDescription = null, tint = UniRose, modifier = Modifier.size(38.dp))
                }
                Spacer(Modifier.height(20.dp))
                Text("Intentional campus dating", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                Spacer(Modifier.height(10.dp))
                Text(
                    "UNI Dating is completely optional and strictly for verified students aged 18 and above. Your dating profile never appears in the general campus feed.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(18.dp))
                UniCard(containerColor = UniRoseSoft.copy(alpha = 0.55f), borderColor = UniRose.copy(alpha = 0.25f)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Lock, null, tint = UniRose, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Privacy-first mutual matching", style = MaterialTheme.typography.titleSmall, color = UniRose)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.VerifiedUser, null, tint = UniRose, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Conversations require a mutual match", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        viewModel.updatePrivacy { it.copy(datingEnabled = true, datingAgeVerified18Plus = true) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UniRose),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("confirm_dating_18plus_button"),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text("I'm 18+ · Enter Dating")
                }
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = onBack) { Text("Not now") }
            }
        } else {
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
                        listOf("Discover", "Matches (${matches.size})").forEach { tab ->
                            val key = tab.substringBefore(" ")
                            InterestTagChip(
                                label = tab,
                                selected = section == key,
                                containerColor = if (section == key) UniRose else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = if (section == key) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                onClick = { section = key },
                            )
                        }
                    }
                }

                if (section == "Discover") {
                    if (activeProfile == null) {
                        item {
                            UniCard {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text("You're all caught up!", style = MaterialTheme.typography.titleLarge)
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        "Check your matches or come back later for more thoughtful introductions.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            UniCard {
                                Column {
                                    Box {
                                        if (activeProfile.photoRes != null) {
                                            UniImage(
                                                resId = activeProfile.photoRes,
                                                contentDescription = activeProfile.student.displayName,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .aspectRatio(4f / 3.4f)
                                                    .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = UniRose,
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(12.dp),
                                        ) {
                                            Text(
                                                text = "${activeProfile.compatibility}% match",
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.padding(18.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${activeProfile.student.displayName}, ${activeProfile.student.age}",
                                                style = MaterialTheme.typography.headlineSmall,
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            VerifiedBadge(size = 18.dp)
                                        }
                                        Text(
                                            text = "${activeProfile.student.faculty} · ${activeProfile.lookingFor}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Spacer(Modifier.height(14.dp))
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = UniRoseSoft.copy(alpha = 0.5f),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(modifier = Modifier.padding(14.dp)) {
                                                Text(
                                                    activeProfile.promptQuestion.uppercase(),
                                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                    color = UniRose,
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Text(activeProfile.promptAnswer, style = MaterialTheme.typography.bodyLarge)
                                            }
                                        }
                                        Spacer(Modifier.height(12.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            activeProfile.student.interests.forEach { InterestTagChip(label = it) }
                                        }
                                        Spacer(Modifier.height(18.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Surface(
                                                onClick = { viewModel.passDatingProfile(activeProfile.id) },
                                                shape = CircleShape,
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                modifier = Modifier
                                                    .size(58.dp)
                                                    .testTag("dating_pass_button"),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Filled.Close, contentDescription = "Pass", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(26.dp))
                                                }
                                            }
                                            Surface(
                                                onClick = { viewModel.likeDatingProfile(activeProfile.id, isSecretCrush = true) },
                                                shape = CircleShape,
                                                color = UniTangerine.copy(alpha = 0.14f),
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .testTag("dating_secret_crush_button"),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Filled.Star, contentDescription = "Send secret crush", tint = UniTangerine, modifier = Modifier.size(24.dp))
                                                }
                                            }
                                            Surface(
                                                onClick = { viewModel.likeDatingProfile(activeProfile.id) },
                                                shape = CircleShape,
                                                color = UniRose,
                                                modifier = Modifier
                                                    .size(62.dp)
                                                    .testTag("dating_like_button"),
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Filled.Favorite, contentDescription = "Like profile", tint = Color.White, modifier = Modifier.size(28.dp))
                                                }
                                            }
                                        }
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            "Tap the star to send a private Secret Crush — revealed only if mutual.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth(),
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    if (matches.isEmpty()) {
                        item {
                            UniCard {
                                Text(
                                    "Your mutual matches will appear here. Start discovering verified students!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(20.dp),
                                )
                            }
                        }
                    } else {
                        items(matches, key = { it.id }) { m ->
                            UniCard(onClick = {
                                val convId = viewModel.startChatWith(m.student, isDating = true)
                                onOpenChat(convId)
                            }) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    StudentAvatar(m.student.initials, m.student.avatarColorIndex, size = 48.dp, showRing = true, ringColor = UniRose)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(m.student.displayName, style = MaterialTheme.typography.titleSmall)
                                        Text("${m.compatibility}% match · Tap to chat", style = MaterialTheme.typography.bodySmall, color = UniRose)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    matchedDialog?.let { match ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissMatchDialog() },
            title = { Text("It's a Mutual Match! ✨") },
            text = { Text("You and ${match.student.displayName} both expressed interest. Start a thoughtful conversation now.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.dismissMatchDialog()
                        val convId = viewModel.startChatWith(match.student, isDating = true)
                        onOpenChat(convId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = UniRose),
                ) { Text("Say Hi") }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissMatchDialog() }) { Text("Keep Browsing") }
            },
        )
    }

    if (showSettings) {
        ModalBottomSheet(onDismissRequest = { showSettings = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Dating Preferences", style = MaterialTheme.typography.titleLarge)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Same university only", style = MaterialTheme.typography.bodyLarge)
                    Switch(
                        checked = prefs.datingSameCampusOnly,
                        onCheckedChange = { v -> viewModel.updatePrivacy { it.copy(datingSameCampusOnly = v) } },
                    )
                }
                OutlinedButton(
                    onClick = {
                        showSettings = false
                        viewModel.updatePrivacy { it.copy(datingEnabled = false, datingAgeVerified18Plus = false) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Pause Campus Dating")
                }
            }
        }
    }
}
