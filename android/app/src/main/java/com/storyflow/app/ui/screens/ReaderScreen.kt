package com.storyflow.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.storyflow.app.data.prefs.ReaderSettings
import com.storyflow.app.data.prefs.ReaderTheme
import com.storyflow.app.ui.theme.ReaderColors
import com.storyflow.app.ui.theme.readerColors
import com.storyflow.app.ui.viewmodel.ReaderViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    viewModel: ReaderViewModel,
    readerSettings: ReaderSettings,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val colors = readerColors(readerSettings.theme)
    val scrollState = rememberScrollState()

    LaunchedEffect(state.chapter?.url) {
        scrollState.scrollTo(0)
    }

    val readProgress = if (scrollState.maxValue > 0) {
        scrollState.value.toFloat() / scrollState.maxValue.toFloat()
    } else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .pointerInput(Unit) {
                detectTapGestures(onTap = { viewModel.toggleControls() })
            }
    ) {
        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(color = colors.accent)
                    Text(
                        text = "Loading chapter…",
                        color = colors.muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            state.chapter != null -> {
                val chapter = state.chapter!!
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(horizontal = readerSettings.horizontalPaddingDp.dp)
                        .padding(top = 96.dp, bottom = 120.dp)
                ) {
                    Text(
                        text = state.chapterTitle,
                        color = colors.text,
                        fontSize = (readerSettings.fontSizeSp + 6).sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    Text(
                        text = "${chapter.readingMinutes} min read · ${chapter.wordCount} words",
                        color = colors.muted,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(bottom = 24.dp)
                    )
                    Text(
                        text = chapter.content,
                        color = colors.text,
                        fontSize = readerSettings.fontSizeSp.sp,
                        lineHeight = (readerSettings.fontSizeSp * readerSettings.lineHeight).sp,
                        fontFamily = FontFamily.Serif
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (state.hasPrevious) {
                            TextButton(onClick = viewModel::goToPreviousChapter) {
                                Icon(
                                    Icons.AutoMirrored.Filled.NavigateBefore,
                                    contentDescription = null,
                                    tint = colors.accent
                                )
                                Text("Previous", color = colors.accent)
                            }
                        } else {
                            Box {}
                        }
                        if (state.hasNext) {
                            TextButton(onClick = viewModel::goToNextChapter) {
                                Text("Next chapter", color = colors.accent)
                                Icon(
                                    Icons.AutoMirrored.Filled.NavigateNext,
                                    contentDescription = null,
                                    tint = colors.accent
                                )
                            }
                        }
                    }
                }
            }
            state.error != null -> {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = "Couldn't load this chapter", color = colors.text, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = state.error!!,
                        color = colors.muted,
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(onClick = viewModel::retry) {
                        Text("Try again", color = colors.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = state.showControls,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Column(modifier = Modifier.background(colors.background.copy(alpha = 0.97f))) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.text
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.chapterTitle,
                            color = colors.text,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Chapter ${state.chapterIndex + 1} of ${state.totalChapters}",
                            color = colors.muted,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    IconButton(onClick = viewModel::toggleSettingsPanel) {
                        Icon(
                            Icons.Default.TextFields,
                            contentDescription = "Reader settings",
                            tint = colors.text
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(colors.muted.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(readProgress)
                            .height(3.dp)
                            .background(colors.accent)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = state.showControls && !state.isLoading,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.background.copy(alpha = 0.97f))
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = viewModel::goToPreviousChapter,
                    enabled = state.hasPrevious
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.NavigateBefore,
                        contentDescription = "Previous chapter",
                        tint = if (state.hasPrevious) colors.accent else colors.muted.copy(alpha = 0.4f)
                    )
                }
                Text(
                    text = "${(readProgress * 100).toInt()}%",
                    color = colors.muted,
                    style = MaterialTheme.typography.labelMedium
                )
                IconButton(
                    onClick = viewModel::goToNextChapter,
                    enabled = state.hasNext
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.NavigateNext,
                        contentDescription = "Next chapter",
                        tint = if (state.hasNext) colors.accent else colors.muted.copy(alpha = 0.4f)
                    )
                }
            }
        }

        if (state.showSettings) {
            ModalBottomSheet(
                onDismissRequest = viewModel::toggleSettingsPanel,
                containerColor = colors.background
            ) {
                ReaderSettingsSheet(
                    readerSettings = readerSettings,
                    colors = colors,
                    onFontSizeChange = viewModel::updateFontSize,
                    onLineHeightChange = viewModel::updateLineHeight,
                    onPaddingChange = viewModel::updatePadding,
                    onThemeChange = viewModel::updateTheme
                )
            }
        }
    }
}

@Composable
private fun ReaderSettingsSheet(
    readerSettings: ReaderSettings,
    colors: ReaderColors,
    onFontSizeChange: (Float) -> Unit,
    onLineHeightChange: (Float) -> Unit,
    onPaddingChange: (Float) -> Unit,
    onThemeChange: (ReaderTheme) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Reading experience",
            color = colors.text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text("Theme", color = colors.muted, style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ReaderTheme.entries.forEach { theme ->
                val themeColors = readerColors(theme)
                FilterChip(
                    selected = readerSettings.theme == theme,
                    onClick = { onThemeChange(theme) },
                    shape = CircleShape,
                    label = {
                        Text(
                            theme.name.lowercase().replaceFirstChar { it.uppercase() }
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        containerColor = themeColors.background,
                        labelColor = themeColors.text,
                        selectedContainerColor = themeColors.accent.copy(alpha = 0.25f),
                        selectedLabelColor = themeColors.text
                    )
                )
            }
        }

        SettingSlider(
            label = "Font size",
            valueLabel = "${readerSettings.fontSizeSp.toInt()}sp",
            value = readerSettings.fontSizeSp,
            range = 14f..28f,
            colors = colors,
            onChange = onFontSizeChange
        )
        SettingSlider(
            label = "Line spacing",
            valueLabel = "%.1f×".format(readerSettings.lineHeight),
            value = readerSettings.lineHeight,
            range = 1.2f..2.2f,
            colors = colors,
            onChange = onLineHeightChange
        )
        SettingSlider(
            label = "Margins",
            valueLabel = "${readerSettings.horizontalPaddingDp.toInt()}dp",
            value = readerSettings.horizontalPaddingDp,
            range = 12f..48f,
            colors = colors,
            onChange = onPaddingChange
        )
    }
}

@Composable
private fun SettingSlider(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    colors: ReaderColors,
    onChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = colors.muted, style = MaterialTheme.typography.labelLarge)
            Text(valueLabel, color = colors.text, style = MaterialTheme.typography.labelLarge)
        }
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}
