package com.example.data

enum class LetterFamily(
    val titleUrdu: String,
    val colorHex: Long
) {
    ALIF("الف", 0xFFE53935),
    BAY("بے کا خاندان", 0xFF00897B),
    JEEM("جیم کا خاندان", 0xFFFB8C00),
    DAAL("دال کا خاندان", 0xFF8E24AA),
    RAY("رے کا خاندان", 0xFF1E88E5),
    SEEN("سین کا خاندان", 0xFF43A047),
    SWAAD("صواد کا خاندان", 0xFFD81B60),
    TOAY("طوئے کا خاندان", 0xFF5E35B1),
    AIN("عین کا خاندان", 0xFF039BE5),
    FAY_QAAF("فے اور قاف", 0xFFF4511E),
    KAAF_GAAF("کاف اور گاف", 0xFF00ACC1),
    NOON_GROUP("ل م ن و", 0xFF7CB342),
    YAY_GROUP("ہ ھ ء ی ے", 0xFFC0CA33)
}

data class QaidaWord(
    val urdu: String,
    val romanForTts: String,
    val english: String,
    val emoji: String,
    val drawableRes: Int? = null,
    val ttsUrdu: String = urdu
)

data class UrduLetter(
    val id: String,
    val char: String,
    val nameUrdu: String,
    val nameRomanForTts: String,
    val phonicSoundForTts: String,
    val urduHint: String,
    val family: LetterFamily,
    val colorHex: Long,
    val initialForm: String,
    val medialForm: String,
    val finalForm: String,
    val isSharartiNau: Boolean = false,
    val joinsLeft: Boolean = !isSharartiNau,
    val words: List<QaidaWord>,
    val strokeTipUrdu: String,
    val sampleSentenceUrdu: String = "",
    val sampleSentenceRomanForTts: String = "",
    val ttsNameUrdu: String = nameUrdu,
    val ttsPhonicUrdu: String = "${char}\u064E",
    val initialExampleUrdu: String = words.firstOrNull()?.urdu.orEmpty(),
    val medialExampleUrdu: String = "",
    val finalExampleUrdu: String = ""
) {
    /**
     * Authentic initial shape (شروع) using Zero-Width Joiner (\u200D) —
     * zero width, no hyphens, no tatweel dashes.
     */
    val displayInitialShape: String
        get() = when {
            initialForm.isNotEmpty() && initialForm != char -> initialForm
            !joinsLeft -> char
            else -> "${char}\u200D"
        }

    /**
     * Authentic medial shape (درمیان) using Zero-Width Joiner (\u200D).
     * Right-joining-only letters connect only from the right (\u200D + char).
     */
    val displayMedialShape: String
        get() = when {
            medialForm.isNotEmpty() && medialForm != char -> medialForm
            !joinsLeft -> "\u200D$char"
            else -> "\u200D${char}\u200D"
        }

    /**
     * Authentic final shape (آخر) using Zero-Width Joiner (\u200D).
     */
    val displayFinalShape: String
        get() = when {
            finalForm.isNotEmpty() && finalForm != char -> finalForm
            else -> "\u200D$char"
        }
}

data class BhaariLetter(
    val id: String,
    val baseChar: String,
    val combinedChar: String,
    val nameRomanForTts: String,
    val phonicSoundForTts: String,
    val exampleUrdu: String,
    val exampleRomanForTts: String,
    val exampleEnglish: String,
    val emoji: String,
    val colorHex: Long,
    val drawableRes: Int? = null,
    val ttsSyllableUrdu: String = "${combinedChar}\u064E",
    val exampleTtsUrdu: String = exampleUrdu
)

enum class HarkatType(
    val titleUrdu: String,
    val titleRomanForTts: String,
    val diacritic: String,
    val ruleUrdu: String,
    val romanSuffixForTts: String,
    val colorHex: Long,
    val positionNoteUrdu: String
) {
    ZABAR(
        titleUrdu = "زبر",
        titleRomanForTts = "Zabar",
        diacritic = "\u064E",
        ruleUrdu = "ہلکی سی اوپر کی آواز (اَ)",
        romanSuffixForTts = "a",
        colorHex = 0xFFE53935,
        positionNoteUrdu = "حرف کے اوپر لگتا ہے"
    ),
    ZER(
        titleUrdu = "زیر",
        titleRomanForTts = "Zer",
        diacritic = "\u0650",
        ruleUrdu = "ہلکی سی نیچے کی آواز (اِ)",
        romanSuffixForTts = "i",
        colorHex = 0xFF1E88E5,
        positionNoteUrdu = "حرف کے نیچے لگتا ہے"
    ),
    PESH(
        titleUrdu = "پیش",
        titleRomanForTts = "Pesh",
        diacritic = "\u064F",
        ruleUrdu = "ہونٹ گول کر کے آواز (اُ)",
        romanSuffixForTts = "u",
        colorHex = 0xFF43A047,
        positionNoteUrdu = "حرف کے اوپر گول نشان"
    )
}

