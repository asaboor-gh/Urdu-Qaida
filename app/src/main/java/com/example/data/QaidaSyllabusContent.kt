package com.example.data

import com.example.R

/**
 * Extended early-Urdu curriculum content inspired by KG and Grade 1 foundational syllabus:
 * - Wahid / Jama (Singular & Plural)
 * - Muzakkar / Moannas (Masculine & Feminine)
 * - Mutazad / Alfaaz Zid (Opposites)
 * - Ham-Awaaz Alfaaz (Rhyming word families)
 * - Everyday vocabulary: Fruits, Vegetables, Body Parts, Animals & Birds, Seasons
 * - Extended Urdu counting (11–20)
 * - Cloze / Missing-letter practice items
 */
object QaidaSyllabusContent {

    val wordPairs: List<WordPairItem> = listOf(
        // Wahid / Jama (Singular & Plural)
        WordPairItem("wj_kitab", WordPairType.WAHID_JAMA, "کتاب", "کتابیں", "کِتاب", "کِتابیں", "Kitaab - Kitaabein", "📘"),
        WordPairItem("wj_tara", WordPairType.WAHID_JAMA, "تارا", "تارے", "تارا", "تارے", "Taara - Taaray", "⭐"),
        WordPairItem("wj_joota", WordPairType.WAHID_JAMA, "جوتا", "جوتے", "جُوتا", "جُوتے", "Joota - Jootay", "👟"),
        WordPairItem("wj_pauda", WordPairType.WAHID_JAMA, "پودا", "پودے", "پودا", "پودے", "Pauda - Pauday", "🌱"),
        WordPairItem("wj_bacha", WordPairType.WAHID_JAMA, "بچہ", "بچے", "بَچّہ", "بَچّے", "Bachcha - Bachchay", "🧒"),
        WordPairItem("wj_ghora", WordPairType.WAHID_JAMA, "گھوڑا", "گھوڑے", "گھوڑا", "گھوڑے", "Ghora - Ghoray", "🐴"),
        WordPairItem("wj_chooha", WordPairType.WAHID_JAMA, "چوہا", "چوہے", "چُوہا", "چُوہے", "Chooha - Choohay", "🐭"),
        WordPairItem("wj_kela", WordPairType.WAHID_JAMA, "کیلا", "کیلے", "کیلا", "کیلے", "Kela - Kelay", "🍌"),
        WordPairItem("wj_darwaza", WordPairType.WAHID_JAMA, "دروازہ", "دروازے", "دَروازہ", "دَروازے", "Darwaza - Darwazay", "🚪"),
        WordPairItem("wj_baat", WordPairType.WAHID_JAMA, "بات", "باتیں", "بات", "باتیں", "Baat - Baatein", "💬"),

        // Muzakkar / Moannas (Masculine & Feminine)
        WordPairItem("mm_abba", WordPairType.MUZAKKAR_MOANNAS, "ابا", "امی", "اَبّا", "اَمّی", "Abba - Ammi", "👨‍👩‍👧"),
        WordPairItem("mm_larka", WordPairType.MUZAKKAR_MOANNAS, "لڑکا", "لڑکی", "لَڑکا", "لَڑکی", "Larka - Larki", "👧"),
        WordPairItem("mm_bhai", WordPairType.MUZAKKAR_MOANNAS, "بھائی", "بہن", "بھائی", "بَہَن", "Bhai - Behan", "🤝"),
        WordPairItem("mm_murgha", WordPairType.MUZAKKAR_MOANNAS, "مرغا", "مرغی", "مُرغا", "مُرغی", "Murgha - Murghi", "🐓"),
        WordPairItem("mm_bakra", WordPairType.MUZAKKAR_MOANNAS, "بکرا", "بکری", "بَکرا", "بَکری", "Bakra - Bakri", "🐐"),
        WordPairItem("mm_ghora", WordPairType.MUZAKKAR_MOANNAS, "گھوڑا", "گھوڑی", "گھوڑا", "گھوڑی", "Ghora - Ghori", "🐴"),
        WordPairItem("mm_sher", WordPairType.MUZAKKAR_MOANNAS, "شیر", "شیرنی", "شیر", "شیرنی", "Shair - Shairni", "🦁"),
        WordPairItem("mm_ustad", WordPairType.MUZAKKAR_MOANNAS, "استاد", "استانی", "اُستاد", "اُستانی", "Ustad - Ustani", "👩‍🏫"),
        WordPairItem("mm_dada", WordPairType.MUZAKKAR_MOANNAS, "دادا", "دادی", "دادا", "دادی", "Dada - Dadi", "👴"),
        WordPairItem("mm_nana", WordPairType.MUZAKKAR_MOANNAS, "نانا", "نانی", "نانا", "نانی", "Nana - Nani", "👵"),

        // Mutazad / Alfaaz Zid (Opposites)
        WordPairItem("mt_din", WordPairType.MUTAZAD, "دن", "رات", "دِن", "رات", "Din - Raat", "☀️"),
        WordPairItem("mt_bara", WordPairType.MUTAZAD, "بڑا", "چھوٹا", "بَڑا", "چھوٹا", "Bara - Chhota", "🐘"),
        WordPairItem("mt_oopar", WordPairType.MUTAZAD, "اوپر", "نیچے", "اوپَر", "نیچے", "Oopar - Neechay", "⬆️"),
        WordPairItem("mt_garam", WordPairType.MUTAZAD, "گرم", "ٹھنڈا", "گَرم", "ٹھَنڈا", "Garam - Thanda", "🔥"),
        WordPairItem("mt_naya", WordPairType.MUTAZAD, "نیا", "پرانا", "نَیا", "پُرانا", "Naya - Purana", "✨"),
        WordPairItem("mt_achha", WordPairType.MUTAZAD, "اچھا", "برا", "اَچّھا", "بُرا", "Achha - Bura", "😊"),
        WordPairItem("mt_khush", WordPairType.MUTAZAD, "خوش", "اداس", "خوش", "اُداس", "Khush - Udaas", "😄"),
        WordPairItem("mt_halka", WordPairType.MUTAZAD, "ہلکا", "بھاری", "ہَلکا", "بھاری", "Halka - Bhaari", "🪶"),
        WordPairItem("mt_tez", WordPairType.MUTAZAD, "تیز", "سست", "تیز", "سُست", "Tez - Sust", "🐇"),
        WordPairItem("mt_andar", WordPairType.MUTAZAD, "اندر", "باہر", "اَندَر", "باہَر", "Andar - Baahar", "🚪")
    )

