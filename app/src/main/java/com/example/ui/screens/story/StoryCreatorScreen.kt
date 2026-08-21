package com.example.ui.screens.story

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.filters.ImageFilterEngine
import com.example.ui.screens.create.SamplePresetPhotos
import com.example.ui.theme.InstaBlue
import com.example.ui.theme.StoryGradientBrush

val StoryStickerOptions = listOf(
    "🔥 Fire Vibes",
    "📍 Tokyo, Japan 🇯🇵",
    "✨ Golden Hour",
    "🌸 Spring Blossom",
    "☕️ Coffee Mood",
    "🏖️ Beach Day"
)

val MusicTrackOptions = listOf(
    "Lofi Sunset - Tokyo Chill",
    "Golden Hour - JVKE",
    "Midnight City - M83",
    "Ludovico Einaudi - Nuvole Bianche"
)

@Composable
fun StoryCreatorScreen(
    onClose: () -> Unit,
    onPublishStory: (mediaUrl: String, caption: String, filterName: String, stickerText: String, musicTrack: String) -> Unit
) {
    var selectedMediaUrl by remember { mutableStateOf(SamplePresetPhotos[1].first) }
    var selectedFilter by remember { mutableStateOf(ImageFilterEngine.Nashville) }
    var selectedSticker by remember { mutableStateOf(StoryStickerOptions[0]) }
    var selectedMusic by remember { mutableStateOf(MusicTrackOptions[0]) }
    var captionText by remember { mutableStateOf("") }

    val activeColorFilter = remember(selectedFilter.name) {
        ImageFilterEngine.getColorFilter(selectedFilter.name)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("story_creator_screen")
    ) {
        // Story Background
        AsyncImage(
            model = selectedMediaUrl,
            contentDescription = "Story Background",
            contentScale = ContentScale.Crop,
            colorFilter = activeColorFilter,
            modifier = Modifier.fillMaxSize()
        )

        // Top Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .testTag("story_creator_close_button")
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }

            // Top Music Tag badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.MusicNote, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(selectedMusic, color = Color.White, fontSize = 11.sp, maxLines = 1)
                }
            }
        }

        // Center Overlay Preview (Stickers & Caption)
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (selectedSticker.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black.copy(alpha = 0.7f))
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = selectedSticker,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }
            }

            if (captionText.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White.copy(alpha = 0.9f))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = captionText,
                        color = Color.Black,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // Bottom Controls Container
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    androidx.compose.ui.graphics.Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.9f))
                    )
                )
                .padding(16.dp)
        ) {
            // Photos Carousel
            LazyRow(
                contentPadding = PaddingValues(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(SamplePresetPhotos) { (url, _) ->
                    val isSelected = selectedMediaUrl == url
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(2.dp, if (isSelected) InstaBlue else Color.Transparent, RoundedCornerShape(8.dp))
                            .clickable { selectedMediaUrl = url }
                    ) {
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sticker Selector
            LazyRow(
                contentPadding = PaddingValues(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(StoryStickerOptions) { sticker ->
                    FilterChip(
                        selected = selectedSticker == sticker,
                        onClick = { selectedSticker = sticker },
                        label = { Text(sticker, fontSize = 11.sp) }
                    )
                }
            }

            // Music Selector
            LazyRow(
                contentPadding = PaddingValues(horizontal = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(MusicTrackOptions) { track ->
                    FilterChip(
                        selected = selectedMusic == track,
                        onClick = { selectedMusic = track },
                        label = { Text("🎵 " + track.take(18) + "...", fontSize = 10.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Text input
            OutlinedTextField(
                value = captionText,
                onValueChange = { captionText = it },
                placeholder = { Text("Add text to your story...", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp) },
                shape = RoundedCornerShape(20.dp),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("story_creator_caption_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Share Story Button
            Button(
                onClick = {
                    onPublishStory(
                        selectedMediaUrl,
                        captionText,
                        selectedFilter.name,
                        selectedSticker,
                        selectedMusic
                    )
                },
                shape = RoundedCornerShape(24.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("share_story_submit_button")
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(StoryGradientBrush)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Your Story", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 15.sp)
                }
            }
        }
    }
}
