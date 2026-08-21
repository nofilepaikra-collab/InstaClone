package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class Post(
    @PrimaryKey val id: String,
    val userId: String,
    val imageUrl: String,
    val caption: String = "",
    val location: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val filterName: String = "Normal",
    val hashtags: String = "", // Comma-separated or space-separated
    val isFlagged: Boolean = false,
    val isRemoved: Boolean = false,
    val moderationNotes: String = ""
)