    val rhymeFamilies: List<RhymeFamily> = listOf(
        RhymeFamily(
            id = "rf_aar",
            endingLabelUrdu = "آر",
            wordsUrdu = listOf("کار", "ہار", "بار", "تار"),
            colorHex = 0xFFE11D48
        ),
        RhymeFamily(
            id = "rf_aal",
            endingLabelUrdu = "آل",
            wordsUrdu = listOf("بال", "جال", "دال", "لال"),
            colorHex = 0xFF0F766E
        ),
        RhymeFamily(
            id = "rf_aan",
            endingLabelUrdu = "آن",
            wordsUrdu = listOf("کان", "نان", "جان", "مان"),
            colorHex = 0xFF1E88E5
        ),
        RhymeFamily(
            id = "rf_aam",
            endingLabelUrdu = "آم",
            wordsUrdu = listOf("آم", "نام", "کام", "شام"),
            colorHex = 0xFFD97706
        ),
        RhymeFamily(
            id = "rf_or",
            endingLabelUrdu = "ور",
            wordsUrdu = listOf("مور", "شور", "زور", "ڈور"),
            colorHex = 0xFF8E24AA
        ),
        RhymeFamily(
            id = "rf_ail",
            endingLabelUrdu = "یل",
            wordsUrdu = listOf("ریل", "تیل", "کھیل", "جھیل"),
            colorHex = 0xFF16A34A
        )
    )

