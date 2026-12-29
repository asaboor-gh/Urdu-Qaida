package com.example

import com.example.audio.GeminiTtsCache
import com.example.audio.LocalUrduAiEngine
import com.example.audio.UrduPronunciationHelper
import com.example.data.HarkatType
import com.example.data.LetterFamily
import com.example.data.LongVowelType
import com.example.data.QaidaPracticeGamesContent
import com.example.data.QaidaRepository
import com.example.data.QaidaSyllabusContent
import com.example.data.VocabCategory
import com.example.data.WordPairType
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Single-source-of-truth exporter for the companion Offline PWA.
 *
 * Reads all structured curriculum content directly from Kotlin repositories, computes exact
 * deterministic audio hashes via [GeminiTtsCache] (matching `app/src/main/assets/qaida_audio/`)
 * and Aerab display text via [UrduPronunciationHelper.displayWithAerab], and writes
 * `pwa/data/app_data.json`.
 */
class PwaDataExporterTest {

    private fun hexColor(colorHex: Long): String {
        val rgb = colorHex and 0xFFFFFFL
        return String.format("#%06X", rgb)
    }

    private fun hash(raw: String): String {
        val clean = raw.trim()
        if (clean.isBlank()) return ""
        return GeminiTtsCache.hashForUrduText(clean)
    }

    private fun aerab(raw: String): String = UrduPronunciationHelper.displayWithAerab(raw, showAerab = true)

    private fun iconKey(drawableRes: Int?): String? = when (drawableRes) {
        R.drawable.ic_pomegranate -> "pomegranate"
        else -> null
    }

    private fun q(value: String?): String {
        if (value == null) return "null"
        return buildString(value.length + 2) {
            append('"')
            for (ch in value) {
                when (ch) {
                    '\\' -> append("\\\\")
                    '"' -> append("\\\"")
                    '\n' -> append("\\n")
                    '\r' -> append("\\r")
                    '\t' -> append("\\t")
                    else -> {
                        if (ch.code < 0x20) {
                            append(String.format("\\u%04x", ch.code))
                        } else {
                            append(ch)
                        }
                    }
                }
            }
            append('"')
        }
    }

    private fun jsonArray(items: List<String>, indent: String = "  "): String {
        if (items.isEmpty()) return "[]"
        return items.joinToString(
            separator = ",\n",
            prefix = "[\n",
            postfix = "\n$indent]"
        ) { "$indent  $it" }
    }

    private fun jsonObj(fields: List<Pair<String, String>>): String {
        return fields.joinToString(separator = ",", prefix = "{", postfix = "}") { (k, v) ->
            "${q(k)}:$v"
        }
    }