data class HarkatBaseLetter(
    val char: String,
    val romanStemForTts: String,
    val nameUrdu: String,
    val nameRomanForTts: String,
    val zabarWordUrdu: String,
    val zabarWordRomanForTts: String,
    val zabarMeaning: String,
    val zerWordUrdu: String,
    val zerWordRomanForTts: String,
    val zerMeaning: String,
    val peshWordUrdu: String,
    val peshWordRomanForTts: String,
    val peshMeaning: String
)

enum class LongVowelType(
    val vowelChar: String,
    val titleUrdu: String,
    val soundHintUrdu: String,
    val romanSuffix: String,
    val colorHex: Long
) {
    ALIF("ا", "الف (ا)", "کھلی لمبی آواز — آ", "aa", 0xFFE53935),
    WAW("و", "واؤ (و)", "گول لمبی آواز — او", "o", 0xFF1E88E5),
    CHOTI_YAY("ی", "چھوٹی ی", "باریک لمبی آواز — ای", "ee", 0xFF00897B),
    BARI_YAY("ے", "بڑی ے", "چوڑی آواز — اے", "ay", 0xFFD97706)
}

data class LongVowelBaseLetter(
    val char: String,
    val nameUrdu: String,
    val romanStem: String,
    val alifWordUrdu: String,
    val alifWordTts: String,
    val alifWordRoman: String,
    val alifMeaning: String,
    val wawWordUrdu: String,
    val wawWordTts: String,
    val wawWordRoman: String,
    val wawMeaning: String,
    val chotiYayWordUrdu: String,
    val chotiYayWordTts: String,
    val chotiYayWordRoman: String,
    val chotiYayMeaning: String,
    val bariYayWordUrdu: String,
    val bariYayWordTts: String,
    val bariYayWordRoman: String,
    val bariYayMeaning: String
)

data class JorhTorhPuzzle(
    val id: String,
    val wordUrdu: String,
    val wordRomanForTts: String,
    val english: String,
    val emoji: String,
    val letters: List<String>,
    val syllabusTagUrdu: String,
    val colorHex: Long,
    val drawableRes: Int? = null,
    val ttsUrdu: String = wordUrdu
)

data class SentenceLesson(
    val id: String,
    val sentenceUrdu: String,
    val wordsUrdu: List<String>,
    val romanForTts: String,
    val english: String,
    val emoji: String,
    val colorHex: Long,
    val categoryUrdu: String = "روزمرہ",
    val drawableRes: Int? = null,
    val ttsUrdu: String = sentenceUrdu
)

data class AdabItem(
    val id: String,
    val urdu: String,
    val romanForTts: String,
    val english: String,
    val emoji: String,
    val lessonNoteUrdu: String,
    val colorHex: Long,
    val ttsUrdu: String = urdu
)

data class UrduNumberItem(
    val count: Int,
    val numeralUrdu: String,
    val wordUrdu: String,
    val ttsUrdu: String,
    val romanForTts: String,
    val english: String,
    val emoji: String,
    val colorHex: Long
)

data class UrduColorItem(
    val id: String,
    val nameUrdu: String,
    val ttsUrdu: String,
    val romanForTts: String,
    val english: String,
    val exampleUrdu: String,
    val exampleTtsUrdu: String,
    val emoji: String,
    val colorHex: Long
)

enum class QuizMode(val labelUrdu: String) {
    MIXED("ملا جلا"),
    HARKAAT("حرکات کی پہچان"),
    SHARARTI_NAU("آگے نہ جڑنے والے"),
    WORD_PAIRS("الفاظ کے جوڑے"),
    HAM_AWAAZ("ہم آواز"),
    MISSING_LETTER("خالی جگہ"),
    MEMORY_MATCH("جوڑا ملائیں"),
    SENTENCE_BUILDER("جملہ بنائیں"),
    CATEGORY_SORT("ٹوکری چھانٹیں"),
    COUNT_AND_PICK("گنو اور چنو")
}

