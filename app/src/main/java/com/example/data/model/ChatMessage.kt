package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class MessageType {
    TEXT,
    PHOTO,
    STORY_REPLY,
    VOICE_NOTE,
    POST_SHARE
}

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey val id: String,
    val conversationId: String,
    val senderId: String,
    val receiverId: String,
    val text: String = "",
    val mediaUrl: String = "",
    val messageType: MessageType = MessageType.TEXT,
    val storyId: String = "",
    val sharedPostId: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isLiked: Boolean = false,
    val isRead: Boolean = false
)
