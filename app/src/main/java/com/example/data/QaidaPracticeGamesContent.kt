package com.example.data

/**
 * Data models and round generators for the 4 additional kid-friendly practice games:
 * - Memory Flip Match (حروف ↔ الفاظ / واحد ↔ جمع)
 * - Sentence Builder (scrambled Urdu word tiles -> RTL sentence)
 * - Category Basket Sort (classify everyday vocabulary into 2 friendly baskets)
 * - Count & Pick (count emoji objects -> pick Urdu numeral + word)
 */
data class MemoryCard(
    val uid: Int,
    val pairId: String,
    val displayText: String,
    val emoji: String = "",
    val ttsUrdu: String = displayText,
    val colorHex: Long = 0xFF0F766E,
    val isFaceUp: Boolean = false,
    val isMatched: Boolean = false
)

data class SentenceBuildQuestion(
    val id: String,
    val fullSentenceUrdu: String,
    val targetWords: List<String>,
    val scrambledWords: List<String>,
    val emoji: String = "",
    val ttsUrdu: String = fullSentenceUrdu,
    val romanForTts: String = "",
    val colorHex: Long = 0xFF16A34A
)

data class SortRoundItem(
    val id: String,
    val promptUrdu: String,
    val ttsUrdu: String,
    val emoji: String,
    val drawableRes: Int? = null,
    val leftLabelUrdu: String,
    val rightLabelUrdu: String,
    val isRightBasket: Boolean,
    val leftColorHex: Long,
    val rightColorHex: Long
)

data class CountPickQuestion(
    val id: String,
    val count: Int,
    val emoji: String,
    val itemNameUrdu: String,
    val options: List<UrduNumberItem>,
    val correctItem: UrduNumberItem,
    val colorHex: Long
)

object QaidaPracticeGamesContent {

    fun buildMemoryDeck(useWordPairs: Boolean = false): List<MemoryCard> {
        val palette = listOf(0xFF0F766E, 0xFF1E88E5, 0xFFE11D48, 0xFFD97706, 0xFF8E24AA, 0xFF16A34A)
        val cards = mutableListOf<MemoryCard>()
        var nextUid = 0

        if (useWordPairs) {
            val chosen = QaidaSyllabusContent.wordPairs.shuffled().take(6)
            chosen.forEachIndexed { idx, pair ->
                val color = palette[idx % palette.size]
                cards.add(
                    MemoryCard(
                        uid = nextUid++,
                        pairId = pair.id,
                        displayText = pair.firstUrdu,
                        emoji = pair.emoji,
                        ttsUrdu = pair.firstTtsUrdu,
                        colorHex = color
                    )
                )
                cards.add(
                    MemoryCard(
                        uid = nextUid++,
                        pairId = pair.id,
                        displayText = pair.secondUrdu,
                        emoji = "",
                        ttsUrdu = pair.secondTtsUrdu,
                        colorHex = color
                    )
                )
            }
        } else {
            val chosen = QaidaRepository.letters
                .filter { it.words.isNotEmpty() && !it.words.first().urdu.contains("اللہ") && it.words.first().emoji.isNotEmpty() }
                .shuffled()
                .take(6)
            chosen.forEachIndexed { idx, letter ->
                val word = letter.words.first()
                val color = palette[idx % palette.size]
                cards.add(
                    MemoryCard(
                        uid = nextUid++,
                        pairId = letter.id,
                        displayText = letter.char,
                        emoji = "",
                        ttsUrdu = letter.ttsNameUrdu,
                        colorHex = color
                    )
                )
                cards.add(
                    MemoryCard(
                        uid = nextUid++,
                        pairId = letter.id,
                        displayText = word.urdu,
                        emoji = word.emoji,
                        ttsUrdu = word.ttsUrdu,
                        colorHex = color
                    )
                )
            }
        }
        return cards.shuffled()
    }

    fun buildSentenceBuildDeck(): List<SentenceBuildQuestion> {
        val suitable = QaidaRepository.sentences
            .filter { it.wordsUrdu.size in 3..5 }
            .shuffled()
            .take(8)

        return suitable.map { s ->
            var scrambled = s.wordsUrdu.shuffled()
            // Ensure kids actually get a shuffled puzzle when possible
            var tries = 0
            while (scrambled == s.wordsUrdu && tries < 5) {
                scrambled = s.wordsUrdu.shuffled()
                tries++
            }
            SentenceBuildQuestion(
                id = "sb_${s.id}",
                fullSentenceUrdu = s.sentenceUrdu,
                targetWords = s.wordsUrdu,
                scrambledWords = scrambled,
                emoji = s.emoji,
                ttsUrdu = s.ttsUrdu,
                romanForTts = s.romanForTts,
                colorHex = s.colorHex
            )
        }
    }