    @Test
    fun exportPwaAppData() {
        val letterFamiliesJson = LetterFamily.entries.map { fam ->
            jsonObj(
                listOf(
                    "id" to q(fam.name),
                    "titleUrdu" to q(fam.titleUrdu),
                    "color" to q(hexColor(fam.colorHex))
                )
            )
        }

        val lettersJson = QaidaRepository.letters.map { letter ->
            val defaultAudioRaw = letter.words.firstOrNull()?.let { "${letter.ttsNameUrdu}، ${it.ttsUrdu}" }
                ?: letter.ttsNameUrdu
            val wordsJson = letter.words.map { w ->
                jsonObj(
                    listOf(
                        "urdu" to q(w.urdu),
                        "aerab" to q(aerab(w.urdu)),
                        "roman" to q(w.romanForTts),
                        "english" to q(w.english),
                        "emoji" to q(w.emoji),
                        "iconKey" to q(iconKey(w.drawableRes)),
                        "audioHash" to q(hash(w.ttsUrdu)),
                        "pairAudioHash" to q(hash("${letter.ttsNameUrdu}، ${w.ttsUrdu}"))
                    )
                )
            }
            val initialHash = if (letter.initialExampleUrdu.isNotBlank()) {
                hash("${letter.ttsPhonicUrdu}، ${letter.initialExampleUrdu}")
            } else hash(letter.ttsNameUrdu)
            val medialHash = if (letter.medialExampleUrdu.isNotBlank()) {
                hash("${letter.ttsPhonicUrdu}، ${letter.medialExampleUrdu}")
            } else hash(letter.ttsNameUrdu)
            val finalHash = if (letter.finalExampleUrdu.isNotBlank()) {
                hash("${letter.ttsPhonicUrdu}، ${letter.finalExampleUrdu}")
            } else hash(letter.ttsNameUrdu)

            jsonObj(
                listOf(
                    "id" to q(letter.id),
                    "char" to q(letter.char),
                    "nameUrdu" to q(letter.nameUrdu),
                    "nameAerab" to q(aerab(letter.nameUrdu)),
                    "nameRoman" to q(letter.nameRomanForTts),
                    "phonicSound" to q(letter.phonicSoundForTts),
                    "urduHint" to q(letter.urduHint),
                    "urduHintAerab" to q(aerab(letter.urduHint)),
                    "family" to q(letter.family.name),
                    "color" to q(hexColor(letter.colorHex)),
                    "initialShape" to q(letter.displayInitialShape),
                    "medialShape" to q(letter.displayMedialShape),
                    "finalShape" to q(letter.displayFinalShape),
                    "isSharartiNau" to letter.isSharartiNau.toString(),
                    "joinsLeft" to letter.joinsLeft.toString(),
                    "strokeTipUrdu" to q(letter.strokeTipUrdu),
                    "strokeTipAerab" to q(aerab(letter.strokeTipUrdu)),
                    "sampleSentenceUrdu" to q(letter.sampleSentenceUrdu),
                    "sampleSentenceAerab" to q(aerab(letter.sampleSentenceUrdu)),
                    "sampleSentenceRoman" to q(letter.sampleSentenceRomanForTts),
                    "sampleSentenceHash" to q(hash(letter.sampleSentenceUrdu)),
                    "nameAudioHash" to q(hash(letter.ttsNameUrdu)),
                    "phonicAudioHash" to q(hash(letter.ttsPhonicUrdu)),
                    "defaultAudioHash" to q(hash(defaultAudioRaw)),
                    "initialExampleUrdu" to q(letter.initialExampleUrdu),
                    "initialExampleAerab" to q(aerab(letter.initialExampleUrdu)),
                    "initialExampleHash" to q(initialHash),
                    "medialExampleUrdu" to q(letter.medialExampleUrdu),
                    "medialExampleAerab" to q(aerab(letter.medialExampleUrdu)),
                    "medialExampleHash" to q(medialHash),
                    "finalExampleUrdu" to q(letter.finalExampleUrdu),
                    "finalExampleAerab" to q(aerab(letter.finalExampleUrdu)),
                    "finalExampleHash" to q(finalHash),
                    "words" to "[${wordsJson.joinToString(",")}]"
                )
            )
        }

        val bhaariJson = QaidaRepository.bhaariLetters.map { b ->
            jsonObj(
                listOf(
                    "id" to q(b.id),
                    "baseChar" to q(b.baseChar),
                    "combinedChar" to q(b.combinedChar),
                    "nameRoman" to q(b.nameRomanForTts),
                    "phonicSound" to q(b.phonicSoundForTts),
                    "exampleUrdu" to q(b.exampleUrdu),
                    "exampleAerab" to q(aerab(b.exampleUrdu)),
                    "exampleRoman" to q(b.exampleRomanForTts),
                    "exampleEnglish" to q(b.exampleEnglish),
                    "emoji" to q(b.emoji),
                    "color" to q(hexColor(b.colorHex)),
                    "audioHash" to q(hash("${b.ttsSyllableUrdu}، ${b.exampleTtsUrdu}")),
                    "exampleAudioHash" to q(hash(b.exampleTtsUrdu))
                )
            )
        }

        val harkatTypesJson = HarkatType.entries.map { t ->
            jsonObj(
                listOf(
                    "id" to q(t.name),
                    "titleUrdu" to q(t.titleUrdu),
                    "titleRoman" to q(t.titleRomanForTts),
                    "diacritic" to q(t.diacritic),
                    "ruleUrdu" to q(t.ruleUrdu),
                    "romanSuffix" to q(t.romanSuffixForTts),
                    "color" to q(hexColor(t.colorHex)),
                    "positionNoteUrdu" to q(t.positionNoteUrdu)
                )
            )
        }

        val harkatBasesJson = QaidaRepository.harkatBaseLetters.map { base ->
            val combos = HarkatType.entries.map { type ->
                val combined = "${base.char}${type.diacritic}"
                val exUrdu = when (type) {
                    HarkatType.ZABAR -> base.zabarWordUrdu
                    HarkatType.ZER -> base.zerWordUrdu
                    HarkatType.PESH -> base.peshWordUrdu
                }
                val exRoman = when (type) {
                    HarkatType.ZABAR -> base.zabarWordRomanForTts
                    HarkatType.ZER -> base.zerWordRomanForTts
                    HarkatType.PESH -> base.peshWordRomanForTts
                }
                val exMeaning = when (type) {
                    HarkatType.ZABAR -> base.zabarMeaning
                    HarkatType.ZER -> base.zerMeaning
                    HarkatType.PESH -> base.peshMeaning
                }
                val spell = "${base.nameUrdu} ${type.titleUrdu} $combined، $exUrdu"
                type.name to jsonObj(
                    listOf(
                        "combined" to q(combined),
                        "exampleUrdu" to q(exUrdu),
                        "exampleAerab" to q(aerab(exUrdu)),
                        "exampleRoman" to q(exRoman),
                        "meaning" to q(exMeaning),
                        "audioHash" to q(hash(spell)),
                        "wordAudioHash" to q(hash(exUrdu))
                    )
                )
            }
            jsonObj(
                listOf(
                    "char" to q(base.char),
                    "nameUrdu" to q(base.nameUrdu),
                    "nameRoman" to q(base.nameRomanForTts),
                    "romanStem" to q(base.romanStemForTts),
                    "combos" to jsonObj(combos)
                )
            )
        }

        val longVowelTypesJson = LongVowelType.entries.map { t ->
            jsonObj(
                listOf(
                    "id" to q(t.name),
                    "vowelChar" to q(t.vowelChar),
                    "titleUrdu" to q(t.titleUrdu),
                    "soundHintUrdu" to q(t.soundHintUrdu),
                    "romanSuffix" to q(t.romanSuffix),
                    "color" to q(hexColor(t.colorHex))
                )
            )
        }

        val longVowelBasesJson = QaidaRepository.longVowelBaseLetters.map { base ->
            val combos = LongVowelType.entries.map { type ->
                val syllable = "${base.char}${type.vowelChar}"
                val (wordUrdu, wordTts, wordRoman, meaning) = when (type) {
                    LongVowelType.ALIF -> listOf(base.alifWordUrdu, base.alifWordTts, base.alifWordRoman, base.alifMeaning)
                    LongVowelType.WAW -> listOf(base.wawWordUrdu, base.wawWordTts, base.wawWordRoman, base.wawMeaning)
                    LongVowelType.CHOTI_YAY -> listOf(base.chotiYayWordUrdu, base.chotiYayWordTts, base.chotiYayWordRoman, base.chotiYayMeaning)
                    LongVowelType.BARI_YAY -> listOf(base.bariYayWordUrdu, base.bariYayWordTts, base.bariYayWordRoman, base.bariYayMeaning)
                }
                val vowelNameUrdu = when (type) {
                    LongVowelType.ALIF -> "الف"
                    LongVowelType.WAW -> "واؤ"
                    LongVowelType.CHOTI_YAY -> "چھوٹی یے"
                    LongVowelType.BARI_YAY -> "بڑی ے"
                }
                val spell = "${base.nameUrdu} $vowelNameUrdu $syllable، $wordTts"
                type.name to jsonObj(
                    listOf(
                        "syllable" to q(syllable),
                        "wordUrdu" to q(wordUrdu),
                        "wordAerab" to q(aerab(wordUrdu)),
                        "wordRoman" to q(wordRoman),
                        "meaning" to q(meaning),
                        "audioHash" to q(hash(spell)),
                        "wordAudioHash" to q(hash(wordTts))
                    )
                )
            }
            jsonObj(
                listOf(
                    "char" to q(base.char),
                    "nameUrdu" to q(base.nameUrdu),
                    "romanStem" to q(base.romanStem),
                    "combos" to jsonObj(combos)
                )
            )
        }

        val jorhTorhJson = QaidaRepository.jorhTorhPuzzles.map { p ->
            jsonObj(
                listOf(
                    "id" to q(p.id),
                    "wordUrdu" to q(p.wordUrdu),
                    "wordAerab" to q(aerab(p.wordUrdu)),
                    "roman" to q(p.wordRomanForTts),
                    "english" to q(p.english),
                    "emoji" to q(p.emoji),
                    "iconKey" to q(iconKey(p.drawableRes)),
                    "letters" to "[${p.letters.joinToString(",") { q(it) }}]",
                    "syllabusTagUrdu" to q(p.syllabusTagUrdu),
                    "color" to q(hexColor(p.colorHex)),
                    "audioHash" to q(hash(p.ttsUrdu))
                )
            )
        }

        val sentencesJson = QaidaRepository.sentences.map { s ->
            val wordChips = s.wordsUrdu.map { rawWord ->
                val cleanWord = rawWord.trim().trimEnd('۔', '،', '؟', '!', '.', ',')
                val spokenWord = if (s.id == "s_ammi" && cleanWord == "کیا") "کِیا" else cleanWord
                jsonObj(
                    listOf(
                        "text" to q(rawWord),
                        "aerab" to q(aerab(rawWord)),
                        "audioHash" to q(hash(spokenWord))
                    )
                )
            }
            jsonObj(
                listOf(
                    "id" to q(s.id),
                    "sentenceUrdu" to q(s.sentenceUrdu),
                    "sentenceAerab" to q(aerab(s.sentenceUrdu)),
                    "words" to "[${wordChips.joinToString(",")}]",
                    "roman" to q(s.romanForTts),
                    "english" to q(s.english),
                    "emoji" to q(s.emoji),
                    "iconKey" to q(iconKey(s.drawableRes)),
                    "color" to q(hexColor(s.colorHex)),
                    "categoryUrdu" to q(s.categoryUrdu),
                    "audioHash" to q(hash(s.ttsUrdu))
                )
            )
        }

        val storiesJson = QaidaRepository.stories.map { st ->
            val linesJson = st.lines.map { l ->
                jsonObj(
                    listOf(
                        "urdu" to q(l.urdu),
                        "aerab" to q(aerab(l.urdu)),
                        "roman" to q(l.romanForTts),
                        "audioHash" to q(hash(l.ttsUrdu))
                    )
                )
            }
            val questionJson = st.question?.let { sq ->
                jsonObj(
                    listOf(
                        "promptUrdu" to q(sq.promptUrdu),
                        "promptAerab" to q(aerab(sq.promptUrdu)),
                        "optionsUrdu" to "[${sq.optionsUrdu.joinToString(",") { q(it) }}]",
                        "optionsAerab" to "[${sq.optionsUrdu.joinToString(",") { q(aerab(it)) }}]",
                        "correctIndex" to sq.correctIndex.toString()
                    )
                )
            } ?: "null"
            jsonObj(
                listOf(
                    "id" to q(st.id),
                    "titleUrdu" to q(st.titleUrdu),
                    "titleAerab" to q(aerab(st.titleUrdu)),
                    "titleAudioHash" to q(hash(st.titleUrdu)),
                    "subtitleUrdu" to q(st.subtitleUrdu),
                    "englishTitle" to q(st.englishTitle),
                    "emoji" to q(st.emoji),
                    "color" to q(hexColor(st.colorHex)),
                    "lines" to "[${linesJson.joinToString(",")}]",
                    "moralUrdu" to q(st.moralUrdu),
                    "moralAerab" to q(aerab(st.moralUrdu)),
                    "moralRoman" to q(st.moralRomanForTts),
                    "moralAudioHash" to q(hash("کہانی کا سبق: ${st.moralTtsUrdu}")),
                    "moralShortAudioHash" to q(hash(st.moralTtsUrdu)),
                    "question" to questionJson
                )
            )
        }

        val numbersJson = (QaidaRepository.urduNumbers + QaidaSyllabusContent.extendedUrduNumbers).map { n ->
            jsonObj(
                listOf(
                    "count" to n.count.toString(),
                    "numeralUrdu" to q(n.numeralUrdu),
                    "wordUrdu" to q(n.wordUrdu),
                    "wordAerab" to q(aerab(n.wordUrdu)),
                    "roman" to q(n.romanForTts),
                    "english" to q(n.english),
                    "emoji" to q(n.emoji),
                    "color" to q(hexColor(n.colorHex)),
                    "audioHash" to q(hash(n.ttsUrdu))
                )
            )
        }

        val colorsJson = QaidaRepository.urduColors.map { c ->
            jsonObj(
                listOf(
                    "id" to q(c.id),
                    "nameUrdu" to q(c.nameUrdu),
                    "nameAerab" to q(aerab(c.nameUrdu)),
                    "roman" to q(c.romanForTts),
                    "english" to q(c.english),
                    "exampleUrdu" to q(c.exampleUrdu),
                    "exampleAerab" to q(aerab(c.exampleUrdu)),
                    "emoji" to q(c.emoji),
                    "color" to q(hexColor(c.colorHex)),
                    "audioHash" to q(hash("${c.ttsUrdu}، ${c.exampleTtsUrdu}")),
                    "nameAudioHash" to q(hash(c.ttsUrdu))
                )
            )
        }

        val daysJson = QaidaRepository.urduDays.map { d ->
            jsonObj(
                listOf(
                    "id" to q(d.id),
                    "orderNumberUrdu" to q(d.orderNumberUrdu),
                    "nameUrdu" to q(d.nameUrdu),
                    "nameAerab" to q(aerab(d.nameUrdu)),
                    "roman" to q(d.romanForTts),
                    "english" to q(d.english),
                    "color" to q(hexColor(d.colorHex)),
                    "audioHash" to q(hash(d.ttsUrdu))
                )
            )
        }

        val shapesJson = QaidaRepository.urduShapes.map { s ->
            jsonObj(
                listOf(
                    "id" to q(s.id),
                    "kind" to q(s.kind.name),
                    "nameUrdu" to q(s.nameUrdu),
                    "nameAerab" to q(aerab(s.nameUrdu)),
                    "roman" to q(s.romanForTts),
                    "english" to q(s.english),
                    "hintUrdu" to q(s.hintUrdu),
                    "hintAerab" to q(aerab(s.hintUrdu)),
                    "color" to q(hexColor(s.colorHex)),
                    "audioHash" to q(hash("${s.ttsUrdu}۔ ${s.ttsHintUrdu}")),
                    "nameAudioHash" to q(hash(s.ttsUrdu))
                )
            )
        }

        val wordPairTypesJson = WordPairType.entries.map { t ->
            jsonObj(
                listOf(
                    "id" to q(t.name),
                    "titleUrdu" to q(t.titleUrdu),
                    "firstLabelUrdu" to q(t.firstLabelUrdu),
                    "secondLabelUrdu" to q(t.secondLabelUrdu),
                    "color" to q(hexColor(t.colorHex))
                )
            )
        }

        val wordPairsJson = QaidaSyllabusContent.wordPairs.map { p ->
            jsonObj(
                listOf(
                    "id" to q(p.id),
                    "type" to q(p.type.name),
                    "firstUrdu" to q(p.firstUrdu),
                    "firstAerab" to q(aerab(p.firstUrdu)),
                    "secondUrdu" to q(p.secondUrdu),
                    "secondAerab" to q(aerab(p.secondUrdu)),
                    "romanHint" to q(p.romanHint),
                    "emoji" to q(p.emoji),
                    "color" to q(hexColor(p.colorHex)),
                    "audioHash" to q(hash("${p.firstTtsUrdu}، ${p.secondTtsUrdu}")),
                    "firstAudioHash" to q(hash(p.firstTtsUrdu)),
                    "secondAudioHash" to q(hash(p.secondTtsUrdu))
                )
            )
        }

        val rhymeFamiliesJson = QaidaSyllabusContent.rhymeFamilies.map { rf ->
            val words = rf.wordsUrdu.mapIndexed { idx, w ->
                val tts = rf.ttsWordsUrdu.getOrElse(idx) { w }
                jsonObj(
                    listOf(
                        "urdu" to q(w),
                        "aerab" to q(aerab(w)),
                        "audioHash" to q(hash(tts))
                    )
                )
            }
            jsonObj(
                listOf(
                    "id" to q(rf.id),
                    "endingLabelUrdu" to q(rf.endingLabelUrdu),
                    "color" to q(hexColor(rf.colorHex)),
                    "audioHash" to q(hash(rf.ttsWordsUrdu.joinToString("، "))),
                    "words" to "[${words.joinToString(",")}]"
                )
            )
        }

        val vocabCategoriesJson = VocabCategory.entries.map { cat ->
            jsonObj(
                listOf(
                    "id" to q(cat.name),
                    "titleUrdu" to q(cat.titleUrdu),
                    "color" to q(hexColor(cat.colorHex))
                )
            )
        }

        val vocabItemsJson = QaidaSyllabusContent.vocabItems.map { v ->
            jsonObj(
                listOf(
                    "id" to q(v.id),
                    "category" to q(v.category.name),
                    "urdu" to q(v.urdu),
                    "aerab" to q(aerab(v.urdu)),
                    "roman" to q(v.romanForTts),
                    "english" to q(v.english),
                    "emoji" to q(v.emoji),
                    "iconKey" to q(iconKey(v.drawableRes)),
                    "color" to q(hexColor(v.colorHex)),
                    "audioHash" to q(hash(v.ttsUrdu))
                )
            )
        }

        val adabJson = QaidaRepository.adabItems.map { a ->
            jsonObj(
                listOf(
                    "id" to q(a.id),
                    "urdu" to q(a.urdu),
                    "aerab" to q(aerab(a.urdu)),
                    "roman" to q(a.romanForTts),
                    "english" to q(a.english),
                    "emoji" to q(a.emoji),
                    "lessonNoteUrdu" to q(a.lessonNoteUrdu),
                    "lessonNoteAerab" to q(aerab(a.lessonNoteUrdu)),
                    "color" to q(hexColor(a.colorHex)),
                    "audioHash" to q(hash(a.ttsUrdu))
                )
            )
        }

        val clozeJson = QaidaSyllabusContent.generateClozeQuestions().map { c ->
            jsonObj(
                listOf(
                    "id" to q(c.id),
                    "wordUrdu" to q(c.wordUrdu),
                    "wordAerab" to q(aerab(c.wordUrdu)),
                    "missingIndex" to c.missingIndex.toString(),
                    "correctChar" to q(c.correctChar),
                    "options" to "[${c.options.joinToString(",") { q(it) }}]",
                    "emoji" to q(c.emoji),
                    "iconKey" to q(iconKey(c.drawableRes)),
                    "englishHint" to q(c.englishHint),
                    "color" to q(hexColor(c.colorHex)),
                    "audioHash" to q(hash(c.wordUrdu))
                )
            )
        }

        val countPickObjectsJson = QaidaPracticeGamesContent.countPickObjects.map { (emoji, itemName) ->
            val prompt = QaidaPracticeGamesContent.countPickPromptUrdu(itemName)
            jsonObj(
                listOf(
                    "emoji" to q(emoji),
                    "itemNameUrdu" to q(itemName),
                    "promptUrdu" to q(prompt),
                    "promptAerab" to q(aerab(prompt)),
                    "audioHash" to q(hash(prompt))
                )
            )
        }

        val phrasePacksJson = LocalUrduAiEngine.phrasePacks.map { pack ->
            val phrases = pack.phrases.map { p ->
                jsonObj(
                    listOf(
                        "text" to q(p),
                        "aerab" to q(aerab(p)),
                        "audioHash" to q(hash(p))
                    )
                )
            }
            jsonObj(
                listOf(
                    "id" to q(pack.id),
                    "titleUrdu" to q(pack.titleUrdu),
                    "phrases" to "[${phrases.joinToString(",")}]"
                )
            )
        }

        val praiseJson = jsonObj(
            listOf(
                "shabash" to jsonObj(listOf("text" to q("شاباش!"), "audioHash" to q(hash("شاباش!")))),
                "bohatKhoob" to jsonObj(listOf("text" to q("بہت خوب!"), "audioHash" to q(hash("بہت خوب!")))),
                "bilkulDurust" to jsonObj(listOf("text" to q("بالکل درست جواب!"), "audioHash" to q(hash("بالکل درست جواب!"))))
            )
        )

        val metaJson = jsonObj(
            listOf(
                "appName" to q("اُردو قاعدہ"),
                "subtitle" to q("جماعت اول و دوم • ابتدائی اُردو نصاب"),
                "versionCode" to BuildConfig.VERSION_CODE.toString(),
                "versionName" to q(BuildConfig.VERSION_NAME),
                "repoOwner" to q("asaboor-gh"),
                "repoName" to q("Urdu-Qaida"),
                "pwaUrl" to q("https://asaboor-gh.github.io/Urdu-Qaida/"),
                "audioCachePrefix" to q("aoede_v1_"),
                "voice" to q("Aoede")
            )
        )

        val json = buildString {
            append("{\n")
            append("  \"meta\": ").append(metaJson).append(",\n")
            append("  \"praise\": ").append(praiseJson).append(",\n")
            append("  \"letterFamilies\": ").append(jsonArray(letterFamiliesJson)).append(",\n")
            append("  \"letters\": ").append(jsonArray(lettersJson)).append(",\n")
            append("  \"bhaariLetters\": ").append(jsonArray(bhaariJson)).append(",\n")
            append("  \"harkatTypes\": ").append(jsonArray(harkatTypesJson)).append(",\n")
            append("  \"harkatBaseLetters\": ").append(jsonArray(harkatBasesJson)).append(",\n")
            append("  \"longVowelTypes\": ").append(jsonArray(longVowelTypesJson)).append(",\n")
            append("  \"longVowelBaseLetters\": ").append(jsonArray(longVowelBasesJson)).append(",\n")
            append("  \"jorhTorhPuzzles\": ").append(jsonArray(jorhTorhJson)).append(",\n")
            append("  \"sentences\": ").append(jsonArray(sentencesJson)).append(",\n")
            append("  \"stories\": ").append(jsonArray(storiesJson)).append(",\n")
            append("  \"numbers\": ").append(jsonArray(numbersJson)).append(",\n")
            append("  \"colors\": ").append(jsonArray(colorsJson)).append(",\n")
            append("  \"days\": ").append(jsonArray(daysJson)).append(",\n")
            append("  \"shapes\": ").append(jsonArray(shapesJson)).append(",\n")
            append("  \"wordPairTypes\": ").append(jsonArray(wordPairTypesJson)).append(",\n")
            append("  \"wordPairs\": ").append(jsonArray(wordPairsJson)).append(",\n")
            append("  \"rhymeFamilies\": ").append(jsonArray(rhymeFamiliesJson)).append(",\n")
            append("  \"vocabCategories\": ").append(jsonArray(vocabCategoriesJson)).append(",\n")
            append("  \"vocabItems\": ").append(jsonArray(vocabItemsJson)).append(",\n")
            append("  \"adabItems\": ").append(jsonArray(adabJson)).append(",\n")
            append("  \"clozeQuestions\": ").append(jsonArray(clozeJson)).append(",\n")
            append("  \"countPickObjects\": ").append(jsonArray(countPickObjectsJson)).append(",\n")
            append("  \"chatPhrasePacks\": ").append(jsonArray(phrasePacksJson)).append("\n")
            append("}\n")
        }

        val repoRoot = File("..").canonicalFile
        val pwaDataDir = if (File("pwa").exists()) File("pwa/data") else File(repoRoot, "pwa/data")
        pwaDataDir.mkdirs()
        val outFile = File(pwaDataDir, "app_data.json")
        outFile.writeText(json, Charsets.UTF_8)

        assertTrue("app_data.json must exist and be non-empty", outFile.exists() && outFile.length() > 10_000)
        assertTrue("All letters must be exported", QaidaRepository.letters.size >= 38)
    }
}
