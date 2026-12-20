package com.example.ui

import android.app.Application
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.GeminiByoClient
import com.example.audio.GeminiErrorReason
import com.example.audio.GeminiKeyCheckResult
import com.example.audio.GeneratedDailySentence
import com.example.audio.GeneratedDailyWord
import com.example.audio.GupShupMode
import com.example.audio.LocalUrduAiEngine
import com.example.audio.QaidaSoundEngine
import com.example.audio.SpeechSpeed
import com.example.audio.SpeechStatusInfo
import com.example.audio.UnifiedSpeechPlayer
import com.example.audio.UrduAiState
import com.example.audio.UrduPronunciationHelper
import com.example.audio.VoiceNoteRecorder
import com.example.data.AdabItem
import com.example.data.ApiKeyConfig
import com.example.data.AppTimerState
import com.example.data.AppTimerStore
import com.example.data.BhaariLetter
import com.example.data.HarkatBaseLetter
import com.example.data.HarkatType
import com.example.data.JorhTorhPuzzle
import com.example.data.LetterFamily
import com.example.data.LongVowelBaseLetter
import com.example.data.LongVowelType
import com.example.data.PinChangeResult
import com.example.data.PinVerifyResult
import com.example.data.ProgressStore
import com.example.data.QaidaProgress
import com.example.data.SecureApiKeyStore
import com.example.data.ClozeQuestion
import com.example.data.CountPickQuestion
import com.example.data.MemoryCard
import com.example.data.QaidaPracticeGamesContent
import com.example.data.QaidaRepository
import com.example.data.QaidaSyllabusContent
import com.example.data.QaidaWord
import com.example.data.QuizMode
import com.example.data.QuizQuestion
import com.example.data.RhymeFamily
import com.example.data.SentenceBuildQuestion
import com.example.data.SentenceLesson
import com.example.data.SortRoundItem
import com.example.data.StoryLesson
import com.example.data.StoryLine
import com.example.data.UrduColorItem
import com.example.data.UrduDayItem
import com.example.data.UrduLetter
import com.example.data.UrduNumberItem
import com.example.data.UrduShapeItem
import com.example.data.VocabItem
import com.example.data.WordPairItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TracingStroke(
    val points: List<Offset>,
    val color: Color,
    val strokeWidth: Float,
    val isSlantedQalam: Boolean = true
)

enum class TracingShapeMode(
    val labelUrdu: String,
    val hintUrdu: String
) {
    FULL("پورا", "پورا حرف لکھیں"),
    INITIAL("شروع", "شروع کی آدھی شکل لکھیں"),
    MEDIAL("درمیان", "درمیان کی جڑنے والی شکل لکھیں"),
    FINAL("آخر", "آخر کی جڑنے والی شکل لکھیں")
}

data class JorhTorhTile(
    val uid: Int,
    val letter: String,
    val used: Boolean = false
)

data class JorhTorhUiState(
    val puzzleIndex: Int = 0,
    val isTorhMode: Boolean = false,
    val tiles: List<JorhTorhTile> = emptyList(),
    val selectedLetters: List<JorhTorhTile> = emptyList(),
    val isSolved: Boolean = false,
    val wrongFlash: Boolean = false,
    val hintedTileUid: Int? = null
) {
    val currentPuzzle: JorhTorhPuzzle
        get() = QaidaRepository.jorhTorhPuzzles[puzzleIndex % QaidaRepository.jorhTorhPuzzles.size]
}

data class QuizUiState(
    val questions: List<QuizQuestion> = QaidaRepository.generateQuizQuestions(),
    val currentIndex: Int = 0,
    val selectedOptionId: String? = null,
    val score: Int = 0,
    val isRoundComplete: Boolean = false
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)
}

data class SharartiNauUiState(
    val deck: List<UrduLetter> = QaidaRepository.buildSharartiNauDeck(),
    val currentIndex: Int = 0,
    val lastGuessJoinsLeft: Boolean? = null,
    val score: Int = 0,
    val isRoundComplete: Boolean = false
) {
    val currentLetter: UrduLetter?
        get() = deck.getOrNull(currentIndex)
}

data class ClozeUiState(
    val questions: List<ClozeQuestion> = QaidaSyllabusContent.generateClozeQuestions(),
    val currentIndex: Int = 0,
    val selectedChar: String? = null,
    val score: Int = 0,
    val isRoundComplete: Boolean = false
) {
    val currentQuestion: ClozeQuestion?
        get() = questions.getOrNull(currentIndex)
}

data class MemoryMatchUiState(
    val useWordPairs: Boolean = false,
    val cards: List<MemoryCard> = QaidaPracticeGamesContent.buildMemoryDeck(false),
    val firstFlippedUid: Int? = null,
    val isChecking: Boolean = false,
    val moves: Int = 0,
    val isRoundComplete: Boolean = false
)

data class SentenceBuilderUiState(
    val questions: List<SentenceBuildQuestion> = QaidaPracticeGamesContent.buildSentenceBuildDeck(),
    val currentIndex: Int = 0,
    val selectedScrambledIndices: List<Int> = emptyList(),
    val isSolved: Boolean = false,
    val wrongFlash: Boolean = false,
    val score: Int = 0,
    val isRoundComplete: Boolean = false
) {
    val currentQuestion: SentenceBuildQuestion?
        get() = questions.getOrNull(currentIndex)
}

data class CategorySortUiState(
    val items: List<SortRoundItem> = QaidaPracticeGamesContent.buildCategorySortDeck(),
    val currentIndex: Int = 0,
    val pickedRightBasket: Boolean? = null,
    val score: Int = 0,
    val isRoundComplete: Boolean = false
) {
    val currentItem: SortRoundItem?
        get() = items.getOrNull(currentIndex)
}

data class CountPickUiState(
    val questions: List<CountPickQuestion> = QaidaPracticeGamesContent.buildCountAndPickDeck(),
    val currentIndex: Int = 0,
    val selectedCount: Int? = null,
    val score: Int = 0,
    val isRoundComplete: Boolean = false
) {
    val currentQuestion: CountPickQuestion?
        get() = questions.getOrNull(currentIndex)
}

class QaidaViewModel(application: Application) : AndroidViewModel(application) {

    private val progressStore = ProgressStore(application)
    private val apiKeyStore = SecureApiKeyStore(application)
    private val appTimerStore = AppTimerStore(application)
    private val geminiClient = GeminiByoClient()
    private val speechPlayer = UnifiedSpeechPlayer(application, geminiClient)
    private val soundEngine = QaidaSoundEngine(application, speechPlayer)
    private val localAiEngine = LocalUrduAiEngine(application, geminiClient, speechPlayer)

    val speechStatus: StateFlow<SpeechStatusInfo> = soundEngine.speechStatus
    val aiState: StateFlow<UrduAiState> = localAiEngine.aiState
    val apiKeyConfig: StateFlow<ApiKeyConfig> = apiKeyStore.config
    val appTimerState: StateFlow<AppTimerState> = appTimerStore.state

    private var timerJob: Job? = null
    private var isAppForeground = false

    private val _generatedWords = MutableStateFlow<List<GeneratedDailyWord>>(emptyList())
    val generatedWords: StateFlow<List<GeneratedDailyWord>> = _generatedWords.asStateFlow()

    private val _activeGeneratedWord = MutableStateFlow<GeneratedDailyWord?>(null)
    val activeGeneratedWord: StateFlow<GeneratedDailyWord?> = _activeGeneratedWord.asStateFlow()

    private val _generatedSentences = MutableStateFlow<List<SentenceLesson>>(emptyList())
    val generatedSentences: StateFlow<List<SentenceLesson>> = _generatedSentences.asStateFlow()

    private val _activeGeneratedSentence = MutableStateFlow<SentenceLesson?>(null)
    val activeGeneratedSentence: StateFlow<SentenceLesson?> = _activeGeneratedSentence.asStateFlow()

    private val _isGeneratingWord = MutableStateFlow(false)
    val isGeneratingWord: StateFlow<Boolean> = _isGeneratingWord.asStateFlow()

