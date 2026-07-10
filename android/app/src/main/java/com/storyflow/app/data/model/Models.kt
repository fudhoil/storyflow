package com.storyflow.app.data.model

data class SearchResponse(
    val query: String,
    val count: Int,
    val stories: List<StorySummary>
)

data class UserSearchResponse(
    val query: String,
    val count: Int,
    val users: List<AuthorSummary>
)

data class AuthorSummary(
    val username: String,
    val name: String?,
    val avatar: String?,
    val description: String?,
    val numFollowers: Long?,
    val numStories: Int?
)

data class AuthorDetailResponse(
    val username: String,
    val name: String?,
    val avatar: String?,
    val description: String?,
    val numFollowers: Long?,
    val numFollowing: Long?,
    val numStories: Int?,
    val stories: List<StorySummary>
)

data class StorySummary(
    val id: String?,
    val title: String,
    val author: String,
    val url: String,
    val coverUrl: String?,
    val reads: String?,
    val votes: String?,
    val partCount: String?,
    val description: String?
)

data class StoryDetailResponse(
    val id: String?,
    val url: String,
    val title: String? = null,
    val author: String? = null,
    val coverUrl: String? = null,
    val description: String? = null,
    val reads: Long? = null,
    val votes: Long? = null,
    val completed: Boolean? = null,
    val chapterCount: Int,
    val chapters: List<ChapterSummary>
)

data class ChapterSummary(
    val index: Int,
    val id: String?,
    val title: String,
    val url: String
)

data class ChapterContentResponse(
    val id: String?,
    val url: String,
    val pageCount: Int,
    val content: String,
    val wordCount: Int,
    val readingMinutes: Int
)