    val vocabItems: List<VocabItem> = listOf(
        // Fruits (پھل)
        VocabItem("fr_aam", VocabCategory.FRUITS, "آم", "آم", "Aam", "Mango", "🥭"),
        VocabItem("fr_kela", VocabCategory.FRUITS, "کیلا", "کیلا", "Kela", "Banana", "🍌"),
        VocabItem("fr_seb", VocabCategory.FRUITS, "سیب", "سیب", "Saib", "Apple", "🍎"),
        VocabItem("fr_anar", VocabCategory.FRUITS, "انار", "اَنار", "Anaar", "Pomegranate", "", drawableRes = R.drawable.ic_pomegranate),
        VocabItem("fr_angoor", VocabCategory.FRUITS, "انگور", "اَنگور", "Angoor", "Grapes", "🍇"),
        VocabItem("fr_malta", VocabCategory.FRUITS, "مالٹا", "مالٹا", "Malta", "Orange", "🍊"),
        VocabItem("fr_tarbooz", VocabCategory.FRUITS, "تربوز", "تَربوز", "Tarbooz", "Watermelon", "🍉"),
        VocabItem("fr_amrood", VocabCategory.FRUITS, "امرود", "اَمرود", "Amrood", "Guava", "🍐"),

        // Vegetables (سبزیاں)
        VocabItem("vg_aaloo", VocabCategory.VEGETABLES, "آلو", "آلو", "Aaloo", "Potato", "🥔"),
        VocabItem("vg_piyaaz", VocabCategory.VEGETABLES, "پیاز", "پِیاز", "Piyaaz", "Onion", "🧅"),
        VocabItem("vg_tamatar", VocabCategory.VEGETABLES, "ٹماٹر", "ٹَماٹَر", "Tamaatar", "Tomato", "🍅"),
        VocabItem("vg_matar", VocabCategory.VEGETABLES, "مٹر", "مَٹَر", "Matar", "Peas", "🫛"),
        VocabItem("vg_gajar", VocabCategory.VEGETABLES, "گاجر", "گاجَر", "Gaajar", "Carrot", "🥕"),
        VocabItem("vg_palak", VocabCategory.VEGETABLES, "پالک", "پالَک", "Paalak", "Spinach", "🥬"),
        VocabItem("vg_kheera", VocabCategory.VEGETABLES, "کھیرا", "کھیرا", "Kheera", "Cucumber", "🥒"),
        VocabItem("vg_gobhi", VocabCategory.VEGETABLES, "گوبھی", "گوبھی", "Gobhi", "Broccoli", "🥦"),

        // Body Parts (جسم کے حصے)
        VocabItem("bd_sar", VocabCategory.BODY_PARTS, "سر", "سَر", "Sar", "Head", "🧑"),
        VocabItem("bd_aankh", VocabCategory.BODY_PARTS, "آنکھ", "آنکھ", "Aankh", "Eye", "👁️"),
        VocabItem("bd_kaan", VocabCategory.BODY_PARTS, "کان", "کان", "Kaan", "Ear", "👂"),
        VocabItem("bd_naak", VocabCategory.BODY_PARTS, "ناک", "ناک", "Naak", "Nose", "👃"),
        VocabItem("bd_munh", VocabCategory.BODY_PARTS, "منہ", "مُوں", "Moonh", "Mouth", "👄"),
        VocabItem("bd_haath", VocabCategory.BODY_PARTS, "ہاتھ", "ہاتھ", "Haath", "Hand", "✋"),
        VocabItem("bd_paon", VocabCategory.BODY_PARTS, "پاؤں", "پاؤں", "Paon", "Foot", "🦶"),
        VocabItem("bd_daant", VocabCategory.BODY_PARTS, "دانت", "دانت", "Daant", "Tooth", "🦷"),

        // Animals & Birds (جانور اور پرندے)
        VocabItem("an_gae", VocabCategory.ANIMALS_BIRDS, "گائے", "گائے", "Gae", "Cow", "🐄"),
        VocabItem("an_bakri", VocabCategory.ANIMALS_BIRDS, "بکری", "بَکری", "Bakri", "Goat", "🐐"),
        VocabItem("an_billi", VocabCategory.ANIMALS_BIRDS, "بلی", "بِلّی", "Billi", "Cat", "🐱"),
        VocabItem("an_ghora", VocabCategory.ANIMALS_BIRDS, "گھوڑا", "گھوڑا", "Ghora", "Horse", "🐴"),
        VocabItem("an_sher", VocabCategory.ANIMALS_BIRDS, "شیر", "شیر", "Shair", "Lion", "🦁"),
        VocabItem("an_haathi", VocabCategory.ANIMALS_BIRDS, "ہاتھی", "ہاتھی", "Haathi", "Elephant", "🐘"),
        VocabItem("an_chiriya", VocabCategory.ANIMALS_BIRDS, "چڑیا", "چِڑِیا", "Chiriya", "Sparrow", "🐦"),
        VocabItem("an_tota", VocabCategory.ANIMALS_BIRDS, "طوطا", "طوطا", "Tota", "Parrot", "🦜"),
        VocabItem("an_mor", VocabCategory.ANIMALS_BIRDS, "مور", "مور", "Mor", "Peacock", "🦚"),
        VocabItem("an_kabootar", VocabCategory.ANIMALS_BIRDS, "کبوتر", "کَبوتَر", "Kabootar", "Pigeon", "🕊️"),

        // Seasons (موسم)
        VocabItem("sn_garmi", VocabCategory.SEASONS, "گرمی", "گَرمی", "Garmi", "Summer", "☀️"),
        VocabItem("sn_sardi", VocabCategory.SEASONS, "سردی", "سَردی", "Sardi", "Winter", "❄️"),
        VocabItem("sn_bahar", VocabCategory.SEASONS, "بہار", "بَہار", "Bahaar", "Spring", "🌸"),
        VocabItem("sn_khizaan", VocabCategory.SEASONS, "خزاں", "خِزاں", "Khizaan", "Autumn", "🍂")
    )

