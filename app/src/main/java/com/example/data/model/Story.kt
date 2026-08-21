package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "stories")
data class Story(
    @PrimaryKey val id: String,
    val userId: String,
    val mediaUrl: String,
    val caption: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val expiresAt: Long = System.currentTimeMillis() + 24 * 60 * 60 * 1000,
    val isSeen: Boolean = false,
    val filterName: String = "Normal",
    val stickerText: String = "",
    val musicTrack: String = "",
    val isFlagged: Boolean = false,
    val isRemoved: Boolean = false
)
