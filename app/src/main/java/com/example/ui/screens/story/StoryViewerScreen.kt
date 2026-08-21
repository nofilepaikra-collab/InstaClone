package com.example.ui.screens.story

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.ReportTargetType
import com.example.data.model.Story
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.ui.components.getTimeAgo
import com.example.ui.filters.ImageFilterEngine
import com.example.ui.theme.InstaHeartRed
import kotlinx.coroutines.delay

@Composable
fun StoryViewerScreen(
    initialUserId: String,
    stories: List<Story>,
    allUsers: List<User>,
    currentUser: User?,
    onClose: () -> Unit,
    onStorySeen: (String) -> Unit,
    onReplyToStory: (Story, String) -> Unit,
    onReportStory: (Story) -> Unit,
    onDeleteStory: (Story) -> Unit
) {
    val userMap = remember(allUsers) { allUsers.associateBy { it.id } }

    // Filter stories for this user or all active users
    val userStories = remember(stories, initialUserId) {
        val userSpecific = stories.filter { it.userId == initialUserId }
        if (userSpecific.isNotEmpty()) userSpecific else stories
    }

    if (userStories.isEmpty()) {
        LaunchedEffect(Unit) { onClose() }
        return
    }

    var currentIndex by remember { mutableIntStateOf(0) }
    val currentStory = userStories.getOrNull(currentIndex) ?: userStories.first()
    val author = userMap[currentStory.userId]

    var isPaused by remember { mutableStateOf(false) }
    var replyText by remember { mutableStateOf("") }
    var menuExpanded by remember { mutableStateOf(false) }

    // Progress animation
    val progress = remember(currentIndex) { Animatable(0f) }

    LaunchedEffect(currentStory.id) {
        onStorySeen(currentStory.id)
    }

    LaunchedEffect(currentIndex, isPaused) {
        if (!isPaused) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = ((1f - progress.value) * 4500).toInt(),
                    easing = LinearEasing
                )
            )
            // Advance to next story when progress reaches 100%
            if (currentIndex < userStories.size - 1) {
                currentIndex++
            } else {
                onClose()
            }
        }
    }

    val colorFilter = remember(currentStory.filterName) {
        ImageFilterEngine.getColorFilter(currentStory.filterName)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPaused = true
                        tryAwaitRelease()
                        isPaused = false
                    },
                    onTap = { offset ->
                        val screenWidth = size.width
                        if (offset.x < screenWidth * 0.35f) {
                            // Tap left: previous story
                            if (currentIndex > 0) {
                                currentIndex--
                            }
                        } else {
                            // Tap right: next story
                            if (currentIndex < userStories.size - 1) {
                                currentIndex++
                            } else {
                                onClose()
                            }
                        }
                    }
                )
            }
            .testTag("story_viewer_screen")
    ) {
        // Story Background Image
        AsyncImage(
            model = currentStory.mediaUrl,
            contentDescription = "Story Media",
            contentScale = ContentScale.Crop,
            colorFilter = colorFilter,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay Gradient for header legibility
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.7f), Color.Transparent)
                    )
                )
        )

        // Top Progress Bars & User Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, start = 12.dp, end = 12.dp)
        ) {
            // Segmented Progress Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                userStories.forEachIndexed { index, _ ->
                    val segmentProgress = when {
                        index < currentIndex -> 1f
                        index == currentIndex -> progress.value
                        else -> 0f
                    }
                    LinearProgressIndicator(
                        progress = { segmentProgress },
                        modifier = Modifier
                            .weight(1f)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.35f)
                    )
                }
            }

            // User Info & Close Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = author?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100",
                        contentDescription = author?.username,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = author?.username ?: currentStory.userId,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                        Text(
                            text = getTimeAgo(currentStory.timestamp),
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.75f)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        IconButton(onClick = { menuExpanded = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Options", tint = Color.White)
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Report Story") },
                                onClick = {
                                    menuExpanded = false
                                    onReportStory(currentStory)
                                },
                                leadingIcon = {
                                    Icon(Icons.Outlined.Flag, contentDescription = null, tint = InstaHeartRed)
                                }
                            )
                            if (currentStory.userId == currentUser?.id) {
                                DropdownMenuItem(
                                    text = { Text("Delete Story", color = InstaHeartRed) },
                                    onClick = {
                                        menuExpanded = false
                                        onDeleteStory(currentStory)
                                        onClose()
                                    }
                                )
                            }
                        }
                    }

                    IconButton(onClick = onClose, modifier = Modifier.testTag("story_viewer_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }
            }
        }

        // Story Sticker & Music Pill
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (currentStory.stickerText.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.65f))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = currentStory.stickerText,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (currentStory.musicTrack.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.85f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = currentStory.musicTrack,
                            color = Color.Black,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            if (currentStory.caption.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = currentStory.caption,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Bottom Reply Bar & Quick Emoji Reactions
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                    )
                )
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Quick Emojis
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                listOf("❤️", "🔥", "😂", "😍", "👏", "😮").forEach { emoji ->
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable {
                                onReplyToStory(currentStory, emoji)
                            }
                            .padding(6.dp)
                    ) {
                        Text(text = emoji, fontSize = 22.sp)
                    }
                }
            }

            // Reply input
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = replyText,
                    onValueChange = { replyText = it },
                    placeholder = { Text("Send message...", color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp) },
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("story_reply_input")
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (replyText.isNotBlank()) {
                            onReplyToStory(currentStory, replyText)
                            replyText = ""
                        }
                    },
                    enabled = replyText.isNotBlank(),
                    modifier = Modifier.testTag("story_reply_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send Reply",
                        tint = if (replyText.isNotBlank()) Color.White else Color.Gray
                    )
                }
            }
        }
    }
}
