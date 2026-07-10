package com.storyflow.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LibraryDao {
    @Query("SELECT * FROM library_stories ORDER BY addedAt DESC")
    fun observeAll(): Flow<List<LibraryStoryEntity>>

    @Query("SELECT * FROM library_stories WHERE url = :url LIMIT 1")
    suspend fun getByUrl(url: String): LibraryStoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(story: LibraryStoryEntity)

    @Query("DELETE FROM library_stories WHERE url = :url")
    suspend fun delete(url: String)

    @Query(
        """
        UPDATE library_stories
        SET lastChapterIndex = :index,
            lastChapterTitle = :title,
            lastChapterUrl = :chapterUrl,
            progressPercent = :progress
        WHERE url = :storyUrl
        """
    )
    suspend fun updateProgress(
        storyUrl: String,
        index: Int,
        title: String,
        chapterUrl: String,
        progress: Float
    )
}

@Dao
interface OfflineChapterDao {
    @Query("SELECT * FROM offline_chapters WHERE storyUrl = :storyUrl ORDER BY chapterIndex ASC")
    fun observeForStory(storyUrl: String): Flow<List<OfflineChapterEntity>>

    @Query("SELECT * FROM offline_chapters WHERE url = :url LIMIT 1")
    suspend fun getByUrl(url: String): OfflineChapterEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(chapter: OfflineChapterEntity)

    @Query("DELETE FROM offline_chapters WHERE storyUrl = :storyUrl")
    suspend fun deleteForStory(storyUrl: String)
}
