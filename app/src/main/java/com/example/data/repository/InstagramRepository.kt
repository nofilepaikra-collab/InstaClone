package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.model.AIRiskLevel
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.UUID

class InstagramRepository(private val db: AppDatabase) {

    private val userDao = db.userDao()
    private val postDao = db.postDao()
    private val storyDao = db.storyDao()
    private val commentDao = db.commentDao()
    private val chatDao = db.chatDao()
    private val moderationDao = db.moderationDao()

    init {
        // Initialize default seed data if DB is empty
        CoroutineScope(Dispatchers.IO).launch {
            seedInitialDataIfNeeded()
        }
    }

    // --- Users ---
    val allUsers: Flow<List<User>> = userDao.getAllUsers()
    val userCount: Flow<Int> = userDao.getUserCount()
    val bannedUserCount: Flow<Int> = userDao.getBannedUserCount()

    fun getUser(userId: String): Flow<User?> = userDao.getUserById(userId)
    suspend fun getUserSync(userId: String): User? = userDao.getUserByIdSync(userId)
    fun searchUsers(query: String): Flow<List<User>> = userDao.searchUsers(query)

    suspend fun updateUserProfile(user: User) = userDao.updateUser(user)
    suspend fun toggleUserBan(userId: String, isBanned: Boolean, adminName: String) {
        userDao.updateUserBanStatus(userId, isBanned)
        logAudit(
            adminName,
            if (isBanned) "BAN_USER" else "UNBAN_USER",
            "User ID: $userId",
            "Updated user ban status to $isBanned"
        )
    }

    suspend fun toggleUserVerification(userId: String, isVerified: Boolean, adminName: String) {
        userDao.updateUserVerification(userId, isVerified)
        logAudit(
            adminName,
            if (isVerified) "VERIFY_USER" else "UNVERIFY_USER",
            "User ID: $userId",
            "Updated verification badge to $isVerified"
        )
    }

    suspend fun updateUserRole(userId: String, role: UserRole, adminName: String) {
        userDao.updateUserRole(userId, role)
        logAudit(
            adminName,
            "CHANGE_ROLE",
            "User ID: $userId",
            "Assigned new role: ${role.name}"
        )
    }

    suspend fun toggleFollow(userId: String, currentFollowState: Boolean) {
        val delta = if (currentFollowState) -1 else 1
        userDao.updateFollowStatus(userId, !currentFollowState, delta)
    }

    // --- Posts ---
    val feedPosts: Flow<List<Post>> = postDao.getActiveFeedPosts()
    val allPostsAdmin: Flow<List<Post>> = postDao.getAllPostsAdmin()
    val savedPosts: Flow<List<Post>> = postDao.getSavedPosts()
    val likedPosts: Flow<List<Post>> = postDao.getLikedPosts()
    val flaggedPosts: Flow<List<Post>> = postDao.getFlaggedPosts()
    val activePostCount: Flow<Int> = postDao.getActivePostCount()

    fun getPost(postId: String): Flow<Post?> = postDao.getPostById(postId)
    suspend fun getPostSync(postId: String): Post? = postDao.getPostByIdSync(postId)
    fun getPostsByUser(userId: String): Flow<List<Post>> = postDao.getPostsByUserId(userId)
    fun searchPosts(query: String): Flow<List<Post>> = postDao.searchPosts(query)

    suspend fun createPost(
        userId: String,
        imageUrl: String,
        caption: String,
        location: String,
        filterName: String,
        hashtags: String
    ): Post {
        val newPost = Post(
            id = "post_${UUID.randomUUID()}",
            userId = userId,
            imageUrl = imageUrl,
            caption = caption,
            location = location,
            timestamp = System.currentTimeMillis(),
            filterName = filterName,
            hashtags = hashtags
        )
        postDao.insertPost(newPost)
        return newPost
    }

