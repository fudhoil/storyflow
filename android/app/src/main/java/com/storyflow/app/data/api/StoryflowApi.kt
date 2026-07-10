package com.storyflow.app.data.api

import com.storyflow.app.data.model.AuthorDetailResponse
import com.storyflow.app.data.model.ChapterContentResponse
import com.storyflow.app.data.model.SearchResponse
import com.storyflow.app.data.model.StoryDetailResponse
import com.storyflow.app.data.model.UserSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface StoryflowApi {
    @GET("/api/search")
    suspend fun search(@Query("q") query: String): SearchResponse

    @GET("/api/search/users")
    suspend fun searchUsers(@Query("q") query: String): UserSearchResponse

    @GET("/api/author")
    suspend fun getAuthor(@Query("username") username: String): AuthorDetailResponse

    @GET("/api/story")
    suspend fun getStory(@Query("url") url: String): StoryDetailResponse

    @GET("/api/chapter")
    suspend fun getChapter(@Query("url") url: String): ChapterContentResponse
}
