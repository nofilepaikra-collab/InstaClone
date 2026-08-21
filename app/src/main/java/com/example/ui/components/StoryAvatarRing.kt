package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.InstaBlue
import com.example.ui.theme.StoryGradientBrush
import com.example.ui.theme.StorySeenGradientBrush

@Composable
fun StoryAvatarRing(
    imageUrl: String,
    username: String,
    hasActiveStory: Boolean,
    isSeen: Boolean = false,
    isCurrentUser: Boolean = false,
    size: Dp = 68.dp,
    onClick: () -> Unit,
    onAddClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp)
            .testTag("story_avatar_${username}")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(size + 8.dp)
        ) {
            val ringBrush: Brush? = when {
                hasActiveStory && !isSeen -> StoryGradientBrush
                hasActiveStory && isSeen -> StorySeenGradientBrush
                else -> null
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(size + 6.dp)
                    .then(
                        if (ringBrush != null) {
                            Modifier
                                .clip(CircleShape)
                                .background(ringBrush)
                                .padding(2.5.dp)
                        } else {
                            Modifier
                        }
                    )
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(if (ringBrush != null) 2.dp else 0.dp)
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "$username profile picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(size)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }

            // Plus icon badge for current user add story
            if (isCurrentUser) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 2.dp, bottom = 2.dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(InstaBlue)
                        .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                        .clickable { onAddClick?.invoke() ?: onClick() }
                        .testTag("add_story_badge_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add story",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (isCurrentUser) "Your story" else username,
            fontSize = 11.sp,
            fontWeight = if (!isSeen && hasActiveStory) FontWeight.Medium else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.size(width = size + 10.dp, height = 16.dp)
        )
    }
}
