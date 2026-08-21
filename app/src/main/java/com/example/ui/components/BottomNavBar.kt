package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.User
import com.example.ui.viewmodel.Screen

@Composable
fun InstagramBottomNavBar(
    currentScreen: Screen,
    currentUser: User?,
    onNavigate: (Screen) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(MaterialTheme.colorScheme.background)
            .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Feed Tab
        Box(
            modifier = Modifier
                .clickable { onNavigate(Screen.Feed) }
                .padding(8.dp)
                .testTag("nav_feed_tab")
        ) {
            Icon(
                imageVector = if (currentScreen is Screen.Feed) Icons.Filled.Home else Icons.Outlined.Home,
                contentDescription = "Feed",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(28.dp)
            )
        }

        // Explore Tab
        Box(
            modifier = Modifier
                .clickable { onNavigate(Screen.Explore) }
                .padding(8.dp)
                .testTag("nav_explore_tab")
        ) {
            Icon(
                imageVector = if (currentScreen is Screen.Explore) Icons.Filled.Search else Icons.Outlined.Search,
                contentDescription = "Explore",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(26.dp)
            )
        }

        // Create Post Tab
        Box(
            modifier = Modifier
                .clickable { onNavigate(Screen.CreatePost) }
                .padding(8.dp)
                .testTag("nav_create_tab")
        ) {
            Icon(
                imageVector = Icons.Outlined.AddBox,
                contentDescription = "Create",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(28.dp)
            )
        }

        // Reels / Explore Video Shortcut
        Box(
            modifier = Modifier
                .clickable { onNavigate(Screen.Explore) }
                .padding(8.dp)
                .testTag("nav_reels_tab")
        ) {
            Icon(
                imageVector = Icons.Outlined.VideoLibrary,
                contentDescription = "Reels",
                tint = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.size(26.dp)
            )
        }

        // Profile Tab
        Box(
            modifier = Modifier
                .clickable { onNavigate(Screen.Profile) }
                .padding(8.dp)
                .testTag("nav_profile_tab")
        ) {
            val isProfile = currentScreen is Screen.Profile
            AsyncImage(
                model = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100",
                contentDescription = "Profile",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .then(
                        if (isProfile) {
                            Modifier.border(2.dp, MaterialTheme.colorScheme.onBackground, CircleShape)
                        } else {
                            Modifier
                        }
                    )
            )
        }
    }
}