    suspend fun togglePostLike(postId: String, isLiked: Boolean) {
        val delta = if (isLiked) -1 else 1
        postDao.toggleLike(postId, !isLiked, delta)
    }

    suspend fun togglePostSave(postId: String, isSaved: Boolean) {
        postDao.toggleSave(postId, !isSaved)
    }

    suspend fun deletePost(postId: String) {
        postDao.deletePost(postId)
    }

    // --- Stories ---
    fun getActiveStories(): Flow<List<Story>> = storyDao.getActiveStories(System.currentTimeMillis())
    val allStoriesAdmin: Flow<List<Story>> = storyDao.getAllStoriesAdmin()
    fun getStoriesByUser(userId: String): Flow<List<Story>> = storyDao.getStoriesByUserId(userId, System.currentTimeMillis())
    fun getActiveStoryCount(): Flow<Int> = storyDao.getActiveStoryCount(System.currentTimeMillis())

    suspend fun createStory(
        userId: String,
        mediaUrl: String,
        caption: String,
        filterName: String,
        stickerText: String,
        musicTrack: String
    ): Story {
        val newStory = Story(
            id = "story_${UUID.randomUUID()}",
            userId = userId,
            mediaUrl = mediaUrl,
            caption = caption,
            timestamp = System.currentTimeMillis(),
            expiresAt = System.currentTimeMillis() + 24 * 60 * 60 * 1000,
            filterName = filterName,
            stickerText = stickerText,
            musicTrack = musicTrack
        )
        storyDao.insertStory(newStory)
        return newStory
    }

    suspend fun markStorySeen(storyId: String) {
        storyDao.markAsSeen(storyId)
    }

    suspend fun deleteStory(storyId: String) {
        storyDao.deleteStory(storyId)
    }

    // --- Comments ---
    fun getComments(postId: String): Flow<List<Comment>> = commentDao.getCommentsForPost(postId)
    val allCommentsAdmin: Flow<List<Comment>> = commentDao.getAllCommentsAdmin()

    suspend fun addComment(postId: String, userId: String, text: String): Comment {
        val newComment = Comment(
            id = "cmt_${UUID.randomUUID()}",
            postId = postId,
            userId = userId,
            text = text,
            timestamp = System.currentTimeMillis()
        )
        commentDao.insertComment(newComment)
        postDao.incrementCommentCount(postId)
        return newComment
    }

    suspend fun toggleCommentLike(commentId: String, isLiked: Boolean) {
        val delta = if (isLiked) -1 else 1
        commentDao.toggleLike(commentId, !isLiked, delta)
    }

    suspend fun deleteComment(commentId: String) {
        commentDao.deleteComment(commentId)
    }

    // --- Chat & Real-Time Messaging ---
    val allConversations: Flow<List<Conversation>> = chatDao.getAllConversations()

    fun getConversation(conversationId: String): Flow<Conversation?> = chatDao.getConversationById(conversationId)
    fun getMessages(conversationId: String): Flow<List<ChatMessage>> = chatDao.getMessagesForConversation(conversationId)
    fun getUnreadCount(userId: String): Flow<Int> = chatDao.getUnreadMessageCount(userId)

    suspend fun getOrCreateConversation(user1: String, user2: String): Conversation {
        val existing = chatDao.findConversationBetween(user1, user2)
        if (existing != null) return existing

        val newConv = Conversation(
            id = "conv_${UUID.randomUUID()}",
            participant1Id = user1,
            participant2Id = user2,
            lastMessage = "Started a conversation",
            lastTimestamp = System.currentTimeMillis()
        )
        chatDao.insertConversation(newConv)
        return newConv
    }

