package com.example.ui.screens.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.PostType
import com.example.ui.components.InterestTagChip
import com.example.ui.components.UniCard
import com.example.ui.components.UniSubScreenTopBar
import com.example.ui.state.UniViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CreatePostScreen(
    viewModel: UniViewModel,
    onBack: () -> Unit,
    onPublished: () -> Unit,
) {
    var postType by remember { mutableStateOf(PostType.TEXT) }
    var content by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("My Campus") }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    val selectedTags = remember { mutableStateListOf("Campus Life") }
    var pollOption1 by remember { mutableStateOf("") }
    var pollOption2 by remember { mutableStateOf("") }
    var previewMode by remember { mutableStateOf(false) }

    val availableTags = remember {
        listOf("Campus Life", "AI", "Startups", "Study Groups", "Photography", "Food", "Music", "Research", "Gaming")
    }
    val audiences = listOf("My Campus", "My Faculty", "Public UNI")

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            pickedImageUri = uri
            if (uri != null && postType == PostType.TEXT) {
                postType = PostType.IMAGE
            }
        },
    )

    Scaffold(
        topBar = {
            UniSubScreenTopBar(
                title = "Create Post",
                onBack = onBack,
                actions = {
                    Button(
                        onClick = {
                            viewModel.createPost(
                                type = postType,
                                content = content,
                                tags = selectedTags.toList(),
                                audience = audience,
                                pollOptionTexts = listOf(pollOption1, pollOption2),
                                customImageUri = pickedImageUri?.toString(),
                            )
                            onPublished()
                        },
                        enabled = content.isNotBlank() && (postType != PostType.POLL || (pollOption1.isNotBlank() && pollOption2.isNotBlank())),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .testTag("publish_post_button"),
                    ) {
                        Text("Publish")
                    }
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Post type picker
            Text("Post Type", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PostType.entries.forEach { type ->
                    InterestTagChip(
                        label = type.label,
                        selected = postType == type,
                        onClick = { postType = type },
                    )
                }
            }

            if (previewMode) {
                UniCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("PREVIEW · $audience · ${postType.label}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        Text(content.ifBlank { "Your post copy will appear here..." }, style = MaterialTheme.typography.bodyLarge)
                        if (pickedImageUri != null) {
                            Spacer(Modifier.height(10.dp))
                            AsyncImage(
                                model = pickedImageUri,
                                contentDescription = "Selected post image",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 10f)
                                    .clip(MaterialTheme.shapes.medium),
                                contentScale = ContentScale.Crop,
                            )
                        }
                        if (postType == PostType.POLL) {
                            Spacer(Modifier.height(10.dp))
                            Text("• ${pollOption1.ifBlank { "Option 1" }}", style = MaterialTheme.typography.bodyMedium)
                            Text("• ${pollOption2.ifBlank { "Option 2" }}", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    placeholder = {
                        Text(
                            when (postType) {
                                PostType.QUESTION -> "Ask your campus a question..."
                                PostType.ACADEMIC_REQUEST -> "What course or problem set do you need help with?"
                                PostType.POLL -> "Write your poll question..."
                                else -> "Share an update, idea, or campus moment..."
                            },
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("create_post_input"),
                    shape = RoundedCornerShape(16.dp),
                    minLines = 5,
                )

                if (postType == PostType.POLL) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Poll Options", style = MaterialTheme.typography.titleSmall)
                        OutlinedTextField(
                            value = pollOption1,
                            onValueChange = { pollOption1 = it },
                            label = { Text("Option 1") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                        )
                        OutlinedTextField(
                            value = pollOption2,
                            onValueChange = { pollOption2 = it },
                            label = { Text("Option 2") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                        )
                    }
                }

                if (pickedImageUri != null) {
                    AsyncImage(
                        model = pickedImageUri,
                        contentDescription = "Attached photo preview",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clip(MaterialTheme.shapes.medium),
                        contentScale = ContentScale.Crop,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = {
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (pickedImageUri == null) "Add Photo" else "Change Photo")
                    }
                    OutlinedButton(
                        onClick = { previewMode = !previewMode },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Preview")
                    }
                }
            }

            if (previewMode) {
                OutlinedButton(
                    onClick = { previewMode = false },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Back to Edit")
                }
            }

            // Interest tags
            Text("Interest Tags", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                availableTags.forEach { tag ->
                    InterestTagChip(
                        label = tag,
                        selected = selectedTags.contains(tag),
                        onClick = {
                            if (selectedTags.contains(tag)) selectedTags.remove(tag) else selectedTags.add(tag)
                        },
                    )
                }
            }

            // Audience
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Public, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(6.dp))
                Text("Audience", style = MaterialTheme.typography.titleSmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                audiences.forEach { aud ->
                    Surface(
                        onClick = { audience = aud },
                        shape = RoundedCornerShape(50),
                        color = if (audience == aud) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = aud,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (audience == aud) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }
}
