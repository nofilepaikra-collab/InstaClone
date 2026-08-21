package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Comment
import kotlinx.coroutines.flow.Flow

@Dao
interface CommentDao {
    @Query("SELECT * FROM comments WHERE postId = :postId AND isRemoved = 0 ORDER BY timestamp ASC")
    fun getCommentsForPost(postId: String): Flow<List<Comment>>

    @Query("SELECT * FROM comments ORDER BY timestamp DESC")
    fun getAllCommentsAdmin(): Flow<List<Comment>>

    @Query("SELECT * FROM comments WHERE id = :commentId")
    suspend fun getCommentById(commentId: String): Comment?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComment(comment: Comment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComments(comments: List<Comment>)

    @Update
    suspend fun updateComment(comment: Comment)

    @Query("UPDATE comments SET isLiked = :isLiked, likesCount = likesCount + :delta WHERE id = :commentId")
    suspend fun toggleLike(commentId: String, isLiked: Boolean, delta: Int)

    @Query("UPDATE comments SET isFlagged = :isFlagged WHERE id = :commentId")
    suspend fun setFlagged(commentId: String, isFlagged: Boolean)

    @Query("UPDATE comments SET isRemoved = :isRemoved WHERE id = :commentId")
    suspend fun setRemoved(commentId: String, isRemoved: Boolean)

    @Query("DELETE FROM comments WHERE id = :commentId")
    suspend fun deleteComment(commentId: String)
}
