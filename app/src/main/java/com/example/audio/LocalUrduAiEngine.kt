package com.example.audio

import android.content.Context
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicLong

enum class GupShupMode(val labelUrdu: String) {
    REPLY("گپ شپ"),
    ECHO("دہرائیں")
}

data class PhrasePack(
    val id: String,
    val titleUrdu: String,
    val phrases: List<String>
)

data class ChatMessage(
    val id: String,
    val senderUrdu: String,
    val isUser: Boolean,
    val isOfflineFallback: Boolean = false,
    val isSafetyNotice: Boolean = false,
    val isVoiceTranscript: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

data class UrduAiState(
    val isReady: Boolean = false,
    val hasUrduVoice: Boolean = false,
    val isSpeaking: Boolean = false,
    val isSynthesizing: Boolean = false,
    val activeSpeechText: String? = null,
    val isThinking: Boolean = false,
    val hasApiKey: Boolean = false,
    val useGeminiTts: Boolean = false,
    val lastNoticeUrdu: String? = null,
    val mode: GupShupMode = GupShupMode.REPLY,
    val speed: SpeechSpeed = SpeechSpeed.NORMAL,
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome",
            senderUrdu = "السلام علیکم! میں آپ کا اُردو دوست مٹھو ہوں۔ اوپر کوئی جملہ دبائیں، یا نیچے لکھیں اور بولیں — میں بچوں کے لیے محفوظ انداز میں جواب دوں گا اور صاف اُردو میں سناؤں گا!",
            isUser = false
        )
    )
)

/**
 * Hybrid kid-safe Urdu speaking & writing companion (گپ شپ):
 * - When a parent configures their own Gemini API key, replies interactively using strict
 *   kid-safety moderation (local PII/content pre-filter + BLOCK_LOW_AND_ABOVE + Urdu tutor prompt).
 * - Whenever no key is saved, internet is unavailable, or quota is exceeded, falls back smoothly
 *   to instant deterministic Urdu replies and on-device Android [TextToSpeech].
 */
