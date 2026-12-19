package com.example

import com.example.audio.UrduPronunciationHelper
import com.example.data.QaidaRepository
import com.example.ui.TracingShapeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QaidaCurriculumTest {

    @Test
    fun repositoryContainsAll40UrduLettersIncludingAlifMaddAnd9SharartiNau() {
        assertEquals(40, QaidaRepository.letters.size)
        assertEquals("alif", QaidaRepository.letters[0].id)
        assertEquals("alif_madd", QaidaRepository.letters[1].id)
        assertEquals("آ", QaidaRepository.letters[1].char)
        assertFalse(QaidaRepository.letters[1].joinsLeft)

        val sharartiNau = QaidaRepository.letters.filter { it.isSharartiNau }
        assertEquals(9, sharartiNau.size)
        assertTrue(QaidaRepository.letters.all { it.words.size >= 3 })
    }

    @Test
    fun bhaariHuroofJorhTorhLongVowelsDaysNumbersColorsAndAdabAreWellFormed() {
        assertEquals(14, QaidaRepository.bhaariLetters.size)
        assertTrue(QaidaRepository.jorhTorhPuzzles.size >= 22)
        assertTrue(QaidaRepository.jorhTorhPuzzles.all { it.letters.size >= 2 })
        assertTrue(QaidaRepository.longVowelBaseLetters.size >= 14)
        assertEquals(10, QaidaRepository.urduNumbers.size)
        assertEquals(8, QaidaRepository.urduShapes.size)
        assertEquals(10, QaidaRepository.urduColors.size)
        assertEquals(7, QaidaRepository.urduDays.size)
        assertTrue(QaidaRepository.adabItems.size >= 14)
        assertTrue(QaidaRepository.urduDays.all {
            it.nameUrdu.isNotBlank() && it.ttsUrdu.isNotBlank() && it.romanForTts.isNotBlank()
        })
        assertTrue(QaidaRepository.urduShapes.all {
            it.nameUrdu.isNotBlank() && it.ttsUrdu.isNotBlank() && it.romanForTts.isNotBlank()
        })
    }

    @Test
    fun sentencesAndPehliKitabStoriesArePopulatedAndVocalized() {
        assertTrue(QaidaRepository.sentences.size >= 30)
        assertTrue(QaidaRepository.sentences.all {
            it.sentenceUrdu.isNotBlank() &&
                it.wordsUrdu.size >= 3 &&
                it.categoryUrdu.isNotBlank()
        })
        assertTrue(QaidaRepository.sentences.any { it.sentenceUrdu.contains("کھانا کھایا") })

        assertEquals(6, QaidaRepository.stories.size)
        QaidaRepository.stories.forEach { story ->
            assertTrue("Missing Urdu title for ${story.id}", story.titleUrdu.isNotBlank())
            assertTrue("Story ${story.id} should have at least 5 lines", story.lines.size >= 5)
            assertTrue("Missing moral for ${story.id}", story.moralUrdu.isNotBlank())
            assertTrue("Missing TTS moral for ${story.id}", story.moralTtsUrdu.isNotBlank())
            assertTrue("Missing Roman moral for ${story.id}", story.moralRomanForTts.isNotBlank())
            story.lines.forEach { line ->
                assertTrue(line.urdu.isNotBlank())
                assertTrue(line.ttsUrdu.isNotBlank())
                assertTrue(line.romanForTts.isNotBlank())
            }
        }
    }

    @Test
    fun letterJoiningShapesUseZwjWithoutHyphensOrTatweel() {
        assertTrue(QaidaRepository.letters.all { it.sampleSentenceUrdu.isNotBlank() })

        QaidaRepository.letters.forEach { letter ->
            val shapes = listOf(
                letter.initialForm,
                letter.medialForm,
                letter.finalForm,
                letter.displayInitialShape,
                letter.displayMedialShape,
                letter.displayFinalShape
            )
            shapes.forEach { shape ->
                assertFalse("Tatweel found in ${letter.id}: $shape", shape.contains("ـ"))
                assertFalse("Hyphen found in ${letter.id}: $shape", shape.contains("-"))
            }

            if (letter.joinsLeft) {
                assertTrue(
                    "Dual-joining initial form for ${letter.id} should end with ZWJ",
                    letter.displayInitialShape.endsWith("\u200D")
                )
                assertTrue(
                    "Dual-joining medial form for ${letter.id} should join both sides",
                    letter.displayMedialShape.startsWith("\u200D") && letter.displayMedialShape.endsWith("\u200D")
                )
                assertTrue(
                    "Dual-joining final form for ${letter.id} should start with ZWJ",
                    letter.displayFinalShape.startsWith("\u200D")
                )
            } else if (letter.id != "hamza") {
                assertFalse(
                    "Right-joining-only letter ${letter.id} must not join to the left in initial form",
                    letter.displayInitialShape.endsWith("\u200D")
                )
                assertFalse(
                    "Right-joining-only letter ${letter.id} must not join to the left in medial form",
                    letter.displayMedialShape.endsWith("\u200D")
                )
            }
        }

        // Anar must have custom pomegranate drawable and no apple emoji
        val anar = QaidaRepository.letters.first { it.id == "alif" }.words.first { it.urdu == "انار" }
        assertEquals(com.example.R.drawable.ic_pomegranate, anar.drawableRes)
        assertEquals("", anar.emoji)

        // Corrected joining examples
        assertEquals("سانپ", QaidaRepository.letters.first { it.id == "pay" }.finalExampleUrdu)
        assertEquals("ٹھنڈ", QaidaRepository.letters.first { it.id == "ddaal" }.finalExampleUrdu)
        assertTrue(QaidaRepository.letters.first { it.id == "do_chashmi_hay" }.initialExampleUrdu != "ھم")
        assertEquals(4, TracingShapeMode.entries.size)

        // Above-mark bay-family medial shapes use consistent ZWJ forms
        val expectedAboveMarkMedials = mapOf(
            "tay" to "\u200Dت\u200D",
            "ttay" to "\u200Dٹ\u200D",
            "say" to "\u200Dث\u200D",
            "noon" to "\u200Dن\u200D",
            "hamza" to "\u200Dئ\u200D"
        )
        expectedAboveMarkMedials.forEach { (id, expectedMedial) ->
            assertEquals(expectedMedial, QaidaRepository.letters.first { it.id == id }.displayMedialShape)
        }
    }

    @Test
    fun pronunciationHelperFixesTitliBilliMoonhChaandAndKitaab() {
        assertEquals("تِتلی", UrduPronunciationHelper.vocalizeForTts("تتلی"))
        assertEquals("بِلّی", UrduPronunciationHelper.vocalizeForTts("بلی"))
        assertEquals("کِتاب", UrduPronunciationHelper.vocalizeForTts("کتاب"))
        assertEquals("مُوں", UrduPronunciationHelper.vocalizeForTts("منہ"))
        assertEquals("چاند", UrduPronunciationHelper.vocalizeForTts("چاند"))
        assertEquals("بادَل", UrduPronunciationHelper.vocalizeForTts("بادل"))
        assertEquals("بادَلوں", UrduPronunciationHelper.vocalizeForTts("بادلوں"))
        assertEquals("چِڑِیا", UrduPronunciationHelper.vocalizeForTts("چڑیا"))
        assertEquals("اِسکول", UrduPronunciationHelper.vocalizeForTts("اسکول"))
        assertEquals("عِزَّت", UrduPronunciationHelper.vocalizeForTts("عزت"))
        assertEquals("مِحنت", UrduPronunciationHelper.vocalizeForTts("محنت"))
        assertEquals("اُونٹ", UrduPronunciationHelper.vocalizeForTts("اونٹ"))
        assertEquals("خَرگوش", UrduPronunciationHelper.vocalizeForTts("خرگوش"))
        assertEquals("تَربوز", UrduPronunciationHelper.vocalizeForTts("تربوز"))
        assertEquals("دَرَخت", UrduPronunciationHelper.vocalizeForTts("درخت"))
        assertEquals("جَنگَل", UrduPronunciationHelper.vocalizeForTts("جنگل"))
        assertEquals("باغ میں", UrduPronunciationHelper.vocalizeForTts("باغ میں"))
        assertEquals("tit-lee", UrduPronunciationHelper.romanFallbackForWord("تتلی"))
        assertEquals("bil-li", UrduPronunciationHelper.romanFallbackForWord("بلی"))
        assertEquals("moonh", UrduPronunciationHelper.romanFallbackForWord("منہ"))
        assertEquals("chahnd", UrduPronunciationHelper.romanFallbackForWord("چاند"))
        assertEquals("عَینَک", UrduPronunciationHelper.vocalizeForTts("عینک"))
        assertEquals("اُونچا", UrduPronunciationHelper.vocalizeForTts("اونچا"))
        assertEquals("کِتاب بادَل", UrduPronunciationHelper.vocalizeForTts("«کتاب» • ← → | — بادل"))
        assertTrue(UrduPronunciationHelper.romanFallbackForWord("سیب").isNotBlank())
        assertTrue(UrduPronunciationHelper.romanFallbackForWord("پیاز").isNotBlank())
        assertTrue(UrduPronunciationHelper.romanFallbackForWord("اسٹرابیری").isNotBlank())
    }

    @Test
    fun sacredNamesHaveNoEmojisAndCurriculumStaysGeneral() {
        val allWords = QaidaRepository.letters.flatMap { it.words }
        val allahWords = allWords.filter { it.urdu.contains("اللہ") }
        assertTrue(allahWords.isNotEmpty())
        assertTrue(allahWords.all { it.emoji.isEmpty() })

        val sacredAdab = QaidaRepository.adabItems.filter {
            it.id in setOf("bismillah", "alhamdulillah", "jazakallah", "mashaallah", "inshaallah", "subhanallah")
        }
        assertEquals(6, sacredAdab.size)
        assertTrue(sacredAdab.all {
            it.emoji.isEmpty() &&
                !it.urdu.contains("لّٰہ") &&
                !it.ttsUrdu.contains("لّٰہ") &&
                it.ttsUrdu.isNotBlank() &&
                it.romanForTts.isNotBlank()
        })

        val allStrings = buildList {
            QaidaRepository.jorhTorhPuzzles.forEach { add(it.syllabusTagUrdu) }
            QaidaRepository.urduShapes.forEach {
                add(it.nameUrdu)
                add(it.hintUrdu)
            }
            QaidaRepository.adabItems.forEach {
                add(it.urdu)
                add(it.lessonNoteUrdu)
            }
            QaidaRepository.sentences.forEach { add(it.sentenceUrdu) }
            QaidaRepository.stories.forEach { story ->
                add(story.titleUrdu)
                add(story.subtitleUrdu)
                add(story.moralUrdu)
                story.lines.forEach { add(it.urdu) }
                story.question?.let { q ->
                    add(q.promptUrdu)
                    addAll(q.optionsUrdu)
                }
            }
        }
        assertFalse(allStrings.any {
            it.contains("الہدیٰ") ||
                it.contains("Al-Huda", ignoreCase = true) ||
                it.contains("پاکستانی") ||
                it.contains("Pakistani", ignoreCase = true) ||
                it.contains("پہلی کتاب")
        })
    }

    @Test
    fun displayAerabNeverExposesTtsRespellingsAndStripsWhenDisabled() {
        assertEquals("مُنہ", UrduPronunciationHelper.displayWithAerab("منہ", true))
        assertFalse(UrduPronunciationHelper.displayWithAerab("منہ", true).contains("مُوں"))
        assertEquals("مُوں", UrduPronunciationHelper.vocalizeForTts("منہ"))
        assertEquals("بادل", UrduPronunciationHelper.displayWithAerab("بادل", false))
        assertEquals("کتاب", UrduPronunciationHelper.displayWithAerab("کتاب", false))
        assertEquals("کِتاب", UrduPronunciationHelper.displayWithAerab("کتاب", true))
        assertEquals("اللہ", UrduPronunciationHelper.displayWithAerab("اللہ", true))
        assertEquals("بِت", UrduPronunciationHelper.vocalizeForTts("بِ\u200Dت\u0652"))
    }

    @Test
    fun allStoriesHaveValidComprehensionQuestions() {
        assertEquals(6, QaidaRepository.stories.size)
        QaidaRepository.stories.forEach { story ->
            val q = story.question
            assertTrue("Missing question for ${story.id}", q != null)
            q!!
            assertTrue("Blank prompt for ${story.id}", q.promptUrdu.isNotBlank())
            assertTrue("Expected at least 3 options for ${story.id}", q.optionsUrdu.size >= 3)
            assertTrue("Invalid correctIndex for ${story.id}", q.correctIndex in q.optionsUrdu.indices)
            assertTrue("Blank option for ${story.id}", q.optionsUrdu.all { it.isNotBlank() })
        }
    }

    @Test
    fun quizGeneratesValidQuestionsWithCorrectOptionPresent() {
        val questions = QaidaRepository.generateQuizQuestions()
        assertEquals(10, questions.size)
        questions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.options.any { it.id == q.correctId })
        }

        val harkaatQuestions = QaidaRepository.generateHarkaatQuizQuestions()
        assertEquals(8, harkaatQuestions.size)
        harkaatQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.options.any { it.id == q.correctId })
        }
    }

    @Test
    fun sharartiNauDeckIsBalanced() {
        val deck = QaidaRepository.buildSharartiNauDeck()
        assertEquals(10, deck.size)
        assertEquals(5, deck.count { it.isSharartiNau })
        assertEquals(5, deck.count { it.joinsLeft })
    }

    @Test
    fun syllabusContentAndPracticeGeneratorsAreValidAndClean() {
        val wordPairs = com.example.data.QaidaSyllabusContent.wordPairs
        val rhymes = com.example.data.QaidaSyllabusContent.rhymeFamilies
        val vocab = com.example.data.QaidaSyllabusContent.vocabItems
        val extNumbers = com.example.data.QaidaSyllabusContent.extendedUrduNumbers

        assertEquals(30, wordPairs.size)
        assertEquals(10, wordPairs.count { it.type == com.example.data.WordPairType.WAHID_JAMA })
        assertEquals(10, wordPairs.count { it.type == com.example.data.WordPairType.MUZAKKAR_MOANNAS })
        assertEquals(10, wordPairs.count { it.type == com.example.data.WordPairType.MUTAZAD })

        assertTrue(rhymes.size >= 6)
        assertTrue(rhymes.all { it.wordsUrdu.size >= 4 })
        assertTrue(vocab.size >= 38)
        assertEquals(10, extNumbers.size)
        assertEquals("۱۱", extNumbers.first().numeralUrdu)
        assertEquals("۲۰", extNumbers.last().numeralUrdu)

        val pairQuestions = com.example.data.QaidaSyllabusContent.generateWordPairQuizQuestions()
        assertEquals(10, pairQuestions.size)
        pairQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.options.any { it.id == q.correctId })
        }

        val rhymeQuestions = com.example.data.QaidaSyllabusContent.generateHamAwaazQuizQuestions()
        assertEquals(6, rhymeQuestions.size)
        rhymeQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.options.any { it.id == q.correctId })
        }

        val clozeQuestions = com.example.data.QaidaSyllabusContent.generateClozeQuestions()
        assertEquals(10, clozeQuestions.size)
        clozeQuestions.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctChar in q.options)
            assertFalse("No tatweel allowed in cloze mask", q.maskedParts.any { it.contains("ـ") })
        }

        val syllabusStrings = buildList {
            wordPairs.forEach { add(it.firstUrdu); add(it.secondUrdu) }
            rhymes.forEach { addAll(it.wordsUrdu) }
            vocab.forEach { add(it.urdu) }
            extNumbers.forEach { add(it.wordUrdu) }
        }
        assertFalse(syllabusStrings.any {
            it.contains("پاکستانی") || it.contains("الہدیٰ") || it.contains("پہلی کتاب")
        })
    }

    @Test
    fun extraPracticeGameGeneratorsAreValidAndBalanced() {
        val letterDeck = com.example.data.QaidaPracticeGamesContent.buildMemoryDeck(useWordPairs = false)
        assertEquals(12, letterDeck.size)
        assertEquals(6, letterDeck.map { it.pairId }.distinct().size)
        assertTrue(letterDeck.groupBy { it.pairId }.values.all { it.size == 2 })

        val pairDeck = com.example.data.QaidaPracticeGamesContent.buildMemoryDeck(useWordPairs = true)
        assertEquals(12, pairDeck.size)
        assertEquals(6, pairDeck.map { it.pairId }.distinct().size)

        val sentences = com.example.data.QaidaPracticeGamesContent.buildSentenceBuildDeck()
        assertEquals(8, sentences.size)
        sentences.forEach { q ->
            assertEquals(q.targetWords.sorted(), q.scrambledWords.sorted())
        }

        val sortDeck = com.example.data.QaidaPracticeGamesContent.buildCategorySortDeck()
        assertEquals(10, sortDeck.size)
        assertTrue(sortDeck.all { it.leftLabelUrdu.isNotBlank() && it.rightLabelUrdu.isNotBlank() })

        val countDeck = com.example.data.QaidaPracticeGamesContent.buildCountAndPickDeck()
        assertEquals(8, countDeck.size)
        countDeck.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.options.any { it.count == q.correctItem.count })
            assertEquals(q.count, q.correctItem.count)
        }
    }
}
