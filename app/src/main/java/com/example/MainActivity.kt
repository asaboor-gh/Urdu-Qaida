package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CollectionsBookmark
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.QaidaViewModel
import com.example.ui.components.AppTimeUpOverlay
import com.example.ui.components.LocalSpeechStatus
import com.example.ui.components.QaidaTopBar
import com.example.ui.components.UrduNastaliqText
import com.example.ui.screens.BasicsLibraryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LettersAndSoundsHubScreen
import com.example.ui.screens.PlayAndAdabScreen
import com.example.ui.screens.ReadingHubScreen
import com.example.ui.screens.TracingScreen
import com.example.ui.theme.UrduQaidaTheme

/**
 * Clean 5-tab top-level navigation architecture (plus full-screen Tracing Slate):
 * 1. گھر (Home)
 * 2. حروف (Letters & Sounds hub: Alphabet + Bhaari/Harkaat/Long Vowels)
 * 3. پڑھیں (Reading hub: Jorh-Torh + Sentences + Stories)
 * 4. خزانہ (Basics Library: Unified Counting 1-20 + Shapes + Colors + Days + Vocab + Pairs + Adab)
 * 5. مشق (Practice hub: 10 Games + RTL Offline Gup Shup TTS Practice)
 */
object QaidaRoutes {
    const val HOME = "home"
    const val LETTERS = "letters"
    const val READING = "reading"
    const val LIBRARY = "library"
    const val PRACTICE = "practice"
    const val TRACING = "tracing"
}

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val urduTitle: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UrduQaidaTheme {
                UrduQaidaApp()
            }
        }
    }
}