    val extendedUrduNumbers: List<UrduNumberItem> = listOf(
        UrduNumberItem(11, "۱۱", "گیارہ", "گیارہ", "Gyaarah", "Eleven", "⭐", 0xFF0F766E),
        UrduNumberItem(12, "۱۲", "بارہ", "بارہ", "Baarah", "Twelve", "🌙", 0xFF1E88E5),
        UrduNumberItem(13, "۱۳", "تیرہ", "تیرہ", "Terah", "Thirteen", "🦋", 0xFF8E24AA),
        UrduNumberItem(14, "۱۴", "چودہ", "چودہ", "Chaudah", "Fourteen", "🌸", 0xFFE11D48),
        UrduNumberItem(15, "۱۵", "پندرہ", "پَندرہ", "Pandrah", "Fifteen", "🍎", 0xFF16A34A),
        UrduNumberItem(16, "۱۶", "سولہ", "سولہ", "Solah", "Sixteen", "🍓", 0xFFD97706),
        UrduNumberItem(17, "۱۷", "سترہ", "سَترہ", "Satrah", "Seventeen", "🎈", 0xFF00ACC1),
        UrduNumberItem(18, "۱۸", "اٹھارہ", "اَٹھارہ", "Athaarah", "Eighteen", "🐝", 0xFF5E35B1),
        UrduNumberItem(19, "۱۹", "انیس", "اُنّیس", "Unnees", "Nineteen", "🌼", 0xFFF4511E),
        UrduNumberItem(20, "۲۰", "بیس", "بیس", "Bees", "Twenty", "🏆", 0xFF0284C7)
    )

    fun generateWordPairQuizQuestions(filterType: WordPairType? = null): List<QuizQuestion> {
        val pool = if (filterType == null) wordPairs else wordPairs.filter { it.type == filterType }
        return pool.shuffled().take(10).map { pair ->
            val sameType = wordPairs.filter { it.type == pair.type && it.id != pair.id }
            val distractors = sameType.shuffled().take(3)
            val promptLabel = when (pair.type) {
                WordPairType.WAHID_JAMA -> "«${pair.firstUrdu}» کی جمع کیا ہے؟"
                WordPairType.MUZAKKAR_MOANNAS -> "«${pair.firstUrdu}» کا مؤنث کیا ہے؟"
                WordPairType.MUTAZAD -> "«${pair.firstUrdu}» کا الٹ کیا ہے؟"
            }
            val options = (listOf(pair) + distractors).shuffled().map { item ->
                QuizOption(
                    id = item.id,
                    displayUrdu = item.secondUrdu,
                    englishHint = "",
                    emoji = item.emoji,
                    colorHex = item.colorHex
                )
            }
            QuizQuestion(
                id = "wp_${pair.id}",
                promptUrdu = promptLabel,
                promptHintEmoji = pair.emoji,
                spokenUrdu = "${pair.firstTtsUrdu}، ${pair.secondTtsUrdu}",
                spokenPhonetic = pair.romanHint,
                options = options,
                correctId = pair.id
            )
        }
    }

