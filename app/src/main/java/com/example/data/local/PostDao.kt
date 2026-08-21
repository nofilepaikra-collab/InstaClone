package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Post
import kotlinx.coroutines.flow.Flow

@Dao
interface PostDao {
    @Query("SELECT * FROM posts WHERE isRemoved = 0 ORDER BY timestamp DESC")
    fun getActiveFeedPosts(): Flow<List<Post>>

    @Query("SELECT * FROM posts ORDER BY timestamp DESC")
    fun getAllPostsAdmin(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE id = :postId")
    fun getPostById(postId: String): Flow<Post?>

    @Query("SELECT * FROM posts WHERE id = :postId")
    suspend fun getPostByIdSync(postId: String): Post?

    @Query("SELECT * FROM posts WHERE userId = :userId AND isRemoved = 0 ORDER BY timestamp DESC")
    fun getPostsByUserId(userId: String): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE isSaved = 1 AND isRemoved = 0 ORDER BY timestamp DESC")
    fun getSavedPosts(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE isLiked = 1 AND isRemoved = 0 ORDER BY timestamp DESC")
    fun getLikedPosts(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE isFlagged = 1 ORDER BY timestamp DESC")
    fun getFlaggedPosts(): Flow<List<Post>>

    @Query("SELECT * FROM posts WHERE isRemoved = 0 AND (caption LIKE '%' || :query || '%' OR hashtags LIKE '%' || :query || '%' OR location LIKE '%' || :query || '%') ORDER BY likesCount DESC")
    fun searchPosts(query: String): Flow<List<Post>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: Post)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<Post>)

    @Update
    suspend fun updatePost(post: Post)

    @Query("UPDATE posts SET isLiked = :isLiked, likesCount = likesCount + :delta WHERE id = :postId")
    suspend fun toggleLike(postId: String, isLiked: Boolean, delta: Int)

    @Query("UPDATE posts SET isSaved = :isSaved WHERE id = :postId")
    suspend fun toggleSave(postId: String, isSaved: Boolean)

    @Query("UPDATE posts SET commentsCount = commentsCount + 1 WHERE id = :postId")
    suspend fun incrementCommentCount(postId: String)

    @Query("UPDATE posts SET isFlagged = :isFlagged WHERE id = :postId")
    suspend fun setFlagged(postId: String, isFlagged: Boolean)

    @Query("UPDATE posts SET isRemoved = :isRemoved, moderationNotes = :notes WHERE id = :postId")
    suspend fun setRemoved(postId: String, isRemoved: Boolean, notes: String = "")

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deletePost(postId: String)

    @Query("SELECT COUNT(*) FROM posts WHERE isRemoved = 0")
    fun getActivePostCount(): Flow<Int>
}
