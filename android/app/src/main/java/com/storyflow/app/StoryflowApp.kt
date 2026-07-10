package com.storyflow.app

import android.app.Application
import com.storyflow.app.data.local.StoryflowDatabase
import com.storyflow.app.data.prefs.ReaderPreferencesRepository

class StoryflowApp : Application() {
    val database: StoryflowDatabase by lazy { StoryflowDatabase.get(this) }
    val readerPreferences: ReaderPreferencesRepository by lazy {
        ReaderPreferencesRepository(this)
    }
}
