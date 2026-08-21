package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AuditLog
import com.example.data.model.ChatMessage
import com.example.data.model.Comment
import com.example.data.model.Conversation
import com.example.data.model.MessageType
import com.example.data.model.ModerationReport
import com.example.data.model.Post
import com.example.data.model.ReportStatus
import com.example.data.model.ReportTargetType
import com.example.data.model.Story
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.data.repository.InstagramRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class Screen {
    object Feed : Screen()
    object Explore : Screen()
    object CreatePost : Screen()
    object Messages : Screen()
    data class ChatDetail(val conversationId: String, val otherUserId: String) : Screen()
    object Profile : Screen()
    data class UserProfile(val userId: String) : Screen()
    data class StoryViewer(val startingUserId: String) : Screen()
    object StoryCreator : Screen()
    object AdminPanel : Screen()
    data class PostDetail(val postId: String) : Screen()
}

class InstagramViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val repository = InstagramRepository(db)

    // Navigation State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Feed)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Active Logged In User
    val currentUserId = MutableStateFlow("user_me")
    val currentUser: StateFlow<User?> = repository.getUser("user_me").stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    // Users
    val allUsers: StateFlow<List<User>> = repository.allUsers.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Feed Posts
    val feedPosts: StateFlow<List<Post>> = repository.feedPosts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val savedPosts: StateFlow<List<Post>> = repository.savedPosts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val likedPosts: StateFlow<List<Post>> = repository.likedPosts.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Stories
    val activeStories: StateFlow<List<Story>> = repository.getActiveStories().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Conversations & Messages
    val conversations: StateFlow<List<Conversation>> = repository.allConversations.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val unreadMessageCount: StateFlow<Int> = repository.getUnreadCount("user_me").stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    // Moderation & Admin
    val allReports: StateFlow<List<ModerationReport>> = repository.allReports.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val pendingReportCount: StateFlow<Int> = repository.pendingReportCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    val auditLogs: StateFlow<List<AuditLog>> = repository.auditLogs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Explore & Search
    val searchQuery = MutableStateFlow("")
    val selectedExploreCategory = MutableStateFlow("For You")

    // Double tap heart animation trigger map (postId -> timestamp)
    private val _likedAnimations = MutableStateFlow<Map<String, Long>>(emptyMap())
    val likedAnimations: StateFlow<Map<String, Long>> = _likedAnimations.asStateFlow()

    // Dialogs & Sheets
    val activeCommentPostId = MutableStateFlow<String?>(null)
    val activeSharePost = MutableStateFlow<Post?>(null)
    val activeReportTarget = MutableStateFlow<Triple<ReportTargetType, String, String>?>(null) // (type, id, ownerUserId)
    val toastMessage = MutableStateFlow<String?>(null)

    // Navigation Methods
    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }

    fun navigateBack() {
        _currentScreen.value = when (_currentScreen.value) {
            is Screen.ChatDetail -> Screen.Messages
            is Screen.StoryViewer, is Screen.StoryCreator, is Screen.PostDetail -> Screen.Feed
            is Screen.UserProfile -> Screen.Explore
            is Screen.AdminPanel -> Screen.Profile
            else -> Screen.Feed
        }
    }

    fun showToast(msg: String) {
        toastMessage.value = msg
    }

    fun clearToast() {
        toastMessage.value = null
    }

    // Switch active user session (useful to test admin vs regular user)
    fun switchUser(userId: String) {
        currentUserId.value = userId
        showToast("Switched active user session to $userId")
    }

    // --- Post Actions ---
    fun togglePostLike(post: Post, isDoubleTap: Boolean = false) {
        viewModelScope.launch {
            if (isDoubleTap) {
                _likedAnimations.value = _likedAnimations.value + (post.id to System.currentTimeMillis())
                if (!post.isLiked) {
                    repository.togglePostLike(post.id, false)
                }
            } else {
                repository.togglePostLike(post.id, post.isLiked)
            }
        }
    }

    fun togglePostSave(post: Post) {
        viewModelScope.launch {
            repository.togglePostSave(post.id, post.isSaved)
            showToast(if (post.isSaved) "Removed from Saved" else "Saved to collection")
        }
    }

    fun deletePost(postId: String) {
        viewModelScope.launch {
            repository.deletePost(postId)
            showToast("Post deleted")
        }
    }

    fun createPost(
        imageUrl: String,
        caption: String,
        location: String,
        filterName: String,
        hashtags: String
    ) {
        viewModelScope.launch {
            repository.createPost(
                userId = currentUserId.value,
                imageUrl = imageUrl,
                caption = caption,
                location = location,
                filterName = filterName,
                hashtags = hashtags
            )
            showToast("Post published to feed! ✨")
            navigateTo(Screen.Feed)
        }
    }

    // --- Story Actions ---
    fun createStory(
        mediaUrl: String,
        caption: String,
        filterName: String,
        stickerText: String,
        musicTrack: String
    ) {
        viewModelScope.launch {
            repository.createStory(
                userId = currentUserId.value,
                mediaUrl = mediaUrl,
                caption = caption,
                filterName = filterName,
                stickerText = stickerText,
                musicTrack = musicTrack
            )
            showToast("Story shared! 🌟")
            navigateTo(Screen.Feed)
        }
    }

    fun markStorySeen(storyId: String) {
        viewModelScope.launch {
            repository.markStorySeen(storyId)
        }
    }

    fun deleteStory(storyId: String) {
        viewModelScope.launch {
            repository.deleteStory(storyId)
            showToast("Story deleted")
        }
    }

    fun replyToStory(story: Story, replyText: String) {
        viewModelScope.launch {
            val conv = repository.getOrCreateConversation(currentUserId.value, story.userId)
            repository.sendMessage(
                conversationId = conv.id,
                senderId = currentUserId.value,
                receiverId = story.userId,
                text = replyText,
                mediaUrl = story.mediaUrl,
                messageType = MessageType.STORY_REPLY,
                storyId = story.id
            )
            showToast("Reply sent to @${story.userId} in Direct")
        }
    }

    // --- Comment Actions ---
    fun getCommentsForPost(postId: String) = repository.getComments(postId)

    fun addComment(postId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.addComment(postId, currentUserId.value, text.trim())
        }
    }

    fun toggleCommentLike(comment: Comment) {
        viewModelScope.launch {
            repository.toggleCommentLike(comment.id, comment.isLiked)
        }
    }

    // --- Direct Messaging Actions ---
    fun openOrCreateChat(otherUserId: String) {
        viewModelScope.launch {
            val conv = repository.getOrCreateConversation(currentUserId.value, otherUserId)
            repository.markMessagesRead(conv.id, currentUserId.value)
            navigateTo(Screen.ChatDetail(conv.id, otherUserId))
        }
    }

    fun sendTextMessage(conversationId: String, receiverId: String, text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.sendMessage(
                conversationId = conversationId,
                senderId = currentUserId.value,
                receiverId = receiverId,
                text = text.trim(),
                messageType = MessageType.TEXT
            )
        }
    }

    fun sendPhotoMessage(conversationId: String, receiverId: String, imageUrl: String) {
        viewModelScope.launch {
            repository.sendMessage(
                conversationId = conversationId,
                senderId = currentUserId.value,
                receiverId = receiverId,
                text = "Photo",
                mediaUrl = imageUrl,
                messageType = MessageType.PHOTO
            )
            showToast("Photo sent in direct message")
        }
    }

    fun sendVoiceMessage(conversationId: String, receiverId: String) {
        viewModelScope.launch {
            repository.sendMessage(
                conversationId = conversationId,
                senderId = currentUserId.value,
                receiverId = receiverId,
                text = "Voice message (0:15)",
                messageType = MessageType.VOICE_NOTE
            )
            showToast("Voice message sent 🎤")
        }
    }

    fun sharePostToUser(post: Post, recipientUserId: String) {
        viewModelScope.launch {
            val conv = repository.getOrCreateConversation(currentUserId.value, recipientUserId)
            repository.sendMessage(
                conversationId = conv.id,
                senderId = currentUserId.value,
                receiverId = recipientUserId,
                text = "Check out this post by @${post.userId}",
                mediaUrl = post.imageUrl,
                messageType = MessageType.POST_SHARE,
                sharedPostId = post.id
            )
            activeSharePost.value = null
            showToast("Post shared via Direct!")
        }
    }

    fun toggleMessageLike(messageId: String) {
        viewModelScope.launch {
            repository.toggleMessageLike(messageId)
        }
    }

    fun markMessagesRead(conversationId: String) {
        viewModelScope.launch {
            repository.markMessagesRead(conversationId, currentUserId.value)
        }
    }

    // --- Moderation & Reporting ---
    fun reportContent(
        targetType: ReportTargetType,
        targetId: String,
        targetUserId: String,
        reason: String
    ) {
        viewModelScope.launch {
            repository.submitReport(
                targetType = targetType,
                targetId = targetId,
                targetUserId = targetUserId,
                reporterUserId = currentUserId.value,
                reason = reason
            )
            activeReportTarget.value = null
            showToast("Report submitted to moderation queue. Thank you for keeping our community safe.")
        }
    }

    // Admin Panel Actions
    fun resolveReport(
        reportId: String,
        action: String, // "REMOVE", "DISMISS", "WARN_USER", "BAN_USER"
        notes: String
    ) {
        viewModelScope.launch {
            val user = currentUser.value
            val adminName = user?.username ?: "admin"
            repository.resolveReport(
                reportId = reportId,
                action = action,
                adminId = currentUserId.value,
                adminUsername = adminName,
                notes = notes
            )
            showToast("Report marked as $action")
        }
    }

    fun adminToggleUserBan(user: User) {
        viewModelScope.launch {
            val admin = currentUser.value
            val adminName = admin?.username ?: "admin"
            repository.toggleUserBan(user.id, !user.isBanned, adminName)
            showToast(if (!user.isBanned) "User ${user.username} has been banned" else "User ${user.username} ban removed")
        }
    }

    fun adminToggleUserVerification(user: User) {
        viewModelScope.launch {
            val admin = currentUser.value
            val adminName = admin?.username ?: "admin"
            repository.toggleUserVerification(user.id, !user.isVerified, adminName)
            showToast("Verification badge updated for @${user.username}")
        }
    }

    fun adminChangeUserRole(user: User, newRole: UserRole) {
        viewModelScope.launch {
            val admin = currentUser.value
            val adminName = admin?.username ?: "admin"
            repository.updateUserRole(user.id, newRole, adminName)
            showToast("Role for @${user.username} updated to ${newRole.name}")
        }
    }

    fun adminRemoveContentDirectly(targetType: ReportTargetType, targetId: String, reason: String) {
        viewModelScope.launch {
            val admin = currentUser.value
            val adminName = admin?.username ?: "admin"
            repository.removeContentDirectly(targetType, targetId, adminName, reason)
            showToast("Content removed by admin")
        }
    }

    fun toggleFollow(user: User) {
        viewModelScope.launch {
            repository.toggleFollow(user.id, user.isFollowing)
            showToast(if (user.isFollowing) "Unfollowed @${user.username}" else "Following @${user.username}")
        }
    }

    fun updateUserBioAndName(name: String, bio: String, website: String, avatarUrl: String) {
        viewModelScope.launch {
            val curr = currentUser.value ?: return@launch
            val updated = curr.copy(
                displayName = name,
                bio = bio,
                website = website,
                avatarUrl = if (avatarUrl.isNotBlank()) avatarUrl else curr.avatarUrl
            )
            repository.updateUserProfile(updated)
            showToast("Profile updated successfully")
        }
    }
}