    fun buildCategorySortDeck(): List<SortRoundItem> {
        val fruits = QaidaSyllabusContent.vocabItems.filter { it.category == VocabCategory.FRUITS }
        val veggies = QaidaSyllabusContent.vocabItems.filter { it.category == VocabCategory.VEGETABLES }
        val body = QaidaSyllabusContent.vocabItems.filter { it.category == VocabCategory.BODY_PARTS }
        val animals = QaidaSyllabusContent.vocabItems.filter { it.category == VocabCategory.ANIMALS_BIRDS }
        val seasons = QaidaSyllabusContent.vocabItems.filter { it.category == VocabCategory.SEASONS }

        val rounds = mutableListOf<SortRoundItem>()

        // Round mix 1: Fruits vs Vegetables
        (fruits.shuffled().take(3) + veggies.shuffled().take(3)).forEach { item ->
            rounds.add(
                SortRoundItem(
                    id = "cs_fv_${item.id}",
                    promptUrdu = item.urdu,
                    ttsUrdu = item.ttsUrdu,
                    emoji = item.emoji,
                    drawableRes = item.drawableRes,
                    leftLabelUrdu = "سبزیاں 🥕",
                    rightLabelUrdu = "پھل 🥭",
                    isRightBasket = item.category == VocabCategory.FRUITS,
                    leftColorHex = 0xFF16A34A,
                    rightColorHex = 0xFFE11D48
                )
            )
        }
        // Round mix 2: Body parts vs Animals/Birds
        (body.shuffled().take(2) + animals.shuffled().take(2)).forEach { item ->
            rounds.add(
                SortRoundItem(
                    id = "cs_ba_${item.id}",
                    promptUrdu = item.urdu,
                    ttsUrdu = item.ttsUrdu,
                    emoji = item.emoji,
                    drawableRes = item.drawableRes,
                    leftLabelUrdu = "جانور و پرندے 🦁",
                    rightLabelUrdu = "جسم کے حصے ✋",
                    isRightBasket = item.category == VocabCategory.BODY_PARTS,
                    leftColorHex = 0xFFD97706,
                    rightColorHex = 0xFF1E88E5
                )
            )
        }
        // Round mix 3: Seasons vs Fruits
        (seasons.shuffled().take(2) + fruits.shuffled().take(1)).forEach { item ->
            rounds.add(
                SortRoundItem(
                    id = "cs_sf_${item.id}",
                    promptUrdu = item.urdu,
                    ttsUrdu = item.ttsUrdu,
                    emoji = item.emoji,
                    drawableRes = item.drawableRes,
                    leftLabelUrdu = "موسم 🌦️",
                    rightLabelUrdu = "پھل 🍎",
                    isRightBasket = item.category == VocabCategory.FRUITS,
                    leftColorHex = 0xFF7C3AED,
                    rightColorHex = 0xFFE11D48
                )
            )
        }
        return rounds.shuffled().take(10)
    }

    internal val countPickObjects: List<Pair<String, String>> = listOf(
        "🍎" to "سیب",
        "⭐" to "ستارے",
        "🦋" to "تتلیاں",
        "🌸" to "پھول",
        "🎈" to "غبارے",
        "🥭" to "آم",
        "🍓" to "اسٹرابیریز",
        "🐥" to "چوزے"
    )

    private val feminineCountItems = setOf("تتلیاں", "اسٹرابیریز")

    fun countPickPromptUrdu(itemNameUrdu: String): String {
        val quantifier = if (itemNameUrdu in feminineCountItems) "کتنی" else "کتنے"
        return "یہ $quantifier $itemNameUrdu ہیں؟"
    }

    fun countPickPromptRoman(itemNameUrdu: String): String {
        val quantifier = if (itemNameUrdu in feminineCountItems) "kitni" else "kitne"
        return "Yeh $quantifier ${com.example.audio.UrduPronunciationHelper.romanFallbackForWord(itemNameUrdu)} hain?"
    }

    fun buildCountAndPickDeck(): List<CountPickQuestion> {
        val objects = countPickObjects
        val palette = listOf(0xFF0F766E, 0xFFE11D48, 0xFF1E88E5, 0xFFD97706, 0xFF8E24AA, 0xFF16A34A)
        val numbers = QaidaRepository.urduNumbers

        return numbers.shuffled().take(8).mapIndexed { idx, target ->
            val obj = objects[idx % objects.size]
            val distractors = numbers.filter { it.count != target.count }.shuffled().take(3)
            CountPickQuestion(
                id = "cp_${target.count}",
                count = target.count,
                emoji = obj.first,
                itemNameUrdu = obj.second,
                options = (listOf(target) + distractors).shuffled(),
                correctItem = target,
                colorHex = palette[idx % palette.size]
            )
        }
    }
}