    suspend fun sendMessage(
        conversationId: String,
        senderId: String,
        receiverId: String,
        text: String,
        mediaUrl: String = "",
        messageType: MessageType = MessageType.TEXT,
        storyId: String = "",
        sharedPostId: String = ""
    ): ChatMessage {
        val msg = ChatMessage(
            id = "msg_${UUID.randomUUID()}",
            conversationId = conversationId,
            senderId = senderId,
            receiverId = receiverId,
            text = text,
            mediaUrl = mediaUrl,
            messageType = messageType,
            storyId = storyId,
            sharedPostId = sharedPostId,
            timestamp = System.currentTimeMillis(),
            isRead = false
        )
        chatDao.insertMessage(msg)
        val preview = when (messageType) {
            MessageType.PHOTO -> "📷 Sent a photo"
            MessageType.VOICE_NOTE -> "🎤 Voice message (0:15)"
            MessageType.STORY_REPLY -> "Replied to story: $text"
            MessageType.POST_SHARE -> "Shared a post"
            else -> text
        }
        chatDao.updateLastMessage(conversationId, preview, System.currentTimeMillis())
        return msg
    }

    suspend fun toggleMessageLike(messageId: String) {
        chatDao.toggleMessageLike(messageId)
    }

    suspend fun markMessagesRead(conversationId: String, userId: String) {
        chatDao.markMessagesAsRead(conversationId, userId)
    }

    // --- Moderation & Admin Actions ---
    val allReports: Flow<List<ModerationReport>> = moderationDao.getAllReports()
    val pendingReportCount: Flow<Int> = moderationDao.getPendingReportCount()
    val auditLogs: Flow<List<AuditLog>> = moderationDao.getAllAuditLogs()

    fun getReportsByStatus(status: ReportStatus): Flow<List<ModerationReport>> =
        moderationDao.getReportsByStatus(status)

    suspend fun submitReport(
        targetType: ReportTargetType,
        targetId: String,
        targetUserId: String,
        reporterUserId: String,
        reason: String
    ): ModerationReport {
        // Compute AI Risk assessment automatically based on reason keywords
        val lowerReason = reason.lowercase()
        val (riskLevel, aiAnalysis) = when {
            lowerReason.contains("hate") || lowerReason.contains("violence") || lowerReason.contains("threat") || lowerReason.contains("harassment") ->
                AIRiskLevel.HIGH to "High risk: Content contains potential policy violation related to safety or harassment."
            lowerReason.contains("spam") || lowerReason.contains("scam") || lowerReason.contains("fake") || lowerReason.contains("copyright") ->
                AIRiskLevel.MEDIUM to "Medium risk: Flagged for authenticity or intellectual property review."
            else ->
                AIRiskLevel.LOW to "Low risk: User reported for minor content concern. Standard review suggested."
        }

        val report = ModerationReport(
            id = "rep_${UUID.randomUUID()}",
            targetType = targetType,
            targetId = targetId,
            targetUserId = targetUserId,
            reporterUserId = reporterUserId,
            reason = reason,
            timestamp = System.currentTimeMillis(),
            status = ReportStatus.PENDING,
            aiRiskLevel = riskLevel,
            aiAnalysis = aiAnalysis
        )
        moderationDao.insertReport(report)

        // Mark target item as flagged
        when (targetType) {
            ReportTargetType.POST -> postDao.setFlagged(targetId, true)
            ReportTargetType.STORY -> storyDao.setFlagged(targetId, true)
            ReportTargetType.COMMENT -> commentDao.setFlagged(targetId, true)
            ReportTargetType.USER -> {}
        }
        return report
    }