@Composable
fun UrduQaidaApp(
    viewModel: QaidaViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: QaidaRoutes.HOME
    var showOfflineDialog by remember { mutableStateOf(false) }

    val speechStatus by viewModel.speechStatus.collectAsStateWithLifecycle()
    val progress by viewModel.progress.collectAsStateWithLifecycle()
    val lettersTab by viewModel.lettersTab.collectAsStateWithLifecycle()
    val selectedLetterIndex by viewModel.selectedLetterIndex.collectAsStateWithLifecycle()
    val selectedFamily by viewModel.selectedFamily.collectAsStateWithLifecycle()
    val selectedHarkatBaseIndex by viewModel.selectedHarkatBaseIndex.collectAsStateWithLifecycle()
    val selectedHarkat by viewModel.selectedHarkat.collectAsStateWithLifecycle()
    val selectedLongVowelBaseIndex by viewModel.selectedLongVowelBaseIndex.collectAsStateWithLifecycle()
    val selectedLongVowelType by viewModel.selectedLongVowelType.collectAsStateWithLifecycle()
    val tracingLetterIndex by viewModel.tracingLetterIndex.collectAsStateWithLifecycle()
    val tracingStrokes by viewModel.tracingStrokes.collectAsStateWithLifecycle()
    val showTracingGuide by viewModel.showTracingGuide.collectAsStateWithLifecycle()
    val isSlantedQalam by viewModel.isSlantedQalam.collectAsStateWithLifecycle()
    val tracingShapeMode by viewModel.tracingShapeMode.collectAsStateWithLifecycle()
    val jorhTorhState by viewModel.jorhTorhState.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val quizMode by viewModel.quizMode.collectAsStateWithLifecycle()
    val sharartiState by viewModel.sharartiState.collectAsStateWithLifecycle()
    val clozeState by viewModel.clozeState.collectAsStateWithLifecycle()
    val memoryState by viewModel.memoryState.collectAsStateWithLifecycle()
    val sentenceBuilderState by viewModel.sentenceBuilderState.collectAsStateWithLifecycle()
    val categorySortState by viewModel.categorySortState.collectAsStateWithLifecycle()
    val countPickState by viewModel.countPickState.collectAsStateWithLifecycle()
    val practiceStreak by viewModel.practiceStreak.collectAsStateWithLifecycle()
    val storyQuestionAnswers by viewModel.storyQuestionAnswers.collectAsStateWithLifecycle()
    val readingTab by viewModel.readingTab.collectAsStateWithLifecycle()
    val libraryFilter by viewModel.libraryFilter.collectAsStateWithLifecycle()
    val playTab by viewModel.playTab.collectAsStateWithLifecycle()
    val activeStoryId by viewModel.activeStoryId.collectAsStateWithLifecycle()
    val activeStoryLineIndex by viewModel.activeStoryLineIndex.collectAsStateWithLifecycle()
    val isStoryPlaying by viewModel.isStoryPlaying.collectAsStateWithLifecycle()
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val apiKeyConfig by viewModel.apiKeyConfig.collectAsStateWithLifecycle()
    val appTimerState by viewModel.appTimerState.collectAsStateWithLifecycle()
    val activeGeneratedWord by viewModel.activeGeneratedWord.collectAsStateWithLifecycle()
    val activeGeneratedSentence by viewModel.activeGeneratedSentence.collectAsStateWithLifecycle()
    val generatedWords by viewModel.generatedWords.collectAsStateWithLifecycle()
    val generatedSentences by viewModel.generatedSentences.collectAsStateWithLifecycle()
    val isGeneratingWord by viewModel.isGeneratingWord.collectAsStateWithLifecycle()
    val isGeneratingSentence by viewModel.isGeneratingSentence.collectAsStateWithLifecycle()
    val dailyGenNoticeUrdu by viewModel.dailyGenNoticeUrdu.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.setAppTimerActive(true)
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> viewModel.setAppTimerActive(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            viewModel.setAppTimerActive(true)
        }
        onDispose {
            viewModel.setAppTimerActive(false)
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Exact 5 destinations on BOTH phone NavigationBar and tablet NavigationRail
    val topDestinations = listOf(
        NavDestination(
            route = QaidaRoutes.HOME,
            labelRes = R.string.nav_home,
            urduTitle = "میرا اُردو قاعدہ",
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home
        ),
        NavDestination(
            route = QaidaRoutes.LETTERS,
            labelRes = R.string.nav_letters,
            urduTitle = "حروف اور آوازیں",
            selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
            unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook
        ),
        NavDestination(
            route = QaidaRoutes.READING,
            labelRes = R.string.nav_reading,
            urduTitle = "پڑھیں اور کہانیاں",
            selectedIcon = Icons.Filled.AutoStories,
            unselectedIcon = Icons.Outlined.AutoStories
        ),
        NavDestination(
            route = QaidaRoutes.LIBRARY,
            labelRes = R.string.nav_library,
            urduTitle = "بنیادی خزانہ",
            selectedIcon = Icons.Filled.CollectionsBookmark,
            unselectedIcon = Icons.Outlined.CollectionsBookmark
        ),
        NavDestination(
            route = QaidaRoutes.PRACTICE,
            labelRes = R.string.nav_practice,
            urduTitle = "مشق اور گپ شپ",
            selectedIcon = Icons.Filled.Quiz,
            unselectedIcon = Icons.Outlined.Quiz
        )
    )

    val activeDest = topDestinations.firstOrNull { it.route == currentRoute }
    val barUrdu = when (currentRoute) {
        QaidaRoutes.TRACING -> "لکھائی کی تختی"
        QaidaRoutes.LETTERS -> if (lettersTab == 1) "آوازیں اور حرکات" else "حروفِ تہجی"
        QaidaRoutes.READING -> when (readingTab) {
            1 -> "آسان جملے"
            2 -> "چھوٹی کہانیاں"
            else -> "جوڑ توڑ"
        }
        QaidaRoutes.PRACTICE -> if (playTab == 1) "گپ شپ" else "کھیل اور مشق"
        else -> activeDest?.urduTitle ?: "اُردو قاعدہ"
    }
    val hideBottomChrome = currentRoute == QaidaRoutes.TRACING

    fun navigateTop(route: String) {
        if (route != currentRoute) {
            viewModel.stopStoryPlayback()
        }
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val density = LocalDensity.current
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val navBottomPx = WindowInsets.navigationBars.getBottom(density)
    val isImeOpen = imeBottomPx > navBottomPx

    CompositionLocalProvider(LocalSpeechStatus provides speechStatus) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp
        val isCompactHeight = maxHeight < 500.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                QaidaTopBar(
                    urduTitle = barUrdu,
                    starsCount = progress.totalStars,
                    soundEnabled = progress.soundEnabled,
                    onToggleSound = viewModel::toggleSound,
                    compact = isCompactHeight,
                    speechStatus = speechStatus,
                    apiKeyConfig = apiKeyConfig,
                    onSelectSpeechSpeed = viewModel::setSpeechSpeed,
                    onSaveAndVerifyKey = viewModel::saveAndVerifyApiKey,
                    onRemoveKey = viewModel::removeApiKey,
                    onToggleGeminiTts = viewModel::setUseGeminiTts,
                    onSetParentPin = viewModel::setParentPin,
                    onVerifyParentPin = viewModel::verifyParentPin,
                    onChangeParentPin = viewModel::changeParentPin,
                    appTimerState = appTimerState,
                    onSetAppTimerLimit = viewModel::setAppTimerLimit,
                    onResetAppTimer = viewModel::resetAppTimer,
                    showAerab = progress.showAerab,
                    onToggleAerab = viewModel::toggleAerab,
                    onDismissTtsError = viewModel::clearTtsError,
                    showStatusDialogExternal = showOfflineDialog,
                    onDismissExternalDialog = { showOfflineDialog = false }
                )
            },
            bottomBar = {
                if (!useRail && !hideBottomChrome && !isImeOpen) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTop(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = {
                                        UrduNastaliqText(
                                            text = stringResource(dest.labelRes),
                                            fontSize = 11.sp,
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false,
                                            lineHeightMultiplier = 1.3f
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${dest.route}")
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            val parentDirection = LocalLayoutDirection.current
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .then(if (isImeOpen) Modifier.imePadding() else Modifier)
                ) {
                    if (useRail && !hideBottomChrome) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            Column(
                                modifier = Modifier.verticalScroll(rememberScrollState()),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                topDestinations.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTop(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes)
                                            )
                                        },
                                        label = {
                                            UrduNastaliqText(
                                                text = stringResource(dest.labelRes),
                                                fontSize = 12.sp,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                softWrap = false,
                                                lineHeightMultiplier = 1.35f
                                            )
                                        },
                                        modifier = Modifier.testTag("rail_${dest.route}")
                                    )
                                }
                            }
                        }
                    }

                    CompositionLocalProvider(LocalLayoutDirection provides parentDirection) {
                        NavHost(
                            navController = navController,
                            startDestination = QaidaRoutes.HOME,
                            modifier = Modifier.weight(1f)
                        ) {
                            composable(QaidaRoutes.HOME) {
                                HomeScreen(
                                    progress = progress,
                                    showAerab = progress.showAerab,
                                    onNavigateToLetters = {
                                        viewModel.selectLettersTab(0)
                                        navigateTop(QaidaRoutes.LETTERS)
                                    },
                                    onNavigateToSounds = {
                                        viewModel.selectLettersTab(1)
                                        navigateTop(QaidaRoutes.LETTERS)
                                    },
                                    onNavigateToJorhTorh = {
                                        viewModel.selectReadingTab(0)
                                        navigateTop(QaidaRoutes.READING)
                                    },
                                    onNavigateToSentences = {
                                        viewModel.selectReadingTab(1)
                                        navigateTop(QaidaRoutes.READING)
                                    },
                                    onNavigateToStories = {
                                        viewModel.selectReadingTab(2)
                                        navigateTop(QaidaRoutes.READING)
                                    },
                                    onNavigateToTracing = { navController.navigate(QaidaRoutes.TRACING) },
                                    onNavigateToCounting = {
                                        viewModel.selectLibraryFilter("numbers")
                                        navigateTop(QaidaRoutes.LIBRARY)
                                    },
                                    onNavigateToLibrary = { filter ->
                                        viewModel.selectLibraryFilter(filter)
                                        navigateTop(QaidaRoutes.LIBRARY)
                                    },
                                    onNavigateToPlay = {
                                        viewModel.selectPlayTab(0)
                                        navigateTop(QaidaRoutes.PRACTICE)
                                    },
                                    onNavigateToGupShup = {
                                        viewModel.selectPlayTab(1)
                                        navigateTop(QaidaRoutes.PRACTICE)
                                    },
                                    onShowOfflineInfo = { showOfflineDialog = true },
                                    hasGeminiKey = apiKeyConfig.hasKey,
                                    activeGeneratedWord = activeGeneratedWord,
                                    activeGeneratedSentence = activeGeneratedSentence,
                                    generatedWordsCount = generatedWords.size,
                                    generatedSentencesCount = generatedSentences.size,
                                    isGeneratingWord = isGeneratingWord,
                                    isGeneratingSentence = isGeneratingSentence,
                                    dailyGenNoticeUrdu = dailyGenNoticeUrdu,
                                    onGenerateDailyWord = viewModel::generateNewDailyWord,
                                    onGenerateDailySentence = viewModel::generateNewDailySentence,
                                    onSelectGeneratedWordAt = { idx ->
                                        generatedWords.getOrNull(idx)?.let(viewModel::showGeneratedWord)
                                    },
                                    onSelectGeneratedSentenceAt = { idx ->
                                        generatedSentences.getOrNull(idx)?.let(viewModel::showGeneratedSentence)
                                    },
                                    onClearActiveGeneratedWord = viewModel::clearActiveGeneratedWord,
                                    onClearActiveGeneratedSentence = viewModel::clearActiveGeneratedSentence,
                                    onSpeakGeneratedWord = viewModel::speakGeneratedDailyWord,
                                    onSpeakDailyWordPair = viewModel::selectLetterWithWord,
                                    onSpeakLetter = { letter -> viewModel.selectLetter(letter, speak = true) },
                                    onSpeakSentence = { s -> viewModel.speakSentence(s, 0) },
                                    onSpeakStory = viewModel::speakFullStory,
                                    activeStoryId = activeStoryId,
                                    isStoryPlaying = isStoryPlaying,
                                    onNavigateToPracticeMode = { mode ->
                                        viewModel.selectPlayTab(0)
                                        viewModel.selectQuizMode(mode)
                                        navigateTop(QaidaRoutes.PRACTICE)
                                    }
                                )
                            }

                            composable(QaidaRoutes.LETTERS) {
                                LettersAndSoundsHubScreen(
                                    selectedTab = lettersTab,
                                    onSelectTab = viewModel::selectLettersTab,
                                    selectedLetterIndex = selectedLetterIndex,
                                    selectedFamily = selectedFamily,
                                    progress = progress,
                                    showAerab = progress.showAerab,
                                    onSelectFamily = viewModel::selectFamilyFilter,
                                    onSelectLetter = { letter -> viewModel.selectLetter(letter, speak = true) },
                                    onSelectNextLetter = viewModel::selectNextLetter,
                                    onSelectPreviousLetter = viewModel::selectPreviousLetter,
                                    onSpeakLetter = { letter -> viewModel.speakLetter(letter) },
                                    onSpeakPhonic = { letter -> viewModel.speakPhonic(letter) },
                                    onSpeakWord = { word -> viewModel.speakWord(word) },
                                    onSpeakSentence = viewModel::speakLetterSentence,
                                    onSpeakJoiningExample = { letter, example ->
                                        viewModel.speakJoiningExample(letter, example)
                                    },
                                    onOpenTracing = { letter, shapeMode ->
                                        viewModel.openTracingForLetter(letter, shapeMode)
                                        navController.navigate(QaidaRoutes.TRACING)
                                    },
                                    selectedHarkatBaseIndex = selectedHarkatBaseIndex,
                                    selectedHarkat = selectedHarkat,
                                    selectedLongVowelBaseIndex = selectedLongVowelBaseIndex,
                                    selectedLongVowelType = selectedLongVowelType,
                                    onSelectHarkatBase = viewModel::selectHarkatBase,
                                    onSelectHarkatType = viewModel::selectHarkatType,
                                    onSelectLongVowelBase = viewModel::selectLongVowelBase,
                                    onSelectLongVowelType = viewModel::selectLongVowelType,
                                    onSpeakBhaari = viewModel::speakBhaariLetter,
                                    onSpeakHarkatCombo = viewModel::speakHarkatCombo,
                                    onSpeakLongVowelCombo = viewModel::speakLongVowelCombo
                                )
                            }

                            composable(QaidaRoutes.READING) {
                                ReadingHubScreen(
                                    readingTab = readingTab,
                                    onSelectReadingTab = viewModel::selectReadingTab,
                                    jorhTorhState = jorhTorhState,
                                    solvedWordIds = progress.solvedWords,
                                    showAerab = progress.showAerab,
                                    onSetJorhTorhMode = viewModel::setJorhTorhMode,
                                    onTapJorhTorhTile = viewModel::tapJorhTorhTile,
                                    onSpeakJorhTorhWord = viewModel::speakCurrentJorhTorhWord,
                                    onJorhTorhHint = viewModel::requestJorhTorhHint,
                                    onResetJorhTorh = viewModel::resetCurrentPuzzle,
                                    onPreviousJorhTorhPuzzle = viewModel::previousJorhTorhPuzzle,
                                    onNextJorhTorhPuzzle = viewModel::nextJorhTorhPuzzle,
                                    readSentenceIds = progress.readSentences,
                                    readStoryIds = progress.readStories,
                                    storyQuestionAnswers = storyQuestionAnswers,
                                    onSpeakSentence = viewModel::speakSentence,
                                    onSpeakWord = viewModel::speakSingleUrduWord,
                                    onMarkSentenceRead = viewModel::markSentenceRead,
                                    onSpeakStory = viewModel::speakFullStory,
                                    onSpeakStoryLine = viewModel::speakStoryLine,
                                    activeStoryId = activeStoryId,
                                    activeStoryLineIndex = activeStoryLineIndex,
                                    isStoryPlaying = isStoryPlaying,
                                    onStopStory = viewModel::stopStoryPlayback,
                                    onMarkStoryRead = viewModel::markStoryRead,
                                    onAnswerStoryQuestion = viewModel::answerStoryQuestion,
                                    onBackHome = { navigateTop(QaidaRoutes.HOME) }
                                )
                            }

                            composable(QaidaRoutes.LIBRARY) {
                                BasicsLibraryScreen(
                                    selectedFilter = libraryFilter,
                                    onSelectFilter = viewModel::selectLibraryFilter,
                                    onSpeakNumber = viewModel::speakUrduNumber,
                                    onSpeakShape = viewModel::speakUrduShape,
                                    onSpeakDay = viewModel::speakUrduDay,
                                    onSpeakColor = viewModel::speakUrduColor,
                                    onSpeakWordPair = viewModel::speakWordPair,
                                    onSpeakRhymeFamily = viewModel::speakRhymeFamily,
                                    onSpeakRhymeWord = viewModel::speakSingleUrduWord,
                                    onSpeakVocabItem = viewModel::speakVocabItem,
                                    onSpeakAdab = viewModel::speakAdab,
                                    showAerab = progress.showAerab
                                )
                            }

                            composable(QaidaRoutes.PRACTICE) {
                                PlayAndAdabScreen(
                                    selectedTab = playTab,
                                    onSelectTab = viewModel::selectPlayTab,
                                    quizMode = quizMode,
                                    onSelectQuizMode = viewModel::selectQuizMode,
                                    quizState = quizState,
                                    sharartiState = sharartiState,
                                    showAerab = progress.showAerab,
                                    onPlayQuizAudio = viewModel::playQuizQuestionAudio,
                                    onAnswerQuiz = viewModel::answerQuiz,
                                    onNextQuizQuestion = viewModel::nextQuizQuestion,
                                    onRestartQuiz = viewModel::restartQuiz,
                                    onSpeakSharartiLetter = viewModel::speakCurrentSharartiLetter,
                                    onAnswerShararti = viewModel::answerSharartiNau,
                                    onNextShararti = viewModel::nextSharartiNau,
                                    onRestartShararti = viewModel::restartSharartiNau,
                                    clozeState = clozeState,
                                    onSpeakClozeWord = viewModel::speakCurrentClozeWord,
                                    onAnswerCloze = viewModel::answerCloze,
                                    onNextCloze = viewModel::nextClozeQuestion,
                                    onRestartCloze = viewModel::restartCloze,
                                    practiceStreak = practiceStreak,
                                    memoryState = memoryState,
                                    onToggleMemoryTopic = viewModel::toggleMemoryTopic,
                                    onTapMemoryCard = viewModel::tapMemoryCard,
                                    onRestartMemory = viewModel::restartMemoryMatch,
                                    sentenceBuilderState = sentenceBuilderState,
                                    onSpeakSentenceBuild = viewModel::speakCurrentSentenceBuild,
                                    onTapSentenceBuildTile = viewModel::tapSentenceBuildTile,
                                    onUndoSentenceBuild = viewModel::undoSentenceBuild,
                                    onNextSentenceBuild = viewModel::nextSentenceBuild,
                                    onRestartSentenceBuild = viewModel::restartSentenceBuild,
                                    categorySortState = categorySortState,
                                    onSpeakSortItem = viewModel::speakCurrentSortItem,
                                    onPickCategoryBasket = viewModel::pickCategoryBasket,
                                    onNextCategorySort = viewModel::nextCategorySort,
                                    onRestartCategorySort = viewModel::restartCategorySort,
                                    countPickState = countPickState,
                                    onSpeakCountPickPrompt = viewModel::speakCurrentCountPickPrompt,
                                    onSelectCountPick = viewModel::selectCountPick,
                                    onNextCountPick = viewModel::nextCountPick,
                                    onRestartCountPick = viewModel::restartCountPick,
                                    aiState = aiState,
                                    onSendChatMessage = viewModel::sendChatPrompt,
                                    onSpeakChatMessage = viewModel::speakChatText,
                                    onStopChatSpeech = viewModel::stopChatSpeech,
                                    onSelectChatMode = viewModel::setGupShupMode,
                                    onSelectChatSpeed = viewModel::setSpeechSpeed,
                                    onClearChat = viewModel::clearGupShup,
                                    onOpenParentSettings = { showOfflineDialog = true },
                                    onSendChatAudio = viewModel::sendChatAudio
                                )
                            }

                            composable(QaidaRoutes.TRACING) {
                                TracingScreen(
                                    letterIndex = tracingLetterIndex,
                                    strokes = tracingStrokes,
                                    tracedLetterIds = progress.tracedLetters,
                                    showGuide = showTracingGuide,
                                    isSlantedQalam = isSlantedQalam,
                                    tracingShapeMode = tracingShapeMode,
                                    onSelectLetter = viewModel::selectTracingLetter,
                                    onPreviousLetter = viewModel::selectPreviousTracingLetter,
                                    onNextLetter = viewModel::selectNextTracingLetter,
                                    onToggleSlantedQalam = viewModel::toggleSlantedQalam,
                                    onSelectTracingShapeMode = viewModel::selectTracingShapeMode,
                                    onAddStroke = viewModel::addTracingStroke,
                                    onUndoStroke = viewModel::undoTracingStroke,
                                    onClearStrokes = viewModel::clearTracingStrokes,
                                    onToggleGuide = viewModel::toggleTracingGuide,
                                    onMarkDone = viewModel::markTracingComplete,
                                    onSpeakLetter = { letter -> viewModel.speakLetter(letter) },
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
        if (appTimerState.isTimeUp) {
            AppTimeUpOverlay(
                timerState = appTimerState,
                onOpenParentSettings = { showOfflineDialog = true }
            )
        }
    }
    }
}
