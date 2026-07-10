package com.storyflow.app.ui

import android.app.Application
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.storyflow.app.BuildConfig
import com.storyflow.app.StoryflowApp
import com.storyflow.app.data.api.ApiClient
import com.storyflow.app.data.prefs.ReaderSettings
import com.storyflow.app.data.repository.StoryRepository
import com.storyflow.app.ui.navigation.Screen
import com.storyflow.app.ui.screens.AuthorScreen
import com.storyflow.app.ui.screens.HomeScreen
import com.storyflow.app.ui.screens.LibraryScreen
import com.storyflow.app.ui.screens.ReaderScreen
import com.storyflow.app.ui.screens.SettingsScreen
import com.storyflow.app.ui.screens.StoryDetailScreen
import com.storyflow.app.ui.viewmodel.AuthorViewModel
import com.storyflow.app.ui.viewmodel.HomeViewModel
import com.storyflow.app.ui.viewmodel.LibraryViewModel
import com.storyflow.app.ui.viewmodel.ReaderViewModel
import com.storyflow.app.ui.viewmodel.SettingsViewModel
import com.storyflow.app.ui.viewmodel.StoryDetailViewModel

@Composable
fun StoryflowAppRoot() {
    val app = LocalContext.current.applicationContext as StoryflowApp
    val repository = StoryRepository(app.database.libraryDao(), app.database.offlineChapterDao())
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val readerSettings by app.readerPreferences.settings.collectAsStateWithLifecycle(
        initialValue = ReaderSettings()
    )

    LaunchedEffect(readerSettings.apiBaseUrl) {
        val url = readerSettings.apiBaseUrl.ifBlank { BuildConfig.DEFAULT_API_URL }
        ApiClient.setBaseUrl(url)
    }

    val bottomRoutes = setOf(Screen.Home.route, Screen.Library.route, Screen.Settings.route)
    val showBottomBar = currentRoute in bottomRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Screen.Home.route,
                        onClick = {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Discover") },
                        label = { Text("Discover") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Screen.Library.route,
                        onClick = {
                            navController.navigate(Screen.Library.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Book, contentDescription = "Library") },
                        label = { Text("Library") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Screen.Settings.route,
                        onClick = {
                            navController.navigate(Screen.Settings.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) {
                val vm: HomeViewModel = viewModel(
                    factory = HomeViewModel.factory(repository)
                )
                HomeScreen(
                    viewModel = vm,
                    onStoryClick = { story ->
                        repository.cacheStory(story)
                        navController.navigate(Screen.Story.createRoute(story.url))
                    },
                    onAuthorClick = { author ->
                        navController.navigate(Screen.Author.createRoute(author.username))
                    }
                )
            }
            composable(Screen.Author.route) { entry ->
                val username = Screen.decode(entry.arguments?.getString("username").orEmpty())
                val vm: AuthorViewModel = viewModel(
                    factory = AuthorViewModel.factory(repository, username)
                )
                AuthorScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onStoryClick = { story ->
                        repository.cacheStory(story)
                        navController.navigate(Screen.Story.createRoute(story.url))
                    }
                )
            }
            composable(Screen.Library.route) {
                val vm: LibraryViewModel = viewModel(
                    factory = LibraryViewModel.factory(repository)
                )
                LibraryScreen(
                    viewModel = vm,
                    onStoryClick = { url ->
                        navController.navigate(Screen.Story.createRoute(url))
                    },
                    onContinueReading = { story ->
                        val chapterUrl = story.lastChapterUrl
                        if (chapterUrl != null) {
                            navController.navigate(
                                Screen.Reader.createRoute(
                                    storyUrl = story.url,
                                    chapterUrl = chapterUrl,
                                    chapterIndex = story.lastChapterIndex,
                                    chapterTitle = story.lastChapterTitle ?: "Chapter",
                                    totalChapters = story.partCount?.toIntOrNull() ?: 1
                                )
                            )
                        } else {
                            navController.navigate(Screen.Story.createRoute(story.url))
                        }
                    }
                )
            }
            composable(Screen.Settings.route) {
                val vm: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.factory(app.readerPreferences)
                )
                SettingsScreen(viewModel = vm, readerSettings = readerSettings)
            }
            composable(Screen.Story.route) { entry ->
                val storyUrl = Screen.decode(entry.arguments?.getString("storyUrl").orEmpty())
                val vm: StoryDetailViewModel = viewModel(
                    factory = StoryDetailViewModel.factory(repository, storyUrl)
                )
                StoryDetailScreen(
                    viewModel = vm,
                    onBack = { navController.popBackStack() },
                    onReadChapter = { chapter, total ->
                        navController.navigate(
                            Screen.Reader.createRoute(
                                storyUrl = storyUrl,
                                chapterUrl = chapter.url,
                                chapterIndex = chapter.index,
                                chapterTitle = chapter.title,
                                totalChapters = total
                            )
                        )
                    }
                )
            }
            composable(Screen.Reader.route) { entry ->
                val storyUrl = Screen.decode(entry.arguments?.getString("storyUrl").orEmpty())
                val chapterUrl = Screen.decode(entry.arguments?.getString("chapterUrl").orEmpty())
                val chapterIndex = entry.arguments?.getString("chapterIndex")?.toIntOrNull() ?: 0
                val chapterTitle = Screen.decode(entry.arguments?.getString("chapterTitle").orEmpty())
                val totalChapters = entry.arguments?.getString("totalChapters")?.toIntOrNull() ?: 1

                val vm: ReaderViewModel = viewModel(
                    factory = ReaderViewModel.factory(
                        repository = repository,
                        prefs = app.readerPreferences,
                        storyUrl = storyUrl,
                        chapterUrl = chapterUrl,
                        chapterIndex = chapterIndex,
                        chapterTitle = chapterTitle,
                        totalChapters = totalChapters
                    )
                )
                ReaderScreen(
                    viewModel = vm,
                    readerSettings = readerSettings,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