    suspend fun resolveReport(
        reportId: String,
        action: String, // "REMOVE", "DISMISS", "WARN_USER", "BAN_USER"
        adminId: String,
        adminUsername: String,
        notes: String
    ) {
        val report = moderationDao.getReportById(reportId) ?: return
        val newStatus = if (action == "DISMISS") ReportStatus.DISMISSED else ReportStatus.RESOLVED

        moderationDao.resolveReport(
            reportId = reportId,
            status = newStatus,
            adminId = adminId,
            resolvedAt = System.currentTimeMillis(),
            notes = notes
        )

        when (action) {
            "REMOVE" -> {
                when (report.targetType) {
                    ReportTargetType.POST -> postDao.setRemoved(report.targetId, true, "Removed by moderator: $notes")
                    ReportTargetType.STORY -> storyDao.setRemoved(report.targetId, true)
                    ReportTargetType.COMMENT -> commentDao.setRemoved(report.targetId, true)
                    ReportTargetType.USER -> userDao.updateUserBanStatus(report.targetUserId, true)
                }
                logAudit(adminUsername, "REMOVE_CONTENT", "${report.targetType}: ${report.targetId}", notes)
            }
            "BAN_USER" -> {
                userDao.updateUserBanStatus(report.targetUserId, true)
                logAudit(adminUsername, "BAN_USER", "User: ${report.targetUserId}", "Banned following report $reportId: $notes")
            }
            "DISMISS" -> {
                when (report.targetType) {
                    ReportTargetType.POST -> postDao.setFlagged(report.targetId, false)
                    ReportTargetType.STORY -> storyDao.setFlagged(report.targetId, false)
                    ReportTargetType.COMMENT -> commentDao.setFlagged(report.targetId, false)
                    ReportTargetType.USER -> {}
                }
                logAudit(adminUsername, "DISMISS_REPORT", "Report: $reportId", "Dismissed report: $notes")
            }
            "WARN_USER" -> {
                logAudit(adminUsername, "WARN_USER", "User: ${report.targetUserId}", "Warning issued regarding report $reportId: $notes")
            }
        }
    }

    suspend fun removeContentDirectly(
        targetType: ReportTargetType,
        targetId: String,
        adminUsername: String,
        reason: String
    ) {
        when (targetType) {
            ReportTargetType.POST -> postDao.setRemoved(targetId, true, reason)
            ReportTargetType.STORY -> storyDao.setRemoved(targetId, true)
            ReportTargetType.COMMENT -> commentDao.setRemoved(targetId, true)
            ReportTargetType.USER -> userDao.updateUserBanStatus(targetId, true)
        }
        logAudit(adminUsername, "DIRECT_CONTENT_REMOVAL", "$targetType: $targetId", reason)
    }

    private suspend fun logAudit(
        adminUsername: String,
        actionType: String,
        target: String,
        details: String
    ) {
        moderationDao.insertAuditLog(
            AuditLog(
                adminUsername = adminUsername,
                actionType = actionType,
                targetDescription = target,
                timestamp = System.currentTimeMillis(),
                details = details
            )
        )
    }

