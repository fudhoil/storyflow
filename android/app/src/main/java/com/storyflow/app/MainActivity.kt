package com.storyflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.storyflow.app.ui.StoryflowAppRoot
import com.storyflow.app.ui.theme.StoryflowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StoryflowTheme {
                StoryflowAppRoot()
            }
        }
    }
}
