package com.storyflow.app.data.repository

import com.storyflow.app.data.api.ApiClient
import com.storyflow.app.data.local.LibraryDao
import com.storyflow.app.data.local.LibraryStoryEntity
import com.storyflow.app.data.local.OfflineChapterDao
import com.storyflow.app.data.local.OfflineChapterEntity
import com.storyflow.app.data.model.AuthorDetailResponse
import com.storyflow.app.data.model.AuthorSummary
import com.storyflow.app.data.model.ChapterContentResponse
import com.storyflow.app.data.model.StoryDetailResponse
import com.storyflow.app.data.model.StorySummary
import kotlinx.coroutines.flow.Flow

class StoryRepository(
    private val libraryDao: LibraryDao,
    private val offlineChapterDao: OfflineChapterDao
) {
    private val storyCache = mutableMapOf<String, StorySummary>()

    fun cacheStory(story: StorySummary) {
        storyCache[story.url] = story
    }

    fun getCachedStory(url: String): StorySummary? = storyCache[url]
    fun observeLibrary(): Flow<List<LibraryStoryEntity>> = libraryDao.observeAll()

    suspend fun search(query: String): List<StorySummary> {
        return ApiClient.api.search(query).stories
    }

    suspend fun searchUsers(query: String): List<AuthorSummary> {
        return ApiClient.api.searchUsers(query).users
    }

    suspend fun getAuthor(username: String): AuthorDetailResponse {
        return ApiClient.api.getAuthor(username)
    }

    suspend fun getStory(url: String): StoryDetailResponse {
        return ApiClient.api.getStory(url)
    }

    suspend fun getChapter(url: String): ChapterContentResponse {
        val offline = offlineChapterDao.getByUrl(url)
        if (offline != null) {
            return ChapterContentResponse(
                id = null,
                url = offline.url,
                pageCount = 1,
                content = offline.content,
                wordCount = offline.wordCount,
                readingMinutes = offline.readingMinutes
            )
        }
        return ApiClient.api.getChapter(url)
    }

    suspend fun isInLibrary(url: String): Boolean = libraryDao.getByUrl(url) != null

    suspend fun addToLibrary(story: StorySummary) {
        libraryDao.upsert(
            LibraryStoryEntity(
                url = story.url,
                id = story.id,
                title = story.title,
                author = story.author,
                coverUrl = story.coverUrl,
                description = story.description,
                partCount = story.partCount
            )
        )
    }

    suspend fun removeFromLibrary(url: String) {
        libraryDao.delete(url)
        offlineChapterDao.deleteForStory(url)
    }

    suspend fun updateReadingProgress(
        storyUrl: String,
        chapterIndex: Int,
        chapterTitle: String,
        chapterUrl: String,
        totalChapters: Int
    ) {
        val progress = if (totalChapters > 0) {
            ((chapterIndex + 1).toFloat() / totalChapters.toFloat()).coerceIn(0f, 1f)
        } else 0f
        libraryDao.updateProgress(storyUrl, chapterIndex, chapterTitle, chapterUrl, progress)
    }

    suspend fun downloadChapter(
        storyUrl: String,
        chapterIndex: Int,
        chapterTitle: String,
        chapterUrl: String
    ) {
        val chapter = ApiClient.api.getChapter(chapterUrl)
        offlineChapterDao.upsert(
            OfflineChapterEntity(
                url = chapterUrl,
                storyUrl = storyUrl,
                chapterIndex = chapterIndex,
                title = chapterTitle,
                content = chapter.content,
                wordCount = chapter.wordCount,
                readingMinutes = chapter.readingMinutes
            )
        )
    }

    fun observeOfflineChapters(storyUrl: String): Flow<List<OfflineChapterEntity>> {
        return offlineChapterDao.observeForStory(storyUrl)
    }
}
