package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SentenceLesson
import com.example.data.StoryLesson
import com.example.data.StoryLine
import com.example.ui.JorhTorhTile
import com.example.ui.JorhTorhUiState
import com.example.ui.components.UrduNastaliqText

/**
 * Tab 3 (پڑھیں) — cohesive reading progression hub uniting word building (جوڑ توڑ),
 * simple sentences (جملے), and moral stories (کہانیاں).
 */
@Composable
fun ReadingHubScreen(
    readingTab: Int,
    onSelectReadingTab: (Int) -> Unit,
    jorhTorhState: JorhTorhUiState,
    solvedWordIds: Set<String>,
    onSetJorhTorhMode: (Boolean) -> Unit,
    onTapJorhTorhTile: (JorhTorhTile) -> Unit,
    onSpeakJorhTorhWord: () -> Unit,
    onJorhTorhHint: () -> Unit,
    onResetJorhTorh: () -> Unit,
    onPreviousJorhTorhPuzzle: () -> Unit,
    onNextJorhTorhPuzzle: () -> Unit,
    readSentenceIds: Set<String>,
    readStoryIds: Set<String>,
    storyQuestionAnswers: Map<String, Int>,
    onSpeakSentence: (SentenceLesson, Int) -> Unit,
    onSpeakWord: (String, Int) -> Unit,
    onMarkSentenceRead: (String) -> Unit,
    onSpeakStory: (StoryLesson) -> Unit,
    onSpeakStoryLine: (StoryLine, Int) -> Unit,
    activeStoryId: String?,
    activeStoryLineIndex: Int?,
    isStoryPlaying: Boolean,
    onStopStory: () -> Unit,
    onMarkStoryRead: (String) -> Unit,
    onAnswerStoryQuestion: (StoryLesson, Int) -> Unit,
    onBackHome: () -> Unit,
    modifier: Modifier = Modifier,
    showAerab: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                SegmentedButton(
                    selected = readingTab == 0,
                    onClick = { onSelectReadingTab(0) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.Extension,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("reading_hub_tab_jorh_torh")
                ) {
                    UrduNastaliqText(
                        text = "جوڑ توڑ",
                        fontSize = 13.sp,
                        color = LocalContentColor.current,
                        maxLines = 1,
                        softWrap = false,
                        lineHeightMultiplier = 1.35f
                    )
                }
                SegmentedButton(
                    selected = readingTab == 1,
                    onClick = { onSelectReadingTab(1) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    icon = {
                        Icon(
                            imageVector = Icons.Filled.AutoStories,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("reading_hub_tab_sentences")
                ) {
                    UrduNastaliqText(
                        text = "جملے",
                        fontSize = 13.sp,
                        color = LocalContentColor.current,
                        maxLines = 1,
                        softWrap = false,
                        lineHeightMultiplier = 1.35f
                    )
                }
                SegmentedButton(
                    selected = readingTab == 2,
                    onClick = { onSelectReadingTab(2) },
                    shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("reading_hub_tab_stories")
                ) {
                    UrduNastaliqText(
                        text = "کہانیاں",
                        fontSize = 13.sp,
                        color = LocalContentColor.current,
                        maxLines = 1,
                        softWrap = false,
                        lineHeightMultiplier = 1.35f
                    )
                }
            }
        }

        if (readingTab == 0) {
            JorhTorhScreen(
                state = jorhTorhState,
                solvedWordIds = solvedWordIds,
                showAerab = showAerab,
                onSetMode = onSetJorhTorhMode,
                onTapTile = onTapJorhTorhTile,
                onSpeakWord = onSpeakJorhTorhWord,
                onHint = onJorhTorhHint,
                onReset = onResetJorhTorh,
                onPreviousPuzzle = onPreviousJorhTorhPuzzle,
                onNextPuzzle = onNextJorhTorhPuzzle,
                onNavigateToSentences = { onSelectReadingTab(1) },
                modifier = Modifier.weight(1f)
            )
        } else {
            SentencesScreen(
                readingTab = if (readingTab == 2) 1 else 0,
                onSelectReadingTab = { sub -> onSelectReadingTab(if (sub == 1) 2 else 1) },
                readSentenceIds = readSentenceIds,
                readStoryIds = readStoryIds,
                storyQuestionAnswers = storyQuestionAnswers,
                showAerab = showAerab,
                onSpeakSentence = onSpeakSentence,
                onSpeakWord = onSpeakWord,
                onMarkRead = onMarkSentenceRead,
                onSpeakStory = onSpeakStory,
                onSpeakStoryLine = onSpeakStoryLine,
                activeStoryId = activeStoryId,
                activeStoryLineIndex = activeStoryLineIndex,
                isStoryPlaying = isStoryPlaying,
                onStopStory = onStopStory,
                onMarkStoryRead = onMarkStoryRead,
                onAnswerStoryQuestion = onAnswerStoryQuestion,
                onBack = onBackHome,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
