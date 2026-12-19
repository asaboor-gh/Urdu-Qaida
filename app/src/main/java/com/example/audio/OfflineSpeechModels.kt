package com.example.audio

enum class SpeechEngineStatus {
    GEMINI_BYO_ACTIVE,
    DEVICE_URDU_LOCAL,
    DEVICE_PHONETIC_FALLBACK,
    INITIALIZING
}

enum class SpeechSpeed(
    val rate: Float,
    val labelUrdu: String
) {
    SLOW(0.70f, "آہستہ"),
    NORMAL(0.86f, "عام"),
    FAST(1.06f, "تیز")
}

data class SpeechStatusInfo(
    val status: SpeechEngineStatus = SpeechEngineStatus.INITIALIZING,
    val detailUrdu: String = "مقامی اُردو آواز تیار ہو رہی ہے…",
    val hasUrduVoice: Boolean = false,
    val speed: SpeechSpeed = SpeechSpeed.NORMAL,
    val hasApiKey: Boolean = false,
    val useGeminiTts: Boolean = false,
    val isSynthesizing: Boolean = false,
    val isSpeaking: Boolean = false,
    val activeSpeechText: String? = null,
    val bundledClipCount: Int = 0,
    val lastErrorUrdu: String? = null
) {
    fun matchesText(text: String): Boolean {
        val active = activeSpeechText?.trim().orEmpty()
        val candidate = text.trim()
        if (active.isEmpty() || candidate.isEmpty()) return false
        return active == candidate || active.startsWith(candidate) || candidate.startsWith(active)
    }

    fun isLoadingText(text: String): Boolean = isSynthesizing && matchesText(text)
    fun isSpeakingText(text: String): Boolean = isSpeaking && !isSynthesizing && matchesText(text)
}

