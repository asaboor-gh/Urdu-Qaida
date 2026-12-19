package com.example

import com.example.audio.LocalUrduAiEngine
import com.example.audio.SpeechSpeed
import com.example.data.QaidaRepository
import com.example.data.QaidaSyllabusContent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineUrduEngineTest {

    @Test
    fun `offline replies and phrase packs contain zero Devanagari characters`() {
        val prompts = listOf(
            "سلام",
            "آپ کا نام کیا ہے؟",
            "تعارف",
            "گنتی سناؤ",
            "کہانی سناؤ",
            "مجھے آم پسند ہے",
            "آسمان کا رنگ نیلا ہے",
            "معاف کیجیے",
            "شکریہ",
            "کھیل کھیلیں",
            "ایک نیا جملہ"
        )

        val devanagariRange = '\u0900'..'\u097F'

        prompts.forEachIndexed { idx, prompt ->
            val reply = LocalUrduAiEngine.generateOfflineReply(prompt, idx)
            assertTrue("Reply should not be blank for '$prompt'", reply.isNotBlank())
            assertFalse(
                "Reply for '$prompt' must not contain Devanagari characters: $reply",
                reply.any { it in devanagariRange }
            )
        }

        LocalUrduAiEngine.phrasePacks.forEach { pack ->
            assertTrue(pack.phrases.isNotEmpty())
            pack.phrases.forEach { phrase ->
                assertFalse(
                    "Phrase must not contain Devanagari characters: $phrase",
                    phrase.any { it in devanagariRange }
                )
            }
        }
    }

    @Test
    fun `unified counting covers 1 through 20 without gaps or duplicates`() {
        val allNumbers = QaidaRepository.urduNumbers + QaidaSyllabusContent.extendedUrduNumbers
        val counts = allNumbers.map { it.count }
        assertEquals((1..20).toList(), counts)
    }

    @Test
    fun `speech speed presets are ordered slow to fast`() {
        assertTrue(SpeechSpeed.SLOW.rate < SpeechSpeed.NORMAL.rate)
        assertTrue(SpeechSpeed.NORMAL.rate < SpeechSpeed.FAST.rate)
    }
}
