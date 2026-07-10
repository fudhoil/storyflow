package com.storyflow.app.data.api

import com.storyflow.app.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private var baseUrl: String = formatUrl(BuildConfig.DEFAULT_API_URL)
    private var retrofit: Retrofit? = null
    private var _api: StoryflowApi? = null

    private fun formatUrl(url: String): String {
        var formatted = url.trim()
        if (formatted.isBlank()) return formatUrl(BuildConfig.DEFAULT_API_URL)
        if (!formatted.startsWith("http://") && !formatted.startsWith("https://")) {
            formatted = "http://$formatted"
        }
        return if (formatted.endsWith("/")) formatted else "$formatted/"
    }

    fun setBaseUrl(url: String) {
        val newUrl = formatUrl(url)
        if (baseUrl != newUrl) {
            baseUrl = newUrl
            retrofit = null
            _api = null
        }
    }

    fun getBaseUrl(): String = baseUrl.trimEnd('/')

    private fun buildRetrofit(): Retrofit {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .retryOnConnectionFailure(true)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val api: StoryflowApi
        get() = _api ?: (retrofit ?: buildRetrofit().also { retrofit = it })
            .create(StoryflowApi::class.java)
            .also { _api = it }
}