class LocalUrduAiEngine(
    context: Context,
    private val geminiClient: GeminiByoClient = GeminiByoClient(),
    private val speechPlayer: UnifiedSpeechPlayer = UnifiedSpeechPlayer(context, geminiClient)
) {
    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var chatJob: Job? = null
    private val chatGeneration = AtomicLong(0L)

    @Volatile
    private var apiKeyProvider: () -> String? = { null }
    @Volatile
    private var useGeminiTtsProvider: () -> Boolean = { false }

    private val _aiState = MutableStateFlow(UrduAiState())
    val aiState: StateFlow<UrduAiState> = _aiState.asStateFlow()

    private var fallbackReplyCursor = 0
    @Volatile
    private var lastMirroredTtsError: String? = null

    init {
        scope.launch {
            speechPlayer.state.collect { playerState ->
                _aiState.update { current ->
                    val playerError = playerState.lastErrorUrdu
                    val ttsNotice = when {
                        current.useGeminiTts && !playerError.isNullOrBlank() -> {
                            lastMirroredTtsError = playerError
                            playerError
                        }
                        lastMirroredTtsError != null && current.lastNoticeUrdu == lastMirroredTtsError -> {
                            lastMirroredTtsError = null
                            null
                        }
                        else -> current.lastNoticeUrdu
                    }
                    current.copy(
                        isReady = playerState.isReady,
                        hasUrduVoice = playerState.hasUrduVoice,
                        isSpeaking = playerState.isSpeaking,
                        isSynthesizing = playerState.isSynthesizing,
                        activeSpeechText = playerState.activeSpeechText,
                        speed = playerState.speed,
                        lastNoticeUrdu = ttsNotice
                    )
                }
            }
        }
    }

    fun configureByoGemini(
        keyProvider: () -> String?,
        useTtsProvider: () -> Boolean
    ) {
        apiKeyProvider = keyProvider
        useGeminiTtsProvider = useTtsProvider
        speechPlayer.configureByoGemini(keyProvider, useTtsProvider)
        syncKeyState()
    }

    fun syncKeyState() {
        val hasKey = !apiKeyProvider().isNullOrBlank()
        val useTts = hasKey && useGeminiTtsProvider()
        val mirroredToClear = if (!useTts) {
            val prev = lastMirroredTtsError
            lastMirroredTtsError = null
            prev
        } else {
            null
        }
        _aiState.update {
            it.copy(
                hasApiKey = hasKey,
                useGeminiTts = useTts,
                lastNoticeUrdu = when {
                    !hasKey -> null
                    mirroredToClear != null && it.lastNoticeUrdu == mirroredToClear -> null
                    else -> it.lastNoticeUrdu
                }
            )
        }
    }

    fun setMode(mode: GupShupMode) {
        _aiState.update { it.copy(mode = mode) }
    }

    fun setSpeed(speed: SpeechSpeed) {
        speechPlayer.setSpeed(speed)
        _aiState.update { it.copy(speed = speed) }
    }

    fun clearConversation() {
        chatGeneration.incrementAndGet()
        stop()
        chatJob?.cancel()
        _aiState.update {
            it.copy(
                isThinking = false,
                lastNoticeUrdu = null,
                messages = listOf(
                    ChatMessage(
                        id = "welcome_${System.nanoTime()}",
                        senderUrdu = "چلیں دوبارہ شروع کریں! اوپر سے کوئی اُردو جملہ چنیں، یا نیچے لکھیں اور بولیں۔",
                        isUser = false
                    )
                )
            )
        }
    }

    /**
     * Speaks text via the shared [UnifiedSpeechPlayer] (Gemini TTS when enabled & available,
     * falling back to on-device Android TextToSpeech without ever overlapping).
     */
    fun speak(text: String, onFinished: (() -> Unit)? = null) {
        val clean = text.trim()
        if (clean.isBlank()) {
            onFinished?.invoke()
            return
        }
        speechPlayer.speak(
            urduText = clean,
            phoneticFallback = UrduPronunciationHelper.romanFallbackForWord(clean),
            allowGeminiTts = true,
            onFinished = onFinished
        )
    }

    fun sendUserMessage(userPrompt: String) {
        val trimmed = userPrompt.trim()
        if (trimmed.isBlank()) return

        val mode = _aiState.value.mode
        val historySnapshot = _aiState.value.messages
        val userMsgId = "msg_${System.nanoTime()}"
        _aiState.update { current ->
            current.copy(
                lastNoticeUrdu = null,
                messages = current.messages + ChatMessage(
                    id = userMsgId,
                    senderUrdu = trimmed,
                    isUser = true
                )
            )
        }

        val myChatGen = chatGeneration.incrementAndGet()
        chatJob?.cancel()

        // Local safety pre-check applies in both Echo and Reply modes so kids stay protected.
        when (val check = GeminiByoClient.checkLocalInputSafety(trimmed)) {
            is SafetyCheckResult.Blocked -> {
                val safeMsg = ChatMessage(
                    id = "msg_safe_${System.nanoTime()}",
                    senderUrdu = check.gentleReplyUrdu,
                    isUser = false,
                    isSafetyNotice = true
                )
                _aiState.update { current ->
                    current.copy(
                        isThinking = false,
                        messages = current.messages + safeMsg
                    )
                }
                speak(check.gentleReplyUrdu)
                return
            }
            SafetyCheckResult.Safe -> Unit
        }

        chatJob = scope.launch {
            if (!isActive || chatGeneration.get() != myChatGen) return@launch
            if (mode == GupShupMode.ECHO) {
                speak(trimmed)
                val echoNote = "بہت خوب! آپ نے کہا: «$trimmed» — دوبارہ سننے کے لیے آواز کا بٹن دبائیں۔"
                _aiState.update { current ->
                    current.copy(
                        isThinking = false,
                        messages = current.messages + ChatMessage(
                            id = "msg_echo_${System.nanoTime()}",
                            senderUrdu = echoNote,
                            isUser = false,
                            isOfflineFallback = true
                        )
                    )
                }
                return@launch
            }

            val key = apiKeyProvider()?.takeIf { it.isNotBlank() }
            if (key != null) {
                _aiState.update { it.copy(isThinking = true) }
                when (val res = geminiClient.sendKidSafeChat(key, trimmed, historySnapshot)) {
                    is GeminiChatResult.Success -> {
                        if (!isActive || chatGeneration.get() != myChatGen) return@launch
                        _aiState.update { current ->
                            current.copy(
                                isThinking = false,
                                lastNoticeUrdu = null,
                                messages = current.messages + ChatMessage(
                                    id = "msg_ai_${System.nanoTime()}",
                                    senderUrdu = res.replyUrdu,
                                    isUser = false,
                                    isOfflineFallback = false
                                )
                            )
                        }
                        speak(res.replyUrdu)
                    }
                    is GeminiChatResult.SafetyBlocked -> {
                        if (!isActive || chatGeneration.get() != myChatGen) return@launch
                        _aiState.update { current ->
                            current.copy(
                                isThinking = false,
                                messages = current.messages + ChatMessage(
                                    id = "msg_safe_${System.nanoTime()}",
                                    senderUrdu = res.gentleReplyUrdu,
                                    isUser = false,
                                    isSafetyNotice = true
                                )
                            )
                        }
                        speak(res.gentleReplyUrdu)
                    }
                    is GeminiChatResult.Failure -> {
                        if (!isActive || chatGeneration.get() != myChatGen) return@launch
                        val fallback = generateOfflineReply(trimmed, fallbackReplyCursor++)
                        _aiState.update { current ->
                            current.copy(
                                isThinking = false,
                                lastNoticeUrdu = res.messageUrdu,
                                messages = current.messages + ChatMessage(
                                    id = "msg_bot_${System.nanoTime()}",
                                    senderUrdu = fallback,
                                    isUser = false,
                                    isOfflineFallback = true
                                )
                            )
                        }
                        speak(fallback)
                    }
                }
            } else {
                val reply = generateOfflineReply(trimmed, fallbackReplyCursor++)
                _aiState.update { current ->
                    current.copy(
                        isThinking = false,
                        messages = current.messages + ChatMessage(
                            id = "msg_bot_${System.nanoTime()}",
                            senderUrdu = reply,
                            isUser = false,
                            isOfflineFallback = true
                        )
                    )
                }
                speak(reply)
            }
        }
    }

    /**
     * Sends a recorded voice clip directly to Gemini so the child sees their spoken Urdu
     * transcript as the sent message AND gets Mithu's warm spoken reply in one round-trip.
     */
    fun sendUserAudio(
        audioBytes: ByteArray,
        mimeType: String = VoiceNoteRecorder.MIME_TYPE
    ) {
        val key = apiKeyProvider()?.takeIf { it.isNotBlank() }
        if (key == null) {
            _aiState.update {
                it.copy(
                    isThinking = false,
                    lastNoticeUrdu = "ذاتی Gemini چابی محفوظ نہیں۔ ابھی Google مائیک یا نیچے لکھ کر مشق کریں۔"
                )
            }
            return
        }

        val mode = _aiState.value.mode
        val historySnapshot = _aiState.value.messages
        val placeholderId = "msg_voice_${System.nanoTime()}"

        _aiState.update { current ->
            current.copy(
                isThinking = true,
                lastNoticeUrdu = null,
                messages = current.messages + ChatMessage(
                    id = placeholderId,
                    senderUrdu = "🎤 آپ کا پیغام سنا جا رہا ہے…",
                    isUser = true,
                    isVoiceTranscript = true
                )
            )
        }

        val myChatGen = chatGeneration.incrementAndGet()
        chatJob?.cancel()
        chatJob = scope.launch {
            if (!isActive || chatGeneration.get() != myChatGen) return@launch
            when (
                val res = geminiClient.sendKidSafeAudioChat(
                    apiKey = key,
                    audioBytes = audioBytes,
                    mimeType = mimeType,
                    history = historySnapshot,
                    isEchoMode = mode == GupShupMode.ECHO
                )
            ) {
                is GeminiVoiceChatResult.Success -> {
                    if (!isActive || chatGeneration.get() != myChatGen) return@launch
                    val replyMessage = if (mode == GupShupMode.ECHO) {
                        ChatMessage(
                            id = "msg_echo_${System.nanoTime()}",
                            senderUrdu = "بہت خوب! آپ نے کہا: «${res.transcriptUrdu}» — دوبارہ سننے کے لیے آواز کا بٹن دبائیں۔",
                            isUser = false,
                            isOfflineFallback = false
                        )
                    } else {
                        ChatMessage(
                            id = "msg_ai_${System.nanoTime()}",
                            senderUrdu = res.replyUrdu,
                            isUser = false,
                            isOfflineFallback = false
                        )
                    }
                    _aiState.update { current ->
                        val updatedMessages = current.messages.map { msg ->
                            if (msg.id == placeholderId) {
                                msg.copy(senderUrdu = res.transcriptUrdu, isVoiceTranscript = true)
                            } else {
                                msg
                            }
                        } + replyMessage
                        current.copy(
                            isThinking = false,
                            lastNoticeUrdu = null,
                            messages = updatedMessages
                        )
                    }
                    speak(if (mode == GupShupMode.ECHO) res.transcriptUrdu else res.replyUrdu)
                }

                is GeminiVoiceChatResult.SafetyBlocked -> {
                    if (!isActive || chatGeneration.get() != myChatGen) return@launch
                    _aiState.update { current ->
                        val updatedMessages = current.messages.map { msg ->
                            if (msg.id == placeholderId) {
                                msg.copy(senderUrdu = res.transcriptUrdu, isVoiceTranscript = true)
                            } else {
                                msg
                            }
                        } + ChatMessage(
                            id = "msg_safe_${System.nanoTime()}",
                            senderUrdu = res.gentleReplyUrdu,
                            isUser = false,
                            isSafetyNotice = true
                        )
                        current.copy(
                            isThinking = false,
                            lastNoticeUrdu = null,
                            messages = updatedMessages
                        )
                    }
                    speak(res.gentleReplyUrdu)
                }

                is GeminiVoiceChatResult.Failure -> {
                    if (!isActive || chatGeneration.get() != myChatGen) return@launch
                    _aiState.update { current ->
                        current.copy(
                            isThinking = false,
                            lastNoticeUrdu = res.messageUrdu,
                            messages = current.messages.filterNot { it.id == placeholderId }
                        )
                    }
                }
            }
        }
    }

    fun stop() {
        speechPlayer.stop()
    }

    fun shutdown() {
        chatGeneration.incrementAndGet()
        chatJob?.cancel()
        chatJob = null
    }

    companion object {
        val phrasePacks: List<PhrasePack> = listOf(
            PhrasePack(
                id = "greetings",
                titleUrdu = "سلام و حال",
                phrases = listOf(
                    "السلام علیکم! آپ کیسے ہیں؟",
                    "صبح بخیر!",
                    "اللہ حافظ، کل ملیں گے",
                    "آپ کا بہت شکریہ"
                )
            ),
            PhrasePack(
                id = "intro",
                titleUrdu = "میرا تعارف",
                phrases = listOf(
                    "آپ کا نام کیا ہے؟",
                    "میرا نام اُردو دوست ہے",
                    "مجھے اُردو پڑھنا پسند ہے",
                    "میں روز مشق کرتا ہوں"
                )
            ),
            PhrasePack(
                id = "fruits_colors",
                titleUrdu = "پھل اور رنگ",
                phrases = listOf(
                    "مجھے آم پسند ہے",
                    "آسمان کا رنگ نیلا ہے",
                    "گھاس ہری بھری ہے",
                    "سیب میٹھا پھل ہے"
                )
            ),
            PhrasePack(
                id = "numbers_story",
                titleUrdu = "گنتی اور کہانی",
                phrases = listOf(
                    "ایک سے دس تک گنتی سناؤ",
                    "مجھے ایک چھوٹی کہانی سناؤ",
                    "چاند اور ستارے پیارے ہیں",
                    "شاباش! ایک بار پھر پڑھیں"
                )
            ),
            PhrasePack(
                id = "adab",
                titleUrdu = "اچھے آداب",
                phrases = listOf(
                    "براہِ کرم میری مدد کریں",
                    "معاف کیجیے",
                    "ماشاء اللہ، بہت اچھا!",
                    "ہمیشہ سچ بولیں"
                )
            )
        )

        fun generateOfflineReply(prompt: String, fallbackIndex: Int = 0): String {
            val p = prompt.trim().lowercase()
            return when {
                "سلام" in p || "ہیلو" in p || "السلام" in p ->
                    "وعلیکم السلام! خوش آمدید۔ آج آپ کون سا اُردو جملہ بول کر مشق کرنا چاہتے ہیں؟"
                "صبح" in p ->
                    "صبح بخیر! نیا دن مبارک ہو۔ چلیں پیارے اُردو الفاظ دہرائیں!"
                "اللہ حافظ" in p || "خدا حافظ" in p || "بائے" in p ->
                    "اللہ حافظ! اپنا خیال رکھیں اور کل پھر اُردو پڑھنے آئیے گا۔"
                "کیسی" in p || "کیسے" in p || "حال" in p || "طبیعت" in p ->
                    "میں بالکل ٹھیک ہوں، الحمد للہ! آپ سنائیں، آج آپ کا دن کیسا گزرا؟"
                "نام" in p || "تعارف" in p || "کون" in p ->
                    "میرا نام اُردو دوست مٹھو ہے اور میں بچوں کے ساتھ اُردو پڑھنے کی مشق کرتا ہوں!"
                "گنتی" in p || "نمبر" in p || "ایک" in p || "دس" in p ->
                    "آئیے مل کر گنیں: ایک، دو، تین، چار، پانچ، چھ، سات، آٹھ، نو، دس! اب خزانے میں ۱۱ تا ۲۰ بھی دیکھیں۔"
                "کہانی" in p || "قصہ" in p || "کوا" in p ->
                    "ایک چھوٹی سی کہانی: ایک پیاسا کوا تھا۔ اُس نے گھڑے میں کنکر ڈالے، پانی اوپر آ گیا اور اُس نے پانی پی لیا! سبق: کوشش سے کامیابی ملتی ہے۔"
                "آم" in p || "سیب" in p || "پھل" in p || "کیلا" in p ->
                    "واہ! آم پھلوں کا بادشاہ ہے اور سیب ہمیں صحت مند رکھتا ہے۔ آپ کا پسندیدہ پھل کون سا ہے؟"
                "رنگ" in p || "نیلا" in p || "لال" in p || "ہرا" in p || "سبز" in p || "پیلا" in p ->
                    "آسمان نیلا ہے، گھاس سبز ہے، سورج پیلا ہے اور گلاب لال ہے۔ کتنے خوبصورت رنگ ہیں!"
                "چاند" in p || "ستارے" in p || "آسمان" in p ->
                    "رات کو آسمان پر پیارا چاند اور چمکتے ستارے نظر آتے ہیں! بالکل آپ کی محنت کے ستاروں کی طرح۔"
                "معاف" in p || "غلطی" in p ->
                    "کوئی بات نہیں! معاف کیجیے کہنا بہت اچھی عادت ہے۔ شاباش!"
                "براہ" in p || "مدد" in p ->
                    "جی ضرور! کوئی بھی لفظ لکھیں یا بولیں، میں اسے صاف اُردو میں پڑھ کر سنا دوں گا۔"
                "شکریہ" in p || "تھینک" in p || "جزاک" in p ->
                    "خوش آمدید! آپ بہت تمیزدار بچے ہیں۔ شاباش!"
                "ماشاء" in p || "شاباش" in p || "اچھا" in p ->
                    "شاباش! اچھے بچے ہمیشہ پیارے الفاظ بولتے ہیں۔"
                "سچ" in p || "آداب" in p ->
                    "ہمیشہ سچ بولنا اور بڑوں کا احترام کرنا سب سے اچھا ادب ہے۔"
                "کھیل" in p || "مشق" in p ->
                    "بہت خوب! اوپر «کھیل اور مشق» ٹیب میں آواز، جوڑے، گنتی اور جملے بنانے کے کھیل موجود ہیں۔"
                "اُردو" in p || "اردو" in p || "پڑھنا" in p || "لکھنا" in p ->
                    "مجھے بھی اُردو زبان بہت پسند ہے! لکھنے اور بولنے کی روزانہ مشق سے تلفظ نکھرتا ہے۔"
                else -> {
                    val replies = listOf(
                        "بہت خوب! آپ نے لکھا: «$prompt»۔ اسے دوبارہ سن کر اپنے ساتھ دہرائیں!",
                        "شاباش! اُردو میں بولنے کی اچھی کوشش ہے۔ کوئی پھل، رنگ یا سلام والا جملہ بھی آزمائیں!",
                        "واہ! کتنا پیارا جملہ ہے۔ اگر آپ صرف اپنا جملہ سننا چاہیں تو «دہرائیں» موڈ دبائیں۔",
                        "زبردست! روزانہ تھوڑی سی اُردو پڑھنے اور سننے سے زبان بہت اچھی ہو جاتی ہے۔"
                    )
                    replies[Math.floorMod(fallbackIndex, replies.size)]
                }
            }
        }
    }
}
