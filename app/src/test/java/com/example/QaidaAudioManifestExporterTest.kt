package com.example

import com.example.audio.GeminiTtsCache
import com.example.audio.LocalUrduAiEngine
import com.example.audio.UrduPronunciationHelper
import com.example.data.HarkatType
import com.example.data.LongVowelType
import com.example.data.QaidaPracticeGamesContent
import com.example.data.QaidaRepository
import com.example.data.QaidaSyllabusContent
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Exports every static spoken Urdu phrase in the app into `scripts/qaida_audio_manifest.json`
 * using the exact same [GeminiTtsCache.normalizeKey] and [GeminiTtsCache.hashForNormalizedKey]
 * functions used at runtime so bundled audio files match with zero hash drift.
 */
class QaidaAudioManifestExporterTest {

    private data class Entry(
        val category: String,
        val raw: String,
        val vocalized: String,
        val hash: String,
        val styleVersion: Int,
        val speechStyle: String
    )

    @Test
    fun exportBundledAudioManifest() {
        val byHash = LinkedHashMap<String, Entry>()

        fun add(category: String, raw: String) {
            val clean = raw.trim()
            if (clean.isBlank()) return
            val vocalized = GeminiTtsCache.normalizeKey(clean)
            if (vocalized.isBlank()) return
            val hash = GeminiTtsCache.hashForNormalizedKey(vocalized)
            val styleVersion = UrduPronunciationHelper.speechStyleVersion(vocalized)
            val speechStyle = UrduPronunciationHelper.buildSpeechStyleMetadata(vocalized)
            byHash.putIfAbsent(hash, Entry(category, clean, vocalized, hash, styleVersion, speechStyle))
        }

        // 1. Praise & common phrases
        add("praise", "شاباش!")
        add("praise", "بہت خوب!")
        add("praise", "بالکل درست جواب!")

        // 2. Letters, phonics, words, joining examples & sample sentences
        for (letter in QaidaRepository.letters) {
            if (letter.words.isEmpty()) {
                add("letters", letter.ttsNameUrdu)
            } else {
                for (word in letter.words) {
                    add("letters", "${letter.ttsNameUrdu}، ${word.ttsUrdu}")
                }
            }
            add("letters", letter.ttsNameUrdu)
            add("phonics", letter.ttsPhonicUrdu)
            for (word in letter.words) {
                add("words", word.ttsUrdu)
            }
            if (letter.initialExampleUrdu.isNotBlank()) add("joining", "${letter.ttsPhonicUrdu}، ${letter.initialExampleUrdu}")
            if (letter.medialExampleUrdu.isNotBlank()) add("joining", "${letter.ttsPhonicUrdu}، ${letter.medialExampleUrdu}")
            if (letter.finalExampleUrdu.isNotBlank()) add("joining", "${letter.ttsPhonicUrdu}، ${letter.finalExampleUrdu}")
            if (letter.sampleSentenceUrdu.isNotBlank()) add("letter_sentences", letter.sampleSentenceUrdu)
        }

        // 3. Bhaari letters
        for (bhaari in QaidaRepository.bhaariLetters) {
            add("bhaari", "${bhaari.ttsSyllableUrdu}، ${bhaari.exampleTtsUrdu}")
            add("bhaari", bhaari.exampleTtsUrdu)
        }

        // 4. Harkaat combinations
        for (base in QaidaRepository.harkatBaseLetters) {
            for (type in HarkatType.entries) {
                val combined = "${base.char}${type.diacritic}"
                val ex = when (type) {
                    HarkatType.ZABAR -> base.zabarWordUrdu
                    HarkatType.ZER -> base.zerWordUrdu
                    HarkatType.PESH -> base.peshWordUrdu
                }
                add("harkaat", "${base.nameUrdu} ${type.titleUrdu} $combined، $ex")
                add("harkaat", ex)
            }
        }

        // 5. Long vowels
        for (base in QaidaRepository.longVowelBaseLetters) {
            for (type in LongVowelType.entries) {
                val syllable = "${base.char}${type.vowelChar}"
                val wordTts = when (type) {
                    LongVowelType.ALIF -> base.alifWordTts
                    LongVowelType.WAW -> base.wawWordTts
                    LongVowelType.CHOTI_YAY -> base.chotiYayWordTts
                    LongVowelType.BARI_YAY -> base.bariYayWordTts
                }
                val vowelNameUrdu = when (type) {
                    LongVowelType.ALIF -> "الف"
                    LongVowelType.WAW -> "واؤ"
                    LongVowelType.CHOTI_YAY -> "چھوٹی یے"
                    LongVowelType.BARI_YAY -> "بڑی ے"
                }
                add("long_vowels", "${base.nameUrdu} $vowelNameUrdu $syllable، $wordTts")
                add("long_vowels", wordTts)
            }
        }

        // 6. Jorh-Torh puzzles
        for (puzzle in QaidaRepository.jorhTorhPuzzles) {
            add("jorh_torh", puzzle.ttsUrdu)
        }

        // 7. Sentences (full sentence + every individual tappable word chip)
        for (sentence in QaidaRepository.sentences) {
            add("sentences", sentence.ttsUrdu)
            for (word in sentence.wordsUrdu) {
                val cleanWord = word.trim().trimEnd('۔', '،', '؟', '!', '.', ',')
                if (cleanWord.isNotBlank()) {
                    val spokenWord = if (sentence.id == "s_ammi" && cleanWord == "کیا") "کِیا" else cleanWord
                    add("sentence_words", spokenWord)
                }
            }
        }

        // 8. Stories (title, each line, moral)
        for (story in QaidaRepository.stories) {
            add("stories", story.titleUrdu)
            for (line in story.lines) {
                add("stories", line.ttsUrdu)
            }
            add("stories", "کہانی کا سبق: ${story.moralTtsUrdu}")
            add("stories", story.moralTtsUrdu)
        }

        // 9. Basics Library: Numbers (1-20), Colors, Days, Shapes, Word Pairs, Rhyme Families, Vocab, Adab
        for (n in QaidaRepository.urduNumbers + QaidaSyllabusContent.extendedUrduNumbers) {
            add("numbers", n.ttsUrdu)
        }
        for (c in QaidaRepository.urduColors) {
            add("colors", "${c.ttsUrdu}، ${c.exampleTtsUrdu}")
            add("colors", c.ttsUrdu)
        }
        for (d in QaidaRepository.urduDays) {
            add("days", d.ttsUrdu)
        }
        for (s in QaidaRepository.urduShapes) {
            add("shapes", "${s.ttsUrdu}۔ ${s.ttsHintUrdu}")
            add("shapes", s.ttsUrdu)
        }
        for (p in QaidaSyllabusContent.wordPairs) {
            add("word_pairs", "${p.firstTtsUrdu}، ${p.secondTtsUrdu}")
            add("word_pairs", p.firstTtsUrdu)
            add("word_pairs", p.secondTtsUrdu)
        }
        for (rf in QaidaSyllabusContent.rhymeFamilies) {
            add("rhymes", rf.ttsWordsUrdu.joinToString("، "))
            for (w in rf.ttsWordsUrdu) add("rhymes", w)
        }
        for (v in QaidaSyllabusContent.vocabItems) {
            add("vocab", v.ttsUrdu)
        }
        for (a in QaidaRepository.adabItems) {
            add("adab", a.ttsUrdu)
        }

        // 10. Practice game static prompts (memory, sentence builder, sort, count & pick, cloze)
        for (q in QaidaPracticeGamesContent.buildSentenceBuildDeck()) {
            add("games", q.ttsUrdu)
        }
        for (item in QaidaPracticeGamesContent.buildCategorySortDeck()) {
            add("games", item.ttsUrdu)
        }
        for ((_, itemNameUrdu) in QaidaPracticeGamesContent.countPickObjects) {
            add("games", QaidaPracticeGamesContent.countPickPromptUrdu(itemNameUrdu))
        }
        for (q in QaidaSyllabusContent.generateClozeQuestions()) {
            add("games", q.wordUrdu)
        }

        // 11. Gup Shup quick phrase pack buttons
        for (pack in LocalUrduAiEngine.phrasePacks) {
            for (phrase in pack.phrases) {
                add("chat_phrases", phrase)
            }
        }

        assertTrue("Manifest should include core curriculum phrases", byHash.size > 150)

        fun jsonEscape(s: String): String = buildString(s.length + 4) {
            for (ch in s) {
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> append(ch)
                }
            }
        }