    // --- Database Initial Seeder ---
    private suspend fun seedInitialDataIfNeeded() {
        val existingUsers = userDao.getAllUsers().firstOrNull()
        if (!existingUsers.isNullOrEmpty()) return

        val defaultUsers = listOf(
            User(
                id = "user_me",
                username = "alex_visuals",
                displayName = "Alex Rivera",
                avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=500&auto=format&fit=crop&q=80",
                bio = "📸 Visual Storyteller | Travel & Architecture\n✨ Chasing golden hours around the globe",
                website = "alexrivera.photography",
                isVerified = true,
                role = UserRole.ADMIN,
                followersCount = 14200,
                followingCount = 485,
                postsCount = 38
            ),
            User(
                id = "user_sarah",
                username = "sarah_wanders",
                displayName = "Sarah Jenkins",
                avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=500&auto=format&fit=crop&q=80",
                bio = "✈️ 32 countries & counting\n🌿 Plant mom & coffee enthusiast\n📍 Currently in Kyoto 🇯🇵",
                isVerified = true,
                role = UserRole.USER,
                followersCount = 48900,
                followingCount = 612,
                postsCount = 154,
                isFollowing = true
            ),
            User(
                id = "user_tokyo",
                username = "tokyo_cybervibes",
                displayName = "Kenji Sato",
                avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=500&auto=format&fit=crop&q=80",
                bio = "⚡️ Neon aesthetics & night photography\n🎌 Shibuya & Shinjuku alleys",
                isVerified = false,
                role = UserRole.USER,
                followersCount = 8920,
                followingCount = 310,
                postsCount = 92,
                isFollowing = true
            ),
            User(
                id = "user_elena",
                username = "elena_design",
                displayName = "Elena Rostova",
                avatarUrl = "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=500&auto=format&fit=crop&q=80",
                bio = "🎨 Minimalist UI/UX & Interior Design\n🏛️ Studio in Milan",
                isVerified = true,
                role = UserRole.MODERATOR,
                followersCount = 27500,
                followingCount = 420,
                postsCount = 110,
                isFollowing = true
            ),
            User(
                id = "user_marcus",
                username = "marcus_fitness",
                displayName = "Marcus Vance",
                avatarUrl = "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=500&auto=format&fit=crop&q=80",
                bio = "💪 Daily workout motivation & nutrition tips\n🏃‍♂️ Marathoner 42.2km",
                isVerified = false,
                role = UserRole.USER,
                followersCount = 16300,
                followingCount = 280,
                postsCount = 85,
                isFollowing = false
            ),
            User(
                id = "user_spammer",
                username = "crypto_fast_profit",
                displayName = "Instant Crypto Gainz",
                avatarUrl = "https://images.unsplash.com/photo-1622979135225-d2ba269bc1df?w=500&auto=format&fit=crop&q=80",
                bio = "🚀 1000% returns guaranteed! DM to double your Bitcoin now!",
                isVerified = false,
                isBanned = false,
                role = UserRole.USER,
                followersCount = 310,
                followingCount = 4500,
                postsCount = 12
            )
        )
        userDao.insertUsers(defaultUsers)

        val defaultPosts = listOf(
            Post(
                id = "post_1",
                userId = "user_sarah",
                imageUrl = "https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?w=1080&auto=format&fit=crop&q=80",
                caption = "Golden morning light filtering through the ancient bamboo grove in Arashiyama. Peaceful beyond words 🎋✨ #Kyoto #TravelJapan #BambooForest #Wanderlust",
                location = "Arashiyama Bamboo Grove, Kyoto, Japan",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 45, // 45m ago
                likesCount = 1842,
                commentsCount = 28,
                isLiked = true,
                isSaved = true,
                filterName = "Golden Hour",
                hashtags = "#Kyoto, #TravelJapan, #BambooForest, #Wanderlust"
            ),
            Post(
                id = "post_2",
                userId = "user_tokyo",
                imageUrl = "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?w=1080&auto=format&fit=crop&q=80",
                caption = "Rain reflections under neon signs. Shinjuku at 2 AM always hits different 🌧️🏙️⚡️ #TokyoNights #Cyberpunk #StreetPhotography #NeonVibes",
                location = "Shinjuku, Tokyo, Japan",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 180, // 3h ago
                likesCount = 3420,
                commentsCount = 45,
                isLiked = false,
                isSaved = false,
                filterName = "Cyberpunk",
                hashtags = "#TokyoNights, #Cyberpunk, #StreetPhotography, #NeonVibes"
            ),
            Post(
                id = "post_3",
                userId = "user_elena",
                imageUrl = "https://images.unsplash.com/photo-1513694203232-719a280e022f?w=1080&auto=format&fit=crop&q=80",
                caption = "Simplicity is the ultimate sophistication. New ceramic study in natural morning shadow ☕️🏺📐 #InteriorDesign #Minimalism #Architecture #MilanStudio",
                location = "Brera Design District, Milan, Italy",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 360, // 6h ago
                likesCount = 985,
                commentsCount = 14,
                isLiked = true,
                isSaved = false,
                filterName = "Valencia",
                hashtags = "#InteriorDesign, #Minimalism, #Architecture, #MilanStudio"
            ),
            Post(
                id = "post_4",
                userId = "user_me",
                imageUrl = "https://images.unsplash.com/photo-1469854523086-cc02fe5d8800?w=1080&auto=format&fit=crop&q=80",
                caption = "Endless coastal highways and sunset tunes 🚗🌅 Road trip through the Pacific Coast Highway was everything I needed. #PCH #California #SunsetVibes #Photography",
                location = "Big Sur, California",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 720, // 12h ago
                likesCount = 2490,
                commentsCount = 37,
                isLiked = true,
                isSaved = true,
                filterName = "Clarendon",
                hashtags = "#PCH, #California, #SunsetVibes, #Photography"
            ),
            Post(
                id = "post_5",
                userId = "user_spammer",
                imageUrl = "https://images.unsplash.com/photo-1518770660439-4636190af475?w=1080&auto=format&fit=crop&q=80",
                caption = "🚀 Guaranteed 500% ROI in 24 hours! Send $500 Bitcoin get $2500 back instantly. Link in bio click now or miss out! #Crypto #FreeMoney #Wealth",
                location = "Wall Street, New York",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 900,
                likesCount = 3,
                commentsCount = 1,
                isFlagged = true,
                filterName = "Normal",
                hashtags = "#Crypto, #FreeMoney, #Wealth"
            )
        )
        postDao.insertPosts(defaultPosts)

        val defaultStories = listOf(
            Story(
                id = "story_sarah_1",
                userId = "user_sarah",
                mediaUrl = "https://images.unsplash.com/photo-1528164344705-475426879c0d?w=1080&auto=format&fit=crop&q=80",
                caption = "Cherry blossoms in full bloom at Mount Fuji! 🌸🗻",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 90,
                filterName = "Nashville",
                stickerText = "🌸 Spring in Japan 🇯🇵",
                musicTrack = "Lofi Sunset - Tokyo Chill"
            ),
            Story(
                id = "story_tokyo_1",
                userId = "user_tokyo",
                mediaUrl = "https://images.unsplash.com/photo-1542051841857-5f90071e7989?w=1080&auto=format&fit=crop&q=80",
                caption = "Midnight ramen pitstop 🍜🥢",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 150,
                filterName = "Cyberpunk",
                stickerText = "🔥 Late Night Vibes",
                musicTrack = "Midnight City - M83"
            ),
            Story(
                id = "story_elena_1",
                userId = "user_elena",
                mediaUrl = "https://images.unsplash.com/photo-1486406146926-c627a92ad1ab?w=1080&auto=format&fit=crop&q=80",
                caption = "New architectural pavilion opening today in Milan 🏛️",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 240,
                filterName = "Clarendon",
                stickerText = "📍 Milan Design Week",
                musicTrack = "Ludovico Einaudi - Nuvole Bianche"
            )
        )
        storyDao.insertStories(defaultStories)

        val defaultComments = listOf(
            Comment(
                id = "cmt_1",
                postId = "post_1",
                userId = "user_me",
                text = "These colors are breathtaking! Which lens did you use for this shot? 😍",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 30,
                likesCount = 12,
                isLiked = true
            ),
            Comment(
                id = "cmt_2",
                postId = "post_1",
                userId = "user_elena",
                text = "The composition with the light rays is pure magic 🎋✨",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 20,
                likesCount = 6,
                isLiked = false
            ),
            Comment(
                id = "cmt_3",
                postId = "post_2",
                userId = "user_sarah",
                text = "The reflection details in the puddles are crazy good! 🌧️⚡️",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 120,
                likesCount = 8,
                isLiked = true
            )
        )
        commentDao.insertComments(defaultComments)

        // Default Direct Message Conversations
        val conv1 = Conversation(
            id = "conv_sarah_me",
            participant1Id = "user_me",
            participant2Id = "user_sarah",
            lastMessage = "Let me know when you're in town for coffee! ☕️",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 15,
            unreadCount = 1
        )
        val conv2 = Conversation(
            id = "conv_tokyo_me",
            participant1Id = "user_me",
            participant2Id = "user_tokyo",
            lastMessage = "Shared your photo to my story 🔥",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 60,
            unreadCount = 0
        )
        val conv3 = Conversation(
            id = "conv_elena_me",
            participant1Id = "user_me",
            participant2Id = "user_elena",
            lastMessage = "Sent a design proposal draft",
            lastTimestamp = System.currentTimeMillis() - 1000 * 60 * 180,
            unreadCount = 0
        )
        chatDao.insertConversation(conv1)
        chatDao.insertConversation(conv2)
        chatDao.insertConversation(conv3)

        val defaultMessages = listOf(
            ChatMessage(
                id = "msg_1",
                conversationId = "conv_sarah_me",
                senderId = "user_sarah",
                receiverId = "user_me",
                text = "Hey Alex! Loved your Big Sur road trip photos 🌅",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 35,
                isRead = true
            ),
            ChatMessage(
                id = "msg_2",
                conversationId = "conv_sarah_me",
                senderId = "user_me",
                receiverId = "user_sarah",
                text = "Thanks Sarah! Kyoto looks mesmerizing right now with all the cherry blossoms.",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 25,
                isRead = true
            ),
            ChatMessage(
                id = "msg_3",
                conversationId = "conv_sarah_me",
                senderId = "user_sarah",
                receiverId = "user_me",
                text = "Let me know when you're in town for coffee! ☕️",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 15,
                isRead = false
            ),
            ChatMessage(
                id = "msg_4",
                conversationId = "conv_tokyo_me",
                senderId = "user_tokyo",
                receiverId = "user_me",
                text = "Yo Alex, check out the new 35mm lens for street night shots!",
                mediaUrl = "https://images.unsplash.com/photo-1503899036084-c55cdd92da26?w=500&auto=format&fit=crop&q=80",
                messageType = MessageType.PHOTO,
                timestamp = System.currentTimeMillis() - 1000 * 60 * 90,
                isRead = true,
                isLiked = true
            )
        )
        chatDao.insertMessages(defaultMessages)

        // Seed Moderation Reports
        val defaultReports = listOf(
            ModerationReport(
                id = "rep_101",
                targetType = ReportTargetType.POST,
                targetId = "post_5",
                targetUserId = "user_spammer",
                reporterUserId = "user_sarah",
                reason = "Financial scam and phishing crypto spam in caption.",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 60,
                status = ReportStatus.PENDING,
                aiRiskLevel = AIRiskLevel.HIGH,
                aiAnalysis = "High probability of deceptive financial fraud / unauthorized promotion. Automated recommendation: Remove content and restrict user."
            ),
            ModerationReport(
                id = "rep_102",
                targetType = ReportTargetType.USER,
                targetId = "user_spammer",
                targetUserId = "user_spammer",
                reporterUserId = "user_elena",
                reason = "Fake bot account sending mass spam links via profile website.",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 120,
                status = ReportStatus.PENDING,
                aiRiskLevel = AIRiskLevel.HIGH,
                aiAnalysis = "High bot activity score detected. Repetitive suspicious URLs identified."
            )
        )
        moderationDao.insertReports(defaultReports)

        // Seed Audit Logs
        val defaultAuditLogs = listOf(
            AuditLog(
                adminUsername = "admin_system",
                actionType = "SYSTEM_INITIALIZE",
                targetDescription = "Instagram Platform Core",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 300,
                details = "Database schema v1.0 provisioned with auto-moderation heuristics and Room storage."
            ),
            AuditLog(
                adminUsername = "admin_system",
                actionType = "VERIFY_USER",
                targetDescription = "User: alex_visuals",
                timestamp = System.currentTimeMillis() - 1000 * 60 * 200,
                details = "Granted verified blue checkmark status to primary creator profile."
            )
        )
        defaultAuditLogs.forEach { moderationDao.insertAuditLog(it) }
    }
}