    fun generateHamAwaazQuizQuestions(): List<QuizQuestion> {
        val questions = mutableListOf<QuizQuestion>()
        rhymeFamilies.shuffled().forEach { family ->
            val indices = family.wordsUrdu.indices.shuffled()
            val promptIdx = indices[0]
            val targetIdx = indices[1]
            val promptWord = family.wordsUrdu[promptIdx]
            val promptTts = family.ttsWordsUrdu.getOrElse(promptIdx) { promptWord }
            val targetWord = family.wordsUrdu[targetIdx]
            val otherWords = rhymeFamilies
                .filter { it.id != family.id }
                .flatMap { it.wordsUrdu }
                .shuffled()
                .take(3)

            val options = buildList {
                add(QuizOption(id = "ok_${family.id}_$targetWord", displayUrdu = targetWord, englishHint = "", emoji = "🎵", colorHex = family.colorHex))
                otherWords.forEachIndexed { idx, w ->
                    add(QuizOption(id = "no_${family.id}_$idx", displayUrdu = w, englishHint = "", emoji = "✨", colorHex = family.colorHex))
                }
            }.shuffled()

            questions.add(
                QuizQuestion(
                    id = "ha_${family.id}",
                    promptUrdu = "«$promptWord» کا ہم آواز لفظ چنیں",
                    promptHintEmoji = "🎶",
                    spokenUrdu = promptTts,
                    spokenPhonetic = promptWord,
                    options = options,
                    correctId = "ok_${family.id}_$targetWord"
                )
            )
        }
        return questions
    }

    private val distractorChars = listOf("ا", "ب", "پ", "ت", "ج", "چ", "د", "ر", "س", "ک", "ل", "م", "ن", "و", "ہ", "ی")

    fun generateClozeQuestions(): List<ClozeQuestion> {
        val seedItems = listOf(
            Triple("انار", 1, "Pomegranate") to ("" to R.drawable.ic_pomegranate),
            Triple("بادل", 2, "Cloud") to ("☁️" to null),
            Triple("تتلی", 0, "Butterfly") to ("🦋" to null),
            Triple("کتاب", 2, "Book") to ("📘" to null),
            Triple("مچھلی", 1, "Fish") to ("🐟" to null),
            Triple("سورج", 0, "Sun") to ("☀️" to null),
            Triple("گاجر", 2, "Carrot") to ("🥕" to null),
            Triple("طوطا", 0, "Parrot") to ("🦜" to null),
            Triple("انگور", 3, "Grapes") to ("🍇" to null),
            Triple("درخت", 1, "Tree") to ("🌳" to null)
        )
        val palette = listOf(0xFF0F766E, 0xFF1E88E5, 0xFFD97706, 0xFFE11D48, 0xFF8E24AA, 0xFF16A34A)
        return seedItems.shuffled().mapIndexed { idx, (wordTriple, visual) ->
            val (word, missingIdx, hint) = wordTriple
            val correctChar = word[missingIdx].toString()
            val others = distractorChars.filter { it != correctChar }.shuffled().take(3)
            ClozeQuestion(
                id = "cloze_$idx",
                wordUrdu = word,
                missingIndex = missingIdx,
                correctChar = correctChar,
                options = (listOf(correctChar) + others).shuffled(),
                emoji = visual.first,
                drawableRes = visual.second,
                englishHint = hint,
                colorHex = palette[idx % palette.size]
            )
        }
    }
}
