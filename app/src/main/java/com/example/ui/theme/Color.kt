package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Instagram Signature Brand Colors
val InstaPurple = Color(0xFF833AB4)
val InstaPink = Color(0xFFC13584)
val InstaRed = Color(0xFFE1306C)
val InstaOrange = Color(0xFFFD1D1D)
val InstaYellow = Color(0xFFF77737)
val InstaWarmYellow = Color(0xFFFCAF45)

val InstaBlue = Color(0xFF0095F6)
val InstaVerifiedBlue = Color(0xFF1D9BF0)
val InstaHeartRed = Color(0xFFED4956)

// Dark Theme Colors
val DarkBackground = Color(0xFF000000)
val DarkSurface = Color(0xFF121212)
val DarkSurfaceVariant = Color(0xFF1E1E1E)
val DarkBorder = Color(0xFF262626)
val DarkTextPrimary = Color(0xFFFFFFFF)
val DarkTextSecondary = Color(0xFFA8A8A8)
val DarkChatBubble = Color(0xFF262626)

// Light Theme Colors
val LightBackground = Color(0xFFFFFFFF)
val LightSurface = Color(0xFFFAFAFA)
val LightSurfaceVariant = Color(0xFFF0F2F5)
val LightBorder = Color(0xFFDBDBDB)
val LightTextPrimary = Color(0xFF000000)
val LightTextSecondary = Color(0xFF737373)
val LightChatBubble = Color(0xFFEFEFEF)

// Gradients
val StoryGradientBrush = Brush.linearGradient(
    colors = listOf(
        InstaWarmYellow,
        InstaOrange,
        InstaRed,
        InstaPink,
        InstaPurple
    )
)

val StorySeenGradientBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF666666),
        Color(0xFF888888)
    )
)

val DirectMessageGradientBrush = Brush.linearGradient(
    colors = listOf(
        Color(0xFF6B11FF),
        Color(0xFF0072FF)
    )
)
