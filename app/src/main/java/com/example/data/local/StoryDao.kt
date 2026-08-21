package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.Story
import kotlinx.coroutines.flow.Flow

@Dao
interface StoryDao {
    @Query("SELECT * FROM stories WHERE isRemoved = 0 AND expiresAt > :currentTime ORDER BY timestamp ASC")
    fun getActiveStories(currentTime: Long): Flow<List<Story>>

    @Query("SELECT * FROM stories ORDER BY timestamp DESC")
    fun getAllStoriesAdmin(): Flow<List<Story>>

    @Query("SELECT * FROM stories WHERE userId = :userId AND isRemoved = 0 AND expiresAt > :currentTime ORDER BY timestamp ASC")
    fun getStoriesByUserId(userId: String, currentTime: Long): Flow<List<Story>>

    @Query("SELECT * FROM stories WHERE id = :storyId")
    suspend fun getStoryById(storyId: String): Story?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStory(story: Story)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStories(stories: List<Story>)

    @Update
    suspend fun updateStory(story: Story)

    @Query("UPDATE stories SET isSeen = 1 WHERE id = :storyId")
    suspend fun markAsSeen(storyId: String)

    @Query("UPDATE stories SET isFlagged = :isFlagged WHERE id = :storyId")
    suspend fun setFlagged(storyId: String, isFlagged: Boolean)

    @Query("UPDATE stories SET isRemoved = :isRemoved WHERE id = :storyId")
    suspend fun setRemoved(storyId: String, isRemoved: Boolean)

    @Query("DELETE FROM stories WHERE id = :storyId")
    suspend fun deleteStory(storyId: String)

    @Query("SELECT COUNT(*) FROM stories WHERE isRemoved = 0 AND expiresAt > :currentTime")
    fun getActiveStoryCount(currentTime: Long): Flow<Int>
}
