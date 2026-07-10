package com.storyflow.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [LibraryStoryEntity::class, OfflineChapterEntity::class],
    version = 1,
    exportSchema = false
)
abstract class StoryflowDatabase : RoomDatabase() {
    abstract fun libraryDao(): LibraryDao
    abstract fun offlineChapterDao(): OfflineChapterDao

    companion object {
        @Volatile
        private var instance: StoryflowDatabase? = null

        fun get(context: Context): StoryflowDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    StoryflowDatabase::class.java,
                    "storyflow.db"
                ).build().also { instance = it }
            }
        }
    }
}
