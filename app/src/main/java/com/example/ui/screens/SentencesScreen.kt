package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.QaidaRepository
import com.example.data.SentenceLesson
import com.example.data.StoryLesson
import com.example.data.StoryLine
import com.example.ui.components.BouncyQaidaCard
import com.example.ui.components.LocalSpeechStatus
import com.example.ui.components.QaidaAnimatedSpeakerIcon
import com.example.ui.components.RtlGridRow
import com.example.ui.components.SectionHeaderPill
import com.example.ui.components.UrduCenteredGlyph
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.UrduNumberText
import com.example.ui.components.formatUrduFractionPlain
import com.example.ui.components.toUrduDigits
import com.example.ui.components.withAerab
import com.example.ui.theme.QaidaEmeraldSuccess
import com.example.ui.theme.QaidaGoldStar
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaErrorAccent
import com.example.ui.theme.qaidaErrorContainer
import com.example.ui.theme.qaidaErrorOnContainer
import com.example.ui.theme.qaidaAmberBody
import com.example.ui.theme.qaidaAmberBorder
import com.example.ui.theme.qaidaAmberContainer
import com.example.ui.theme.qaidaAmberTitle
import com.example.ui.theme.qaidaMintBody
import com.example.ui.theme.qaidaMintContainer
import com.example.ui.theme.qaidaMintTitle
import com.example.ui.theme.qaidaSuccessAccent
import com.example.ui.theme.qaidaSuccessContainer
import com.example.ui.theme.qaidaSuccessOnContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SentencesScreen(
    readingTab: Int,
    onSelectReadingTab: (Int) -> Unit,
    readSentenceIds: Set<String>,
    readStoryIds: Set<String>,
    onSpeakSentence: (SentenceLesson, Int) -> Unit,
    onSpeakWord: (String, Int) -> Unit,
    onMarkRead: (String) -> Unit,
    onSpeakStory: (StoryLesson) -> Unit,
    onSpeakStoryLine: (StoryLine, Int) -> Unit,
    onMarkStoryRead: (String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    showAerab: Boolean = true,
    activeStoryId: String? = null,
    activeStoryLineIndex: Int? = null,
    isStoryPlaying: Boolean = false,
    onStopStory: () -> Unit = {},
    storyQuestionAnswers: Map<String, Int> = emptyMap(),
    onAnswerStoryQuestion: (StoryLesson, Int) -> Unit = { _, _ -> }
) {
    DisposableEffect(Unit) {
        onDispose { onStopStory() }
    }
    val isDark = isSystemInDarkTheme()
    val categories = remember {
        QaidaRepository.sentences.map { it.categoryUrdu }.distinct()
    }
    var selectedCategory by rememberSaveable { mutableStateOf<String?>(null) }
    val visibleSentences = remember(selectedCategory) {
        if (selectedCategory == null) {
            QaidaRepository.sentences
        } else {
            QaidaRepository.sentences.filter { it.categoryUrdu == selectedCategory }
        }
    }

    var selectedStoryIndex by rememberSaveable { mutableIntStateOf(0) }
    var isReadingStoryDetail by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 700.dp
        val isCompactHeight = maxHeight < 500.dp
        val maxContentWidth = if (isWide) 1040.dp else 680.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = maxContentWidth)
                .padding(horizontal = if (isCompactHeight) 12.dp else 16.dp)
        ) {
            // Compact Top Header + Mode Tabs (RTL)
            Spacer(modifier = Modifier.height(if (isCompactHeight) 6.dp else 12.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                onStopStory()
                                if (readingTab == 1 && !isWide && isReadingStoryDetail) {
                                    isReadingStoryDetail = false
                                } else {
                                    onBack()
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("sentences_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "واپس"
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        UrduNastaliqText(
                            text = stringResource(R.string.sentences_title),
                            fontSize = if (isCompactHeight) 20.sp else 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.4f
                        )
                    }

                    val doneCount = if (readingTab == 0) readSentenceIds.size else readStoryIds.size
                    val totalCount = if (readingTab == 0) QaidaRepository.sentences.size else QaidaRepository.stories.size
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = qaidaSuccessContainer(isDark),
                        border = BorderStroke(1.dp, qaidaSuccessAccent(isDark).copy(alpha = 0.6f))
                    ) {
                        UrduNumberText(
                            text = formatUrduFractionPlain(doneCount, totalCount),
                            fontSize = 15.sp,
                            color = qaidaSuccessOnContainer(isDark),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 6.dp else 10.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = readingTab == 0,
                        onClick = { onSelectReadingTab(0) },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.AutoStories,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tab_reading_sentences")
                    ) {
                        UrduNastaliqText(
                            text = stringResource(R.string.sentences_tab_title),
                            fontSize = 14.sp,
                            color = LocalContentColor.current,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.35f
                        )
                    }
                    SegmentedButton(
                        selected = readingTab == 1,
                        onClick = { onSelectReadingTab(1) },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        icon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("tab_reading_stories")
                    ) {
                        UrduNastaliqText(
                            text = stringResource(R.string.stories_tab_title),
                            fontSize = 14.sp,
                            color = LocalContentColor.current,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.35f
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(if (isCompactHeight) 8.dp else 12.dp))

            if (readingTab == 0) {
                // Simple Sentences Reader Tab
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = qaidaMintContainer(isDark),
                            border = BorderStroke(1.5.dp, qaidaMintTitle(isDark).copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(if (isCompactHeight) 12.dp else 16.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                UrduNastaliqText(
                                    text = "چھوٹے اور پیارے اُردو جملے پڑھیں",
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = qaidaMintTitle(isDark),
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.45f,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                UrduNastaliqText(
                                    text = "ہر لفظ پر دبا کر اس کی آواز سنیں، پھر پورا جملہ ملا کر پڑھیں!",
                                    fontSize = 15.sp,
                                    color = qaidaMintBody(isDark),
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.5f,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    // Category Filter Chips
                    item {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedCategory == null,
                                        onClick = { selectedCategory = null },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Filled.Apps,
                                                contentDescription = null,
                                                tint = if (selectedCategory == null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            UrduNastaliqText(
                                                text = "سب (${QaidaRepository.sentences.size.toUrduDigits()})",
                                                fontSize = 14.sp,
                                                color = if (selectedCategory == null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                softWrap = false,
                                                lineHeightMultiplier = 1.3f
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("sentence_filter_all")
                                    )
                                }
                                itemsIndexed(categories) { idx, cat ->
                                    val isSel = selectedCategory == cat
                                    val catIcon = when (cat) {
                                        "میرا گھر" -> Icons.Filled.Home
                                        "جانور و قدرت" -> Icons.Filled.Pets
                                        "اچھی عادتیں" -> Icons.Filled.Favorite
                                        "میرا اسکول" -> Icons.Filled.School
                                        else -> Icons.Filled.AutoStories
                                    }
                                    FilterChip(
                                        selected = isSel,
                                        onClick = { selectedCategory = if (isSel) null else cat },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = catIcon,
                                                contentDescription = null,
                                                tint = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        label = {
                                            UrduNastaliqText(
                                                text = cat,
                                                fontSize = 14.sp,
                                                color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                softWrap = false,
                                                lineHeightMultiplier = 1.3f
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary
                                        ),
                                        modifier = Modifier.testTag("sentence_filter_$idx")
                                    )
                                }
                            }
                        }
                    }

                    if (isWide) {
                        val chunked = visibleSentences.chunked(2)
                        items(chunked) { pair ->
                            RtlGridRow(
                                items = pair,
                                columns = 2,
                                horizontalSpacing = 14.dp
                            ) { item, _ ->
                                val idx = QaidaRepository.sentences.indexOf(item)
                                SentenceCard(
                                    item = item,
                                    index = idx,
                                    isRead = item.id in readSentenceIds,
                                    isDark = isDark,
                                    showAerab = showAerab,
                                    onSpeakSentence = { onSpeakSentence(item, idx) },
                                    onSpeakWord = onSpeakWord,
                                    onMarkRead = { onMarkRead(item.id) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    } else {
                        itemsIndexed(visibleSentences) { _, item ->
                            val idx = QaidaRepository.sentences.indexOf(item)
                            SentenceCard(
                                item = item,
                                index = idx,
                                isRead = item.id in readSentenceIds,
                                isDark = isDark,
                                showAerab = showAerab,
                                onSpeakSentence = { onSpeakSentence(item, idx) },
                                onSpeakWord = onSpeakWord,
                                onMarkRead = { onMarkRead(item.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                // Short Stories Section (چھوٹی کہانیاں)
                val safeStoryIndex = selectedStoryIndex.coerceIn(0, QaidaRepository.stories.lastIndex)
                val activeStory = QaidaRepository.stories[safeStoryIndex]

                if (isWide) {
                    // Tablet & Landscape 2-Pane Master-Detail Reader (Shelf Right, Reader Left in RTL)
                    val parentDir = LocalLayoutDirection.current
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .padding(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Right Pane: Story Shelf List
                            CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .fillMaxHeight()
                                ) {
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        item {
                                            SectionHeaderPill(
                                                urduTitle = "کہانیوں کا خزانہ",
                                                accentColor = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        itemsIndexed(QaidaRepository.stories) { idx, story ->
                                            StoryShelfCard(
                                                story = story,
                                                index = idx,
                                                isSelected = idx == safeStoryIndex,
                                                isRead = story.id in readStoryIds,
                                                isDark = isDark,
                                                showAerab = showAerab,
                                                onClick = {
                                                    if (idx != safeStoryIndex) onStopStory()
                                                    selectedStoryIndex = idx
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            // Left Pane: Active Story Reader
                            CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.5.dp,
                                        Color(activeStory.colorHex).adaptiveAccent(isDark).copy(alpha = 0.45f)
                                    ),
                                    modifier = Modifier
                                        .weight(1.45f)
                                        .fillMaxHeight()
                                ) {
                                    LazyColumn(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        item {
                                            StoryReaderContent(
                                                story = activeStory,
                                                storyIndex = safeStoryIndex,
                                                totalStories = QaidaRepository.stories.size,
                                                isRead = activeStory.id in readStoryIds,
                                                isDark = isDark,
                                                showAerab = showAerab,
                                                isPlayingThisStory = isStoryPlaying && activeStoryId == activeStory.id,
                                                activeLineIndex = if (activeStoryId == activeStory.id) activeStoryLineIndex else null,
                                                selectedQuestionOption = storyQuestionAnswers[activeStory.id],
                                                onAnswerQuestion = { optIdx -> onAnswerStoryQuestion(activeStory, optIdx) },
                                                onSpeakFullStory = { onSpeakStory(activeStory) },
                                                onStopStory = onStopStory,
                                                onSpeakLine = onSpeakStoryLine,
                                                onMarkStoryRead = { onMarkStoryRead(activeStory.id) },
                                                onPrevStory = {
                                                    if (safeStoryIndex > 0) {
                                                        onStopStory()
                                                        selectedStoryIndex = safeStoryIndex - 1
                                                    }
                                                },
                                                onNextStory = {
                                                    if (safeStoryIndex < QaidaRepository.stories.lastIndex) {
                                                        onStopStory()
                                                        selectedStoryIndex = safeStoryIndex + 1
                                                    }
                                                },
                                                onBackToShelf = null
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Phone Portrait: Shelf -> Reader with BackHandler
                    BackHandler(enabled = isReadingStoryDetail) {
                        onStopStory()
                        isReadingStoryDetail = false
                    }

                    if (isReadingStoryDetail) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                StoryReaderContent(
                                    story = activeStory,
                                    storyIndex = safeStoryIndex,
                                    totalStories = QaidaRepository.stories.size,
                                    isRead = activeStory.id in readStoryIds,
                                    isDark = isDark,
                                    showAerab = showAerab,
                                    isPlayingThisStory = isStoryPlaying && activeStoryId == activeStory.id,
                                    activeLineIndex = if (activeStoryId == activeStory.id) activeStoryLineIndex else null,
                                    selectedQuestionOption = storyQuestionAnswers[activeStory.id],
                                    onAnswerQuestion = { optIdx -> onAnswerStoryQuestion(activeStory, optIdx) },
                                    onSpeakFullStory = { onSpeakStory(activeStory) },
                                    onStopStory = onStopStory,
                                    onSpeakLine = onSpeakStoryLine,
                                    onMarkStoryRead = { onMarkStoryRead(activeStory.id) },
                                    onPrevStory = {
                                        if (safeStoryIndex > 0) {
                                            onStopStory()
                                            selectedStoryIndex = safeStoryIndex - 1
                                        }
                                    },
                                    onNextStory = {
                                        if (safeStoryIndex < QaidaRepository.stories.lastIndex) {
                                            onStopStory()
                                            selectedStoryIndex = safeStoryIndex + 1
                                        }
                                    },
                                    onBackToShelf = {
                                        onStopStory()
                                        isReadingStoryDetail = false
                                    }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = qaidaAmberContainer(isDark),
                                    border = BorderStroke(1.5.dp, qaidaAmberBorder(isDark).copy(alpha = 0.6f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        UrduNastaliqText(
                                            text = "آسان اور چھوٹی کہانیاں",
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = qaidaAmberTitle(isDark),
                                            textAlign = TextAlign.Right,
                                            lineHeightMultiplier = 1.45f,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        UrduNastaliqText(
                                            text = "سادہ اُردو میں پیاری اخلاقی کہانیاں پڑھیں اور ہر سطر دبا کر سنیں!",
                                            fontSize = 14.sp,
                                            color = qaidaAmberBody(isDark),
                                            textAlign = TextAlign.Right,
                                            lineHeightMultiplier = 1.5f,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                            itemsIndexed(QaidaRepository.stories) { idx, story ->
                                StoryShelfCard(
                                    story = story,
                                    index = idx,
                                    isSelected = idx == safeStoryIndex,
                                    isRead = story.id in readStoryIds,
                                    isDark = isDark,
                                    showAerab = showAerab,
                                    onClick = {
                                        selectedStoryIndex = idx
                                        isReadingStoryDetail = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryShelfCard(
    story: StoryLesson,
    index: Int,
    isSelected: Boolean,
    isRead: Boolean,
    isDark: Boolean,
    showAerab: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rawColor = Color(story.colorHex)
    val accentColor = rawColor.adaptiveAccent(isDark)
    val successAccent = qaidaSuccessAccent(isDark)

    BouncyQaidaCard(
        onClick = onClick,
        containerColor = if (isSelected) accentColor.copy(alpha = 0.16f) else accentColor.copy(alpha = 0.08f),
        borderColor = when {
            isSelected -> accentColor
            isRead -> successAccent
            else -> accentColor.copy(alpha = 0.4f)
        },
        modifier = modifier
            .fillMaxWidth()
            .testTag("story_shelf_card_${story.id}")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = story.emoji, fontSize = 34.sp)

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp)
                ) {
                    UrduNastaliqText(
                        text = story.titleUrdu.withAerab(showAerab),
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.45f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    UrduNastaliqText(
                        text = story.subtitleUrdu,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.4f,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isRead) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "پڑھ لی",
                            tint = successAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Surface(
                            shape = CircleShape,
                            color = accentColor.copy(alpha = 0.16f),
                            modifier = Modifier.size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                UrduCenteredGlyph(
                                    text = (index + 1).toUrduDigits(),
                                    color = accentColor,
                                    fontSize = 15.sp,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryReaderContent(
    story: StoryLesson,
    storyIndex: Int,
    totalStories: Int,
    isRead: Boolean,
    isDark: Boolean,
    showAerab: Boolean,
    isPlayingThisStory: Boolean,
    activeLineIndex: Int?,
    selectedQuestionOption: Int?,
    onAnswerQuestion: (Int) -> Unit,
    onSpeakFullStory: () -> Unit,
    onStopStory: () -> Unit,
    onSpeakLine: (StoryLine, Int) -> Unit,
    onMarkStoryRead: () -> Unit,
    onPrevStory: () -> Unit,
    onNextStory: () -> Unit,
    onBackToShelf: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val rawColor = Color(story.colorHex)
    val accentColor = rawColor.adaptiveAccent(isDark)
    val successAccent = qaidaSuccessAccent(isDark)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top Story Nav Controls (RTL)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (onBackToShelf != null) {
                    OutlinedButton(
                        onClick = onBackToShelf,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("story_back_to_shelf_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        UrduNastaliqText(
                            text = "تمام کہانیاں",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.3f
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(4.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPrevStory,
                        enabled = storyIndex > 0,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("story_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "پچھلی کہانی",
                            tint = if (storyIndex > 0) accentColor else MaterialTheme.colorScheme.outline
                        )
                    }
                    UrduNumberText(
                        text = formatUrduFractionPlain(storyIndex + 1, totalStories),
                        fontSize = 15.sp,
                        color = accentColor
                    )
                    IconButton(
                        onClick = onNextStory,
                        enabled = storyIndex < totalStories - 1,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("story_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "اگلی کہانی",
                            tint = if (storyIndex < totalStories - 1) accentColor else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }

        // Story Title Header Card (RTL — responsive stacked layout so titles never squeeze on phones)
        val isTitleActive = isPlayingThisStory && activeLineIndex == -1
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = accentColor.copy(alpha = if (isTitleActive) 0.20f else 0.12f)
                .compositeOver(MaterialTheme.colorScheme.surface),
            border = BorderStroke(if (isTitleActive) 2.5.dp else 1.5.dp, accentColor.copy(alpha = if (isTitleActive) 0.9f else 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(text = story.emoji, fontSize = 44.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            UrduNastaliqText(
                                text = story.titleUrdu.withAerab(showAerab),
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.45f,
                                modifier = Modifier.fillMaxWidth()
                            )
                            UrduNastaliqText(
                                text = story.subtitleUrdu,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.4f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                val speechStatus = LocalSpeechStatus.current
                val isStoryLoading = isPlayingThisStory && speechStatus.isSynthesizing
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Button(
                        onClick = { if (isPlayingThisStory) onStopStory() else onSpeakFullStory() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isPlayingThisStory) qaidaErrorAccent(isDark) else rawColor
                        ),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("story_listen_all_button")
                    ) {
                        QaidaAnimatedSpeakerIcon(
                            isLoading = isStoryLoading,
                            isSpeaking = isPlayingThisStory && !isStoryLoading && speechStatus.isSpeaking,
                            tint = Color.White,
                            ringColor = Color.White,
                            iconSize = 20.dp,
                            ringSize = 32.dp,
                            imageVector = if (isPlayingThisStory) Icons.Filled.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = if (isPlayingThisStory) "روکیں" else stringResource(R.string.stories_listen_all)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        UrduNastaliqText(
                            text = if (isPlayingThisStory) "کہانی روکیں" else stringResource(R.string.stories_listen_all),
                            fontSize = 15.sp,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.35f
                        )
                    }
                }
            }
        }

        // Story Lines (Interactive tap-to-listen with live narration highlight)
        story.lines.forEachIndexed { lineIdx, line ->
            val isLineActive = isPlayingThisStory && activeLineIndex == lineIdx
            BouncyQaidaCard(
                onClick = { onSpeakLine(line, lineIdx) },
                containerColor = if (isLineActive) {
                    accentColor.copy(alpha = 0.14f).compositeOver(MaterialTheme.colorScheme.surface)
                } else {
                    MaterialTheme.colorScheme.surface
                },
                borderColor = if (isLineActive) accentColor else accentColor.copy(alpha = 0.28f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("story_line_${story.id}_$lineIdx")
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        UrduNastaliqText(
                            text = line.urdu.withAerab(showAerab),
                            fontSize = 20.sp,
                            fontWeight = if (isLineActive) FontWeight.Bold else FontWeight.Normal,
                            color = if (isLineActive) accentColor else MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.55f,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        val lineSpeechStatus = LocalSpeechStatus.current
                        QaidaAnimatedSpeakerIcon(
                            isLoading = lineSpeechStatus.isLoadingText(line.ttsUrdu),
                            isSpeaking = lineSpeechStatus.isSpeakingText(line.ttsUrdu) || (isLineActive && !lineSpeechStatus.isSynthesizing),
                            tint = accentColor,
                            ringColor = accentColor,
                            iconSize = if (isLineActive) 22.dp else 20.dp,
                            ringSize = 34.dp,
                            contentDescription = "سنیں"
                        )
                    }
                }
            }
        }

        // Moral Box (کہانی کا سبق)
        val isMoralActive = isPlayingThisStory && activeLineIndex == story.lines.size
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = qaidaAmberContainer(isDark),
            border = BorderStroke(
                width = if (isMoralActive) 2.5.dp else 1.5.dp,
                color = if (isMoralActive) accentColor else qaidaAmberBorder(isDark).copy(alpha = 0.65f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.End
            ) {
                UrduNastaliqText(
                    text = stringResource(R.string.stories_moral_label),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = qaidaAmberTitle(isDark),
                    textAlign = TextAlign.Right,
                    lineHeightMultiplier = 1.4f,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                UrduNastaliqText(
                    text = story.moralUrdu.withAerab(showAerab),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = qaidaAmberBody(isDark),
                    textAlign = TextAlign.Right,
                    lineHeightMultiplier = 1.5f,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Story Comprehension MCQ Card
        story.question?.let { q ->
            val errAccent = qaidaErrorAccent(isDark)
            val errBg = qaidaErrorContainer(isDark)
            val errText = qaidaErrorOnContainer(isDark)
            val okBg = qaidaSuccessContainer(isDark)
            val okText = qaidaSuccessOnContainer(isDark)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("story_question_card_${story.id}")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Quiz,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            UrduNastaliqText(
                                text = "چھوٹا سوال (ستارہ جیتیں)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.4f
                            )
                        }
                    }
                    UrduNastaliqText(
                        text = q.promptUrdu.withAerab(showAerab),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.5f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    q.optionsUrdu.forEachIndexed { optIdx, optText ->
                        val isChosen = selectedQuestionOption == optIdx
                        val isRightOpt = optIdx == q.correctIndex
                        val cardBg = when {
                            isChosen && isRightOpt -> okBg
                            isChosen && !isRightOpt -> errBg
                            else -> accentColor.copy(alpha = 0.08f)
                        }
                        val cardBorder = when {
                            isChosen && isRightOpt -> successAccent
                            isChosen && !isRightOpt -> errAccent
                            else -> accentColor.copy(alpha = 0.35f)
                        }
                        val labelColor = when {
                            isChosen && isRightOpt -> okText
                            isChosen && !isRightOpt -> errText
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        BouncyQaidaCard(
                            onClick = { onAnswerQuestion(optIdx) },
                            containerColor = cardBg,
                            borderColor = cardBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("story_q_opt_${story.id}_$optIdx")
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    UrduNastaliqText(
                                        text = optText.withAerab(showAerab),
                                        fontSize = 16.sp,
                                        fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Normal,
                                        color = labelColor,
                                        textAlign = TextAlign.Right,
                                        lineHeightMultiplier = 1.45f,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (isChosen) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Icon(
                                            imageVector = if (isRightOpt) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                                            contentDescription = null,
                                            tint = if (isRightOpt) successAccent else errAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    val answeredRight = selectedQuestionOption == q.correctIndex
                    val answeredWrong = selectedQuestionOption != null && !answeredRight
                    AnimatedVisibility(
                        visible = answeredRight,
                        enter = fadeIn() + expandVertically() + scaleIn(
                            initialScale = 0.85f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        BouncyQaidaCard(
                            onClick = { onAnswerQuestion(q.correctIndex) },
                            containerColor = okBg,
                            borderColor = successAccent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 52.dp)
                                .testTag("story_q_shabash_${story.id}")
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(QaidaGoldStar.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = QaidaGoldStar,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        UrduNastaliqText(
                                            text = "شاباش! بالکل درست جواب!",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = okText,
                                            textAlign = TextAlign.Right,
                                            lineHeightMultiplier = 1.4f,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        UrduNastaliqText(
                                            text = "+۱ ستارہ — دوبارہ سننے کے لیے دبائیں",
                                            fontSize = 12.sp,
                                            color = okText.copy(alpha = 0.85f),
                                            textAlign = TextAlign.Right,
                                            lineHeightMultiplier = 1.35f,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "شاباش سنیں",
                                        tint = successAccent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                    AnimatedVisibility(
                        visible = answeredWrong,
                        enter = fadeIn() + expandVertically(),
                        exit = fadeOut() + shrinkVertically()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = errBg,
                            border = BorderStroke(1.2.dp, errAccent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("story_q_try_again_${story.id}")
                        ) {
                            UrduNastaliqText(
                                text = "دوبارہ کہانی دیکھ کر صحیح جواب چنیں!",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = errText,
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.4f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        // Complete Story Button
        Button(
            onClick = onMarkStoryRead,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRead) QaidaEmeraldSuccess else rawColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .testTag("story_mark_read_${story.id}")
        ) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = stringResource(R.string.stories_mark_read),
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            UrduNastaliqText(
                text = if (isRead) "شاباش! کہانی مکمل ہو گئی" else stringResource(R.string.stories_mark_read),
                fontSize = 16.sp,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
                lineHeightMultiplier = 1.35f
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceCard(
    item: SentenceLesson,
    index: Int,
    isRead: Boolean,
    isDark: Boolean,
    showAerab: Boolean,
    onSpeakSentence: () -> Unit,
    onSpeakWord: (String, Int) -> Unit,
    onMarkRead: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rawColor = Color(item.colorHex)
    val accentColor = rawColor.adaptiveAccent(isDark)
    val successAccent = qaidaSuccessAccent(isDark)
    val opaqueTint = accentColor.copy(alpha = 0.09f).compositeOver(MaterialTheme.colorScheme.surface)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = opaqueTint,
        border = BorderStroke(
            width = if (isRead) 2.dp else 1.5.dp,
            color = if (isRead) successAccent else accentColor.copy(alpha = 0.42f)
        ),
        modifier = modifier.testTag("sentence_card_${item.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (item.emoji.isNotEmpty()) {
                            Text(text = item.emoji, fontSize = 30.sp)
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isRead) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = qaidaSuccessContainer(isDark),
                                    border = BorderStroke(1.dp, successAccent)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = "پڑھ لیا",
                                            tint = successAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        UrduNastaliqText(
                                            text = "مکمل",
                                            fontSize = 12.sp,
                                            color = qaidaSuccessOnContainer(isDark),
                                            maxLines = 1,
                                            softWrap = false,
                                            lineHeightMultiplier = 1.3f
                                        )
                                    }
                                }
                            } else {
                                UrduNumberText(
                                    text = (index + 1).toUrduDigits(),
                                    fontSize = 15.sp,
                                    color = accentColor
                                )
                            }
                        }
                    }
                }

                // Full Urdu Nastaliq Sentence
                UrduNastaliqText(
                    text = item.sentenceUrdu.withAerab(showAerab),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    textAlign = TextAlign.Right,
                    lineHeightMultiplier = 1.5f,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = item.english,
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDirection = TextDirection.Ltr
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )

                // Interactive Word-by-Word RTL Chips
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item.wordsUrdu.forEachIndexed { wordIdx, word ->
                            val spokenWord = if (item.id == "s_ammi" && word.trimEnd('۔', '،', '؟', '!', '.', ',') == "کیا") {
                                "کِیا"
                            } else {
                                word
                            }
                            BouncyQaidaCard(
                                onClick = { onSpeakWord(spokenWord, wordIdx) },
                                containerColor = MaterialTheme.colorScheme.surface,
                                borderColor = accentColor.copy(alpha = 0.35f),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sentence_word_${item.id}_$wordIdx")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    UrduNastaliqText(
                                        text = word.withAerab(showAerab),
                                        fontSize = 20.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        lineHeightMultiplier = 1.35f
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.height(12.dp))
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onSpeakSentence,
                            border = BorderStroke(1.5.dp, accentColor),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("sentence_listen_${item.id}")
                        ) {
                            val sentenceSpeechStatus = LocalSpeechStatus.current
                            QaidaAnimatedSpeakerIcon(
                                isLoading = sentenceSpeechStatus.isLoadingText(item.ttsUrdu),
                                isSpeaking = sentenceSpeechStatus.isSpeakingText(item.ttsUrdu),
                                tint = accentColor,
                                ringColor = accentColor,
                                iconSize = 18.dp,
                                ringSize = 30.dp,
                                contentDescription = stringResource(R.string.sentences_listen)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            UrduNastaliqText(
                                text = stringResource(R.string.sentences_listen),
                                fontSize = 13.sp,
                                color = accentColor,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }

                        Button(
                            onClick = onMarkRead,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRead) QaidaEmeraldSuccess else rawColor
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("sentence_read_${item.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = stringResource(R.string.sentences_mark_read),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            UrduNastaliqText(
                                text = stringResource(R.string.sentences_mark_read),
                                fontSize = 13.sp,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }
                    }
                }
            }
        }
    }
}
