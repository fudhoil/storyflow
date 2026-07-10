package com.storyflow.app.ui.navigation

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Library : Screen("library")
    data object Settings : Screen("settings")

    data object Author : Screen("author/{username}") {
        fun createRoute(username: String) = "author/${encode(username)}"
    }

    data object Story : Screen("story/{storyUrl}") {
        fun createRoute(storyUrl: String) = "story/${encode(storyUrl)}"
    }

    data object Reader : Screen(
        "reader/{storyUrl}/{chapterUrl}/{chapterIndex}/{chapterTitle}/{totalChapters}"
    ) {
        fun createRoute(
            storyUrl: String,
            chapterUrl: String,
            chapterIndex: Int,
            chapterTitle: String,
            totalChapters: Int
        ) = "reader/${encode(storyUrl)}/${encode(chapterUrl)}/$chapterIndex/${encode(chapterTitle)}/$totalChapters"
    }

    companion object {
        private fun encode(value: String): String = java.net.URLEncoder.encode(value, "UTF-8")
        fun decode(value: String): String = java.net.URLDecoder.decode(value, "UTF-8")
    }
}
