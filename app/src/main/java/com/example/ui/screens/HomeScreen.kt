package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlin.random.Random
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.GeneratedDailyWord
import com.example.data.QaidaProgress
import com.example.data.QaidaRepository
import com.example.data.QaidaWord
import com.example.data.QuizMode
import com.example.data.SentenceLesson
import com.example.data.StoryLesson
import com.example.data.UrduLetter
import com.example.ui.components.BouncyQaidaCard
import com.example.ui.components.LocalSpeechStatus
import com.example.ui.components.QaidaAnimatedSpeakerIcon
import com.example.ui.components.RtlGridRow
import com.example.ui.components.SectionHeaderPill
import com.example.ui.components.UrduCenteredGlyph
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.UrduNumberText
import com.example.ui.components.formatUrduFraction
import com.example.ui.components.formatUrduFractionPlain
import com.example.ui.components.toUrduDigits
import com.example.ui.components.withAerab
import com.example.ui.theme.QaidaGoldStar
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaAmberBorder
import com.example.ui.theme.qaidaAmberContainer
import com.example.ui.theme.qaidaAmberTitle
import com.example.ui.theme.qaidaMintBody
import com.example.ui.theme.qaidaMintContainer
import com.example.ui.theme.qaidaMintTitle

private data class LibraryTileSpec(
    val urduTitle: String,
    val urduSubtitle: String,
    val icon: ImageVector,
    val accentHex: Long,
    val tag: String,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    progress: QaidaProgress,
    onNavigateToLetters: () -> Unit,
    onNavigateToSounds: () -> Unit,
    onNavigateToJorhTorh: () -> Unit,
    onNavigateToSentences: () -> Unit,
    onNavigateToStories: () -> Unit,
    onNavigateToTracing: () -> Unit,
    onNavigateToCounting: () -> Unit,
    onNavigateToPlay: () -> Unit,
    onSpeakLetter: (UrduLetter) -> Unit,
    onSpeakSentence: (SentenceLesson) -> Unit,
    onSpeakStory: (StoryLesson) -> Unit,
    modifier: Modifier = Modifier,
    showAerab: Boolean = true,
    activeStoryId: String? = null,
    isStoryPlaying: Boolean = false,
    onNavigateToPracticeMode: (QuizMode) -> Unit = { _ -> onNavigateToPlay() },
    onNavigateToLibrary: (String?) -> Unit = { _ -> onNavigateToCounting() },
    onNavigateToGupShup: () -> Unit = onNavigateToPlay,
    onShowOfflineInfo: () -> Unit = {},
    hasGeminiKey: Boolean = false,
    activeGeneratedWord: GeneratedDailyWord? = null,
    activeGeneratedSentence: SentenceLesson? = null,
    generatedWordsCount: Int = 0,
    generatedSentencesCount: Int = 0,
    isGeneratingWord: Boolean = false,
    isGeneratingSentence: Boolean = false,
    dailyGenNoticeUrdu: String? = null,
    onGenerateDailyWord: (() -> Unit) -> Unit = { fallback -> fallback() },
    onGenerateDailySentence: (() -> Unit) -> Unit = { fallback -> fallback() },
    onSelectGeneratedWordAt: (Int) -> Unit = {},
    onSelectGeneratedSentenceAt: (Int) -> Unit = {},
    onClearActiveGeneratedWord: () -> Unit = {},
    onClearActiveGeneratedSentence: () -> Unit = {},
    onSpeakGeneratedWord: (GeneratedDailyWord) -> Unit = {},
    onSpeakDailyWordPair: (UrduLetter, QaidaWord) -> Unit = { letter, _ -> onSpeakLetter(letter) }
) {
    val isDark = isSystemInDarkTheme()
    val allWordPairs = remember {
        QaidaRepository.letters.flatMap { letter ->
            letter.words.map { word -> letter to word }
        }
    }
    var wordIndex by rememberSaveable {
        mutableIntStateOf(if (allWordPairs.isNotEmpty()) Random.nextInt(allWordPairs.size) else 0)
    }
    var sentenceIndex by rememberSaveable {
        mutableIntStateOf(if (QaidaRepository.sentences.isNotEmpty()) Random.nextInt(QaidaRepository.sentences.size) else 0)
    }

    val safeWordIndex = wordIndex.coerceIn(0, (allWordPairs.size - 1).coerceAtLeast(0))
    val safeSentenceIndex = sentenceIndex.coerceIn(0, (QaidaRepository.sentences.size - 1).coerceAtLeast(0))
    val (featuredLetter, featuredWord) = allWordPairs[safeWordIndex]
    val featuredSentence = QaidaRepository.sentences[safeSentenceIndex]
    val displayedSentence = activeGeneratedSentence ?: featuredSentence
    val aiWordMatchedLetter = remember(activeGeneratedWord) {
        activeGeneratedWord?.let { gw ->
            QaidaRepository.letters.firstOrNull { it.char == gw.letterChar }
        }
    }
    val nextRandomIndex: (Int, Int) -> Int = { size, current ->
        when {
            size <= 1 -> 0
            else -> {
                val pick = Random.nextInt(size - 1)
                if (pick >= current) pick + 1 else pick
            }
        }
    }
    val shuffleWord: () -> Unit = {
        if (generatedWordsCount > 0 && activeGeneratedWord == null && Random.nextBoolean()) {
            onSelectGeneratedWordAt(Random.nextInt(generatedWordsCount))
        } else {
            onClearActiveGeneratedWord()
            wordIndex = nextRandomIndex(allWordPairs.size, safeWordIndex)
        }
    }
    val shuffleSentence: () -> Unit = {
        if (generatedSentencesCount > 0 && activeGeneratedSentence == null && Random.nextBoolean()) {
            onSelectGeneratedSentenceAt(Random.nextInt(generatedSentencesCount))
        } else {
            onClearActiveGeneratedSentence()
            sentenceIndex = nextRandomIndex(QaidaRepository.sentences.size, safeSentenceIndex)
        }
    }

    val totalLetters = QaidaRepository.letters.size
    val totalWords = QaidaRepository.jorhTorhPuzzles.size
    val totalSentences = QaidaRepository.sentences.size
    val totalStories = QaidaRepository.stories.size

    val libraryTiles = listOf(
        LibraryTileSpec(
            urduTitle = "حروف اور آوازیں",
            urduSubtitle = "حروفِ تہجی، بھاری حروف، حرکات و عِلّت",
            icon = Icons.AutoMirrored.Filled.MenuBook,
            accentHex = 0xFF0F766E,
            tag = "home_tile_huroof",
            onClick = onNavigateToLetters
        ),
        LibraryTileSpec(
            urduTitle = "پڑھیں اور کہانیاں",
            urduSubtitle = "جوڑ توڑ، جملے و ${totalStories.toUrduDigits()} کہانیاں",
            icon = Icons.Filled.AutoStories,
            accentHex = 0xFF16A34A,
            tag = "home_tile_sentences",
            onClick = onNavigateToJorhTorh
        ),
        LibraryTileSpec(
            urduTitle = "بنیادی خزانہ",
            urduSubtitle = "گنتی ۱-۲۰، اشکال، رنگ، الفاظ اور آداب",
            icon = Icons.Filled.CollectionsBookmark,
            accentHex = 0xFFD97706,
            tag = "home_tile_counting",
            onClick = { onNavigateToLibrary(null) }
        ),
        LibraryTileSpec(
            urduTitle = "کھیل اور مشق",
            urduSubtitle = "آواز، جوڑے، گنتی اور جملے بنانے کے کھیل",
            icon = Icons.Filled.Quiz,
            accentHex = 0xFF1E88E5,
            tag = "home_tile_quiz_adab",
            onClick = onNavigateToPlay
        ),
        LibraryTileSpec(
            urduTitle = "گپ شپ",
            urduSubtitle = "محفوظ اُردو بات چیت اور تلفظ مشق",
            icon = Icons.AutoMirrored.Filled.Chat,
            accentHex = 0xFF8E24AA,
            tag = "home_tile_gup_shup",
            onClick = onNavigateToGupShup
        ),
        LibraryTileSpec(
            urduTitle = "لکھائی کی تختی",
            urduSubtitle = "پورا حرف اور آدھی اشکال لکھیں",
            icon = Icons.Filled.Draw,
            accentHex = 0xFFE11D48,
            tag = "home_tile_tracing",
            onClick = onNavigateToTracing
        )
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 720.dp
        val isCompactHeight = maxHeight < 500.dp
        val isLandscapeFriendly = maxWidth >= 560.dp
        val statCols = if (maxWidth >= 520.dp) 4 else 2
        val contentMaxWidth = if (isWide) 1040.dp else 720.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = contentMaxWidth)
                .testTag("home_lazy_column"),
            contentPadding = PaddingValues(if (isCompactHeight) 10.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 12.dp)
        ) {
            // 1. Compact Illustrated Hero with Direct Start CTA
            item {
                val heroHeight = when {
                    isCompactHeight -> 112.dp
                    isWide -> 158.dp
                    else -> 144.dp
                }
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    shadowElevation = 3.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(heroHeight)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_qaida_hero_1797532212397),
                            contentDescription = "اُردو قاعدہ",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color(0x280B3B36),
                                            Color(0xE00B3B36)
                                        )
                                    )
                                )
                        )
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    UrduNastaliqText(
                                        text = "میرا پیارا اُردو قاعدہ",
                                        fontSize = if (isCompactHeight) 20.sp else 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        textAlign = TextAlign.Right,
                                        lineHeightMultiplier = 1.35f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    UrduNastaliqText(
                                        text = stringResource(R.string.home_subtitle),
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.9f),
                                        textAlign = TextAlign.Right,
                                        maxLines = 1,
                                        lineHeightMultiplier = 1.3f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Surface(
                                    onClick = onNavigateToLetters,
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFFF59E0B),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("home_quick_start_button")
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = null,
                                            tint = Color(0xFF1E293B),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        UrduNastaliqText(
                                            text = "شروع کریں",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF1E293B),
                                            maxLines = 1,
                                            softWrap = false,
                                            lineHeightMultiplier = 1.3f
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 1b. Daily Word & Daily Sentence (Moved above all other cards)
            if (isLandscapeFriendly) {
                item {
                    val parentDir = LocalLayoutDirection.current
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                DailyWordCard(
                                    featuredLetter = aiWordMatchedLetter ?: featuredLetter,
                                    letterChar = activeGeneratedWord?.letterChar ?: featuredLetter.char,
                                    wordUrdu = activeGeneratedWord?.wordUrdu ?: featuredWord.urdu,
                                    english = activeGeneratedWord?.english ?: featuredWord.english,
                                    emoji = activeGeneratedWord?.emoji ?: featuredWord.emoji,
                                    drawableRes = when {
                                        activeGeneratedWord == null -> featuredWord.drawableRes
                                        activeGeneratedWord.wordUrdu.contains("انار") -> R.drawable.ic_pomegranate
                                        else -> null
                                    },
                                    isAiGenerated = activeGeneratedWord != null,
                                    hasGeminiKey = hasGeminiKey,
                                    isGenerating = isGeneratingWord,
                                    isDark = isDark,
                                    showAerab = showAerab,
                                    onSpeak = {
                                        val gw = activeGeneratedWord
                                        if (gw != null) onSpeakGeneratedWord(gw) else onSpeakDailyWordPair(featuredLetter, featuredWord)
                                    },
                                    onShuffle = shuffleWord,
                                    onGenerateNew = { onGenerateDailyWord(shuffleWord) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                FeaturedSentenceCard(
                                    featuredSentence = displayedSentence,
                                    isAiGenerated = activeGeneratedSentence != null,
                                    hasGeminiKey = hasGeminiKey,
                                    isGenerating = isGeneratingSentence,
                                    isDark = isDark,
                                    showAerab = showAerab,
                                    onSpeakSentence = onSpeakSentence,
                                    onShuffle = shuffleSentence,
                                    onGenerateNew = { onGenerateDailySentence(shuffleSentence) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                        }
                    }
                }
            } else {
                item {
                    DailyWordCard(
                        featuredLetter = aiWordMatchedLetter ?: featuredLetter,
                        letterChar = activeGeneratedWord?.letterChar ?: featuredLetter.char,
                        wordUrdu = activeGeneratedWord?.wordUrdu ?: featuredWord.urdu,
                        english = activeGeneratedWord?.english ?: featuredWord.english,
                        emoji = activeGeneratedWord?.emoji ?: featuredWord.emoji,
                        drawableRes = when {
                            activeGeneratedWord == null -> featuredWord.drawableRes
                            activeGeneratedWord.wordUrdu.contains("انار") -> R.drawable.ic_pomegranate
                            else -> null
                        },
                        isAiGenerated = activeGeneratedWord != null,
                        hasGeminiKey = hasGeminiKey,
                        isGenerating = isGeneratingWord,
                        isDark = isDark,
                        showAerab = showAerab,
                        onSpeak = {
                            val gw = activeGeneratedWord
                            if (gw != null) onSpeakGeneratedWord(gw) else onSpeakDailyWordPair(featuredLetter, featuredWord)
                        },
                        onShuffle = shuffleWord,
                        onGenerateNew = { onGenerateDailyWord(shuffleWord) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    FeaturedSentenceCard(
                        featuredSentence = displayedSentence,
                        isAiGenerated = activeGeneratedSentence != null,
                        hasGeminiKey = hasGeminiKey,
                        isGenerating = isGeneratingSentence,
                        isDark = isDark,
                        showAerab = showAerab,
                        onSpeakSentence = onSpeakSentence,
                        onShuffle = shuffleSentence,
                        onGenerateNew = { onGenerateDailySentence(shuffleSentence) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            if (!dailyGenNoticeUrdu.isNullOrBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        UrduNastaliqText(
                            text = dailyGenNoticeUrdu,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = TextAlign.Right,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // 2. Unified Compact Progress & Stars Strip
            item {
                val statSpecs = listOf(
                    Triple(
                        stringResource(R.string.home_letters_learned),
                        formatUrduFractionPlain(progress.learnedLetters.size, totalLetters),
                        Color(0xFF0F766E).adaptiveAccent(isDark)
                    ),
                    Triple(
                        stringResource(R.string.home_tracing_done),
                        formatUrduFractionPlain(progress.tracedLetters.size, totalLetters),
                        Color(0xFFE11D48).adaptiveAccent(isDark)
                    ),
                    Triple(
                        stringResource(R.string.home_words_built),
                        formatUrduFractionPlain(progress.solvedWords.size, totalWords),
                        Color(0xFFD97706).adaptiveAccent(isDark)
                    ),
                    Triple(
                        "جملے و کہانیاں",
                        formatUrduFractionPlain(
                            progress.readSentences.size + progress.readStories.size,
                            totalSentences + totalStories
                        ),
                        Color(0xFF16A34A).adaptiveAccent(isDark)
                    )
                )
                val nextMilestone = ((progress.totalStars / 10) + 1) * 10
                val milestoneProgress = (progress.totalStars % 10) / 10f
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("star_milestone_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "ستارے",
                                    tint = QaidaGoldStar,
                                    modifier = Modifier.size(20.dp)
                                )
                                UrduNumberText(
                                    text = formatUrduFractionPlain(progress.totalStars, nextMilestone),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                LinearProgressIndicator(
                                    progress = { milestoneProgress.coerceIn(0.05f, 1f) },
                                    color = QaidaGoldStar,
                                    trackColor = QaidaGoldStar.copy(alpha = 0.18f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                                UrduNastaliqText(
                                    text = "اگلا انعام",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    lineHeightMultiplier = 1.3f
                                )
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            statSpecs.chunked(statCols).forEach { rowStats ->
                                RtlGridRow(
                                    items = rowStats,
                                    columns = statCols,
                                    horizontalSpacing = 8.dp
                                ) { (label, value, accent), _ ->
                                    ProgressStatPill(
                                        labelUrdu = label,
                                        value = value,
                                        accent = accent,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Quick Practice Patterns Strip (New Interactive Games)
            item {
                val quickPractices = listOf(
                    Triple(QuizMode.WORD_PAIRS, "🧩", 0xFF8E24AA),
                    Triple(QuizMode.HAM_AWAAZ, "🎵", 0xFF1E88E5),
                    Triple(QuizMode.MISSING_LETTER, "✏️", 0xFFE11D48),
                    Triple(QuizMode.MEMORY_MATCH, "🃏", 0xFF16A34A),
                    Triple(QuizMode.SENTENCE_BUILDER, "🧱", 0xFF0D9488),
                    Triple(QuizMode.CATEGORY_SORT, "🧺", 0xFFEA580C),
                    Triple(QuizMode.COUNT_AND_PICK, "🔢", 0xFF7C3AED),
                    Triple(QuizMode.SHARARTI_NAU, "🔤", 0xFFD97706)
                )
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(quickPractices) { (mode, emoji, hex) ->
                            val accent = Color(hex).adaptiveAccent(isDark)
                            Surface(
                                onClick = { onNavigateToPracticeMode(mode) },
                                shape = RoundedCornerShape(50),
                                color = accent.copy(alpha = 0.12f),
                                border = BorderStroke(1.2.dp, accent.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("home_quick_${mode.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Text(text = emoji, fontSize = 16.sp)
                                    UrduNastaliqText(
                                        text = mode.labelUrdu,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accent,
                                        maxLines = 1,
                                        softWrap = false,
                                        lineHeightMultiplier = 1.3f
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Learning Garden Library Grid (Moved near the top for fast kid navigation)
            item {
                val columns = when {
                    maxWidth >= 720.dp -> 3
                    isLandscapeFriendly -> 3
                    else -> 2
                }
                val tileRows = libraryTiles.chunked(columns)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    tileRows.forEach { rowTiles ->
                        RtlGridRow(
                            items = rowTiles,
                            columns = columns,
                            horizontalSpacing = 10.dp
                        ) { spec, _ ->
                            ModuleTile(
                                urduTitle = spec.urduTitle,
                                urduSubtitle = spec.urduSubtitle,
                                icon = spec.icon,
                                accentColor = Color(spec.accentHex).adaptiveAccent(isDark),
                                tag = spec.tag,
                                onClick = spec.onClick,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }



            item { Spacer(modifier = Modifier.height(10.dp)) }
        }
    }
}

@Composable
private fun DailyWordCard(
    featuredLetter: UrduLetter,
    letterChar: String,
    wordUrdu: String,
    english: String,
    emoji: String,
    drawableRes: Int?,
    isAiGenerated: Boolean,
    hasGeminiKey: Boolean,
    isGenerating: Boolean,
    isDark: Boolean,
    showAerab: Boolean,
    onSpeak: () -> Unit,
    onShuffle: () -> Unit,
    onGenerateNew: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rawColor = Color(featuredLetter.colorHex)
    val accent = rawColor.adaptiveAccent(isDark)
    BouncyQaidaCard(
        onClick = onSpeak,
        containerColor = accent.copy(alpha = 0.10f),
        borderColor = accent.copy(alpha = 0.4f),
        modifier = modifier.testTag("daily_word_card")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    UrduNastaliqText(
                        text = if (isAiGenerated) {
                            "${stringResource(R.string.home_daily_word)} • ✨ نیا"
                        } else {
                            stringResource(R.string.home_daily_word)
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.25f,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (hasGeminiKey) {
                            IconButton(
                                onClick = onGenerateNew,
                                enabled = !isGenerating,
                                modifier = Modifier.testTag("daily_word_ai_generate_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isGenerating) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = "Gemini سے نیا لفظ بنائیں",
                                            tint = accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                        IconButton(
                            onClick = onShuffle,
                            modifier = Modifier.testTag("daily_word_shuffle_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shuffle,
                                    contentDescription = "نیا لفظ",
                                    tint = accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.weight(1f)
                    ) {
                        UrduNastaliqText(
                            text = wordUrdu.withAerab(showAerab),
                            fontSize = 27.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent,
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.42f,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = english,
                            style = MaterialTheme.typography.labelMedium.copy(
                                textDirection = TextDirection.Ltr
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    if (drawableRes != null) {
                        Image(
                            painter = painterResource(drawableRes),
                            contentDescription = english,
                            modifier = Modifier.size(34.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    } else if (emoji.isNotEmpty()) {
                        Text(text = emoji, fontSize = 28.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = rawColor,
                        modifier = Modifier.size(54.dp)
                    ) {
                        UrduCenteredGlyph(
                            text = letterChar,
                            color = Color.White,
                            fontSize = 32.sp,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedSentenceCard(
    featuredSentence: SentenceLesson,
    isAiGenerated: Boolean,
    hasGeminiKey: Boolean,
    isGenerating: Boolean,
    isDark: Boolean,
    showAerab: Boolean,
    onSpeakSentence: (SentenceLesson) -> Unit,
    onShuffle: () -> Unit,
    onGenerateNew: () -> Unit,
    modifier: Modifier = Modifier
) {
    val titleTint = qaidaMintTitle(isDark)
    val subTint = qaidaMintBody(isDark)
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = qaidaMintContainer(isDark),
        border = BorderStroke(1.5.dp, titleTint.copy(alpha = 0.4f)),
        modifier = modifier.testTag("featured_sentence_card")
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    UrduNastaliqText(
                        text = if (isAiGenerated) "آج کا آسان جملہ • ✨ نیا" else "آج کا آسان جملہ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleTint,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.25f,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (hasGeminiKey) {
                            IconButton(
                                onClick = onGenerateNew,
                                enabled = !isGenerating,
                                modifier = Modifier.testTag("featured_sentence_ai_generate_button")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(titleTint.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isGenerating) {
                                        CircularProgressIndicator(
                                            strokeWidth = 2.dp,
                                            color = titleTint,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.Filled.AutoAwesome,
                                            contentDescription = "Gemini سے نیا جملہ بنائیں",
                                            tint = titleTint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                        IconButton(
                            onClick = onShuffle,
                            modifier = Modifier.testTag("featured_sentence_shuffle_button")
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(titleTint.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shuffle,
                                    contentDescription = "نیا جملہ",
                                    tint = titleTint,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        horizontalAlignment = Alignment.Start,
                        modifier = Modifier.weight(1f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            UrduNastaliqText(
                                text = featuredSentence.sentenceUrdu.withAerab(showAerab),
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = titleTint,
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.45f,
                                modifier = Modifier.weight(1f)
                            )
                            val resolvedDrawableRes = featuredSentence.drawableRes
                                ?: if (featuredSentence.sentenceUrdu.contains("انار")) R.drawable.ic_pomegranate else null
                            if (resolvedDrawableRes != null) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Image(
                                    painter = painterResource(resolvedDrawableRes),
                                    contentDescription = featuredSentence.english,
                                    modifier = Modifier.size(26.dp)
                                )
                            } else if (featuredSentence.emoji.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = featuredSentence.emoji, fontSize = 22.sp)
                            }
                        }
                        Text(
                            text = featuredSentence.english,
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDirection = TextDirection.Ltr
                            ),
                            color = subTint.copy(alpha = 0.85f),
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    val speechStatus = LocalSpeechStatus.current
                    IconButton(
                        onClick = { onSpeakSentence(featuredSentence) },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(titleTint.copy(alpha = 0.16f))
                            .size(48.dp)
                            .testTag("home_speak_sentence_button")
                    ) {
                        QaidaAnimatedSpeakerIcon(
                            isLoading = speechStatus.isLoadingText(featuredSentence.ttsUrdu),
                            isSpeaking = speechStatus.isSpeakingText(featuredSentence.ttsUrdu),
                            tint = titleTint,
                            ringColor = titleTint,
                            iconSize = 22.dp,
                            ringSize = 38.dp,
                            contentDescription = "جملہ سنیں"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressStatPill(
    labelUrdu: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = accent.copy(alpha = 0.12f).compositeOver(MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            UrduNumberText(
                text = value,
                fontSize = 18.sp,
                color = accent
            )
            UrduNastaliqText(
                text = labelUrdu,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeightMultiplier = 1.4f,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ModuleTile(
    urduTitle: String,
    urduSubtitle: String,
    icon: ImageVector,
    accentColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BouncyQaidaCard(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.surface,
        borderColor = accentColor.copy(alpha = 0.4f),
        modifier = modifier
            .heightIn(min = 136.dp)
            .testTag(tag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = accentColor.copy(alpha = 0.16f).compositeOver(MaterialTheme.colorScheme.surface),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = icon,
                                contentDescription = urduTitle,
                                tint = accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = accentColor.copy(alpha = 0.5f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.End
            ) {
                UrduNastaliqText(
                    text = urduTitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    textAlign = TextAlign.Right,
                    lineHeightMultiplier = 1.4f,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(2.dp))
                UrduNastaliqText(
                    text = urduSubtitle,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Right,
                    lineHeightMultiplier = 1.42f,
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