    private val _isGeneratingSentence = MutableStateFlow(false)
    val isGeneratingSentence: StateFlow<Boolean> = _isGeneratingSentence.asStateFlow()

    private val _dailyGenNoticeUrdu = MutableStateFlow<String?>(null)
    val dailyGenNoticeUrdu: StateFlow<String?> = _dailyGenNoticeUrdu.asStateFlow()

    fun clearActiveGeneratedWord() {
        _activeGeneratedWord.value = null
        _dailyGenNoticeUrdu.value = null
    }

    fun clearActiveGeneratedSentence() {
        _activeGeneratedSentence.value = null
        _dailyGenNoticeUrdu.value = null
    }

    fun showGeneratedWord(word: GeneratedDailyWord) {
        _activeGeneratedWord.value = word
        _dailyGenNoticeUrdu.value = null
    }

    fun showGeneratedSentence(sentence: SentenceLesson) {
        _activeGeneratedSentence.value = sentence
        _dailyGenNoticeUrdu.value = null
    }

    fun generateNewDailyWord(onFallbackShuffle: () -> Unit = {}) {
        val key = apiKeyStore.getApiKey()?.takeIf { it.isNotBlank() }
        if (key == null) {
            onFallbackShuffle()
            return
        }
        if (_isGeneratingWord.value) return
        _isGeneratingWord.value = true
        _dailyGenNoticeUrdu.value = null
        viewModelScope.launch {
            val avoid = _generatedWords.value.map { it.wordUrdu }
            val result = geminiClient.generateDailyWord(key, avoid)
            _isGeneratingWord.value = false
            if (result != null) {
                _generatedWords.update { current ->
                    if (current.any { it.wordUrdu == result.wordUrdu }) current else current + result
                }
                _activeGeneratedWord.value = result
                speakSingle(result.ttsUrdu, result.roman, 3)
            } else {
                _dailyGenNoticeUrdu.value = "نیا لفظ ابھی نہیں بن سکا — مقامی لفظ دکھایا جا رہا ہے۔"
                onFallbackShuffle()
            }
        }
    }

    fun generateNewDailySentence(onFallbackShuffle: () -> Unit = {}) {
        val key = apiKeyStore.getApiKey()?.takeIf { it.isNotBlank() }
        if (key == null) {
            onFallbackShuffle()
            return
        }
        if (_isGeneratingSentence.value) return
        _isGeneratingSentence.value = true
        _dailyGenNoticeUrdu.value = null
        viewModelScope.launch {
            val avoid = _generatedSentences.value.map { it.sentenceUrdu }
            val result = geminiClient.generateDailySentence(key, avoid)
            _isGeneratingSentence.value = false
            if (result != null) {
                val lesson = SentenceLesson(
                    id = "ai_sent_${System.nanoTime()}",
                    sentenceUrdu = result.sentenceUrdu,
                    romanForTts = result.roman,
                    english = result.english,
                    wordsUrdu = result.sentenceUrdu.replace("۔", "").split(" ").filter { it.isNotBlank() },
                    emoji = result.emoji,
                    colorHex = 0xFF0F766E,
                    ttsUrdu = result.ttsUrdu
                )
                _generatedSentences.update { current ->
                    if (current.any { it.sentenceUrdu == lesson.sentenceUrdu }) current else current + lesson
                }
                _activeGeneratedSentence.value = lesson
                speakSentence(lesson, 4)
            } else {
                _dailyGenNoticeUrdu.value = "نیا جملہ ابھی نہیں بن سکا — مقامی جملہ دکھایا جا رہا ہے۔"
                onFallbackShuffle()
            }
        }
    }

    fun speakGeneratedDailyWord(word: GeneratedDailyWord) {
        speakSingle(
            urduText = word.ttsUrdu,
            phoneticFallback = word.roman,
            noteIndex = 3
        )
    }

    fun setParentPin(rawPin: String): Boolean = apiKeyStore.setParentPin(rawPin)

    fun verifyParentPin(rawPin: String): PinVerifyResult = apiKeyStore.verifyParentPin(rawPin)

    fun changeParentPin(currentPin: String, newPin: String): PinChangeResult =
        apiKeyStore.changeParentPin(currentPin, newPin)

    fun setAppTimerActive(active: Boolean) {
        isAppForeground = active
        if (active) {
            if (timerJob?.isActive == true) return
            timerJob = viewModelScope.launch {
                while (isActive && isAppForeground) {
                    delay(1_000L)
                    if (!isAppForeground) break
                    val justExpired = appTimerStore.tickSeconds(1)
                    if (justExpired) {
                        soundEngine.stopAllSpeech()
                        localAiEngine.stop()
                        clearStoryPlaybackState()
                    }
                }
            }
        } else {
            timerJob?.cancel()
            timerJob = null
            appTimerStore.flush()
        }
    }

    fun setAppTimerLimit(minutes: Int) {
        appTimerStore.setLimitMinutes(minutes)
        if (appTimerStore.state.value.isTimeUp) {
            soundEngine.stopAllSpeech()
            localAiEngine.stop()
            clearStoryPlaybackState()
        }
    }

    fun resetAppTimer() {
        appTimerStore.resetToday()
    }

    fun saveAndVerifyApiKey(rawKey: String, onResult: (Boolean, String) -> Unit) {
        val clean = SecureApiKeyStore.sanitizeApiKeyInput(rawKey)
        if (!SecureApiKeyStore.validateKeyFormat(clean)) {
            val detail = when {
                clean.isEmpty() -> "Please paste your Gemini API key first."
                clean.length < 20 -> "Key looks too short (${clean.length} chars). Please copy the full Gemini API key."
                clean.any { it.isWhitespace() } -> "Key contains spaces or line breaks. Please paste a single continuous key."
                else -> "Key contains unexpected characters. Copy only the Gemini API key (letters, numbers, '.', '_', '-')."
            }
            onResult(false, detail)
            return
        }
        viewModelScope.launch {
            when (val res = geminiClient.validateApiKey(clean)) {
                is GeminiKeyCheckResult.Valid -> {
                    val saved = apiKeyStore.saveApiKey(clean)
                    if (saved) {
                        speechPlayer.resetGeminiCooldown()
                        soundEngine.refreshSpeechStatus()
                        localAiEngine.syncKeyState()
                        onResult(true, "Saved and verified (${res.modelUsed}). Kid-safe AI features are now active.")
                    } else {
                        onResult(false, "Encrypted storage is unavailable on this device.")
                    }
                }
                is GeminiKeyCheckResult.Invalid -> {
                    val suffix = buildString {
                        if (res.httpCode > 0) append(" [HTTP ${res.httpCode}]")
                        if (res.detailEn.isNotBlank()) append(": ${res.detailEn}")
                    }
                    val englishMsg = when (res.reason) {
                        GeminiErrorReason.NO_KEY ->
                            "Please enter your Gemini API key."
                        GeminiErrorReason.INVALID_KEY ->
                            "Google Gemini rejected this key (invalid or unauthorized)$suffix"
                        GeminiErrorReason.QUOTA_EXCEEDED ->
                            "This key's quota is currently exhausted$suffix. Try again later; offline voice stays active."
                        GeminiErrorReason.NETWORK_ERROR ->
                            "Could not reach Gemini (no internet or timed out)$suffix. Check your connection and retry."
                        GeminiErrorReason.SERVER_ERROR ->
                            "Gemini verification failed$suffix"
                    }
                    onResult(false, englishMsg)
                }
            }
        }
    }

    fun removeApiKey() {
        apiKeyStore.clearApiKey()
        speechPlayer.resetGeminiCooldown()
        soundEngine.refreshSpeechStatus()
        localAiEngine.syncKeyState()
    }

    fun setUseGeminiTts(enabled: Boolean) {
        soundEngine.stopAllSpeech()
        clearStoryPlaybackState()
        apiKeyStore.setUseGeminiTts(enabled)
        speechPlayer.resetGeminiCooldown()
        soundEngine.refreshSpeechStatus()
        localAiEngine.syncKeyState()
    }

