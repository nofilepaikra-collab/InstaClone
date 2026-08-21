package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.data.model.Post
import com.example.data.model.ReportTargetType
import com.example.data.model.Story
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.ui.components.CommentsBottomSheet
import com.example.ui.components.InstagramBottomNavBar
import com.example.ui.components.ReportDialog
import com.example.ui.components.SharePostDialog
import com.example.ui.screens.admin.AdminPanelScreen
import com.example.ui.screens.create.CreatePostScreen
import com.example.ui.screens.explore.ExploreScreen
import com.example.ui.screens.feed.FeedScreen
import com.example.ui.screens.messages.ChatDetailScreen
import com.example.ui.screens.messages.DirectMessagesScreen
import com.example.ui.screens.post.PostDetailScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.profile.UserProfileScreen
import com.example.ui.screens.story.StoryCreatorScreen
import com.example.ui.screens.story.StoryViewerScreen
import com.example.ui.theme.InstagramAppTheme
import com.example.ui.viewmodel.InstagramViewModel
import com.example.ui.viewmodel.Screen

class MainActivity : ComponentActivity() {
    private val viewModel: InstagramViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            InstagramAppTheme {
                InstagramApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun InstagramApp(viewModel: InstagramViewModel) {
    val context = LocalContext.current
    val currentScreen by viewModel.currentScreen.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val allUsers by viewModel.allUsers.collectAsState()
    val feedPosts by viewModel.feedPosts.collectAsState()
    val savedPosts by viewModel.savedPosts.collectAsState()
    val likedPosts by viewModel.likedPosts.collectAsState()
    val activeStories by viewModel.activeStories.collectAsState()
    val conversations by viewModel.conversations.collectAsState()
    val unreadCount by viewModel.unreadMessageCount.collectAsState()
    val reports by viewModel.allReports.collectAsState()
    val pendingReportCount by viewModel.pendingReportCount.collectAsState()
    val auditLogs by viewModel.auditLogs.collectAsState()
    val likedAnimations by viewModel.likedAnimations.collectAsState()

    // Dialog / Sheet states
    val activeCommentPostId by viewModel.activeCommentPostId.collectAsState()
    val activeSharePost by viewModel.activeSharePost.collectAsState()
    val activeReportTarget by viewModel.activeReportTarget.collectAsState()
    val toastMessage by viewModel.toastMessage.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }

    // Display toast message when triggered
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    // Bottom Navigation Bar should be visible on standard tabs
    val showBottomBar = currentScreen is Screen.Feed ||
            currentScreen is Screen.Explore ||
            currentScreen is Screen.Profile

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                InstagramBottomNavBar(
                    currentScreen = currentScreen,
                    currentUser = currentUser,
                    onNavigate = { viewModel.navigateTo(it) }
                )
            }
        },
        modifier = Modifier.fillMaxSize().testTag("instagram_scaffold")
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    is Screen.Feed -> {
                        FeedScreen(
                            posts = feedPosts,
                            stories = activeStories,
                            allUsers = allUsers,
                            currentUser = currentUser,
                            unreadCount = unreadCount,
                            pendingReportsCount = pendingReportCount,
                            likedAnimations = likedAnimations,
                            onNavigate = { viewModel.navigateTo(it) },
                            onLikePost = { post, isDoubleTap -> viewModel.togglePostLike(post, isDoubleTap) },
                            onSavePost = { post -> viewModel.togglePostSave(post) },
                            onCommentPost = { post -> viewModel.activeCommentPostId.value = post.id },
                            onSharePost = { post -> viewModel.activeSharePost.value = post },
                            onReportPost = { post ->
                                viewModel.activeReportTarget.value = Triple(ReportTargetType.POST, post.id, post.userId)
                            },
                            onDeletePost = { post -> viewModel.deletePost(post.id) },
                            onAdminRemovePost = { post ->
                                viewModel.adminRemoveContentDirectly(ReportTargetType.POST, post.id, "Violates community standards")
                            }
                        )
                    }

                    is Screen.Explore -> {
                        ExploreScreen(
                            posts = feedPosts,
                            users = allUsers,
                            onSelectPost = { post -> viewModel.navigateTo(Screen.PostDetail(post.id)) },
                            onSelectUser = { userId ->
                                if (userId == currentUser?.id) {
                                    viewModel.navigateTo(Screen.Profile)
                                } else {
                                    viewModel.navigateTo(Screen.UserProfile(userId))
                                }
                            },
                            onToggleFollow = { user -> viewModel.toggleFollow(user) }
                        )
                    }

                    is Screen.CreatePost -> {
                        CreatePostScreen(
                            onBack = { viewModel.navigateBack() },
                            onPublishPost = { imageUrl, caption, location, filterName, hashtags ->
                                viewModel.createPost(imageUrl, caption, location, filterName, hashtags)
                            }
                        )
                    }

                    is Screen.Messages -> {
                        DirectMessagesScreen(
                            conversations = conversations,
                            allUsers = allUsers,
                            currentUser = currentUser,
                            onBack = { viewModel.navigateBack() },
                            onOpenConversation = { conv ->
                                val otherId = if (conv.participant1Id == currentUser?.id) conv.participant2Id else conv.participant1Id
                                viewModel.openOrCreateChat(otherId)
                            },
                            onStartNewChatWithUser = { user ->
                                viewModel.openOrCreateChat(user.id)
                            }
                        )
                    }

                    is Screen.ChatDetail -> {
                        val otherUser = allUsers.find { it.id == targetScreen.otherUserId }
                        val messagesFlow = viewModel.repository.getMessages(targetScreen.conversationId)
                        val messages by messagesFlow.collectAsState(initial = emptyList())

                        ChatDetailScreen(
                            conversationId = targetScreen.conversationId,
                            otherUser = otherUser,
                            currentUser = currentUser,
                            messages = messages,
                            onBack = { viewModel.navigateBack() },
                            onSendMessage = { text ->
                                viewModel.sendTextMessage(targetScreen.conversationId, targetScreen.otherUserId, text)
                            },
                            onSendPhoto = { photoUrl ->
                                viewModel.sendPhotoMessage(targetScreen.conversationId, targetScreen.otherUserId, photoUrl)
                            },
                            onSendVoiceNote = {
                                viewModel.sendVoiceMessage(targetScreen.conversationId, targetScreen.otherUserId)
                            },
                            onToggleMessageLike = { msgId ->
                                viewModel.toggleMessageLike(msgId)
                            },
                            onUserClick = { userId ->
                                viewModel.navigateTo(Screen.UserProfile(userId))
                            }
                        )
                    }

                    is Screen.Profile -> {
                        val myPosts = feedPosts.filter { it.userId == currentUser?.id }
                        ProfileScreen(
                            user = currentUser,
                            allUsers = allUsers,
                            userPosts = myPosts,
                            savedPosts = savedPosts,
                            likedPosts = likedPosts,
                            onSelectPost = { post -> viewModel.navigateTo(Screen.PostDetail(post.id)) },
                            onNavigateToAdmin = { viewModel.navigateTo(Screen.AdminPanel) },
                            onSwitchUser = { userId -> viewModel.switchUser(userId) },
                            onUpdateProfile = { name, bio, site, avatar ->
                                viewModel.updateUserBioAndName(name, bio, site, avatar)
                            }
                        )
                    }

                    is Screen.UserProfile -> {
                        val profileUser = allUsers.find { it.id == targetScreen.userId }
                        val userPosts = feedPosts.filter { it.userId == targetScreen.userId }
                        UserProfileScreen(
                            user = profileUser,
                            userPosts = userPosts,
                            currentUser = currentUser,
                            onBack = { viewModel.navigateBack() },
                            onToggleFollow = { user -> viewModel.toggleFollow(user) },
                            onSendMessage = { user -> viewModel.openOrCreateChat(user.id) },
                            onSelectPost = { post -> viewModel.navigateTo(Screen.PostDetail(post.id)) },
                            onReportUser = { user ->
                                viewModel.activeReportTarget.value = Triple(ReportTargetType.USER, user.id, user.id)
                            },
                            onAdminToggleBan = { user -> viewModel.adminToggleUserBan(user) }
                        )
                    }

                    is Screen.StoryViewer -> {
                        StoryViewerScreen(
                            initialUserId = targetScreen.startingUserId,
                            stories = activeStories,
                            allUsers = allUsers,
                            currentUser = currentUser,
                            onClose = { viewModel.navigateBack() },
                            onStorySeen = { storyId -> viewModel.markStorySeen(storyId) },
                            onReplyToStory = { story, reply -> viewModel.replyToStory(story, reply) },
                            onReportStory = { story ->
                                viewModel.activeReportTarget.value = Triple(ReportTargetType.STORY, story.id, story.userId)
                            },
                            onDeleteStory = { story ->
                                viewModel.deleteStory(story.id)
                            }
                        )
                    }

                    is Screen.StoryCreator -> {
                        StoryCreatorScreen(
                            onClose = { viewModel.navigateBack() },
                            onPublishStory = { mediaUrl, caption, filterName, stickerText, musicTrack ->
                                viewModel.createStory(mediaUrl, caption, filterName, stickerText, musicTrack)
                            }
                        )
                    }

                    is Screen.AdminPanel -> {
                        AdminPanelScreen(
                            currentUser = currentUser,
                            allUsers = allUsers,
                            reports = reports,
                            posts = feedPosts,
                            stories = activeStories,
                            auditLogs = auditLogs,
                            onBack = { viewModel.navigateBack() },
                            onResolveReport = { reportId, action, notes ->
                                viewModel.resolveReport(reportId, action, notes)
                            },
                            onToggleUserBan = { user -> viewModel.adminToggleUserBan(user) },
                            onToggleUserVerification = { user -> viewModel.adminToggleUserVerification(user) },
                            onChangeUserRole = { user, role -> viewModel.adminChangeUserRole(user, role) },
                            onRemoveContentDirectly = { targetType, targetId, reason ->
                                viewModel.adminRemoveContentDirectly(targetType, targetId, reason)
                            }
                        )
                    }

                    is Screen.PostDetail -> {
                        val post = feedPosts.find { it.id == targetScreen.postId }
                        val author = allUsers.find { it.id == post?.userId }

                        PostDetailScreen(
                            post = post,
                            author = author,
                            currentUser = currentUser,
                            likedAnimations = likedAnimations,
                            onBack = { viewModel.navigateBack() },
                            onUserClick = { userId ->
                                if (userId == currentUser?.id) viewModel.navigateTo(Screen.Profile)
                                else viewModel.navigateTo(Screen.UserProfile(userId))
                            },
                            onLikeClick = { post?.let { viewModel.togglePostLike(it, false) } },
                            onDoubleTap = { post?.let { viewModel.togglePostLike(it, true) } },
                            onCommentClick = { post?.let { viewModel.activeCommentPostId.value = it.id } },
                            onShareClick = { post?.let { viewModel.activeSharePost.value = it } },
                            onSaveClick = { post?.let { viewModel.togglePostSave(it) } },
                            onReportClick = {
                                post?.let {
                                    viewModel.activeReportTarget.value = Triple(ReportTargetType.POST, it.id, it.userId)
                                }
                            },
                            onDeleteClick = if (post?.userId == currentUser?.id) { { post?.let { viewModel.deletePost(it.id); viewModel.navigateBack() } } } else null,
                            onAdminRemoveClick = if (currentUser?.role == UserRole.ADMIN || currentUser?.role == UserRole.MODERATOR) {
                                { post?.let { viewModel.adminRemoveContentDirectly(ReportTargetType.POST, it.id, "Violation"); viewModel.navigateBack() } }
                            } else null
                        )
                    }
                }
            }

            // Comments Bottom Sheet Modal
            activeCommentPostId?.let { postId ->
                val commentsFlow = viewModel.getCommentsForPost(postId)
                val comments by commentsFlow.collectAsState(initial = emptyList())

                CommentsBottomSheet(
                    comments = comments,
                    allUsers = allUsers,
                    currentUser = currentUser,
                    onDismiss = { viewModel.activeCommentPostId.value = null },
                    onAddComment = { text -> viewModel.addComment(postId, text) },
                    onToggleCommentLike = { comment -> viewModel.toggleCommentLike(comment) },
                    onReportComment = { comment ->
                        viewModel.activeReportTarget.value = Triple(ReportTargetType.COMMENT, comment.id, comment.userId)
                    }
                )
            }

            // Share Post Modal Dialog
            activeSharePost?.let { post ->
                SharePostDialog(
                    post = post,
                    users = allUsers,
                    currentUserId = currentUser?.id ?: "user_me",
                    onDismiss = { viewModel.activeSharePost.value = null },
                    onShareToUser = { recipient ->
                        viewModel.sharePostToUser(post, recipient.id)
                    }
                )
            }

            // Content Reporting Modal Dialog
            activeReportTarget?.let { (targetType, targetId, targetUserId) ->
                ReportDialog(
                    targetType = targetType,
                    targetId = targetId,
                    onDismiss = { viewModel.activeReportTarget.value = null },
                    onSubmitReport = { reason ->
                        viewModel.reportContent(targetType, targetId, targetUserId, reason)
                    }
                )
            }
        }
    }
}