enum class WordPairType(
    val titleUrdu: String,
    val firstLabelUrdu: String,
    val secondLabelUrdu: String,
    val colorHex: Long
) {
    WAHID_JAMA("واحد اور جمع", "واحد", "جمع", 0xFF0F766E),
    MUZAKKAR_MOANNAS("مذکر اور مؤنث", "مذکر", "مؤنث", 0xFF8E24AA),
    MUTAZAD("الفاظ ضد (الٹ)", "لفظ", "الٹ", 0xFFD97706)
}

data class WordPairItem(
    val id: String,
    val type: WordPairType,
    val firstUrdu: String,
    val secondUrdu: String,
    val firstTtsUrdu: String = firstUrdu,
    val secondTtsUrdu: String = secondUrdu,
    val romanHint: String = "",
    val emoji: String = "",
    val colorHex: Long = type.colorHex
)

data class RhymeFamily(
    val id: String,
    val endingLabelUrdu: String,
    val wordsUrdu: List<String>,
    val ttsWordsUrdu: List<String> = wordsUrdu,
    val colorHex: Long
)

enum class VocabCategory(
    val titleUrdu: String,
    val colorHex: Long
) {
    FRUITS("پھل", 0xFFE11D48),
    VEGETABLES("سبزیاں", 0xFF16A34A),
    BODY_PARTS("جسم کے حصے", 0xFF1E88E5),
    ANIMALS_BIRDS("جانور اور پرندے", 0xFFD97706),
    SEASONS("موسم", 0xFF7C3AED)
}

data class VocabItem(
    val id: String,
    val category: VocabCategory,
    val urdu: String,
    val ttsUrdu: String = urdu,
    val romanForTts: String = "",
    val english: String = "",
    val emoji: String = "",
    val colorHex: Long = category.colorHex,
    val drawableRes: Int? = null
)

data class ClozeQuestion(
    val id: String,
    val wordUrdu: String,
    val missingIndex: Int,
    val correctChar: String,
    val options: List<String>,
    val emoji: String = "",
    val drawableRes: Int? = null,
    val englishHint: String = "",
    val colorHex: Long = 0xFF0F766E
) {
    val maskedParts: List<String>
        get() = wordUrdu.mapIndexed { idx, c -> if (idx == missingIndex) "؟" else c.toString() }
}

data class QuizQuestion(
    val id: String,
    val promptUrdu: String,
    val promptHintEmoji: String,
    val spokenUrdu: String,
    val spokenPhonetic: String,
    val options: List<QuizOption>,
    val correctId: String,
    val promptHintDrawableRes: Int? = null,
    val promptShapeKind: ShapeKind? = null
)

data class QuizOption(
    val id: String,
    val displayUrdu: String,
    val englishHint: String,
    val emoji: String,
    val colorHex: Long,
    val drawableRes: Int? = null,
    val shapeKind: ShapeKind? = null
)

data class StoryLine(
    val urdu: String,
    val ttsUrdu: String = urdu,
    val romanForTts: String
)

data class StoryQuestion(
    val promptUrdu: String,
    val optionsUrdu: List<String>,
    val correctIndex: Int
)

data class StoryLesson(
    val id: String,
    val titleUrdu: String,
    val subtitleUrdu: String,
    val englishTitle: String,
    val emoji: String,
    val colorHex: Long,
    val lines: List<StoryLine>,
    val moralUrdu: String,
    val moralTtsUrdu: String = moralUrdu,
    val moralRomanForTts: String,
    val question: StoryQuestion? = null
)

data class UrduDayItem(
    val id: String,
    val orderNumberUrdu: String,
    val nameUrdu: String,
    val ttsUrdu: String,
    val romanForTts: String,
    val english: String,
    val colorHex: Long
)

enum class ShapeKind {
    CIRCLE,
    TRIANGLE,
    SQUARE,
    RECTANGLE,
    OVAL,
    STAR,
    CRESCENT,
    HEART
}

data class UrduShapeItem(
    val id: String,
    val kind: ShapeKind,
    val nameUrdu: String,
    val ttsUrdu: String,
    val romanForTts: String,
    val english: String,
    val hintUrdu: String,
    val ttsHintUrdu: String = hintUrdu,
    val colorHex: Long
)