    fun clearTtsError() {
        speechPlayer.resetGeminiCooldown()
        soundEngine.refreshSpeechStatus()
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        soundEngine.setSpeechSpeed(speed)
        localAiEngine.setSpeed(speed)
    }

    fun sendChatPrompt(prompt: String) {
        localAiEngine.sendUserMessage(prompt)
    }

    fun sendChatAudio(audioBytes: ByteArray, mimeType: String = VoiceNoteRecorder.MIME_TYPE) {
        localAiEngine.sendUserAudio(audioBytes, mimeType)
    }

    fun speakChatText(text: String) {
        localAiEngine.speak(text)
    }

    fun stopChatSpeech() {
        localAiEngine.stop()
    }

    fun setGupShupMode(mode: GupShupMode) {
        localAiEngine.setMode(mode)
    }

    fun clearGupShup() {
        localAiEngine.clearConversation()
    }

    val progress: StateFlow<QaidaProgress> = progressStore.progressFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = QaidaProgress()
        )

    private val _selectedLetterIndex = MutableStateFlow(0)
    val selectedLetterIndex: StateFlow<Int> = _selectedLetterIndex.asStateFlow()

    private val _selectedFamily = MutableStateFlow<LetterFamily?>(null)
    val selectedFamily: StateFlow<LetterFamily?> = _selectedFamily.asStateFlow()

    private val _selectedHarkatBaseIndex = MutableStateFlow(0)
    val selectedHarkatBaseIndex: StateFlow<Int> = _selectedHarkatBaseIndex.asStateFlow()

    private val _selectedHarkat = MutableStateFlow(HarkatType.ZABAR)
    val selectedHarkat: StateFlow<HarkatType> = _selectedHarkat.asStateFlow()

    private val _selectedLongVowelBaseIndex = MutableStateFlow(0)
    val selectedLongVowelBaseIndex: StateFlow<Int> = _selectedLongVowelBaseIndex.asStateFlow()

    private val _selectedLongVowelType = MutableStateFlow(LongVowelType.ALIF)
    val selectedLongVowelType: StateFlow<LongVowelType> = _selectedLongVowelType.asStateFlow()

    private val _tracingLetterIndex = MutableStateFlow(0)
    val tracingLetterIndex: StateFlow<Int> = _tracingLetterIndex.asStateFlow()

    private val _tracingStrokes = MutableStateFlow<List<TracingStroke>>(emptyList())
    val tracingStrokes: StateFlow<List<TracingStroke>> = _tracingStrokes.asStateFlow()

    private val _showTracingGuide = MutableStateFlow(true)
    val showTracingGuide: StateFlow<Boolean> = _showTracingGuide.asStateFlow()

    private val _isSlantedQalam = MutableStateFlow(true)
    val isSlantedQalam: StateFlow<Boolean> = _isSlantedQalam.asStateFlow()

    private val _tracingShapeMode = MutableStateFlow(TracingShapeMode.FULL)
    val tracingShapeMode: StateFlow<TracingShapeMode> = _tracingShapeMode.asStateFlow()

    private val _jorhTorhState = MutableStateFlow(buildPuzzleState(0, false))
    val jorhTorhState: StateFlow<JorhTorhUiState> = _jorhTorhState.asStateFlow()

    private val _quizState = MutableStateFlow(QuizUiState())
    val quizState: StateFlow<QuizUiState> = _quizState.asStateFlow()

    private val _quizMode = MutableStateFlow(QuizMode.MIXED)
    val quizMode: StateFlow<QuizMode> = _quizMode.asStateFlow()

    private val _sharartiState = MutableStateFlow(SharartiNauUiState())
    val sharartiState: StateFlow<SharartiNauUiState> = _sharartiState.asStateFlow()

    private val _clozeState = MutableStateFlow(ClozeUiState())
    val clozeState: StateFlow<ClozeUiState> = _clozeState.asStateFlow()

    private val _memoryState = MutableStateFlow(MemoryMatchUiState())
    val memoryState: StateFlow<MemoryMatchUiState> = _memoryState.asStateFlow()

    private val _sentenceBuilderState = MutableStateFlow(SentenceBuilderUiState())
    val sentenceBuilderState: StateFlow<SentenceBuilderUiState> = _sentenceBuilderState.asStateFlow()

    private val _categorySortState = MutableStateFlow(CategorySortUiState())
    val categorySortState: StateFlow<CategorySortUiState> = _categorySortState.asStateFlow()

    private val _countPickState = MutableStateFlow(CountPickUiState())
    val countPickState: StateFlow<CountPickUiState> = _countPickState.asStateFlow()

    private val _practiceStreak = MutableStateFlow(0)
    val practiceStreak: StateFlow<Int> = _practiceStreak.asStateFlow()

    private val _storyQuestionAnswers = MutableStateFlow<Map<String, Int>>(emptyMap())
    val storyQuestionAnswers: StateFlow<Map<String, Int>> = _storyQuestionAnswers.asStateFlow()
    private val rewardedStoryQuestions = mutableSetOf<String>()

    private val _lettersTab = MutableStateFlow(0)
    val lettersTab: StateFlow<Int> = _lettersTab.asStateFlow()

    private val _readingTab = MutableStateFlow(0)
    val readingTab: StateFlow<Int> = _readingTab.asStateFlow()

    private val _libraryFilter = MutableStateFlow<String?>(null)
    val libraryFilter: StateFlow<String?> = _libraryFilter.asStateFlow()

    private val _playTab = MutableStateFlow(0)
    val playTab: StateFlow<Int> = _playTab.asStateFlow()

    private val _activeStoryId = MutableStateFlow<String?>(null)
    val activeStoryId: StateFlow<String?> = _activeStoryId.asStateFlow()

    // -1 = story title, 0..lines.lastIndex = line index, lines.size = moral
    private val _activeStoryLineIndex = MutableStateFlow<Int?>(null)
    val activeStoryLineIndex: StateFlow<Int?> = _activeStoryLineIndex.asStateFlow()

    private val _isStoryPlaying = MutableStateFlow(false)
    val isStoryPlaying: StateFlow<Boolean> = _isStoryPlaying.asStateFlow()

    private fun clearStoryPlaybackState() {
        _activeStoryId.value = null
        _activeStoryLineIndex.value = null
        _isStoryPlaying.value = false
    }

    fun stopStoryPlayback() {
        if (_isStoryPlaying.value || _activeStoryId.value != null) {
            soundEngine.stopAllSpeech()
            clearStoryPlaybackState()
        }
    }

    private fun speakSingle(
        urduText: String,
        phoneticFallback: String,
        noteIndex: Int = 0,
        playChime: Boolean = true,
        isLongForm: Boolean = false
    ) {
        clearStoryPlaybackState()
        soundEngine.speakQaida(
            urduText = urduText,
            phoneticFallback = phoneticFallback,
            noteIndex = noteIndex,
            playChime = playChime,
            isLongForm = isLongForm
        )
    }

    private fun speakShabashSingle(extraUrdu: String = "", extraPhonetic: String = "") {
        clearStoryPlaybackState()
        soundEngine.speakShabash(extraUrdu, extraPhonetic)
    }

    init {
        val keyProvider: () -> String? = { apiKeyStore.getApiKey() }
        val useTtsProvider: () -> Boolean = { apiKeyStore.config.value.useGeminiTts }
        speechPlayer.configureByoGemini(keyProvider, useTtsProvider)
        soundEngine.configureByoGemini(keyProvider, useTtsProvider)
        localAiEngine.configureByoGemini(keyProvider, useTtsProvider)
        viewModelScope.launch {
            progress.collect { p ->
                soundEngine.setSoundEnabled(p.soundEnabled)
            }
        }
    }

    fun toggleSound() {
        val next = !progress.value.soundEnabled
        if (!next) {
            clearStoryPlaybackState()
        }
        soundEngine.setSoundEnabled(next)
        viewModelScope.launch {
            progressStore.setSoundEnabled(next)
        }
        if (next) {
            soundEngine.playMarimbaNote(4)
        }
    }

    fun toggleAerab() {
        val next = !progress.value.showAerab
        viewModelScope.launch {
            progressStore.setShowAerab(next)
        }
        soundEngine.playMarimbaNote(if (next) 5 else 2)
    }

    fun selectFamilyFilter(family: LetterFamily?) {
        _selectedFamily.value = family
        soundEngine.playMarimbaNote(1)
    }

    fun selectLetter(letter: UrduLetter, speak: Boolean = true) {
        val idx = QaidaRepository.letters.indexOfFirst { it.id == letter.id }.coerceAtLeast(0)
        _selectedLetterIndex.value = idx
        _tracingLetterIndex.value = idx
        if (speak) {
            speakLetter(letter, idx)
        }
        viewModelScope.launch {
            progressStore.markLetterLearned(letter.id)
        }
    }

    fun selectLetterWithWord(letter: UrduLetter, word: QaidaWord) {
        val idx = QaidaRepository.letters.indexOfFirst { it.id == letter.id }.coerceAtLeast(0)
        _selectedLetterIndex.value = idx
        _tracingLetterIndex.value = idx
        val urdu = "${letter.ttsNameUrdu}، ${word.ttsUrdu}"
        val phonetic = "${letter.nameRomanForTts}. ${letter.phonicSoundForTts}. ${word.romanForTts}"
        speakSingle(urdu, phonetic, idx)
        viewModelScope.launch {
            progressStore.markLetterLearned(letter.id)
        }
    }

    fun selectNextLetter() {
        val current = _selectedLetterIndex.value
        val next = (current + 1).coerceAtMost(QaidaRepository.letters.lastIndex)
        selectLetter(QaidaRepository.letters[next], speak = true)
    }

    fun selectPreviousLetter() {
        val current = _selectedLetterIndex.value
        val prev = (current - 1).coerceAtLeast(0)
        selectLetter(QaidaRepository.letters[prev], speak = true)
    }

    fun speakLetter(letter: UrduLetter, pitchIndex: Int = 0) {
        val firstWord = letter.words.firstOrNull()
        val urdu = if (firstWord != null) "${letter.ttsNameUrdu}، ${firstWord.ttsUrdu}" else letter.ttsNameUrdu
        val phonetic = if (firstWord != null) {
            "${letter.nameRomanForTts}. ${letter.phonicSoundForTts}. ${firstWord.romanForTts}"
        } else {
            "${letter.nameRomanForTts}. ${letter.phonicSoundForTts}"
        }
        speakSingle(urdu, phonetic, pitchIndex)
    }

    fun speakPhonic(letter: UrduLetter, pitchIndex: Int = 2) {
        speakSingle(letter.ttsPhonicUrdu, letter.phonicSoundForTts, pitchIndex)
    }

    fun speakWord(word: QaidaWord, pitchIndex: Int = 3) {
        speakSingle(word.ttsUrdu, word.romanForTts, pitchIndex)
    }

    fun speakJoiningExample(letter: UrduLetter, exampleUrdu: String, pitchIndex: Int = 2) {
        val speakText = if (exampleUrdu.isNotBlank()) "${letter.ttsPhonicUrdu}، $exampleUrdu" else letter.ttsNameUrdu
        val roman = if (exampleUrdu.isNotBlank()) {
            "${letter.phonicSoundForTts}, ${UrduPronunciationHelper.romanFallbackForWord(exampleUrdu)}"
        } else {
            letter.nameRomanForTts
        }
        speakSingle(speakText, roman, pitchIndex)
    }

    fun speakLetterSentence(letter: UrduLetter) {
        if (letter.sampleSentenceUrdu.isNotEmpty()) {
            speakSingle(
                urduText = letter.sampleSentenceUrdu,
                phoneticFallback = letter.sampleSentenceRomanForTts,
                noteIndex = 4
            )
        }
    }

    fun speakBhaariLetter(item: BhaariLetter, index: Int) {
        speakSingle(
            urduText = "${item.ttsSyllableUrdu}، ${item.exampleTtsUrdu}",
            phoneticFallback = "${item.nameRomanForTts}, ${item.phonicSoundForTts}. ${item.exampleRomanForTts}",
            noteIndex = index
        )
    }

    fun selectHarkatBase(index: Int) {
        _selectedHarkatBaseIndex.value = index
        val base = QaidaRepository.harkatBaseLetters[index]
        speakHarkatCombo(base, _selectedHarkat.value, index)
    }

    fun selectHarkatType(type: HarkatType) {
        _selectedHarkat.value = type
        val index = _selectedHarkatBaseIndex.value
        val base = QaidaRepository.harkatBaseLetters[index]
        speakHarkatCombo(base, type, index)
    }

    fun speakHarkatCombo(base: HarkatBaseLetter, type: HarkatType, index: Int) {
        val combined = "${base.char}${type.diacritic}"
        val phoneticCombo = "${base.romanStemForTts}${type.romanSuffixForTts}"
        val exampleUrdu = when (type) {
            HarkatType.ZABAR -> base.zabarWordUrdu
            HarkatType.ZER -> base.zerWordUrdu
            HarkatType.PESH -> base.peshWordUrdu
        }
        val exampleRoman = when (type) {
            HarkatType.ZABAR -> base.zabarWordRomanForTts
            HarkatType.ZER -> base.zerWordRomanForTts
            HarkatType.PESH -> base.peshWordRomanForTts
        }
        val urduSpell = "${base.nameUrdu} ${type.titleUrdu} $combined، $exampleUrdu"
        val phonetic = "${base.nameRomanForTts} ${type.titleRomanForTts} $phoneticCombo: $exampleRoman"
        speakSingle(
            urduText = urduSpell,
            phoneticFallback = phonetic,
            noteIndex = index
        )
    }

    fun selectLongVowelBase(index: Int) {
        val safeIdx = index.coerceIn(0, QaidaRepository.longVowelBaseLetters.lastIndex)
        _selectedLongVowelBaseIndex.value = safeIdx
        val base = QaidaRepository.longVowelBaseLetters[safeIdx]
        speakLongVowelCombo(base, _selectedLongVowelType.value, safeIdx)
    }

    fun selectLongVowelType(type: LongVowelType) {
        _selectedLongVowelType.value = type
        val idx = _selectedLongVowelBaseIndex.value.coerceIn(0, QaidaRepository.longVowelBaseLetters.lastIndex)
        val base = QaidaRepository.longVowelBaseLetters[idx]
        speakLongVowelCombo(base, type, idx)
    }

    fun speakLongVowelCombo(base: LongVowelBaseLetter, type: LongVowelType, index: Int) {
        val syllable = "${base.char}${type.vowelChar}"
        val (wordTts, wordRoman) = when (type) {
            LongVowelType.ALIF -> base.alifWordTts to base.alifWordRoman
            LongVowelType.WAW -> base.wawWordTts to base.wawWordRoman
            LongVowelType.CHOTI_YAY -> base.chotiYayWordTts to base.chotiYayWordRoman
            LongVowelType.BARI_YAY -> base.bariYayWordTts to base.bariYayWordRoman
        }
        val vowelNameUrdu = when (type) {
            LongVowelType.ALIF -> "الف"
            LongVowelType.WAW -> "واؤ"
            LongVowelType.CHOTI_YAY -> "چھوٹی یے"
            LongVowelType.BARI_YAY -> "بڑی ے"
        }
        val urduSpell = "${base.nameUrdu} $vowelNameUrdu $syllable، $wordTts"
        val phonetic = "${base.romanStem}${type.romanSuffix}, $wordRoman"
        speakSingle(
            urduText = urduSpell,
            phoneticFallback = phonetic,
            noteIndex = index
        )
    }

    fun speakSentence(sentence: SentenceLesson, index: Int) {
        speakSingle(
            urduText = sentence.ttsUrdu,
            phoneticFallback = sentence.romanForTts,
            noteIndex = index
        )
    }

    fun speakSingleUrduWord(wordUrdu: String, index: Int = 2) {
        val cleanWord = wordUrdu.trim().trimEnd('۔', '،', '؟', '!', '.', ',')
        if (cleanWord.isBlank()) return
        speakSingle(
            urduText = cleanWord,
            phoneticFallback = UrduPronunciationHelper.romanFallbackForWord(cleanWord),
            noteIndex = index
        )
    }

    fun selectLettersTab(tab: Int) {
        stopStoryPlayback()
        _lettersTab.value = tab.coerceIn(0, 1)
    }

    fun selectReadingTab(tab: Int) {
        stopStoryPlayback()
        _readingTab.value = tab.coerceIn(0, 2)
    }

    fun selectLibraryFilter(filter: String?) {
        _libraryFilter.value = filter
    }

    fun selectPlayTab(tab: Int) {
        stopStoryPlayback()
        _playTab.value = tab.coerceIn(0, 1)
    }

    fun markSentenceRead(sentenceId: String) {
        speakShabashSingle()
        viewModelScope.launch {
            progressStore.markSentenceRead(sentenceId)
        }
    }

    fun speakStoryLine(line: StoryLine, index: Int) {
        speakSingle(
            urduText = line.ttsUrdu,
            phoneticFallback = line.romanForTts,
            noteIndex = index,
            playChime = false,
            isLongForm = true
        )
    }

    fun speakFullStory(story: StoryLesson) {
        if (_isStoryPlaying.value && _activeStoryId.value == story.id) {
            stopStoryPlayback()
            return
        }

        val urduSegments = buildList {
            add(story.titleUrdu)
            story.lines.forEach { add(it.ttsUrdu) }
            add("کہانی کا سبق: ${story.moralTtsUrdu}")
        }
        val romanSegments = buildList {
            add(story.englishTitle)
            story.lines.forEach { add(it.romanForTts) }
            add("Moral: ${story.moralRomanForTts}")
        }

        _activeStoryId.value = story.id
        _activeStoryLineIndex.value = -1
        _isStoryPlaying.value = true

        soundEngine.speakStorySequence(
            urduSegments = urduSegments,
            romanFallbacks = romanSegments,
            onSegmentStarted = { segmentIdx ->
                if (_activeStoryId.value == story.id) {
                    _activeStoryLineIndex.value = when {
                        segmentIdx == 0 -> -1
                        segmentIdx in 1..story.lines.size -> segmentIdx - 1
                        else -> story.lines.size
                    }
                }
            },
            onFinished = {
                if (_activeStoryId.value == story.id) {
                    clearStoryPlaybackState()
                }
            }
        )
    }

    fun markStoryRead(storyId: String) {
        speakShabashSingle("بہت خوب!", "Great reading!")
        viewModelScope.launch {
            progressStore.markStoryRead(storyId)
        }
    }

    fun answerStoryQuestion(story: StoryLesson, selectedIndex: Int) {
        val question = story.question ?: return
        val isCorrect = selectedIndex == question.correctIndex
        _storyQuestionAnswers.update { it + (story.id to selectedIndex) }
        if (isCorrect) {
            speakShabashSingle("بالکل درست جواب!", "Correct answer!")
            if (rewardedStoryQuestions.add(story.id)) {
                viewModelScope.launch {
                    progressStore.addQuizStar(1)
                }
            }
        } else {
            soundEngine.playGentleTryAgain()
        }
    }

    fun speakAdab(item: AdabItem, index: Int) {
        speakSingle(
            urduText = item.ttsUrdu,
            phoneticFallback = item.romanForTts,
            noteIndex = index
        )
    }

    fun speakUrduNumber(item: UrduNumberItem, index: Int) {
        speakSingle(
            urduText = item.ttsUrdu,
            phoneticFallback = "${item.romanForTts}, ${item.english}",
            noteIndex = index
        )
    }

    fun speakUrduColor(item: UrduColorItem, index: Int) {
        speakSingle(
            urduText = "${item.ttsUrdu}، ${item.exampleTtsUrdu}",
            phoneticFallback = "${item.romanForTts}, ${item.english}",
            noteIndex = index
        )
    }

    fun speakUrduDay(item: UrduDayItem, index: Int) {
        speakSingle(
            urduText = item.ttsUrdu,
            phoneticFallback = "${item.romanForTts}, ${item.english}",
            noteIndex = index
        )
    }

    fun speakUrduShape(item: UrduShapeItem, index: Int) {
        speakSingle(
            urduText = "${item.ttsUrdu}۔ ${item.ttsHintUrdu}",
            phoneticFallback = "${item.romanForTts}, ${item.english}",
            noteIndex = index
        )
    }

    fun speakWordPair(item: WordPairItem, index: Int) {
        speakSingle(
            urduText = "${item.firstTtsUrdu}، ${item.secondTtsUrdu}",
            phoneticFallback = item.romanHint,
            noteIndex = index
        )
    }

    fun speakRhymeFamily(family: RhymeFamily, index: Int) {
        val joined = family.ttsWordsUrdu.joinToString("، ")
        val roman = family.wordsUrdu.joinToString(", ") {
            UrduPronunciationHelper.romanFallbackForWord(it)
        }
        speakSingle(
            urduText = joined,
            phoneticFallback = roman,
            noteIndex = index
        )
    }

    fun speakVocabItem(item: VocabItem, index: Int) {
        speakSingle(
            urduText = item.ttsUrdu,
            phoneticFallback = "${item.romanForTts}, ${item.english}",
            noteIndex = index
        )
    }

    // Tracing Slate Controls
    fun openTracingForLetter(letter: UrduLetter, shapeMode: TracingShapeMode = TracingShapeMode.FULL) {
        val idx = QaidaRepository.letters.indexOfFirst { it.id == letter.id }.coerceAtLeast(0)
        _selectedLetterIndex.value = idx
        _tracingLetterIndex.value = idx
        _tracingShapeMode.value = shapeMode
        _tracingStrokes.value = emptyList()
    }

    fun selectTracingLetter(index: Int) {
        _tracingLetterIndex.value = index.coerceIn(0, QaidaRepository.letters.lastIndex)
        _tracingStrokes.value = emptyList()
        val letter = QaidaRepository.letters[_tracingLetterIndex.value]
        speakLetter(letter, _tracingLetterIndex.value)
    }

    fun selectNextTracingLetter() {
        val next = (_tracingLetterIndex.value + 1).coerceAtMost(QaidaRepository.letters.lastIndex)
        selectTracingLetter(next)
    }

    fun selectPreviousTracingLetter() {
        val prev = (_tracingLetterIndex.value - 1).coerceAtLeast(0)
        selectTracingLetter(prev)
    }

    fun selectTracingShapeMode(mode: TracingShapeMode) {
        _tracingShapeMode.value = mode
        _tracingStrokes.value = emptyList()
        soundEngine.playMarimbaNote(mode.ordinal + 1)
    }

    fun toggleSlantedQalam(slanted: Boolean) {
        _isSlantedQalam.value = slanted
        soundEngine.playMarimbaNote(if (slanted) 5 else 2)
    }

    fun addTracingStroke(stroke: TracingStroke) {
        _tracingStrokes.update { it + stroke }
        soundEngine.playMarimbaNote(_tracingStrokes.value.size)
    }

    fun undoTracingStroke() {
        _tracingStrokes.update { if (it.isEmpty()) it else it.dropLast(1) }
    }

    fun clearTracingStrokes() {
        _tracingStrokes.value = emptyList()
    }

    fun toggleTracingGuide() {
        _showTracingGuide.update { !it }
    }

    fun markTracingComplete() {
        val letter = QaidaRepository.letters[_tracingLetterIndex.value]
        soundEngine.speakShabash(letter.ttsNameUrdu, letter.nameRomanForTts)
        viewModelScope.launch {
            progressStore.markLetterTraced(letter.id)
            progressStore.markLetterLearned(letter.id)
        }
    }

    // Jorh-Torh Workshop Controls
    private fun buildPuzzleState(index: Int, isTorhMode: Boolean): JorhTorhUiState {
        val puzzle = QaidaRepository.jorhTorhPuzzles[index % QaidaRepository.jorhTorhPuzzles.size]
        val extraDistractors = listOf("ن", "م", "ل", "س", "ر", "ب", "ک")
            .filter { it !in puzzle.letters }
            .take(2)
        val combinedPool = (puzzle.letters + extraDistractors).shuffled()
        val tiles = combinedPool.mapIndexed { idx, ch ->
            JorhTorhTile(uid = idx, letter = ch, used = false)
        }
        return JorhTorhUiState(
            puzzleIndex = index,
            isTorhMode = isTorhMode,
            tiles = tiles,
            selectedLetters = emptyList(),
            isSolved = false,
            hintedTileUid = null
        )
    }

    fun setJorhTorhMode(isTorh: Boolean) {
        _jorhTorhState.value = buildPuzzleState(_jorhTorhState.value.puzzleIndex, isTorh)
        soundEngine.playMarimbaNote(if (isTorh) 4 else 2)
    }

    fun tapJorhTorhTile(tile: JorhTorhTile) {
        val state = _jorhTorhState.value
        if (state.isSolved || tile.used) return

        val targetLetters = state.currentPuzzle.letters
        val nextPosition = state.selectedLetters.size
        if (nextPosition >= targetLetters.size) return

        val expectedChar = targetLetters[nextPosition]
        if (tile.letter == expectedChar) {
            val updatedTiles = state.tiles.map { if (it.uid == tile.uid) it.copy(used = true) else it }
            val updatedSelected = state.selectedLetters + tile.copy(used = true)
            val solvedNow = updatedSelected.size == targetLetters.size

            _jorhTorhState.value = state.copy(
                tiles = updatedTiles,
                selectedLetters = updatedSelected,
                isSolved = solvedNow,
                wrongFlash = false,
                hintedTileUid = null
            )

            if (solvedNow) {
                val puzzle = state.currentPuzzle
                soundEngine.speakShabash(puzzle.ttsUrdu, puzzle.wordRomanForTts)
                viewModelScope.launch {
                    progressStore.markWordSolved(puzzle.id)
                }
            } else {
                val matchedLetter = QaidaRepository.letters.firstOrNull { it.char == tile.letter }
                if (matchedLetter != null) {
                    soundEngine.speakQaida(
                        urduText = matchedLetter.ttsPhonicUrdu,
                        phoneticFallback = matchedLetter.phonicSoundForTts,
                        noteIndex = nextPosition + 1
                    )
                } else {
                    soundEngine.playMarimbaNote(nextPosition + 1)
                }
            }
        } else {
            soundEngine.playGentleTryAgain()
            _jorhTorhState.value = state.copy(wrongFlash = true)
        }
    }

    fun requestJorhTorhHint() {
        val state = _jorhTorhState.value
        if (state.isSolved) return
        val nextPos = state.selectedLetters.size
        val expectedChar = state.currentPuzzle.letters.getOrNull(nextPos) ?: return
        val hintTile = state.tiles.firstOrNull { !it.used && it.letter == expectedChar } ?: return
        _jorhTorhState.value = state.copy(hintedTileUid = hintTile.uid, wrongFlash = false)
        val matched = QaidaRepository.letters.firstOrNull { it.char == expectedChar }
        if (matched != null) {
            soundEngine.speakQaida(matched.ttsNameUrdu, matched.nameRomanForTts, nextPos + 2)
        } else {
            soundEngine.playMarimbaNote(nextPos + 2)
        }
    }

    fun speakCurrentJorhTorhWord() {
        val puzzle = _jorhTorhState.value.currentPuzzle
        soundEngine.speakQaida(puzzle.ttsUrdu, puzzle.wordRomanForTts, 4)
    }

    fun resetCurrentPuzzle() {
        val state = _jorhTorhState.value
        _jorhTorhState.value = buildPuzzleState(state.puzzleIndex, state.isTorhMode)
    }

    fun nextJorhTorhPuzzle() {
        val state = _jorhTorhState.value
        val nextIdx = (state.puzzleIndex + 1) % QaidaRepository.jorhTorhPuzzles.size
        _jorhTorhState.value = buildPuzzleState(nextIdx, state.isTorhMode)
        val nextPuzzle = _jorhTorhState.value.currentPuzzle
        soundEngine.speakQaida(nextPuzzle.ttsUrdu, nextPuzzle.wordRomanForTts, 2)
    }

    fun previousJorhTorhPuzzle() {
        val state = _jorhTorhState.value
        val count = QaidaRepository.jorhTorhPuzzles.size
        val prevIdx = (state.puzzleIndex - 1 + count) % count
        _jorhTorhState.value = buildPuzzleState(prevIdx, state.isTorhMode)
        val prevPuzzle = _jorhTorhState.value.currentPuzzle
        soundEngine.speakQaida(prevPuzzle.ttsUrdu, prevPuzzle.wordRomanForTts, 1)
    }

    // Quiz Controls (Mashq)
    fun playQuizQuestionAudio() {
        val q = _quizState.value.currentQuestion ?: return
        soundEngine.speakQaida(q.spokenUrdu, q.spokenPhonetic, 3)
    }

    fun answerQuiz(optionId: String) {
        val state = _quizState.value
        val question = state.currentQuestion ?: return
        if (state.selectedOptionId != null) return

        val isCorrect = optionId == question.correctId
        if (isCorrect) {
            _practiceStreak.value += 1
            soundEngine.speakShabash()
            viewModelScope.launch {
                progressStore.addQuizStar(1)
            }
        } else {
            _practiceStreak.value = 0
            soundEngine.playGentleTryAgain()
        }

        _quizState.value = state.copy(
            selectedOptionId = optionId,
            score = if (isCorrect) state.score + 1 else state.score
        )
    }

    fun nextQuizQuestion() {
        val state = _quizState.value
        val nextIdx = state.currentIndex + 1
        if (nextIdx >= state.questions.size) {
            soundEngine.speakShabash("بہت خوب!", "Well done!")
            _quizState.value = state.copy(isRoundComplete = true)
        } else {
            _quizState.value = state.copy(
                currentIndex = nextIdx,
                selectedOptionId = null
            )
            val nextQ = state.questions[nextIdx]
            soundEngine.speakQaida(nextQ.spokenUrdu, nextQ.spokenPhonetic, 3)
        }
    }

    fun selectQuizMode(mode: QuizMode) {
        if (_quizMode.value == mode) return
        _quizMode.value = mode
        when (mode) {
            QuizMode.MIXED -> {
                val fresh = QaidaRepository.generateQuizQuestions()
                _quizState.value = QuizUiState(questions = fresh)
                fresh.firstOrNull()?.let {
                    soundEngine.speakQaida(it.spokenUrdu, it.spokenPhonetic, 3)
                }
            }
            QuizMode.HARKAAT -> {
                val fresh = QaidaRepository.generateHarkaatQuizQuestions()
                _quizState.value = QuizUiState(questions = fresh)
                fresh.firstOrNull()?.let {
                    soundEngine.speakQaida(it.spokenUrdu, it.spokenPhonetic, 3)
                }
            }
            QuizMode.SHARARTI_NAU -> {
                val fresh = QaidaRepository.buildSharartiNauDeck()
                _sharartiState.value = SharartiNauUiState(deck = fresh)
                fresh.firstOrNull()?.let {
                    soundEngine.speakQaida(it.ttsNameUrdu, it.nameRomanForTts, 2)
                }
            }
            QuizMode.WORD_PAIRS -> {
                val fresh = QaidaSyllabusContent.generateWordPairQuizQuestions()
                _quizState.value = QuizUiState(questions = fresh)
                fresh.firstOrNull()?.let {
                    soundEngine.speakQaida(it.spokenUrdu, it.spokenPhonetic, 3)
                }
            }
            QuizMode.HAM_AWAAZ -> {
                val fresh = QaidaSyllabusContent.generateHamAwaazQuizQuestions()
                _quizState.value = QuizUiState(questions = fresh)
                fresh.firstOrNull()?.let {
                    soundEngine.speakQaida(it.spokenUrdu, it.spokenPhonetic, 3)
                }
            }
            QuizMode.MISSING_LETTER -> {
                val fresh = QaidaSyllabusContent.generateClozeQuestions()
                _clozeState.value = ClozeUiState(questions = fresh)
                fresh.firstOrNull()?.let {
                    speakSingle(it.wordUrdu, UrduPronunciationHelper.romanFallbackForWord(it.wordUrdu), 3)
                }
            }
            QuizMode.MEMORY_MATCH -> {
                stopStoryPlayback()
                _memoryState.value = MemoryMatchUiState(
                    useWordPairs = _memoryState.value.useWordPairs,
                    cards = QaidaPracticeGamesContent.buildMemoryDeck(_memoryState.value.useWordPairs)
                )
            }
            QuizMode.SENTENCE_BUILDER -> {
                val fresh = QaidaPracticeGamesContent.buildSentenceBuildDeck()
                _sentenceBuilderState.value = SentenceBuilderUiState(questions = fresh)
                fresh.firstOrNull()?.let {
                    speakSingle(it.ttsUrdu, it.romanForTts, 3)
                }
            }
            QuizMode.CATEGORY_SORT -> {
                val fresh = QaidaPracticeGamesContent.buildCategorySortDeck()
                _categorySortState.value = CategorySortUiState(items = fresh)
                fresh.firstOrNull()?.let {
                    speakSingle(it.ttsUrdu, UrduPronunciationHelper.romanFallbackForWord(it.promptUrdu), 2)
                }
            }
            QuizMode.COUNT_AND_PICK -> {
                val fresh = QaidaPracticeGamesContent.buildCountAndPickDeck()
                _countPickState.value = CountPickUiState(questions = fresh)
                fresh.firstOrNull()?.let {
                    speakSingle(
                        QaidaPracticeGamesContent.countPickPromptUrdu(it.itemNameUrdu),
                        QaidaPracticeGamesContent.countPickPromptRoman(it.itemNameUrdu),
                        3
                    )
                }
            }
        }
    }

    fun restartQuiz() {
        val fresh = when (_quizMode.value) {
            QuizMode.HARKAAT -> QaidaRepository.generateHarkaatQuizQuestions()
            QuizMode.WORD_PAIRS -> QaidaSyllabusContent.generateWordPairQuizQuestions()
            QuizMode.HAM_AWAAZ -> QaidaSyllabusContent.generateHamAwaazQuizQuestions()
            else -> QaidaRepository.generateQuizQuestions()
        }
        _quizState.value = QuizUiState(questions = fresh)
        fresh.firstOrNull()?.let {
            soundEngine.speakQaida(it.spokenUrdu, it.spokenPhonetic, 3)
        }
    }

    fun speakCurrentClozeWord() {
        val q = _clozeState.value.currentQuestion ?: return
        speakSingle(q.wordUrdu, UrduPronunciationHelper.romanFallbackForWord(q.wordUrdu), 3)
    }

    fun answerCloze(selectedChar: String) {
        val state = _clozeState.value
        val q = state.currentQuestion ?: return
        if (state.selectedChar != null) return

        val isCorrect = selectedChar == q.correctChar
        if (isCorrect) {
            _practiceStreak.value += 1
            speakShabashSingle(q.wordUrdu, UrduPronunciationHelper.romanFallbackForWord(q.wordUrdu))
            viewModelScope.launch {
                progressStore.addQuizStar(1)
            }
        } else {
            _practiceStreak.value = 0
            soundEngine.playGentleTryAgain()
        }
        _clozeState.value = state.copy(
            selectedChar = selectedChar,
            score = if (isCorrect) state.score + 1 else state.score
        )
    }

    fun nextClozeQuestion() {
        val state = _clozeState.value
        val nextIdx = state.currentIndex + 1
        if (nextIdx >= state.questions.size) {
            speakShabashSingle("بہت خوب!", "Well done!")
            _clozeState.value = state.copy(isRoundComplete = true)
        } else {
            _clozeState.value = state.copy(
                currentIndex = nextIdx,
                selectedChar = null
            )
            val nextQ = state.questions[nextIdx]
            speakSingle(nextQ.wordUrdu, UrduPronunciationHelper.romanFallbackForWord(nextQ.wordUrdu), 3)
        }
    }

    fun restartCloze() {
        val fresh = QaidaSyllabusContent.generateClozeQuestions()
        _clozeState.value = ClozeUiState(questions = fresh)
        fresh.firstOrNull()?.let {
            speakSingle(it.wordUrdu, UrduPronunciationHelper.romanFallbackForWord(it.wordUrdu), 3)
        }
    }

    fun speakCurrentSharartiLetter() {
        val letter = _sharartiState.value.currentLetter ?: return
        soundEngine.speakQaida(letter.ttsNameUrdu, letter.nameRomanForTts, 2)
    }

    fun answerSharartiNau(joinsLeftGuess: Boolean) {
        val state = _sharartiState.value
        val letter = state.currentLetter ?: return
        if (state.lastGuessJoinsLeft != null) return

        val isCorrect = joinsLeftGuess == letter.joinsLeft
        if (isCorrect) {
            _practiceStreak.value += 1
            soundEngine.speakShabash(letter.ttsNameUrdu, letter.nameRomanForTts)
            viewModelScope.launch {
                progressStore.addQuizStar(1)
            }
        } else {
            _practiceStreak.value = 0
            soundEngine.playGentleTryAgain()
        }

        _sharartiState.value = state.copy(
            lastGuessJoinsLeft = joinsLeftGuess,
            score = if (isCorrect) state.score + 1 else state.score
        )
    }

    fun nextSharartiNau() {
        val state = _sharartiState.value
        val nextIdx = state.currentIndex + 1
        if (nextIdx >= state.deck.size) {
            soundEngine.speakShabash("بہت خوب!", "Well done!")
            _sharartiState.value = state.copy(isRoundComplete = true)
        } else {
            _sharartiState.value = state.copy(
                currentIndex = nextIdx,
                lastGuessJoinsLeft = null
            )
            val nextLetter = state.deck[nextIdx]
            soundEngine.speakQaida(nextLetter.ttsNameUrdu, nextLetter.nameRomanForTts, 2)
        }
    }

    fun restartSharartiNau() {
        val fresh = QaidaRepository.buildSharartiNauDeck()
        _sharartiState.value = SharartiNauUiState(deck = fresh)
        fresh.firstOrNull()?.let {
            soundEngine.speakQaida(it.ttsNameUrdu, it.nameRomanForTts, 2)
        }
    }

    // Memory Flip Match Controls
    fun toggleMemoryTopic(useWordPairs: Boolean) {
        _memoryState.value = MemoryMatchUiState(
            useWordPairs = useWordPairs,
            cards = QaidaPracticeGamesContent.buildMemoryDeck(useWordPairs)
        )
    }

    fun tapMemoryCard(uid: Int) {
        val state = _memoryState.value
        if (state.isChecking || state.isRoundComplete) return
        val card = state.cards.firstOrNull { it.uid == uid } ?: return
        if (card.isMatched || card.isFaceUp) return

        val flippedCards = state.cards.map { if (it.uid == uid) it.copy(isFaceUp = true) else it }
        val firstUid = state.firstFlippedUid

        if (firstUid == null) {
            speakSingle(card.ttsUrdu, UrduPronunciationHelper.romanFallbackForWord(card.displayText), 2)
            _memoryState.value = state.copy(cards = flippedCards, firstFlippedUid = uid)
            return
        }

        val firstCard = flippedCards.firstOrNull { it.uid == firstUid } ?: return
        val nextMoves = state.moves + 1
        if (firstCard.pairId == card.pairId) {
            val matchedCards = flippedCards.map {
                if (it.uid == firstUid || it.uid == uid) it.copy(isMatched = true, isFaceUp = true) else it
            }
            val complete = matchedCards.all { it.isMatched }
            _practiceStreak.value += 1
            speakShabashSingle(card.ttsUrdu, UrduPronunciationHelper.romanFallbackForWord(card.displayText))
            viewModelScope.launch { progressStore.addQuizStar(if (complete) 2 else 1) }
            _memoryState.value = state.copy(
                cards = matchedCards,
                firstFlippedUid = null,
                moves = nextMoves,
                isRoundComplete = complete
            )
        } else {
            speakSingle(card.ttsUrdu, UrduPronunciationHelper.romanFallbackForWord(card.displayText), 2)
            _practiceStreak.value = 0
            _memoryState.value = state.copy(
                cards = flippedCards,
                firstFlippedUid = null,
                isChecking = true,
                moves = nextMoves
            )
            viewModelScope.launch {
                delay(850)
                _memoryState.update { current ->
                    current.copy(
                        cards = current.cards.map { c ->
                            if (c.uid == firstUid || c.uid == uid) c.copy(isFaceUp = false) else c
                        },
                        isChecking = false
                    )
                }
            }
        }
    }

    fun restartMemoryMatch() {
        val usePairs = _memoryState.value.useWordPairs
        _memoryState.value = MemoryMatchUiState(
            useWordPairs = usePairs,
            cards = QaidaPracticeGamesContent.buildMemoryDeck(usePairs)
        )
    }

    // Sentence Builder Controls
    fun speakCurrentSentenceBuild() {
        val q = _sentenceBuilderState.value.currentQuestion ?: return
        soundEngine.speakQaida(q.ttsUrdu, q.romanForTts, 3)
    }

    fun tapSentenceBuildTile(scrambledIndex: Int) {
        val state = _sentenceBuilderState.value
        val q = state.currentQuestion ?: return
        if (state.isSolved || scrambledIndex in state.selectedScrambledIndices) return

        val nextPos = state.selectedScrambledIndices.size
        val tappedWord = q.scrambledWords.getOrNull(scrambledIndex) ?: return
        val expectedWord = q.targetWords.getOrNull(nextPos) ?: return

        if (tappedWord == expectedWord) {
            val updated = state.selectedScrambledIndices + scrambledIndex
            val solvedNow = updated.size == q.targetWords.size
            if (solvedNow) {
                _practiceStreak.value += 1
                speakShabashSingle(q.ttsUrdu, q.romanForTts)
                viewModelScope.launch { progressStore.addQuizStar(1) }
            } else {
                val cleanWord = tappedWord.trim().trimEnd('۔', '،', '؟', '!', '.', ',')
                if (cleanWord.isNotBlank()) {
                    speakSingle(cleanWord, UrduPronunciationHelper.romanFallbackForWord(cleanWord), nextPos + 1)
                }
            }
            _sentenceBuilderState.value = state.copy(
                selectedScrambledIndices = updated,
                isSolved = solvedNow,
                wrongFlash = false,
                score = if (solvedNow) state.score + 1 else state.score
            )
        } else {
            _practiceStreak.value = 0
            soundEngine.playGentleTryAgain()
            _sentenceBuilderState.value = state.copy(wrongFlash = true)
        }
    }

    fun undoSentenceBuild() {
        val state = _sentenceBuilderState.value
        if (state.isSolved || state.selectedScrambledIndices.isEmpty()) return
        _sentenceBuilderState.value = state.copy(
            selectedScrambledIndices = state.selectedScrambledIndices.dropLast(1),
            wrongFlash = false
        )
    }

    fun nextSentenceBuild() {
        val state = _sentenceBuilderState.value
        val nextIdx = state.currentIndex + 1
        if (nextIdx >= state.questions.size) {
            soundEngine.speakShabash("بہت خوب!", "Well done!")
            _sentenceBuilderState.value = state.copy(isRoundComplete = true)
        } else {
            _sentenceBuilderState.value = state.copy(
                currentIndex = nextIdx,
                selectedScrambledIndices = emptyList(),
                isSolved = false,
                wrongFlash = false
            )
            val nextQ = state.questions[nextIdx]
            soundEngine.speakQaida(nextQ.ttsUrdu, nextQ.romanForTts, 3)
        }
    }

    fun restartSentenceBuild() {
        val fresh = QaidaPracticeGamesContent.buildSentenceBuildDeck()
        _sentenceBuilderState.value = SentenceBuilderUiState(questions = fresh)
        fresh.firstOrNull()?.let { soundEngine.speakQaida(it.ttsUrdu, it.romanForTts, 3) }
    }

    // Category Basket Sort Controls
    fun speakCurrentSortItem() {
        val item = _categorySortState.value.currentItem ?: return
        speakSingle(item.ttsUrdu, UrduPronunciationHelper.romanFallbackForWord(item.promptUrdu), 2)
    }

    fun pickCategoryBasket(pickedRight: Boolean) {
        val state = _categorySortState.value
        val item = state.currentItem ?: return
        if (state.pickedRightBasket != null) return

        val isCorrect = pickedRight == item.isRightBasket
        if (isCorrect) {
            _practiceStreak.value += 1
            speakShabashSingle(item.ttsUrdu, UrduPronunciationHelper.romanFallbackForWord(item.promptUrdu))
            viewModelScope.launch { progressStore.addQuizStar(1) }
        } else {
            _practiceStreak.value = 0
            soundEngine.playGentleTryAgain()
        }
        _categorySortState.value = state.copy(
            pickedRightBasket = pickedRight,
            score = if (isCorrect) state.score + 1 else state.score
        )
    }

    fun nextCategorySort() {
        val state = _categorySortState.value
        val nextIdx = state.currentIndex + 1
        if (nextIdx >= state.items.size) {
            speakShabashSingle("بہت خوب!", "Well done!")
            _categorySortState.value = state.copy(isRoundComplete = true)
        } else {
            _categorySortState.value = state.copy(currentIndex = nextIdx, pickedRightBasket = null)
            val nextItem = state.items[nextIdx]
            speakSingle(nextItem.ttsUrdu, UrduPronunciationHelper.romanFallbackForWord(nextItem.promptUrdu), 2)
        }
    }

    fun restartCategorySort() {
        val fresh = QaidaPracticeGamesContent.buildCategorySortDeck()
        _categorySortState.value = CategorySortUiState(items = fresh)
        fresh.firstOrNull()?.let {
            speakSingle(it.ttsUrdu, UrduPronunciationHelper.romanFallbackForWord(it.promptUrdu), 2)
        }
    }

    // Count & Pick Controls
    fun speakCurrentCountPickPrompt() {
        val q = _countPickState.value.currentQuestion ?: return
        speakSingle(
            QaidaPracticeGamesContent.countPickPromptUrdu(q.itemNameUrdu),
            QaidaPracticeGamesContent.countPickPromptRoman(q.itemNameUrdu),
            3
        )
    }

    fun selectCountPick(selected: Int) {
        val state = _countPickState.value
        val q = state.currentQuestion ?: return
        if (state.selectedCount != null) return

        val isCorrect = selected == q.count
        if (isCorrect) {
            _practiceStreak.value += 1
            speakShabashSingle(q.correctItem.ttsUrdu, q.correctItem.english)
            viewModelScope.launch { progressStore.addQuizStar(1) }
        } else {
            _practiceStreak.value = 0
            soundEngine.playGentleTryAgain()
        }
        _countPickState.value = state.copy(
            selectedCount = selected,
            score = if (isCorrect) state.score + 1 else state.score
        )
    }

    fun nextCountPick() {
        val state = _countPickState.value
        val nextIdx = state.currentIndex + 1
        if (nextIdx >= state.questions.size) {
            speakShabashSingle("بہت خوب!", "Well done!")
            _countPickState.value = state.copy(isRoundComplete = true)
        } else {
            _countPickState.value = state.copy(currentIndex = nextIdx, selectedCount = null)
            val nextQ = state.questions[nextIdx]
            speakSingle(
                QaidaPracticeGamesContent.countPickPromptUrdu(nextQ.itemNameUrdu),
                QaidaPracticeGamesContent.countPickPromptRoman(nextQ.itemNameUrdu),
                3
            )
        }
    }

    fun restartCountPick() {
        val fresh = QaidaPracticeGamesContent.buildCountAndPickDeck()
        _countPickState.value = CountPickUiState(questions = fresh)
        fresh.firstOrNull()?.let {
            speakSingle(
                QaidaPracticeGamesContent.countPickPromptUrdu(it.itemNameUrdu),
                QaidaPracticeGamesContent.countPickPromptRoman(it.itemNameUrdu),
                3
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        timerJob = null
        appTimerStore.flush()
        soundEngine.shutdown()
        localAiEngine.shutdown()
        speechPlayer.shutdown()
    }
}
