package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.GupShupMode
import com.example.audio.SpeechSpeed
import com.example.audio.UrduAiState
import com.example.data.QuizMode
import com.example.data.QuizQuestion
import com.example.ui.CategorySortUiState
import com.example.ui.ClozeUiState
import com.example.ui.CountPickUiState
import com.example.ui.MemoryMatchUiState
import com.example.ui.QuizUiState
import com.example.ui.SentenceBuilderUiState
import com.example.ui.SharartiNauUiState
import com.example.ui.components.BouncyQaidaCard
import com.example.ui.components.CategorySortGameSection
import com.example.ui.components.ClozeGameSection
import com.example.ui.components.CountAndPickGameSection
import com.example.ui.components.GupShupInputBar
import com.example.ui.components.GupShupSection
import com.example.ui.components.LocalSpeechStatus
import com.example.ui.components.MemoryMatchGameSection
import com.example.ui.components.QaidaAnimatedSpeakerIcon
import com.example.ui.components.RtlGridRow
import com.example.ui.components.SentenceBuilderGameSection
import com.example.ui.components.UrduCenteredGlyph
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.UrduNumberText
import com.example.ui.components.UrduShapeIllustration
import com.example.ui.components.formatUrduFraction
import com.example.ui.components.formatUrduFractionPlain
import com.example.ui.components.toUrduDigits
import com.example.ui.components.withAerab
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaAmberBody
import com.example.ui.theme.qaidaAmberBorder
import com.example.ui.theme.qaidaAmberContainer
import com.example.ui.theme.qaidaAmberTitle
import com.example.ui.theme.qaidaErrorAccent
import com.example.ui.theme.qaidaErrorContainer
import com.example.ui.theme.qaidaErrorOnContainer
import com.example.ui.theme.qaidaMintBody
import com.example.ui.theme.qaidaMintContainer
import com.example.ui.theme.qaidaMintTitle
import com.example.ui.theme.qaidaSuccessAccent
import com.example.ui.theme.qaidaSuccessContainer
import com.example.ui.theme.qaidaSuccessOnContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayAndAdabScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    quizState: QuizUiState,
    onPlayQuizAudio: () -> Unit,
    onAnswerQuiz: (String) -> Unit,
    onNextQuizQuestion: () -> Unit,
    onRestartQuiz: () -> Unit,
    modifier: Modifier = Modifier,
    showAerab: Boolean = true,
    quizMode: QuizMode = QuizMode.MIXED,
    onSelectQuizMode: (QuizMode) -> Unit = {},
    sharartiState: SharartiNauUiState = SharartiNauUiState(),
    onSpeakSharartiLetter: () -> Unit = {},
    onAnswerShararti: (Boolean) -> Unit = {},
    onNextShararti: () -> Unit = {},
    onRestartShararti: () -> Unit = {},
    clozeState: ClozeUiState = ClozeUiState(),
    onSpeakClozeWord: () -> Unit = {},
    onAnswerCloze: (String) -> Unit = {},
    onNextCloze: () -> Unit = {},
    onRestartCloze: () -> Unit = {},
    practiceStreak: Int = 0,
    memoryState: MemoryMatchUiState = MemoryMatchUiState(),
    onToggleMemoryTopic: (Boolean) -> Unit = {},
    onTapMemoryCard: (Int) -> Unit = {},
    onRestartMemory: () -> Unit = {},
    sentenceBuilderState: SentenceBuilderUiState = SentenceBuilderUiState(),
    onSpeakSentenceBuild: () -> Unit = {},
    onTapSentenceBuildTile: (Int) -> Unit = {},
    onUndoSentenceBuild: () -> Unit = {},
    onNextSentenceBuild: () -> Unit = {},
    onRestartSentenceBuild: () -> Unit = {},
    categorySortState: CategorySortUiState = CategorySortUiState(),
    onSpeakSortItem: () -> Unit = {},
    onPickCategoryBasket: (Boolean) -> Unit = {},
    onNextCategorySort: () -> Unit = {},
    onRestartCategorySort: () -> Unit = {},
    countPickState: CountPickUiState = CountPickUiState(),
    onSpeakCountPickPrompt: () -> Unit = {},
    onSelectCountPick: (Int) -> Unit = {},
    onNextCountPick: () -> Unit = {},
    onRestartCountPick: () -> Unit = {},
    aiState: UrduAiState = UrduAiState(),
    onSendChatMessage: (String) -> Unit = {},
    onSpeakChatMessage: (String) -> Unit = {},
    onStopChatSpeech: () -> Unit = {},
    onSelectChatMode: (GupShupMode) -> Unit = {},
    onSelectChatSpeed: (SpeechSpeed) -> Unit = {},
    onClearChat: () -> Unit = {},
    onOpenParentSettings: () -> Unit = {},
    onSendChatAudio: (ByteArray, String) -> Unit = { _, _ -> }
) {
    val isDark = isSystemInDarkTheme()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 680.dp
        val isCompactHeight = maxHeight < 500.dp
        val memoryColumns = if (maxWidth >= 600.dp) 4 else 3
        val maxContentWidth = if (isWide) 980.dp else 680.dp

        val listState = rememberLazyListState()
        var lastScrollTriggerSize by rememberSaveable { androidx.compose.runtime.mutableIntStateOf(aiState.messages.size) }
        LaunchedEffect(selectedTab, aiState.messages.size, aiState.isThinking) {
            val messageAdded = aiState.messages.size > lastScrollTriggerSize
            if (selectedTab == 1 && (messageAdded || aiState.isThinking) && listState.layoutInfo.totalItemsCount > 0) {
                listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - 1)
            }
            lastScrollTriggerSize = aiState.messages.size
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = maxContentWidth)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(if (isCompactHeight) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 14.dp)
            ) {
            item {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedTab == 0,
                            onClick = { onSelectTab(0) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.SportsEsports,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tab_quiz")
                        ) {
                            UrduNastaliqText(
                                text = stringResource(R.string.tab_quiz),
                                fontSize = 14.sp,
                                color = LocalContentColor.current,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }
                        SegmentedButton(
                            selected = selectedTab == 1,
                            onClick = { onSelectTab(1) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Chat,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tab_gup_shup")
                        ) {
                            UrduNastaliqText(
                                text = stringResource(R.string.tab_gup_shup),
                                fontSize = 14.sp,
                                color = LocalContentColor.current,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                item {
                    val modeMeta = mapOf(
                        QuizMode.MIXED to ("🎧" to 0xFF0F766E),
                        QuizMode.HARKAAT to ("🔊" to 0xFF0284C7),
                        QuizMode.SHARARTI_NAU to ("🔤" to 0xFFD97706),
                        QuizMode.WORD_PAIRS to ("🧩" to 0xFF8E24AA),
                        QuizMode.HAM_AWAAZ to ("🎵" to 0xFF1E88E5),
                        QuizMode.MISSING_LETTER to ("✏️" to 0xFFE11D48),
                        QuizMode.MEMORY_MATCH to ("🃏" to 0xFF16A34A),
                        QuizMode.SENTENCE_BUILDER to ("🧱" to 0xFF0D9488),
                        QuizMode.CATEGORY_SORT to ("🧺" to 0xFFEA580C),
                        QuizMode.COUNT_AND_PICK to ("🔢" to 0xFF7C3AED)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (practiceStreak > 0) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFFB923C).copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, Color(0xFFEA580C).copy(alpha = 0.5f)),
                                        modifier = Modifier.testTag("practice_streak_badge")
                                    ) {
                                        UrduNastaliqText(
                                            text = "🔥 مسلسل درست: ${practiceStreak.toUrduDigits()}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFC2410C).adaptiveAccent(isDark),
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("quiz_mode_hub_row")
                            ) {
                                itemsIndexed(QuizMode.entries) { _, mode ->
                                    val isSel = quizMode == mode
                                    val (emoji, hex) = modeMeta[mode] ?: ("🎮" to 0xFF0F766E)
                                    val accent = Color(hex).adaptiveAccent(isDark)
                                    Surface(
                                        onClick = { onSelectQuizMode(mode) },
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (isSel) accent else accent.copy(alpha = 0.10f),
                                        border = BorderStroke(if (isSel) 2.dp else 1.dp, accent.copy(alpha = if (isSel) 1f else 0.4f)),
                                        modifier = Modifier
                                            .heightIn(min = 52.dp)
                                            .testTag("quiz_mode_${mode.name.lowercase()}")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        ) {
                                            Text(text = emoji, fontSize = 18.sp)
                                            UrduNastaliqText(
                                                text = mode.labelUrdu,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) Color.White else MaterialTheme.colorScheme.onSurface,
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

                if (quizMode == QuizMode.SHARARTI_NAU) {
                    item {
                        SharartiNauGameSection(
                            state = sharartiState,
                            isDark = isDark,
                            isCompactHeight = isCompactHeight,
                            showAerab = showAerab,
                            onSpeakLetter = onSpeakSharartiLetter,
                            onAnswer = onAnswerShararti,
                            onNext = onNextShararti,
                            onRestart = onRestartShararti
                        )
                    }
                } else if (quizMode == QuizMode.MISSING_LETTER) {
                    item {
                        ClozeGameSection(
                            state = clozeState,
                            isDark = isDark,
                            isCompactHeight = isCompactHeight,
                            showAerab = showAerab,
                            onSpeakWord = onSpeakClozeWord,
                            onSelectChar = onAnswerCloze,
                            onNext = onNextCloze,
                            onRestart = onRestartCloze
                        )
                    }
                } else if (quizMode == QuizMode.MEMORY_MATCH) {
                    item {
                        MemoryMatchGameSection(
                            state = memoryState,
                            columns = memoryColumns,
                            isDark = isDark,
                            isCompactHeight = isCompactHeight,
                            showAerab = showAerab,
                            onToggleTopic = onToggleMemoryTopic,
                            onTapCard = onTapMemoryCard,
                            onRestart = onRestartMemory
                        )
                    }
                } else if (quizMode == QuizMode.SENTENCE_BUILDER) {
                    item {
                        SentenceBuilderGameSection(
                            state = sentenceBuilderState,
                            isDark = isDark,
                            isCompactHeight = isCompactHeight,
                            showAerab = showAerab,
                            onSpeakSentence = onSpeakSentenceBuild,
                            onTapWordTile = onTapSentenceBuildTile,
                            onUndoLast = onUndoSentenceBuild,
                            onNext = onNextSentenceBuild,
                            onRestart = onRestartSentenceBuild
                        )
                    }
                } else if (quizMode == QuizMode.CATEGORY_SORT) {
                    item {
                        CategorySortGameSection(
                            state = categorySortState,
                            isDark = isDark,
                            isCompactHeight = isCompactHeight,
                            showAerab = showAerab,
                            onSpeakItem = onSpeakSortItem,
                            onPickBasket = onPickCategoryBasket,
                            onNext = onNextCategorySort,
                            onRestart = onRestartCategorySort
                        )
                    }
                } else if (quizMode == QuizMode.COUNT_AND_PICK) {
                    item {
                        CountAndPickGameSection(
                            state = countPickState,
                            isDark = isDark,
                            isCompactHeight = isCompactHeight,
                            showAerab = showAerab,
                            onSelectCount = onSelectCountPick,
                            onNext = onNextCountPick,
                            onRestart = onRestartCountPick,
                            onSpeakPrompt = onSpeakCountPickPrompt
                        )
                    }
                } else if (quizState.isRoundComplete) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(2.dp, Color(0xFFF59E0B)),
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_star_garden_1797532211750),
                                    contentDescription = "شاباش",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (isCompactHeight) 140.dp else 210.dp)
                                        .clip(RoundedCornerShape(20.dp))
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                UrduNastaliqText(
                                    text = "شاباش!",
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    lineHeightMultiplier = 1.45f
                                )
                                UrduNastaliqText(
                                    text = "آپ کا اسکور: ${formatUrduFraction(quizState.score, quizState.questions.size)}",
                                    fontSize = 22.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeightMultiplier = 1.45f
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Button(
                                    onClick = onRestartQuiz,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("quiz_restart_button")
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Filled.Refresh,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            UrduNastaliqText(
                                                text = stringResource(R.string.quiz_restart),
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onPrimary,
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
                } else {
                    val question = quizState.currentQuestion
                    if (question != null) {
                        item {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        UrduNastaliqText(
                                            text = "اسکور: ${quizState.score.toUrduDigits()}",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary,
                                            lineHeightMultiplier = 1.4f
                                        )
                                        UrduNumberText(
                                            text = formatUrduFractionPlain(quizState.currentIndex + 1, quizState.questions.size),
                                            fontSize = 15.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { (quizState.currentIndex + 1).toFloat() / quizState.questions.size.toFloat() },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(50))
                                    )
                                }
                            }
                        }

                        if (isWide) {
                            // Tablet & Landscape 2-Pane RTL Mashq Layout (Prompt on Right, Options on Left)
                            item {
                                val parentDir = LocalLayoutDirection.current
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Max),
                                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                            QuizPromptCard(
                                                question = question,
                                                compact = isCompactHeight,
                                                showAerab = showAerab,
                                                onPlayQuizAudio = onPlayQuizAudio,
                                                modifier = Modifier
                                                    .weight(0.9f)
                                                    .fillMaxHeight()
                                            )
                                        }
                                        CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                            Column(
                                                modifier = Modifier
                                                    .weight(1.25f)
                                                    .fillMaxHeight(),
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                val optionRows = question.options.chunked(2)
                                                optionRows.forEachIndexed { rowIdx, rowOpts ->
                                                    QuizOptionsRow(
                                                        rowOpts = rowOpts,
                                                        rowIdx = rowIdx,
                                                        quizState = quizState,
                                                        question = question,
                                                        isDark = isDark,
                                                        showAerab = showAerab,
                                                        onAnswerQuiz = onAnswerQuiz
                                                    )
                                                }
                                                if (quizState.selectedOptionId != null) {
                                                    QuizFeedbackCard(
                                                        question = question,
                                                        selectedOptionId = quizState.selectedOptionId,
                                                        isDark = isDark,
                                                        showAerab = showAerab,
                                                        onNextQuizQuestion = onNextQuizQuestion
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            item {
                                QuizPromptCard(
                                    question = question,
                                    compact = isCompactHeight,
                                    showAerab = showAerab,
                                    onPlayQuizAudio = onPlayQuizAudio,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            val optionRows = question.options.chunked(2)
                            itemsIndexed(optionRows) { rowIdx, rowOpts ->
                                QuizOptionsRow(
                                    rowOpts = rowOpts,
                                    rowIdx = rowIdx,
                                    quizState = quizState,
                                    question = question,
                                    isDark = isDark,
                                    showAerab = showAerab,
                                    onAnswerQuiz = onAnswerQuiz
                                )
                            }

                            if (quizState.selectedOptionId != null) {
                                item {
                                    QuizFeedbackCard(
                                        question = question,
                                        selectedOptionId = quizState.selectedOptionId,
                                        isDark = isDark,
                                        showAerab = showAerab,
                                        onNextQuizQuestion = onNextQuizQuestion
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Gup Shup (گپ شپ) — Hybrid Kid-Safe Urdu AI Chat + Local System TTS Fallback
                item {
                    GupShupSection(
                        aiState = aiState,
                        onSendMessage = onSendChatMessage,
                        onSpeakMessage = onSpeakChatMessage,
                        onStopSpeech = onStopChatSpeech,
                        onSelectMode = onSelectChatMode,
                        onSelectSpeed = onSelectChatSpeed,
                        onClearConversation = onClearChat,
                        onOpenParentSettings = onOpenParentSettings,
                        showInlineInputBar = false,
                        onSendAudio = onSendChatAudio
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }

            if (selectedTab == 1) {
                GupShupInputBar(
                    aiState = aiState,
                    onSendMessage = onSendChatMessage,
                    onSendAudio = onSendChatAudio,
                    pinned = true
                )
            }
        }
    }
}

@Composable
private fun QuizPromptCard(
    question: QuizQuestion,
    compact: Boolean,
    showAerab: Boolean,
    onPlayQuizAudio: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.primaryContainer
            .copy(alpha = 0.45f)
            .compositeOver(MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (compact) 14.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (question.promptShapeKind != null) {
                UrduShapeIllustration(
                    kind = question.promptShapeKind,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(if (compact) 48.dp else 60.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
            } else if (question.promptHintDrawableRes != null) {
                Image(
                    painter = painterResource(id = question.promptHintDrawableRes),
                    contentDescription = null,
                    modifier = Modifier.size(if (compact) 44.dp else 54.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
            } else if (question.promptHintEmoji.isNotEmpty()) {
                Text(text = question.promptHintEmoji, fontSize = if (compact) 36.sp else 44.sp)
                Spacer(modifier = Modifier.height(4.dp))
            }
            UrduNastaliqText(
                text = question.promptUrdu.withAerab(showAerab),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                lineHeightMultiplier = 1.48f,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            UrduNastaliqText(
                text = stringResource(R.string.quiz_listen_prompt),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                lineHeightMultiplier = 1.45f,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onPlayQuizAudio,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("quiz_replay_sound_button")
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val speechStatus = LocalSpeechStatus.current
                        QaidaAnimatedSpeakerIcon(
                            isLoading = speechStatus.isLoadingText(question.spokenUrdu),
                            isSpeaking = speechStatus.isSpeakingText(question.spokenUrdu),
                            tint = MaterialTheme.colorScheme.onPrimary,
                            ringColor = MaterialTheme.colorScheme.onPrimary,
                            iconSize = 18.dp,
                            ringSize = 30.dp,
                            contentDescription = stringResource(R.string.quiz_play_again)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        UrduNastaliqText(
                            text = stringResource(R.string.quiz_play_again),
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onPrimary,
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

@Composable
private fun QuizOptionsRow(
    rowOpts: List<com.example.data.QuizOption>,
    rowIdx: Int,
    quizState: QuizUiState,
    question: QuizQuestion,
    isDark: Boolean,
    showAerab: Boolean,
    onAnswerQuiz: (String) -> Unit
) {
    val successAccent = qaidaSuccessAccent(isDark)
    val successBg = qaidaSuccessContainer(isDark)
    val errorAccent = qaidaErrorAccent(isDark)
    val errorBg = qaidaErrorContainer(isDark)

    RtlGridRow(
        items = rowOpts,
        columns = 2,
        horizontalSpacing = 12.dp
    ) { opt, colIdx ->
        val answered = quizState.selectedOptionId != null
        val isSelected = quizState.selectedOptionId == opt.id
        val isCorrect = opt.id == question.correctId
        val optAccent = Color(opt.colorHex).adaptiveAccent(isDark)

        val cardBg = when {
            answered && isCorrect -> successBg
            answered && isSelected && !isCorrect -> errorBg
            else -> optAccent.copy(alpha = 0.11f)
        }
        val cardBorder = when {
            answered && isCorrect -> successAccent
            answered && isSelected && !isCorrect -> errorAccent
            else -> optAccent.copy(alpha = 0.5f)
        }
        val glyphColor = when {
            answered && isCorrect -> qaidaSuccessOnContainer(isDark)
            answered && isSelected && !isCorrect -> qaidaErrorOnContainer(isDark)
            else -> optAccent
        }

        BouncyQaidaCard(
            onClick = { onAnswerQuiz(opt.id) },
            containerColor = cardBg,
            borderColor = cardBorder,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .testTag("quiz_option_${rowIdx}_$colIdx")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (opt.shapeKind != null) {
                    UrduShapeIllustration(
                        kind = opt.shapeKind,
                        color = glyphColor,
                        modifier = Modifier.size(46.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                } else if (opt.drawableRes != null) {
                    Image(
                        painter = painterResource(id = opt.drawableRes),
                        contentDescription = null,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                } else if (opt.emoji.isNotEmpty()) {
                    Text(text = opt.emoji, fontSize = 26.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                }
                if (opt.displayUrdu.length <= 2) {
                    UrduCenteredGlyph(
                        text = opt.displayUrdu,
                        color = glyphColor,
                        fontSize = 42.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                    )
                } else {
                    UrduNastaliqText(
                        text = opt.displayUrdu.withAerab(showAerab),
                        fontSize = if (opt.shapeKind != null) 26.sp else 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = glyphColor,
                        lineHeightMultiplier = 1.45f
                    )
                }
                if (answered) {
                    Text(
                        text = opt.englishHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = when {
                            isCorrect -> qaidaSuccessOnContainer(isDark).copy(alpha = 0.85f)
                            isSelected -> qaidaErrorOnContainer(isDark).copy(alpha = 0.85f)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QuizFeedbackCard(
    question: QuizQuestion,
    selectedOptionId: String,
    isDark: Boolean,
    showAerab: Boolean,
    onNextQuizQuestion: () -> Unit
) {
    val isRight = selectedOptionId == question.correctId
    val correctOption = question.options.firstOrNull { it.id == question.correctId }
    val bg = if (isRight) qaidaSuccessContainer(isDark) else qaidaErrorContainer(isDark)
    val border = if (isRight) qaidaSuccessAccent(isDark) else qaidaErrorAccent(isDark)
    val textColor = if (isRight) qaidaSuccessOnContainer(isDark) else qaidaErrorOnContainer(isDark)
    val feedbackText = if (isRight) {
        "شاباش! درست جواب (+۱ ستارہ)"
    } else {
        "کوئی بات نہیں! درست جواب: «${correctOption?.displayUrdu.orEmpty().withAerab(showAerab)}»"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.5.dp, border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_feedback_banner")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isRight) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                        contentDescription = null,
                        tint = border,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    UrduNastaliqText(
                        text = feedbackText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.45f,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Button(
                    onClick = onNextQuizQuestion,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRight) Color(0xFF16A34A) else Color(0xFFE11D48)
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("quiz_next_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        UrduNastaliqText(
                            text = stringResource(R.string.quiz_next),
                            fontSize = 14.sp,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.35f
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SharartiNauGameSection(
    state: SharartiNauUiState,
    isDark: Boolean,
    isCompactHeight: Boolean,
    showAerab: Boolean,
    onSpeakLetter: () -> Unit,
    onAnswer: (Boolean) -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit
) {
    val successAccent = qaidaSuccessAccent(isDark)
    val successBg = qaidaSuccessContainer(isDark)
    val successText = qaidaSuccessOnContainer(isDark)
    val errorAccent = qaidaErrorAccent(isDark)
    val errorBg = qaidaErrorContainer(isDark)
    val errorText = qaidaErrorOnContainer(isDark)

    if (state.isRoundComplete) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, Color(0xFFF59E0B)),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("shararti_complete_card")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_star_garden_1797532211750),
                    contentDescription = "شاباش",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isCompactHeight) 140.dp else 200.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                UrduNastaliqText(
                    text = "شاباش!",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                UrduNastaliqText(
                    text = "شرارتی نو کا اسکور: ${formatUrduFraction(state.score, state.deck.size)}",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("shararti_restart_button")
                ) {
                    UrduNastaliqText(
                        text = stringResource(R.string.quiz_restart),
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
        return
    }

    val letter = state.currentLetter ?: return
    val rawColor = Color(letter.colorHex)
    val accent = rawColor.adaptiveAccent(isDark)
    val answered = state.lastGuessJoinsLeft != null
    val isCorrect = state.lastGuessJoinsLeft == letter.joinsLeft

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Explanation Banner + Progress
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = qaidaAmberContainer(isDark),
            border = BorderStroke(1.5.dp, qaidaAmberBorder(isDark).copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalAlignment = Alignment.End
            ) {
                UrduNastaliqText(
                    text = "آگے نہ جڑنے والے حروف (شرارتی نو): ا، د، ڈ، ذ، ر، ڑ، ز، ژ، و".withAerab(showAerab),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = qaidaAmberTitle(isDark),
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
                UrduNastaliqText(
                    text = "یہ حروف اپنے پیچھے والے حرف سے جڑ سکتے ہیں مگر آگے نہیں جڑتے۔ بتائیں کیا یہ حرف آگے جڑتا ہے؟".withAerab(showAerab),
                    fontSize = 14.sp,
                    color = qaidaAmberBody(isDark),
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                UrduNastaliqText(
                    text = "اسکور: ${state.score.toUrduDigits()}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                UrduNumberText(
                    text = formatUrduFractionPlain(state.currentIndex + 1, state.deck.size),
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        LinearProgressIndicator(
            progress = { (state.currentIndex + 1).toFloat() / state.deck.size.coerceAtLeast(1).toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        // Target Letter Stage
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = accent.copy(alpha = 0.10f).compositeOver(MaterialTheme.colorScheme.surface),
            border = BorderStroke(2.dp, accent.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("shararti_letter_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BouncyQaidaCard(
                    onClick = onSpeakLetter,
                    containerColor = rawColor,
                    borderColor = accent,
                    modifier = Modifier.size(if (isCompactHeight) 96.dp else 118.dp)
                ) {
                    UrduCenteredGlyph(
                        text = letter.char,
                        color = Color.White,
                        fontSize = if (isCompactHeight) 56.sp else 68.sp,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                UrduNastaliqText(
                    text = letter.nameUrdu,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Button(
                    onClick = onSpeakLetter,
                    colors = ButtonDefaults.buttonColors(containerColor = rawColor),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("shararti_speak_button")
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "آواز سنیں",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            UrduNastaliqText(
                                text = "آواز سنیں",
                                fontSize = 15.sp,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // Two Large Sorting Buttons (RTL)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BouncyQaidaCard(
                    onClick = { onAnswer(false) },
                    containerColor = when {
                        answered && !letter.joinsLeft -> successBg
                        answered && state.lastGuessJoinsLeft == false && letter.joinsLeft -> errorBg
                        else -> Color(0xFFE11D48).adaptiveAccent(isDark).copy(alpha = 0.12f)
                    },
                    borderColor = when {
                        answered && !letter.joinsLeft -> successAccent
                        answered && state.lastGuessJoinsLeft == false && letter.joinsLeft -> errorAccent
                        else -> Color(0xFFE11D48).adaptiveAccent(isDark)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 68.dp)
                        .testTag("shararti_answer_no_join")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        UrduNastaliqText(
                            text = "آگے نہیں جڑتا",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                BouncyQaidaCard(
                    onClick = { onAnswer(true) },
                    containerColor = when {
                        answered && letter.joinsLeft -> successBg
                        answered && state.lastGuessJoinsLeft == true && !letter.joinsLeft -> errorBg
                        else -> Color(0xFF0F766E).adaptiveAccent(isDark).copy(alpha = 0.12f)
                    },
                    borderColor = when {
                        answered && letter.joinsLeft -> successAccent
                        answered && state.lastGuessJoinsLeft == true && !letter.joinsLeft -> errorAccent
                        else -> Color(0xFF0F766E).adaptiveAccent(isDark)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 68.dp)
                        .testTag("shararti_answer_joins")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        UrduNastaliqText(
                            text = "آگے جڑتا ہے",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (answered) {
            val explanation = when {
                letter.isSharartiNau -> "«${letter.char}» شرارتی نو میں سے ہے، اس لیے یہ آگے نہیں جڑتا۔"
                !letter.joinsLeft -> "«${letter.char}» بھی آگے نہیں جڑتا۔"
                else -> "«${letter.char}» دوست حرف ہے، یہ آگے والے حرف سے جڑتا ہے۔"
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isCorrect) successBg else errorBg,
                border = BorderStroke(1.5.dp, if (isCorrect) successAccent else errorAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shararti_feedback_banner")
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        UrduNastaliqText(
                            text = (if (isCorrect) "شاباش! " else "یاد رکھیں: ") + explanation.withAerab(showAerab),
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCorrect) successText else errorText,
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.48f,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = onNext,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCorrect) Color(0xFF16A34A) else Color(0xFFE11D48)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("shararti_next_button")
                        ) {
                            UrduNastaliqText(
                                text = "اگلا حرف",
                                fontSize = 14.sp,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}
