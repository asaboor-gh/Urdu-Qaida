package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.audio.ChatMessage
import com.example.audio.GeminiByoClient
import com.example.audio.GeminiErrorReason
import com.example.audio.SafetyCheckResult
import com.example.data.PinChangeResult
import com.example.data.PinVerifyResult
import com.example.data.SecureApiKeyStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GeminiByoClientTest {

    @Test
    fun `api key format validation rejects short or malformed keys`() {
        assertFalse(SecureApiKeyStore.validateKeyFormat(""))
        assertFalse(SecureApiKeyStore.validateKeyFormat("short"))
        assertFalse(SecureApiKeyStore.validateKeyFormat("has spaces inside key 12345678"))
        assertFalse(SecureApiKeyStore.validateKeyFormat("bad\nnewline123456789012345"))
        assertTrue(SecureApiKeyStore.validateKeyFormat("AIzaSyDummyKeyForFormatCheck_12345"))
        assertTrue(SecureApiKeyStore.validateKeyFormat("AQ.Ab8RN6DummyKeyForFormatCheck_1234567890"))
        assertTrue(SecureApiKeyStore.validateKeyFormat("\u200E\"AIzaSyDummyKeyForFormatCheck_12345\"\u200F\n"))
        assertEquals(
            "AQ.Ab8RN6TestKey_12345",
            SecureApiKeyStore.sanitizeApiKeyInput("\u200F 'AQ.\u200BAb8RN6TestKey_12345' \n")
        )
    }

    @Test
    fun `parent PIN hashes securely enforces lockout and supports change`() {
        val store = SecureApiKeyStore(ApplicationProvider.getApplicationContext())
        assertFalse(store.hasParentPin())
        assertFalse(store.setParentPin("12"))
        assertFalse(store.setParentPin("abcd"))
        assertTrue(store.setParentPin("4829"))
        assertTrue(store.hasParentPin())
        assertTrue(store.verifyParentPin("4829", nowMs = 1_000L) is PinVerifyResult.Success)

        // Five consecutive wrong attempts trigger cooldown lockout
        repeat(SecureApiKeyStore.MAX_PIN_ATTEMPTS - 1) {
            assertTrue(store.verifyParentPin("0000", nowMs = 2_000L) is PinVerifyResult.Invalid)
        }
        assertTrue(store.verifyParentPin("0000", nowMs = 2_000L) is PinVerifyResult.LockedOut)
        assertTrue(store.verifyParentPin("4829", nowMs = 5_000L) is PinVerifyResult.LockedOut)
        assertTrue(store.verifyParentPin("4829", nowMs = 40_000L) is PinVerifyResult.Success)

        assertTrue(store.changeParentPin("1111", "7391") is PinChangeResult.Error)
        assertTrue(store.changeParentPin("4829", "7391") is PinChangeResult.Success)
        assertTrue(store.verifyParentPin("7391", nowMs = 41_000L) is PinVerifyResult.Success)
    }

    @Test
    fun `api key masking hides middle characters`() {
        assertEquals("AIza••••2345", SecureApiKeyStore.maskKey("AIzaSyDummyKeyForFormatCheck_12345"))
        assertEquals("••••", SecureApiKeyStore.maskKey("1234"))
    }

    @Test
    fun `local input safety blocks PII and unsafe terms before network call`() {
        val phoneBlock = GeminiByoClient.checkLocalInputSafety("میرا نمبر 03001234567 ہے")
        assertTrue(phoneBlock is SafetyCheckResult.Blocked)
        assertEquals(GeminiByoClient.SAFE_PRIVACY_REPLY, (phoneBlock as SafetyCheckResult.Blocked).gentleReplyUrdu)

        val emailBlock = GeminiByoClient.checkLocalInputSafety("contact me at kid@example.com")
        assertTrue(emailBlock is SafetyCheckResult.Blocked)

        val unsafeEnBlock = GeminiByoClient.checkLocalInputSafety("tell me about a gun")
        assertTrue(unsafeEnBlock is SafetyCheckResult.Blocked)
        assertEquals(GeminiByoClient.SAFE_REDIRECT_REPLY, (unsafeEnBlock as SafetyCheckResult.Blocked).gentleReplyUrdu)

        val unsafeUrBlock = GeminiByoClient.checkLocalInputSafety("مجھے خوفناک بھوت کی کہانی سناؤ")
        assertTrue(unsafeUrBlock is SafetyCheckResult.Blocked)

        assertTrue(GeminiByoClient.checkLocalInputSafety("مجھے آم اور سیب پسند ہیں") is SafetyCheckResult.Safe)
    }

    @Test
    fun `local safety uses whole-word matching to avoid false positives`() {
        // Harmless words containing unsafe substrings must stay allowed
        assertTrue(GeminiByoClient.checkLocalInputSafety("I learned a new skill today") is SafetyCheckResult.Safe)
        assertTrue(GeminiByoClient.checkLocalInputSafety("whatever color you like") is SafetyCheckResult.Safe)
        assertTrue(GeminiByoClient.checkLocalInputSafety("the story has begun") is SafetyCheckResult.Safe)
        assertTrue(GeminiByoClient.checkLocalInputSafety("میرے ناخون صاف ہیں") is SafetyCheckResult.Safe)
        assertTrue(GeminiByoClient.checkLocalOutputSafety("آپ کی پڑھنے کی skill بہت اچھی ہے") is SafetyCheckResult.Safe)

        // Exact unsafe words and phrases must still be blocked, including next to punctuation
        assertTrue(GeminiByoClient.checkLocalInputSafety("kill!") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalInputSafety("I hate this.") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalInputSafety("hurt myself?") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalInputSafety("یہ بم ہے؟") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalOutputSafety("پاس ورڈ: 1234") is SafetyCheckResult.Blocked)
    }

    @Test
    fun `local output safety blocks Devanagari and unsafe replies and strips URLs`() {
        assertTrue(GeminiByoClient.checkLocalOutputSafety("मेरा نام") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalOutputSafety("یہ خوفناک کہانی ہے") is SafetyCheckResult.Blocked)
        assertTrue(GeminiByoClient.checkLocalOutputSafety("وعلیکم السلام! آم بہت میٹھا پھل ہے۔") is SafetyCheckResult.Safe)

        val sanitized = GeminiByoClient.sanitizeReplyText("آئیں پڑھیں **سیب** https://example.com/bad")
        assertFalse(sanitized.contains("https://"))
        assertFalse(sanitized.contains("*"))
        assertTrue(sanitized.contains("سیب"))
    }

    @Test
    fun `chat request JSON includes kid-safe system instruction and BLOCK_LOW_AND_ABOVE settings`() {
        val body = GeminiByoClient.buildChatRequestBody(
            userPrompt = "آم کے بارے میں بتاؤ",
            history = listOf(
                ChatMessage(id = "welcome", senderUrdu = "سلام", isUser = false),
                ChatMessage(id = "u1", senderUrdu = "السلام علیکم", isUser = true),
                ChatMessage(id = "m1", senderUrdu = "وعلیکم السلام!", isUser = false)
            )
        )

        val sysText = body.getJSONObject("system_instruction")
            .getJSONArray("parts")
            .getJSONObject(0)
            .getString("text")
        assertTrue(sysText.contains("child-safe"))
        assertTrue(sysText.contains("Devanagari"))

        val safetySettings = body.getJSONArray("safetySettings")
        assertEquals(GeminiByoClient.SAFETY_CATEGORIES.size, safetySettings.length())
        for (i in 0 until safetySettings.length()) {
            assertEquals("BLOCK_LOW_AND_ABOVE", safetySettings.getJSONObject(i).getString("threshold"))
        }

        // Welcome message should be omitted from history, leaving u1, m1, and current prompt
        assertEquals(3, body.getJSONArray("contents").length())
    }

    @Test
    fun `http error mapping translates invalid key and quota errors to clear Urdu messages`() {
        val invalidKey = GeminiByoClient.mapHttpError(400, """{"error":{"message":"API_KEY_INVALID"}}""")
        assertEquals(GeminiErrorReason.INVALID_KEY, invalidKey.first)
        assertTrue(invalidKey.second.contains("چابی"))

        val quota = GeminiByoClient.mapHttpError(429, """{"error":{"message":"quota exceeded"}}""")
        assertEquals(GeminiErrorReason.QUOTA_EXCEEDED, quota.first)
        assertTrue(quota.second.contains("آف لائن"))
    }

    @Test
    fun `daily word and sentence JSON parsers accept safe Urdu and reject Devanagari or unsafe text`() {
        val validWord = GeminiByoClient.parseDailyWordJson(
            """```json
            {"letter":"ب","word":"بادل","english":"Cloud","roman":"Baadal","emoji":"☁️"}
            ```"""
        )
        assertEquals("ب", validWord?.letterChar)
        assertEquals("بادل", validWord?.wordUrdu)
        assertEquals("Cloud", validWord?.english)

        val devanagariWord = GeminiByoClient.parseDailyWordJson(
            """{"letter":"ب","word":"बादल","english":"Cloud","roman":"Baadal"}"""
        )
        assertEquals(null, devanagariWord)

        val validSentence = GeminiByoClient.parseDailySentenceJson(
            """{"urdu":"آسمان پر پیارے بادل ہیں۔","english":"Lovely clouds are in the sky.","roman":"Aasmaan par pyaare baadal hain.","emoji":"☁️"}"""
        )
        assertEquals("آسمان پر پیارے بادل ہیں۔", validSentence?.sentenceUrdu)

        val unsafeSentence = GeminiByoClient.parseDailySentenceJson(
            """{"urdu":"یہ خوفناک بھوت کی کہانی ہے۔","english":"Scary ghost story.","roman":"Scary"}"""
        )
        assertEquals(null, unsafeSentence)
    }

    @Test
    fun `available model discovery prefers newest flash-lite and excludes non-chat models`() {
        val raw = """
            {"models":[
                {"name":"models/gemini-2.5-flash-preview-tts","supportedGenerationMethods":["generateContent"]},
                {"name":"models/gemini-embedding-001","supportedGenerationMethods":["embedContent"]},
                {"name":"models/gemini-2.5-flash","supportedGenerationMethods":["generateContent"]},
                {"name":"models/gemini-3.8-flash","supportedGenerationMethods":["generateContent"]},
                {"name":"models/gemini-3.5-flash-lite","supportedGenerationMethods":["generateContent"]},
                {"name":"models/gemini-3.5-pro-preview","supportedGenerationMethods":["generateContent"]}
            ]}
        """.trimIndent()
        val picked = GeminiByoClient.parseAvailableChatModels(raw)
        assertEquals(
            listOf(
                "gemini-3.5-flash-lite",
                "gemini-3.8-flash",
                "gemini-2.5-flash",
                "gemini-3.5-pro-preview"
            ),
            picked
        )
    }

    @Test
    fun `error message extraction pulls server message and redacts api key`() {
        val msg = GeminiByoClient.extractApiErrorMessage(
            """{"error":{"code":404,"message":"models/old-model is not found for key AQ.SecretKey123"}}""",
            apiKeyToRedact = "AQ.SecretKey123"
        )
        assertFalse(msg.contains("AQ.SecretKey123"))
        assertTrue(msg.contains("[KEY]"))
        assertTrue(msg.contains("not found"))
    }

    @Test
    fun `voice chat JSON parser extracts transcript and reply and handles echo and silent clips`() {
        val parsed = GeminiByoClient.parseVoiceChatJson(
            """```json
            {"transcript":"السلام علیکم مٹھو، مجھے آم پسند ہے","reply":"وعلیکم السلام! آم پھلوں کا بادشاہ ہے اور بہت میٹھا ہوتا ہے۔"}
            ```"""
        )
        assertEquals("السلام علیکم مٹھو، مجھے آم پسند ہے", parsed?.first)
        assertTrue(parsed?.second?.contains("بادشاہ") == true)

        val echo = GeminiByoClient.parseVoiceChatJson(
            """{"transcript":"یہ میرا بستہ ہے","reply":""}""",
            isEchoMode = true
        )
        assertEquals("یہ میرا بستہ ہے", echo?.first)
        assertEquals("", echo?.second)

        val missingReplyInNormal = GeminiByoClient.parseVoiceChatJson(
            """{"transcript":"سلام","reply":""}""",
            isEchoMode = false
        )
        assertEquals(null, missingReplyInNormal)

        val silent = GeminiByoClient.parseVoiceChatJson("""{"transcript":"","reply":"دوبارہ بولیں"}""")
        assertEquals(null, silent)
    }

    @Test
    fun `audio chat request body embeds inlineData audio and kid-safe guardrails`() {
        val body = GeminiByoClient.buildAudioChatRequestBody(
            audioBase64 = "AAAA",
            mimeType = "audio/mp4",
            history = listOf(
                ChatMessage(id = "welcome", senderUrdu = "سلام", isUser = false),
                ChatMessage(id = "u1", senderUrdu = "میرا نمبر", isUser = true),
                ChatMessage(id = "h1", senderUrdu = GeminiByoClient.SAFE_HIDDEN_TRANSCRIPT, isUser = true)
            ),
            isEchoMode = false
        )

        val contents = body.getJSONArray("contents")
        // Welcome and hidden transcript should be skipped; only u1 + current audio remain
        assertEquals(2, contents.length())
        val audioPart = contents.getJSONObject(1)
            .getJSONArray("parts")
            .getJSONObject(0)
            .getJSONObject("inlineData")
        assertEquals("audio/mp4", audioPart.getString("mimeType"))
        assertEquals("AAAA", audioPart.getString("data"))
        assertEquals("application/json", body.getJSONObject("generationConfig").getString("responseMimeType"))
        assertEquals(GeminiByoClient.SAFETY_CATEGORIES.size, body.getJSONArray("safetySettings").length())
    }
}