        val repoRoot = File("..").canonicalFile
        val scriptsDir = if (File("scripts").exists()) File("scripts") else File(repoRoot, "scripts")
        scriptsDir.mkdirs()
        val manifestFile = File(scriptsDir, "qaida_audio_manifest.json")

        val json = buildString {
            append("{\n")
            append("  \"version\": 2,\n")
            append("  \"cacheKeyPrefix\": \"aoede_v1_\",\n")
            append("  \"voice\": \"Aoede\",\n")
            append("  \"languageCode\": \"${UrduPronunciationHelper.URDU_LANGUAGE_CODE}\",\n")
            append("  \"model\": \"gemini-3.8-flash-tts\",\n")
            append("  \"count\": ${byHash.size},\n")
            append("  \"entries\": [\n")
            val entries = byHash.values.toList()
            entries.forEachIndexed { idx, e ->
                append(
                    "    {\"hash\":\"${e.hash}\",\"category\":\"${jsonEscape(e.category)}\"," +
                        "\"text\":\"${jsonEscape(e.raw)}\",\"vocalized\":\"${jsonEscape(e.vocalized)}\"," +
                        "\"styleVersion\":${e.styleVersion},\"speechStyle\":\"${jsonEscape(e.speechStyle)}\"}"
                )
                if (idx < entries.lastIndex) append(',')
                append('\n')
            }
            append("  ]\n")
            append("}\n")
        }
        manifestFile.writeText(json, Charsets.UTF_8)
        assertTrue("Manifest file must exist", manifestFile.exists() && manifestFile.length() > 1000)
    }
}
