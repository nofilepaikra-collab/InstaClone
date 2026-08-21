package com.example.ui.screens.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Divider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Post
import com.example.data.model.ReportTargetType
import com.example.data.model.Story
import com.example.data.model.User
import com.example.data.model.UserRole
import com.example.ui.components.InstagramTopBar
import com.example.ui.components.PostCard
import com.example.ui.components.StoryAvatarRing
import com.example.ui.viewmodel.Screen

@Composable
fun FeedScreen(
    posts: List<Post>,
    stories: List<Story>,
    allUsers: List<User>,
    currentUser: User?,
    unreadCount: Int,
    pendingReportsCount: Int,
    likedAnimations: Map<String, Long>,
    onNavigate: (Screen) -> Unit,
    onLikePost: (Post, Boolean) -> Unit,
    onSavePost: (Post) -> Unit,
    onCommentPost: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onReportPost: (Post) -> Unit,
    onDeletePost: (Post) -> Unit,
    onAdminRemovePost: (Post) -> Unit
) {
    val userMap = remember(allUsers) { allUsers.associateBy { it.id } }

    // Group active stories by user
    val userStoryMap = remember(stories) { stories.groupBy { it.userId } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top App Bar
        InstagramTopBar(
            unreadCount = unreadCount,
            pendingReportsCount = pendingReportsCount,
            userRole = currentUser?.role ?: UserRole.USER,
            onDirectMessagesClick = { onNavigate(Screen.Messages) },
            onCreatePostClick = { onNavigate(Screen.CreatePost) },
            onAdminPanelClick = { onNavigate(Screen.AdminPanel) },
            onNotificationsClick = { /* Notifications preview */ }
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("feed_lazy_column")
        ) {
            // Stories Tray
            item {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .testTag("stories_tray"),
                    contentPadding = PaddingValues(horizontal = 8.dp)
                ) {
                    // Current user story / Add story
                    item {
                        val myStories = userStoryMap[currentUser?.id]
                        StoryAvatarRing(
                            imageUrl = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=100",
                            username = currentUser?.username ?: "You",
                            hasActiveStory = !myStories.isNullOrEmpty(),
                            isSeen = myStories?.all { it.isSeen } == true,
                            isCurrentUser = true,
                            onClick = {
                                if (!myStories.isNullOrEmpty()) {
                                    onNavigate(Screen.StoryViewer(currentUser?.id ?: "user_me"))
                                } else {
                                    onNavigate(Screen.StoryCreator)
                                }
                            },
                            onAddClick = { onNavigate(Screen.StoryCreator) }
                        )
                    }

                    // Other users with active stories
                    val otherUsersWithStories = allUsers.filter { it.id != currentUser?.id && userStoryMap.containsKey(it.id) }
                    items(otherUsersWithStories, key = { it.id }) { user ->
                        val userStories = userStoryMap[user.id] ?: emptyList()
                        val allSeen = userStories.all { it.isSeen }
                        StoryAvatarRing(
                            imageUrl = user.avatarUrl,
                            username = user.username,
                            hasActiveStory = userStories.isNotEmpty(),
                            isSeen = allSeen,
                            onClick = { onNavigate(Screen.StoryViewer(user.id)) }
                        )
                    }
                }

                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f)
                )
            }

            // Empty Feed State
            if (posts.isEmpty()) {
                item {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                    ) {
                        Text(
                            text = "No posts yet.\nFollow more creators or share your first photo!",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                // Post Cards
                items(posts, key = { it.id }) { post ->
                    val author = userMap[post.userId]
                    val animTrigger = likedAnimations[post.id] ?: 0L

                    PostCard(
                        post = post,
                        author = author,
                        currentUser = currentUser,
                        animTrigger = animTrigger,
                        onUserClick = { userId ->
                            if (userId == currentUser?.id) {
                                onNavigate(Screen.Profile)
                            } else {
                                onNavigate(Screen.UserProfile(userId))
                            }
                        },
                        onLikeClick = { onLikePost(post, false) },
                        onDoubleTap = { onLikePost(post, true) },
                        onCommentClick = { onCommentPost(post) },
                        onShareClick = { onSharePost(post) },
                        onSaveClick = { onSavePost(post) },
                        onReportClick = { onReportPost(post) },
                        onDeleteClick = if (post.userId == currentUser?.id) { { onDeletePost(post) } } else null,
                        onAdminRemoveClick = if (currentUser?.role == UserRole.ADMIN || currentUser?.role == UserRole.MODERATOR) { { onAdminRemovePost(post) } } else null
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
