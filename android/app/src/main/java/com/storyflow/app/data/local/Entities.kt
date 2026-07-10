package com.storyflow.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "library_stories")
data class LibraryStoryEntity(
    @PrimaryKey val url: String,
    val id: String?,
    val title: String,
    val author: String,
    val coverUrl: String?,
    val description: String?,
    val partCount: String?,
    val addedAt: Long = System.currentTimeMillis(),
    val lastChapterIndex: Int = 0,
    val lastChapterTitle: String? = null,
    val lastChapterUrl: String? = null,
    val progressPercent: Float = 0f
)

@Entity(tableName = "offline_chapters")
data class OfflineChapterEntity(
    @PrimaryKey val url: String,
    val storyUrl: String,
    val chapterIndex: Int,
    val title: String,
    val content: String,
    val wordCount: Int,
    val readingMinutes: Int,
    val downloadedAt: Long = System.currentTimeMillis()
)
