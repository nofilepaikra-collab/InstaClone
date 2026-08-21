package com.example.ui.screens.create

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddLocation
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.filters.FilterPreset
import com.example.ui.filters.ImageFilterEngine
import com.example.ui.theme.InstaBlue

val SamplePresetPhotos = listOf(
    "https://images.unsplash.com/photo-1506744038136-46273834b3fb?w=1080&auto=format&fit=crop&q=80" to "Yosemite Valley",
    "https://images.unsplash.com/photo-1519501025264-65ba15a82390?w=1080&auto=format&fit=crop&q=80" to "Tokyo Night City",
    "https://images.unsplash.com/photo-1507525428034-b723cf961d3e?w=1080&auto=format&fit=crop&q=80" to "Tropical Sunset Beach",
    "https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=1080&auto=format&fit=crop&q=80" to "Cozy Cafe Interior",
    "https://images.unsplash.com/photo-1470071459604-3b5ec3a7fe05?w=1080&auto=format&fit=crop&q=80" to "Misty Alpine Mountains",
    "https://images.unsplash.com/photo-1492691527719-9d1e07e534b4?w=1080&auto=format&fit=crop&q=80" to "Cinematic Portrait"
)

val PopularHashtags = listOf("#Photography", "#Travel", "#Aesthetic", "#Vibes", "#Art", "#GoldenHour", "#Life", "#OOTD")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    onBack: () -> Unit,
    onPublishPost: (imageUrl: String, caption: String, location: String, filterName: String, hashtags: String) -> Unit
) {
    var selectedImageUrl by remember { mutableStateOf(SamplePresetPhotos[0].first) }
    var selectedFilter by remember { mutableStateOf(ImageFilterEngine.Normal) }
    var captionText by remember { mutableStateOf("") }
    var locationText by remember { mutableStateOf("Big Sur, California") }
    var selectedHashtags by remember { mutableStateOf(setOf("#Photography", "#Aesthetic")) }

    // Adjustment sliders
    var brightness by remember { mutableFloatStateOf(0f) }
    var contrast by remember { mutableFloatStateOf(1f) }
    var saturation by remember { mutableFloatStateOf(1f) }
    var showAdjustments by remember { mutableStateOf(false) }

    val activeColorFilter = remember(selectedFilter.name, brightness, contrast, saturation) {
        ImageFilterEngine.getColorFilter(
            presetName = selectedFilter.name,
            brightness = brightness,
            contrast = contrast,
            saturation = saturation
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("create_post_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }

            Text(
                text = "New Post",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )

            TextButton(
                onClick = {
                    val hashtagsString = selectedHashtags.joinToString(", ")
                    onPublishPost(
                        selectedImageUrl,
                        captionText,
                        locationText,
                        selectedFilter.name,
                        hashtagsString
                    )
                },
                modifier = Modifier.testTag("share_post_header_button")
            ) {
                Text(
                    text = "Share",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = InstaBlue
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Photo Preview with Active Filter
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = selectedImageUrl,
                    contentDescription = "Selected photo",
                    contentScale = ContentScale.Crop,
                    colorFilter = activeColorFilter,
                    modifier = Modifier.fillMaxSize()
                )

                // Toggle Adjustments Button on photo
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                        .clickable { showAdjustments = !showAdjustments }
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Adjust filters",
                        tint = if (showAdjustments) InstaBlue else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Photo Selection Row
            Text(
                text = "Choose Photo",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 12.dp, bottom = 6.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(SamplePresetPhotos) { (url, label) ->
                    val isSelected = selectedImageUrl == url
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) InstaBlue else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedImageUrl = url }
                    ) {
                        AsyncImage(
                            model = url,
                            contentDescription = label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            // Filter Selector Carousel
            Text(
                text = "Filter Studio",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 14.dp, bottom = 6.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("filter_carousel")
            ) {
                items(ImageFilterEngine.allFilters) { filter ->
                    val isSelected = selectedFilter.name == filter.name
                    val thumbFilter = remember(filter.name) {
                        ImageFilterEngine.getColorFilter(filter.name)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable { selectedFilter = filter }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) InstaBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                                    shape = RoundedCornerShape(10.dp)
                                )
                        ) {
                            AsyncImage(
                                model = selectedImageUrl,
                                contentDescription = filter.name,
                                contentScale = ContentScale.Crop,
                                colorFilter = thumbFilter,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = filter.name,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) InstaBlue else MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            // Optional Fine-tuning Sliders (Brightness, Contrast, Saturation)
            if (showAdjustments) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "Fine Tune Adjustments",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Brightness
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Brightness", fontSize = 12.sp)
                        Slider(
                            value = brightness,
                            onValueChange = { brightness = it },
                            valueRange = -40f..40f,
                            colors = SliderDefaults.colors(thumbColor = InstaBlue, activeTrackColor = InstaBlue),
                            modifier = Modifier.width(200.dp)
                        )
                    }

                    // Contrast
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Contrast", fontSize = 12.sp)
                        Slider(
                            value = contrast,
                            onValueChange = { contrast = it },
                            valueRange = 0.7f..1.4f,
                            colors = SliderDefaults.colors(thumbColor = InstaBlue, activeTrackColor = InstaBlue),
                            modifier = Modifier.width(200.dp)
                        )
                    }

                    // Saturation
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Saturation", fontSize = 12.sp)
                        Slider(
                            value = saturation,
                            onValueChange = { saturation = it },
                            valueRange = 0.3f..1.8f,
                            colors = SliderDefaults.colors(thumbColor = InstaBlue, activeTrackColor = InstaBlue),
                            modifier = Modifier.width(200.dp)
                        )
                    }
                }
            }

            // Caption Input
            OutlinedTextField(
                value = captionText,
                onValueChange = { captionText = it },
                placeholder = { Text("Write a captivating caption...") },
                shape = RoundedCornerShape(12.dp),
                minLines = 3,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("create_post_caption_input")
            )

            // Hashtag Pills
            Text(
                text = "Add Hashtags",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 16.dp, top = 6.dp, bottom = 4.dp)
            )

            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(PopularHashtags) { tag ->
                    val isChecked = selectedHashtags.contains(tag)
                    FilterChip(
                        selected = isChecked,
                        onClick = {
                            selectedHashtags = if (isChecked) selectedHashtags - tag else selectedHashtags + tag
                        },
                        label = { Text(tag, fontSize = 12.sp) }
                    )
                }
            }

            // Location Input
            OutlinedTextField(
                value = locationText,
                onValueChange = { locationText = it },
                label = { Text("Add Location") },
                leadingIcon = { Icon(Icons.Default.AddLocation, contentDescription = null, tint = InstaBlue) },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("create_post_location_input")
            )

            // Bottom Publish Button
            Button(
                onClick = {
                    val hashtagsString = selectedHashtags.joinToString(", ")
                    onPublishPost(
                        selectedImageUrl,
                        captionText,
                        locationText,
                        selectedFilter.name,
                        hashtagsString
                    )
                },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = InstaBlue),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(50.dp)
                    .testTag("publish_post_submit_button")
            ) {
                Text("Share Post to Feed", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
