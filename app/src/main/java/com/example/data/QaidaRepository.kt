package com.example.data

import com.example.R

object QaidaRepository {

    val letters: List<UrduLetter> = listOf(
        UrduLetter(
            id = "alif",
            char = "ا",
            nameUrdu = "الف",
            ttsNameUrdu = "اَلِف",
            nameRomanForTts = "Alif",
            phonicSoundForTts = "Uh",
            ttsPhonicUrdu = "اَ",
            urduHint = "سیدھا کھڑا حرف — بالکل ایک لکیر جیسا",
            family = LetterFamily.ALIF,
            colorHex = 0xFFE53935,
            initialForm = "ا",
            medialForm = "\u200Dا",
            finalForm = "\u200Dا",
            isSharartiNau = true,
            joinsLeft = false,
            words = listOf(
                QaidaWord("انار", "Uh-naar", "Pomegranate", "", R.drawable.ic_pomegranate, ttsUrdu = "اَنار"),
                QaidaWord("انگور", "Ung-goor", "Grapes", "🍇", ttsUrdu = "اَنگور"),
                QaidaWord("اللہ", "Allah", "Allah", "", ttsUrdu = "اللہ")
            ),
            initialExampleUrdu = "انار",
            medialExampleUrdu = "کتاب",
            finalExampleUrdu = "تارا",
            strokeTipUrdu = "اوپر سے نیچے ایک سیدھی لکیر کھینچیں!",
            sampleSentenceUrdu = "انار میٹھا اور مزیدار ہے۔",
            sampleSentenceRomanForTts = "Anar meetha aur mazedar hai"
        ),
        UrduLetter(
            id = "alif_madd",
            char = "آ",
            nameUrdu = "الف مد آ",
            ttsNameUrdu = "اَلِف مَد آ",
            nameRomanForTts = "Alif Madd Aa",
            phonicSoundForTts = "Aaaa",
            ttsPhonicUrdu = "آ",
            urduHint = "الف کے اوپر مد — لمبی «آ» کی آواز",
            family = LetterFamily.ALIF,
            colorHex = 0xFFD32F2F,
            initialForm = "آ",
            medialForm = "\u200Dآ",
            finalForm = "\u200Dآ",
            isSharartiNau = false,
            joinsLeft = false,
            words = listOf(
                QaidaWord("آم", "Aam", "Mango", "🥭", ttsUrdu = "آم"),
                QaidaWord("آگ", "Aag", "Fire", "🔥", ttsUrdu = "آگ"),
                QaidaWord("آسمان", "Aas-maan", "Sky", "🌤️", ttsUrdu = "آسمان"),
                QaidaWord("آلو", "Aa-loo", "Potato", "🥔", ttsUrdu = "آلو")
            ),
            initialExampleUrdu = "آم",
            medialExampleUrdu = "قرآن",
            finalExampleUrdu = "آیا",
            strokeTipUrdu = "اوپر سے نیچے سیدھی لکیر بنائیں اور اوپر لہر جیسا مد (ٓ) لگائیں!",
            sampleSentenceUrdu = "میٹھا آم گرمیوں کا مزیدار پھل ہے۔",
            sampleSentenceRomanForTts = "Meetha aam garmiyon ka mazedar phal hai"
        ),
        UrduLetter(
            id = "bay",
            char = "ب",
            nameUrdu = "بے",
            ttsNameUrdu = "بے",
            nameRomanForTts = "Bay",
            phonicSoundForTts = "Buh",
            ttsPhonicUrdu = "بَ",
            urduHint = "نیچے ۱ نقطہ",
            family = LetterFamily.BAY,
            colorHex = 0xFF00897B,
            initialForm = "ب\u200D",
            medialForm = "\u200Dب\u200D",
            finalForm = "\u200Dب",
            words = listOf(
                QaidaWord("بکری", "Bak-ree", "Goat", "🐐", ttsUrdu = "بَکری"),
                QaidaWord("بطخ", "But-takh", "Duck", "🦆", ttsUrdu = "بَطَخ"),
                QaidaWord("بستہ", "Bas-ta", "School Bag", "🎒", ttsUrdu = "بَستہ")
            ),
            initialExampleUrdu = "بکری",
            medialExampleUrdu = "کبوتر",
            finalExampleUrdu = "سیب",
            strokeTipUrdu = "دائیں سے بائیں کشتی بنائیں اور نیچے ۱ نقطہ لگائیں۔",
            sampleSentenceUrdu = "بکری ہری گھاس کھاتی ہے۔",
            sampleSentenceRomanForTts = "Bakri hari ghaas khaati hai"
        ),
        UrduLetter(
            id = "pay",
            char = "پ",
            nameUrdu = "پے",
            ttsNameUrdu = "پے",
            nameRomanForTts = "Pay",
            phonicSoundForTts = "Puh",
            ttsPhonicUrdu = "پَ",
            urduHint = "نیچے ۳ نقطے",
            family = LetterFamily.BAY,
            colorHex = 0xFF00ACC1,
            initialForm = "پ\u200D",
            medialForm = "\u200Dپ\u200D",
            finalForm = "\u200Dپ",
            words = listOf(
                QaidaWord("پتہ", "Pat-ta", "Leaf", "🍃", ttsUrdu = "پَتّہ"),
                QaidaWord("پانی", "Paa-ni", "Water", "💧", ttsUrdu = "پانی"),
                QaidaWord("پنسل", "Pen-cil", "Pencil", "✏️", ttsUrdu = "پِنسِل")
            ),
            initialExampleUrdu = "پانی",
            medialExampleUrdu = "ناشپاتی",
            finalExampleUrdu = "سانپ",
            strokeTipUrdu = "دائیں سے بائیں کشتی بنائیں اور نیچے ۳ نقطے لگائیں۔",
            sampleSentenceUrdu = "پانی صاف پینا چاہیے۔",
            sampleSentenceRomanForTts = "Paani saaf peena chahiye"
        ),
        UrduLetter(
            id = "tay",
            char = "ت",
            nameUrdu = "تے",
            ttsNameUrdu = "تے",
            nameRomanForTts = "Tay",
            phonicSoundForTts = "Tuh",
            ttsPhonicUrdu = "تَ",
            urduHint = "کشتی کے اندر ۲ نقطے",
            family = LetterFamily.BAY,
            colorHex = 0xFF26A69A,
            initialForm = "ت\u200D",
            medialForm = "\u200Dت\u200D",
            finalForm = "\u200Dت",
            words = listOf(
                QaidaWord("تتلی", "Tit-lee", "Butterfly", "🦋", ttsUrdu = "تِتلی"),
                QaidaWord("تربوز", "Tar-booz", "Watermelon", "🍉", ttsUrdu = "تَربوز"),
                QaidaWord("تارا", "Taa-ra", "Star", "⭐", ttsUrdu = "تارا")
            ),
            initialExampleUrdu = "تتلی",
            medialExampleUrdu = "کتاب",
            finalExampleUrdu = "درخت",
            strokeTipUrdu = "کشتی بنا کر اس کے اندر اوپر ۲ نقطے لگائیں۔",
            sampleSentenceUrdu = "تتلی پھول پر بیٹھی ہے۔",
            sampleSentenceRomanForTts = "Titli phool par baithi hai"
        ),
        UrduLetter(
            id = "ttay",
            char = "ٹ",
            nameUrdu = "ٹے",
            ttsNameUrdu = "ٹے",
            nameRomanForTts = "Ttay",
            phonicSoundForTts = "Tta",
            ttsPhonicUrdu = "ٹَ",
            urduHint = "کشتی کے اوپر چھوٹی سی ط کی ٹوپی",
            family = LetterFamily.BAY,
            colorHex = 0xFF00796B,
            initialForm = "ٹ\u200D",
            medialForm = "\u200Dٹ\u200D",
            finalForm = "\u200Dٹ",
            words = listOf(
                QaidaWord("ٹماٹر", "Ta-maa-tar", "Tomato", "🍅", ttsUrdu = "ٹَماٹَر"),
                QaidaWord("ٹوپی", "To-pee", "Cap", "🧢", ttsUrdu = "ٹوپی"),
                QaidaWord("ٹوکری", "Tok-ree", "Basket", "🧺", ttsUrdu = "ٹوکری")
            ),
            initialExampleUrdu = "ٹوپی",
            medialExampleUrdu = "لٹو",
            finalExampleUrdu = "ٹکٹ",
            strokeTipUrdu = "کشتی بنائیں اور اس کے اوپر چھوٹی سی ط کی ٹوپی رکھیں۔",
            sampleSentenceUrdu = "ٹماٹر لال اور تازہ ہے۔",
            sampleSentenceRomanForTts = "Tamatar laal aur taza hai"
        ),
        UrduLetter(
            id = "say",
            char = "ث",
            nameUrdu = "ثے",
            ttsNameUrdu = "ثے",
            nameRomanForTts = "Say",
            phonicSoundForTts = "Suh",
            ttsPhonicUrdu = "ثَ",
            urduHint = "کشتی کے اوپر ۳ نقطے",
            family = LetterFamily.BAY,
            colorHex = 0xFF2E7D32,
            initialForm = "ث\u200D",
            medialForm = "\u200Dث\u200D",
            finalForm = "\u200Dث",
            words = listOf(
                QaidaWord("ثمر", "Sa-mar", "Fruits", "🧺", ttsUrdu = "ثَمَر"),
                QaidaWord("ثابت", "Saa-bit", "Solid / Whole", "💎", ttsUrdu = "ثابِت"),
                QaidaWord("ثواب", "Sa-waab", "Good Deed Reward", "🌟", ttsUrdu = "ثَواب")
            ),
            initialExampleUrdu = "ثمر",
            medialExampleUrdu = "مثال",
            finalExampleUrdu = "بحث",
            strokeTipUrdu = "کشتی بنائیں اور اوپر تکون کی طرح ۳ نقطے لگائیں۔",
            sampleSentenceUrdu = "باغ میں میٹھے ثمر لگے ہیں۔",
            sampleSentenceRomanForTts = "Baagh mein meethe samar lagay hain"
        ),
        UrduLetter(
            id = "jeem",
            char = "ج",
            nameUrdu = "جیم",
            ttsNameUrdu = "جیم",
            nameRomanForTts = "Jeem",
            phonicSoundForTts = "Juh",
            ttsPhonicUrdu = "جَ",
            urduHint = "پیٹ میں ۱ نقطہ",
            family = LetterFamily.JEEM,
            colorHex = 0xFFFB8C00,
            initialForm = "ج\u200D",
            medialForm = "\u200Dج\u200D",
            finalForm = "\u200Dج",
            words = listOf(
                QaidaWord("جوتا", "Joo-ta", "Shoe", "👟", ttsUrdu = "جُوتا"),
                QaidaWord("جہاز", "Ja-haaz", "Aeroplane", "✈️", ttsUrdu = "جَہاز"),
                QaidaWord("جال", "Jaal", "Net", "🕸️", ttsUrdu = "جال")
            ),
            initialExampleUrdu = "جہاز",
            medialExampleUrdu = "مسجد",
            finalExampleUrdu = "حج",
            strokeTipUrdu = "چھوٹی سی چھت بنا کر نیچے گول پیٹ گھمائیں اور بیچ میں ۱ نقطہ رکھیں۔",
            sampleSentenceUrdu = "جہاز بادلوں میں اڑتا ہے۔",
            sampleSentenceRomanForTts = "Jahaz baadlon mein urhta hai"
        ),
        UrduLetter(
            id = "chay",
            char = "چ",
            nameUrdu = "چے",
            ttsNameUrdu = "چے",
            nameRomanForTts = "Chay",
            phonicSoundForTts = "Chuh",
            ttsPhonicUrdu = "چَ",
            urduHint = "پیٹ میں ۳ نقطے",
            family = LetterFamily.JEEM,
            colorHex = 0xFFF57C00,
            initialForm = "چ\u200D",
            medialForm = "\u200Dچ\u200D",
            finalForm = "\u200Dچ",
            words = listOf(
                QaidaWord("چاند", "Chahnd", "Moon", "🌙", ttsUrdu = "چاند"),
                QaidaWord("چڑیا", "Chi-ri-ya", "Sparrow", "🐦", ttsUrdu = "چِڑِیا"),
                QaidaWord("چابی", "Chaa-bee", "Key", "🔑", ttsUrdu = "چابی")
            ),
            initialExampleUrdu = "چاند",
            medialExampleUrdu = "مچھلی",
            finalExampleUrdu = "سچ",
            strokeTipUrdu = "جیم جیسی شکل بنائیں اور پیٹ میں ۳ نقطے لگائیں۔",
            sampleSentenceUrdu = "چاند رات کو چمکتا ہے۔",
            sampleSentenceRomanForTts = "Chaand raat ko chamakta hai"
        ),
        UrduLetter(
            id = "hay_badi",
            char = "ح",
            nameUrdu = "حے",
            ttsNameUrdu = "حے",
            nameRomanForTts = "Hay",
            phonicSoundForTts = "Hah",
            ttsPhonicUrdu = "حَ",
            urduHint = "بالکل خالی — کوئی نقطہ نہیں",
            family = LetterFamily.JEEM,
            colorHex = 0xFFEF6C00,
            initialForm = "ح\u200D",
            medialForm = "\u200Dح\u200D",
            finalForm = "\u200Dح",
            words = listOf(
                QaidaWord("حلوہ", "Hal-wa", "Sweet Dish", "🍮", ttsUrdu = "حَلوہ"),
                QaidaWord("حج", "Hajj", "Pilgrimage", "🕋", ttsUrdu = "حَج"),
                QaidaWord("حوض", "Hauz", "Fountain", "⛲", ttsUrdu = "حوض")
            ),
            initialExampleUrdu = "حلوہ",
            medialExampleUrdu = "محل",
            finalExampleUrdu = "صبح",
            strokeTipUrdu = "جیم جیسی گولائی بنائیں مگر کوئی نقطہ نہ لگائیں۔",
            sampleSentenceUrdu = "امی جان نے میٹھا حلوہ بنایا۔",
            sampleSentenceRomanForTts = "Ammi jaan ne meetha halwa banaya"
        ),
        UrduLetter(
            id = "khay",
            char = "خ",
            nameUrdu = "خے",
            ttsNameUrdu = "خے",
            nameRomanForTts = "Khay",
            phonicSoundForTts = "Khuh",
            ttsPhonicUrdu = "خَ",
            urduHint = "سر کے اوپر ۱ نقطہ",
            family = LetterFamily.JEEM,
            colorHex = 0xFFE65100,
            initialForm = "خ\u200D",
            medialForm = "\u200Dخ\u200D",
            finalForm = "\u200Dخ",
            words = listOf(
                QaidaWord("خرگوش", "Khar-gosh", "Rabbit", "🐇", ttsUrdu = "خَرگوش"),
                QaidaWord("خوبانی", "Khoo-baa-nee", "Apricot", "🍑", ttsUrdu = "خُوبانی"),
                QaidaWord("خط", "Khat", "Letter", "✉️", ttsUrdu = "خَط")
            ),
            initialExampleUrdu = "خرگوش",
            medialExampleUrdu = "نخلستان",
            finalExampleUrdu = "بطخ",
            strokeTipUrdu = "ح جیسی شکل بنا کر اوپر ۱ نقطہ لگائیں۔",
            sampleSentenceUrdu = "خرگوش گاجر شوق سے کھاتا ہے۔",
            sampleSentenceRomanForTts = "Khargosh gaajar shouq se khaata hai"
        ),
        UrduLetter(
            id = "daal",
            char = "د",
            nameUrdu = "دال",
            ttsNameUrdu = "دال",
            nameRomanForTts = "Daal",
            phonicSoundForTts = "Duh",
            ttsPhonicUrdu = "دَ",
            urduHint = "کھلی چونچ جیسی گولائی",
            family = LetterFamily.DAAL,
            colorHex = 0xFF8E24AA,
            initialForm = "د",
            medialForm = "\u200Dد",
            finalForm = "\u200Dد",
            isSharartiNau = true,
            joinsLeft = false,
            words = listOf(
                QaidaWord("درخت", "Da-rakht", "Tree", "🌳", ttsUrdu = "دَرَخت"),
                QaidaWord("دعا", "Du-aa", "Prayer", "🤲", ttsUrdu = "دُعا"),
                QaidaWord("دودھ", "Doodh", "Milk", "🥛", ttsUrdu = "دُودھ")
            ),
            initialExampleUrdu = "درخت",
            medialExampleUrdu = "بادل",
            finalExampleUrdu = "چاند",
            strokeTipUrdu = "اوپر سے نیچے بائیں طرف ہلکی سی گولائی موڑیں۔",
            sampleSentenceUrdu = "درخت ہمیں سایہ اور پھل دیتے ہیں۔",
            sampleSentenceRomanForTts = "Darakht hamein saya aur phal detay hain"
        ),
        UrduLetter(
            id = "ddaal",
            char = "ڈ",
            nameUrdu = "ڈال",
            ttsNameUrdu = "ڈال",
            nameRomanForTts = "Ddaal",
            phonicSoundForTts = "Dda",
            ttsPhonicUrdu = "ڈَ",
            urduHint = "دال کے اوپر چھوٹی سی ط کی ٹوپی",
            family = LetterFamily.DAAL,
            colorHex = 0xFF7B1FA2,
            initialForm = "ڈ",
            medialForm = "\u200Dڈ",
            finalForm = "\u200Dڈ",
            isSharartiNau = true,
            joinsLeft = false,
            words = listOf(
                QaidaWord("ڈبہ", "Dab-ba", "Box", "📦", ttsUrdu = "ڈَبّہ"),
                QaidaWord("ڈول", "Dol", "Bucket", "🪣", ttsUrdu = "ڈول"),
                QaidaWord("ڈرم", "Drum", "Drum", "🥁", ttsUrdu = "ڈرَم")
            ),
            initialExampleUrdu = "ڈبہ",
            medialExampleUrdu = "جھنڈا",
            finalExampleUrdu = "ٹھنڈ",
            strokeTipUrdu = "دال لکھ کر اوپر چھوٹی سی ط کی ٹوپی رکھیں۔",
            sampleSentenceUrdu = "ڈبے میں میرے کھلونے ہیں۔",
            sampleSentenceRomanForTts = "Dabbay mein mere khilone hain"
        ),
        UrduLetter(
            id = "zaal",
            char = "ذ",
            nameUrdu = "ذال",
            ttsNameUrdu = "ذال",
            nameRomanForTts = "Zaal",
            phonicSoundForTts = "Zuh",
            ttsPhonicUrdu = "ذَ",
            urduHint = "دال کے اوپر ۱ نقطہ",
            family = LetterFamily.DAAL,
            colorHex = 0xFF6A1B9A,
            initialForm = "ذ",
            medialForm = "\u200Dذ",
            finalForm = "\u200Dذ",
            isSharartiNau = true,
            joinsLeft = false,
            words = listOf(
                QaidaWord("ذرہ", "Zar-ra", "Particle", "✨", ttsUrdu = "ذَرّہ"),
                QaidaWord("ذہین", "Za-heen", "Smart", "🧠", ttsUrdu = "ذَہین"),
                QaidaWord("ذائقہ", "Zaa-i-qa", "Taste", "🍓", ttsUrdu = "ذائِقہ")
            ),
            initialExampleUrdu = "ذہین",
            medialExampleUrdu = "مذہب",
            finalExampleUrdu = "کاغذ",
            strokeTipUrdu = "دال لکھ کر اس کے اوپر ۱ نقطہ لگائیں۔",
            sampleSentenceUrdu = "احمد ایک ذہین طالب علم ہے۔",
            sampleSentenceRomanForTts = "Ahmad aik zaheen taalib ilm hai"
        ),
        UrduLetter(
            id = "ray",
            char = "ر",
            nameUrdu = "رے",
            ttsNameUrdu = "رے",
            nameRomanForTts = "Ray",
            phonicSoundForTts = "Ruh",
            ttsPhonicUrdu = "رَ",
            urduHint = "پھسلن پٹی جیسا حرف",
            family = LetterFamily.RAY,
            colorHex = 0xFF1E88E5,
            initialForm = "ر",
            medialForm = "\u200Dر",
            finalForm = "\u200Dر",
            isSharartiNau = true,
            joinsLeft = false,
            words = listOf(
                QaidaWord("ریل گاڑی", "Rail Gaa-dee", "Train", "🚂", ttsUrdu = "ریل گاڑی"),
                QaidaWord("رسی", "Ras-see", "Rope", "🪢", ttsUrdu = "رَسّی"),
                QaidaWord("روٹی", "Ro-tee", "Bread", "🫓", ttsUrdu = "روٹی")
            ),
            initialExampleUrdu = "روٹی",
            medialExampleUrdu = "برف",
            finalExampleUrdu = "گھر",
            strokeTipUrdu = "تھوڑا سیدھا نیچے آ کر بائیں طرف پھسل جائیں۔",
            sampleSentenceUrdu = "ریل گاڑی پٹری پر چلتی ہے۔",
            sampleSentenceRomanForTts = "Rail gaadi patri par chalti hai"
        ),
        UrduLetter(
            id = "rray",
            char = "ڑ",
            nameUrdu = "ڑے",
            ttsNameUrdu = "ڑے",
            nameRomanForTts = "Rray",
            phonicSoundForTts = "Rr",
            ttsPhonicUrdu = "ڑَ",
            urduHint = "رے کے اوپر چھوٹی سی ط کی ٹوپی",
            family = LetterFamily.RAY,
            colorHex = 0xFF1976D2,
            initialForm = "ڑ",
            medialForm = "\u200Dڑ",
            finalForm = "\u200Dڑ",
            isSharartiNau = true,
            joinsLeft = false,
            words = listOf(
                QaidaWord("پہاڑ", "Pa-haar", "Mountain", "⛰️", ttsUrdu = "پَہاڑ"),
                QaidaWord("گھڑی", "Gha-dee", "Clock", "⏰", ttsUrdu = "گھَڑی"),
                QaidaWord("لڑکا", "Lad-ka", "Boy", "👦", ttsUrdu = "لَڑکا")
            ),
            initialExampleUrdu = "پہاڑ",
            medialExampleUrdu = "لڑکا",
            finalExampleUrdu = "ربڑ",
            strokeTipUrdu = "رے بنائیں اور اس کے اوپر ط کی ٹوپی رکھیں۔",
            sampleSentenceUrdu = "پہاڑ بہت اونچا اور سرسبز ہے۔",
            sampleSentenceRomanForTts = "Pahaar bohat ooncha aur sarsabz hai"
        ),
        UrduLetter(
            id = "zay",
            char = "ز",
            nameUrdu = "زے",
            ttsNameUrdu = "زے",
            nameRomanForTts = "Zay",
            phonicSoundForTts = "Zuh",
            ttsPhonicUrdu = "زَ",
            urduHint = "رے کے اوپر ۱ نقطہ",
            family = LetterFamily.RAY,
            colorHex = 0xFF1565C0,
            initialForm = "ز",
            medialForm = "\u200Dز",
            finalForm = "\u200Dز",
            isSharartiNau = true,
            joinsLeft = false,
            words = listOf(
                QaidaWord("زرافہ", "Za-raa-fa", "Giraffe", "🦒", ttsUrdu = "زَرافہ"),
                QaidaWord("زمین", "Za-meen", "Earth", "🌍", ttsUrdu = "زَمین"),
                QaidaWord("زیور", "Ze-war", "Jewels", "💍", ttsUrdu = "زیوَر")
            ),
            initialExampleUrdu = "زمین",
            medialExampleUrdu = "مزدور",
            finalExampleUrdu = "میز",
            strokeTipUrdu = "رے بنا کر اوپر ۱ نقطہ لگائیں۔",
            sampleSentenceUrdu = "زرافہ باغ میں گھاس چرتا ہے۔",
            sampleSentenceRomanForTts = "Zarafa baagh mein ghaas charta hai"
        ),
        UrduLetter(
            id = "zhay",
            char = "ژ",
            nameUrdu = "ژے",
            ttsNameUrdu = "ژے",
            nameRomanForTts = "Zhay",
            phonicSoundForTts = "Zh",
            ttsPhonicUrdu = "ژَ",
            urduHint = "رے کے اوپر ۳ نقطے",
            family = LetterFamily.RAY,
            colorHex = 0xFF0D47A1,
            initialForm = "ژ",
            medialForm = "\u200Dژ",
            finalForm = "\u200Dژ",
            isSharartiNau = true,
            joinsLeft = false,
            words = listOf(
                QaidaWord("ژالہ باری", "Zhaa-la Baa-ree", "Hailstorm", "🌨️", ttsUrdu = "ژالہ باری"),
                QaidaWord("ٹیلی ویژن", "Te-le-vi-zhun", "Television", "📺", ttsUrdu = "ٹیلی ویژَن"),
                QaidaWord("اژدہا", "Azh-da-haa", "Dragon", "🐉", ttsUrdu = "اَژدَہا")
            ),
            initialExampleUrdu = "ژالہ",
            medialExampleUrdu = "مژگان",
            finalExampleUrdu = "مژہ",
            strokeTipUrdu = "رے بنائیں اور اوپر ۳ نقطے لگائیں۔",
            sampleSentenceUrdu = "آج پہاڑوں پر ژالہ باری ہوئی۔",
            sampleSentenceRomanForTts = "Aaj pahaaron par zhaala baari hui"
        ),
        UrduLetter(
            id = "seen",
            char = "س",
            nameUrdu = "سین",
            ttsNameUrdu = "سین",
            nameRomanForTts = "Seen",
            phonicSoundForTts = "Sss",
            ttsPhonicUrdu = "سَ",
            urduHint = "چھوٹے دندانے اور گول پیالہ",
            family = LetterFamily.SEEN,
            colorHex = 0xFF43A047,
            initialForm = "س\u200D",
            medialForm = "\u200Dس\u200D",
            finalForm = "\u200Dس",
            words = listOf(
                QaidaWord("سیب", "Saib", "Apple", "🍎", ttsUrdu = "سیب"),
                QaidaWord("سورج", "Soo-raj", "Sun", "☀️", ttsUrdu = "سُورَج"),
                QaidaWord("سائیکل", "Sai-kal", "Bicycle", "🚲", ttsUrdu = "سائیکَل")
            ),
            initialExampleUrdu = "سیب",
            medialExampleUrdu = "بستہ",
            finalExampleUrdu = "بس",
            strokeTipUrdu = "دو چھوٹے دندانے بنا کر نیچے گول پیالہ بنائیں۔",
            sampleSentenceUrdu = "سیب لال اور میٹھا ہے۔",
            sampleSentenceRomanForTts = "Saib laal aur meetha hai"
        ),
        UrduLetter(
            id = "sheen",
            char = "ش",
            nameUrdu = "شین",
            ttsNameUrdu = "شین",
            nameRomanForTts = "Sheen",
            phonicSoundForTts = "Shh",
            ttsPhonicUrdu = "شَ",
            urduHint = "سین کے اوپر ۳ نقطے",
            family = LetterFamily.SEEN,
            colorHex = 0xFF2E7D32,
            initialForm = "ش\u200D",
            medialForm = "\u200Dش\u200D",
            finalForm = "\u200Dش",
            words = listOf(
                QaidaWord("شیر", "Sher", "Lion", "🦁", ttsUrdu = "شیر"),
                QaidaWord("شلجم", "Shal-jam", "Turnip", "🥗", ttsUrdu = "شَلجَم"),
                QaidaWord("شہد", "Sha-had", "Honey", "🍯", ttsUrdu = "شَہَد")
            ),
            initialExampleUrdu = "شیر",
            medialExampleUrdu = "مشرق",
            finalExampleUrdu = "خوش",
            strokeTipUrdu = "سین بنائیں اور دندانوں کے اوپر ۳ نقطے لگائیں۔",
            sampleSentenceUrdu = "شیر جنگل کا بادشاہ ہے۔",
            sampleSentenceRomanForTts = "Sher jungle ka badshah hai"
        ),
        UrduLetter(
            id = "swaad",
            char = "ص",
            nameUrdu = "صواد",
            ttsNameUrdu = "صُواد",
            nameRomanForTts = "Swaad",
            phonicSoundForTts = "Swa",
            ttsPhonicUrdu = "صَ",
            urduHint = "بادام جیسا حلقہ اور بڑا پیالہ",
            family = LetterFamily.SWAAD,
            colorHex = 0xFFD81B60,
            initialForm = "ص\u200D",
            medialForm = "\u200Dص\u200D",
            finalForm = "\u200Dص",
            words = listOf(
                QaidaWord("صابن", "Saa-bun", "Soap", "🧼", ttsUrdu = "صابُن"),
                QaidaWord("صبح", "Su-bah", "Morning", "🌅", ttsUrdu = "صُبح"),
                QaidaWord("صندوق", "San-dooq", "Chest", "🧰", ttsUrdu = "صَندوق")
            ),
            initialExampleUrdu = "صابن",
            medialExampleUrdu = "فصل",
            finalExampleUrdu = "قمیص",
            strokeTipUrdu = "ترچھا گول حلقہ بنا کر نیچے گہرا پیالہ موڑیں۔",
            sampleSentenceUrdu = "صابن سے ہاتھ اچھی طرح دھوئیں۔",
            sampleSentenceRomanForTts = "Saabun se haath achi tarah dhoiyein"
        ),
        UrduLetter(
            id = "zwaad",
            char = "ض",
            nameUrdu = "ضواد",
            ttsNameUrdu = "ضُواد",
            nameRomanForTts = "Zwaad",
            phonicSoundForTts = "Zwa",
            ttsPhonicUrdu = "ضَ",
            urduHint = "صواد کے اوپر ۱ نقطہ",
            family = LetterFamily.SWAAD,
            colorHex = 0xFFC2185B,
            initialForm = "ض\u200D",
            medialForm = "\u200Dض\u200D",
            finalForm = "\u200Dض",
            words = listOf(
                QaidaWord("ضیافت", "Zi-yaa-fat", "Feast", "🍽️", ttsUrdu = "ضِیافَت"),
                QaidaWord("ضروری", "Za-roo-ree", "Important", "⭐", ttsUrdu = "ضَروری"),
                QaidaWord("ضلع", "Zila", "District", "🗺️", ttsUrdu = "ضِلَع")
            ),
            initialExampleUrdu = "ضروری",
            medialExampleUrdu = "حاضر",
            finalExampleUrdu = "حوض",
            strokeTipUrdu = "صواد لکھ کر حلقے کے اوپر ۱ نقطہ لگائیں۔",
            sampleSentenceUrdu = "ہم نے ضیافت میں کھانا کھایا۔",
            sampleSentenceRomanForTts = "Hum ne ziyafat mein khaana khaya"
        ),
        UrduLetter(
            id = "toay",
            char = "ط",
            nameUrdu = "طوئے",
            ttsNameUrdu = "طَوئے",
            nameRomanForTts = "Toay",
            phonicSoundForTts = "Toa",
            ttsPhonicUrdu = "طَ",
            urduHint = "سیدھا ڈنڈا اور نیچے خوبصورت حلقہ",
            family = LetterFamily.TOAY,
            colorHex = 0xFF5E35B1,
            initialForm = "ط\u200D",
            medialForm = "\u200Dط\u200D",
            finalForm = "\u200Dط",
            words = listOf(
                QaidaWord("طوطا", "To-taa", "Parrot", "🦜", ttsUrdu = "طوطا"),
                QaidaWord("طبلہ", "Tab-la", "Drum", "🪘", ttsUrdu = "طَبلہ"),
                QaidaWord("طیارہ", "Tay-yaa-ra", "Airplane", "✈️", ttsUrdu = "طَیّارہ")
            ),
            initialExampleUrdu = "طوطا",
            medialExampleUrdu = "خطرہ",
            finalExampleUrdu = "خط",
            strokeTipUrdu = "اوپر سے نیچے سیدھی لکیر کھینچ کر دائیں طرف گول لوپ بند کریں۔",
            sampleSentenceUrdu = "میرا طوطا میٹھی باتیں کرتا ہے۔",
            sampleSentenceRomanForTts = "Mera tota meethi baatein karta hai"
        ),
        UrduLetter(
            id = "zoay",
            char = "ظ",
            nameUrdu = "ظوئے",
            ttsNameUrdu = "ظَوئے",
            nameRomanForTts = "Zoay",
            phonicSoundForTts = "Zoa",
            ttsPhonicUrdu = "ظَ",
            urduHint = "طوئے کے اوپر ۱ نقطہ",
            family = LetterFamily.TOAY,
            colorHex = 0xFF4527A0,
            initialForm = "ظ\u200D",
            medialForm = "\u200Dظ\u200D",
            finalForm = "\u200Dظ",
            words = listOf(
                QaidaWord("ظروف", "Zu-roof", "Dishes", "🥣", ttsUrdu = "ظُروف"),
                QaidaWord("ظہر", "Zo-har", "Noon Prayer", "🕌", ttsUrdu = "ظُہر"),
                QaidaWord("ظرف", "Zarf", "Vessel / Grace", "🏺", ttsUrdu = "ظَرف")
            ),
            initialExampleUrdu = "ظہر",
            medialExampleUrdu = "نظم",
            finalExampleUrdu = "حفظ",
            strokeTipUrdu = "طوئے بنائیں اور لوپ کے اوپر ۱ نقطہ رکھیں۔",
            sampleSentenceUrdu = "کھانے کے بعد ظروف صاف کریں۔",
            sampleSentenceRomanForTts = "Khaanay ke baad zuroof saaf karein"
        ),
        UrduLetter(
            id = "ain",
            char = "ع",
            nameUrdu = "عین",
            ttsNameUrdu = "عَین",
            nameRomanForTts = "Ain",
            phonicSoundForTts = "Aaa",
            ttsPhonicUrdu = "عَ",
            urduHint = "چھوٹا سر اور بڑا گول دامن",
            family = LetterFamily.AIN,
            colorHex = 0xFF039BE5,
            initialForm = "ع\u200D",
            medialForm = "\u200Dع\u200D",
            finalForm = "\u200Dع",
            words = listOf(
                QaidaWord("عینک", "Ai-nak", "Glasses", "👓", ttsUrdu = "عینک"),
                QaidaWord("عمارت", "I-maa-rat", "Building", "🏢", ttsUrdu = "عِمارَت"),
                QaidaWord("علم", "Ilm", "Knowledge", "📚", ttsUrdu = "عِلم")
            ),
            initialExampleUrdu = "عینک",
            medialExampleUrdu = "تعمیر",
            finalExampleUrdu = "شمع",
            strokeTipUrdu = "اوپر چھوٹا سا موڑ بنا کر نیچے بڑی گولائی گھمائیں۔",
            sampleSentenceUrdu = "علم حاصل کرنا سب کے لیے ضروری ہے۔",
            sampleSentenceRomanForTts = "Ilm haasil karna sab ke liye zaroori hai"
        ),
        UrduLetter(
            id = "ghain",
            char = "غ",
            nameUrdu = "غین",
            ttsNameUrdu = "غَین",
            nameRomanForTts = "Ghain",
            phonicSoundForTts = "Ghuh",
            ttsPhonicUrdu = "غَ",
            urduHint = "عین کے اوپر ۱ نقطہ",
            family = LetterFamily.AIN,
            colorHex = 0xFF0288D1,
            initialForm = "غ\u200D",
            medialForm = "\u200Dغ\u200D",
            finalForm = "\u200Dغ",
            words = listOf(
                QaidaWord("غبارہ", "Ghu-baa-ra", "Balloon", "🎈", ttsUrdu = "غُبارہ"),
                QaidaWord("غار", "Ghaar", "Cave", "🪨", ttsUrdu = "غار"),
                QaidaWord("غالیچہ", "Ghaa-lee-cha", "Carpet", "🧶", ttsUrdu = "غالیچہ")
            ),
            initialExampleUrdu = "غبارہ",
            medialExampleUrdu = "شغل",
            finalExampleUrdu = "تیغ",
            strokeTipUrdu = "عین بنائیں اور اس کے اوپر ۱ نقطہ لگائیں۔",
            sampleSentenceUrdu = "لال غبارہ ہوا میں اونچا اڑ گیا۔",
            sampleSentenceRomanForTts = "Laal ghubara hawa mein ooncha urh gaya"
        ),
        UrduLetter(
            id = "fay",
            char = "ف",
            nameUrdu = "فے",
            ttsNameUrdu = "فے",
            nameRomanForTts = "Fay",
            phonicSoundForTts = "Fuh",
            ttsPhonicUrdu = "فَ",
            urduHint = "گول سر، لمبی کشتی اور اوپر ۱ نقطہ",
            family = LetterFamily.FAY_QAAF,
            colorHex = 0xFFF4511E,
            initialForm = "ف\u200D",
            medialForm = "\u200Dف\u200D",
            finalForm = "\u200Dف",
            words = listOf(
                QaidaWord("فوارہ", "Fuw-waa-ra", "Fountain", "⛲", ttsUrdu = "فَوّارہ"),
                QaidaWord("فٹبال", "Foot-ball", "Football", "⚽", ttsUrdu = "فُٹبال"),
                QaidaWord("فوجی", "Fau-jee", "Soldier", "🫡", ttsUrdu = "فوجی")
            ),
            initialExampleUrdu = "فوارہ",
            medialExampleUrdu = "سفر",
            finalExampleUrdu = "صاف",
            strokeTipUrdu = "چھوٹا گول سر بنا کر سیدھی کشتی چلائیں اور ۱ نقطہ اوپر رکھیں۔",
            sampleSentenceUrdu = "باغ کے فوارے سے ٹھنڈا پانی گرتا ہے۔",
            sampleSentenceRomanForTts = "Baagh ke fuwwaray se thanda paani girta hai"
        ),
        UrduLetter(
            id = "qaaf",
            char = "ق",
            nameUrdu = "قاف",
            ttsNameUrdu = "قاف",
            nameRomanForTts = "Qaaf",
            phonicSoundForTts = "Qah",
            ttsPhonicUrdu = "قَ",
            urduHint = "گول سر، گہرا پیالہ اور اوپر ۲ نقطے",
            family = LetterFamily.FAY_QAAF,
            colorHex = 0xFFE64A19,
            initialForm = "ق\u200D",
            medialForm = "\u200Dق\u200D",
            finalForm = "\u200Dق",
            words = listOf(
                QaidaWord("قلم", "Qa-lam", "Pen", "🖋️", ttsUrdu = "قَلَم"),
                QaidaWord("قینچی", "Qain-chee", "Scissors", "✂️", ttsUrdu = "قینچی"),
                QaidaWord("قرآن", "Qu-raan", "Quran", "📖", ttsUrdu = "قُرآن")
            ),
            initialExampleUrdu = "قلم",
            medialExampleUrdu = "عقل",
            finalExampleUrdu = "ورق",
            strokeTipUrdu = "گول سر کے بعد گہرا پیالہ بنائیں اور اوپر ۲ نقطے لگائیں۔",
            sampleSentenceUrdu = "قلم سے خوبصورت لکھائی کریں۔",
            sampleSentenceRomanForTts = "Qalam se khoobsurat likhai karein"
        ),
        UrduLetter(
            id = "kaaf",
            char = "ک",
            nameUrdu = "کاف",
            ttsNameUrdu = "کاف",
            nameRomanForTts = "Kaaf",
            phonicSoundForTts = "Kuh",
            ttsPhonicUrdu = "کَ",
            urduHint = "اوپر ۱ ترچھا کَش",
            family = LetterFamily.KAAF_GAAF,
            colorHex = 0xFF00ACC1,
            initialForm = "ک\u200D",
            medialForm = "\u200Dک\u200D",
            finalForm = "\u200Dک",
            words = listOf(
                QaidaWord("کتاب", "Ki-taab", "Book", "📖", ttsUrdu = "کِتاب"),
                QaidaWord("کبوتر", "Ka-boo-tar", "Pigeon", "🕊️", ttsUrdu = "کَبوتَر"),
                QaidaWord("کیلا", "Ke-laa", "Banana", "🍌", ttsUrdu = "کیلا")
            ),
            initialExampleUrdu = "کتاب",
            medialExampleUrdu = "بکری",
            finalExampleUrdu = "عینک",
            strokeTipUrdu = "سیدھی لکیر سے کشتی بنائیں اور اوپر ۱ ترچھا ڈنڈا لگائیں۔",
            sampleSentenceUrdu = "میں روزانہ اپنی کتاب پڑھتا ہوں۔",
            sampleSentenceRomanForTts = "Main rozana apni kitaab parhta hoon"
        ),
        UrduLetter(
            id = "gaaf",
            char = "گ",
            nameUrdu = "گاف",
            ttsNameUrdu = "گاف",
            nameRomanForTts = "Gaaf",
            phonicSoundForTts = "Guh",
            ttsPhonicUrdu = "گَ",
            urduHint = "اوپر ۲ ترچھے کَش",
            family = LetterFamily.KAAF_GAAF,
            colorHex = 0xFF00838F,
            initialForm = "گ\u200D",
            medialForm = "\u200Dگ\u200D",
            finalForm = "\u200Dگ",
            words = listOf(
                QaidaWord("گائے", "Gaa-ye", "Cow", "🐄", ttsUrdu = "گائے"),
                QaidaWord("گاجر", "Gaa-jar", "Carrot", "🥕", ttsUrdu = "گاجَر"),
                QaidaWord("گلاب", "Gu-laab", "Rose", "🌹", ttsUrdu = "گُلاب")
            ),
            initialExampleUrdu = "گلاب",
            medialExampleUrdu = "جنگل",
            finalExampleUrdu = "پتنگ",
            strokeTipUrdu = "کاف کی طرح بنائیں اور اوپر ۲ ترچھے ڈنڈے لگائیں!",
            sampleSentenceUrdu = "گائے ہمیں تازہ اور میٹھا دودھ دیتی ہے۔",
            sampleSentenceRomanForTts = "Gaaye hamein taza aur meetha doodh deti hai"
        ),
        UrduLetter(
            id = "laam",
            char = "ل",
            nameUrdu = "لام",
            ttsNameUrdu = "لام",
            nameRomanForTts = "Laam",
            phonicSoundForTts = "Luh",
            ttsPhonicUrdu = "لَ",
            urduHint = "چھتری کے دستے جیسا حرف",
            family = LetterFamily.NOON_GROUP,
            colorHex = 0xFF7CB342,
            initialForm = "ل\u200D",
            medialForm = "\u200Dل\u200D",
            finalForm = "\u200Dل",
            words = listOf(
                QaidaWord("لیموں", "Lee-moo", "Lemon", "🍋", ttsUrdu = "لیموں"),
                QaidaWord("لٹو", "Lat-too", "Spinning Top", "🪀", ttsUrdu = "لَٹّو"),
                QaidaWord("لکڑی", "Lak-dee", "Wood", "🪵", ttsUrdu = "لَکڑی")
            ),
            initialExampleUrdu = "لیموں",
            medialExampleUrdu = "قلم",
            finalExampleUrdu = "پھول",
            strokeTipUrdu = "اوپر سے سیدھا نیچے آئیں اور نیچے گول پیالہ موڑ دیں۔",
            sampleSentenceUrdu = "لیموں کا ٹھنڈا شربت تیار ہے۔",
            sampleSentenceRomanForTts = "Leemoo ka thanda sharbat tayyar hai"
        ),
        UrduLetter(
            id = "meem",
            char = "م",
            nameUrdu = "میم",
            ttsNameUrdu = "میم",
            nameRomanForTts = "Meem",
            phonicSoundForTts = "Muh",
            ttsPhonicUrdu = "مَ",
            urduHint = "چھوٹا گول سر اور نیچے سیدھی دم",
            family = LetterFamily.NOON_GROUP,
            colorHex = 0xFF558B2F,
            initialForm = "م\u200D",
            medialForm = "\u200Dم\u200D",
            finalForm = "\u200Dم",
            words = listOf(
                QaidaWord("مچھلی", "Machh-lee", "Fish", "🐟", ttsUrdu = "مَچھلی"),
                QaidaWord("مور", "Mor", "Peacock", "🦚", ttsUrdu = "مور"),
                QaidaWord("مسجد", "Mas-jid", "Mosque", "🕌", ttsUrdu = "مَسجِد")
            ),
            initialExampleUrdu = "مچھلی",
            medialExampleUrdu = "ٹماٹر",
            finalExampleUrdu = "قلم",
            strokeTipUrdu = "دائیں طرف چھوٹا سا گول سر بنا کر بائیں بڑھیں اور سیدھا نیچے اتریں۔",
            sampleSentenceUrdu = "مور نے باغ میں خوبصورت ناچ دکھایا۔",
            sampleSentenceRomanForTts = "Mor ne baagh mein khoobsurat naach dikhaya"
        ),
        UrduLetter(
            id = "noon",
            char = "ن",
            nameUrdu = "نون",
            ttsNameUrdu = "نون",
            nameRomanForTts = "Noon",
            phonicSoundForTts = "Nuh",
            ttsPhonicUrdu = "نَ",
            urduHint = "گہرا پیالہ اور بیچ میں ۱ نقطہ",
            family = LetterFamily.NOON_GROUP,
            colorHex = 0xFF33691E,
            initialForm = "ن\u200D",
            medialForm = "\u200Dن\u200D",
            finalForm = "\u200Dن",
            words = listOf(
                QaidaWord("نل", "Nal", "Water Tap", "🚰", ttsUrdu = "نَل"),
                QaidaWord("ناشپاتی", "Naash-paa-tee", "Pear", "🍐", ttsUrdu = "ناشپاتی"),
                QaidaWord("نارنجی", "Naa-ran-jee", "Orange", "🍊", ttsUrdu = "نارَنجی")
            ),
            initialExampleUrdu = "نل",
            medialExampleUrdu = "پنسل",
            finalExampleUrdu = "صابن",
            strokeTipUrdu = "گول گہرا پیالہ بنائیں اور بیچ میں ۱ نقطہ لگائیں۔",
            sampleSentenceUrdu = "نل بند کر کے پانی کو بچائیں۔",
            sampleSentenceRomanForTts = "Nal band kar ke paani ko bachaayein"
        ),
        UrduLetter(
            id = "noon_ghuna",
            char = "ں",
            nameUrdu = "نون غنہ",
            ttsNameUrdu = "نون غُنّہ",
            nameRomanForTts = "Noon Ghuna",
            phonicSoundForTts = "Nnn",
            ttsPhonicUrdu = "آں",
            urduHint = "گہرا پیالہ بغیر کسی نقطے کے",
            family = LetterFamily.NOON_GROUP,
            colorHex = 0xFF558B2F,
            initialForm = "ں",
            medialForm = "\u200Dں",
            finalForm = "\u200Dں",
            joinsLeft = false,
            words = listOf(
                QaidaWord("ماں", "Maan", "Mother", "👩", ttsUrdu = "ماں"),
                QaidaWord("ہیں", "Hain", "Are", "✨", ttsUrdu = "ہَیں"),
                QaidaWord("پاؤں", "Paa-oon", "Foot", "🦶", ttsUrdu = "پاؤں")
            ),
            initialExampleUrdu = "ماں",
            medialExampleUrdu = "میں",
            finalExampleUrdu = "ہیں",
            strokeTipUrdu = "ن کی طرح گہرا پیالہ بنائیں لیکن کوئی نقطہ نہ لگائیں۔",
            sampleSentenceUrdu = "ماں اپنے بچے سے بہت پیار کرتی ہے۔",
            sampleSentenceRomanForTts = "Maan apnay bachay se bohat pyaar karti hai"
        ),
        UrduLetter(
            id = "waw",
            char = "و",
            nameUrdu = "واؤ",
            ttsNameUrdu = "واؤ",
            nameRomanForTts = "Waw",
            phonicSoundForTts = "Wuh",
            ttsPhonicUrdu = "وَ",
            urduHint = "چھوٹا سا سر اور رے جیسی دم",
            family = LetterFamily.NOON_GROUP,
            colorHex = 0xFF689F38,
            initialForm = "و",
            medialForm = "\u200Dو",
            finalForm = "\u200Dو",
            isSharartiNau = true,
            joinsLeft = false,
            words = listOf(
                QaidaWord("ورزش", "War-zish", "Exercise", "🤸", ttsUrdu = "وَرزِش"),
                QaidaWord("ورق", "Wa-raq", "Page", "📄", ttsUrdu = "وَرَق"),
                QaidaWord("وقت", "Waqt", "Time", "⏳", ttsUrdu = "وَقت")
            ),
            initialExampleUrdu = "ورزش",
            medialExampleUrdu = "طوطا",
            finalExampleUrdu = "آلو",
            strokeTipUrdu = "اوپر چھوٹا سا گول حلقہ بنا کر نیچے رے کی طرح پھسل جائیں۔",
            sampleSentenceUrdu = "روزانہ ورزش سے صحت اچھی رہتی ہے۔",
            sampleSentenceRomanForTts = "Rozana warzish se sehat achi rehti hai"
        ),
        UrduLetter(
            id = "choti_hay",
            char = "ہ",
            nameUrdu = "چھوٹی ہ",
            ttsNameUrdu = "چھوٹی ہے",
            nameRomanForTts = "Choti Hay",
            phonicSoundForTts = "Huh",
            ttsPhonicUrdu = "ہَ",
            urduHint = "دل کی شکل جیسا گول حرف",
            family = LetterFamily.YAY_GROUP,
            colorHex = 0xFFAFB42B,
            initialForm = "ہ\u200D",
            medialForm = "\u200Dہ\u200D",
            finalForm = "\u200Dہ",
            words = listOf(
                QaidaWord("ہاتھی", "Haa-thee", "Elephant", "🐘", ttsUrdu = "ہاتھی"),
                QaidaWord("ہوائی جہاز", "Ha-waa-ee Ja-haaz", "Airplane", "✈️", ttsUrdu = "ہَوائی جَہاز"),
                QaidaWord("ہرن", "Hi-ran", "Deer", "🦌", ttsUrdu = "ہِرَن")
            ),
            initialExampleUrdu = "ہاتھی",
            medialExampleUrdu = "بہت",
            finalExampleUrdu = "بستہ",
            strokeTipUrdu = "گول قطرے جیسی شکل بنائیں۔",
            sampleSentenceUrdu = "ہاتھی ایک بڑا اور طاقتور جانور ہے۔",
            sampleSentenceRomanForTts = "Haathi aik barha aur taaqatwar jaanwar hai"
        ),
        UrduLetter(
            id = "do_chashmi_hay",
            char = "ھ",
            nameUrdu = "دو چشمی ھ",
            ttsNameUrdu = "دو چَشمی ہے",
            nameRomanForTts = "Do Chashmi Hay",
            phonicSoundForTts = "Bhaari H",
            ttsPhonicUrdu = "بھَ",
            urduHint = "دو آنکھوں والی ھ — بھاری حروف بناتی ہے",
            family = LetterFamily.YAY_GROUP,
            colorHex = 0xFF9E9D24,
            initialForm = "ھ\u200D",
            medialForm = "\u200Dھ\u200D",
            finalForm = "\u200Dھ",
            words = listOf(
                QaidaWord("بھالو", "Bhaa-loo", "Bear", "🐻", ttsUrdu = "بھالو"),
                QaidaWord("پھول", "Phool", "Flower", "🌸", ttsUrdu = "پھول"),
                QaidaWord("گھر", "Ghar", "House", "🏠", ttsUrdu = "گھَر")
            ),
            initialExampleUrdu = "بھالو",
            medialExampleUrdu = "مچھلی",
            finalExampleUrdu = "دودھ",
            strokeTipUrdu = "تتلی کی طرح دو جڑی ہوئی آنکھیں بنائیں!",
            sampleSentenceUrdu = "ہمارا پیارا گھر بہت صاف ستھرا ہے۔",
            sampleSentenceRomanForTts = "Hamara pyara ghar bohat saaf suthra hai"
        ),
        UrduLetter(
            id = "hamza",
            char = "ء",
            nameUrdu = "ہمزہ",
            ttsNameUrdu = "ہَمزہ",
            nameRomanForTts = "Hamza",
            phonicSoundForTts = "Ah",
            ttsPhonicUrdu = "اَ",
            urduHint = "الفاظ میں آواز جوڑنے کا نشان",
            family = LetterFamily.YAY_GROUP,
            colorHex = 0xFF827717,
            initialForm = "ء",
            medialForm = "\u200Dئ\u200D",
            finalForm = "\u200Dئ",
            joinsLeft = false,
            words = listOf(
                QaidaWord("چائے", "Chai", "Tea", "☕", ttsUrdu = "چائے"),
                QaidaWord("آئینہ", "Aa-ee-na", "Mirror", "🪞", ttsUrdu = "آئینہ"),
                QaidaWord("گائے", "Gaa-ye", "Cow", "🐄", ttsUrdu = "گائے")
            ),
            initialExampleUrdu = "چائے",
            medialExampleUrdu = "آئینہ",
            finalExampleUrdu = "گئے",
            strokeTipUrdu = "اوپر چھوٹا موڑ بنا کر نیچے ترچھی لکیر کھینچیں۔",
            sampleSentenceUrdu = "صبح گرم چائے اور ناشتہ تیار ہے۔",
            sampleSentenceRomanForTts = "Subah garam chai aur nashta tayyar hai"
        ),
        UrduLetter(
            id = "choti_yay",
            char = "ی",
            nameUrdu = "چھوٹی ی",
            ttsNameUrdu = "چھوٹی یے",
            nameRomanForTts = "Choti Yay",
            phonicSoundForTts = "Ee",
            ttsPhonicUrdu = "یَ",
            urduHint = "بطخ کی گردن اور گول پیالہ",
            family = LetterFamily.YAY_GROUP,
            colorHex = 0xFF009688,
            initialForm = "ی\u200D",
            medialForm = "\u200Dی\u200D",
            finalForm = "\u200Dی",
            words = listOf(
                QaidaWord("یکہ", "Yak-ka", "Cart", "🐎", ttsUrdu = "یَکّہ"),
                QaidaWord("یاد", "Yaad", "Memory", "💭", ttsUrdu = "یاد"),
                QaidaWord("بلی", "Bil-li", "Cat", "🐱", ttsUrdu = "بِلّی")
            ),
            initialExampleUrdu = "یاد",
            medialExampleUrdu = "سیب",
            finalExampleUrdu = "بلی",
            strokeTipUrdu = "اوپر سے مڑ کر نیچے گول پیالے میں گھوم جائیں۔",
            sampleSentenceUrdu = "سفید بلی گیند کے ساتھ کھیلتی ہے۔",
            sampleSentenceRomanForTts = "Safaid billi gaind ke saath khelti hai"
        ),
        UrduLetter(
            id = "bari_yay",
            char = "ے",
            nameUrdu = "بڑی ے",
            ttsNameUrdu = "بَڑی یے",
            nameRomanForTts = "Bari Yay",
            phonicSoundForTts = "Ay",
            ttsPhonicUrdu = "ے",
            urduHint = "لفظ کے آخر میں لمبی آواز",
            family = LetterFamily.YAY_GROUP,
            colorHex = 0xFF00796B,
            initialForm = "ے",
            medialForm = "\u200Dے",
            finalForm = "\u200Dے",
            joinsLeft = false,
            words = listOf(
                QaidaWord("تارے", "Taa-ray", "Stars", "🌟", ttsUrdu = "تارے"),
                QaidaWord("پتے", "Pat-tay", "Leaves", "🍃", ttsUrdu = "پَتّے"),
                QaidaWord("انڈے", "An-day", "Eggs", "🥚", ttsUrdu = "اَنڈے")
            ),
            initialExampleUrdu = "تارے",
            medialExampleUrdu = "پتے",
            finalExampleUrdu = "کیلے",
            strokeTipUrdu = "اوپر سے چھوٹا موڑ دے کر دائیں طرف لمبی سیدھی دم کھینچیں۔",
            sampleSentenceUrdu = "رات کے وقت نیلے آسمان پر تارے چمکتے ہیں۔",
            sampleSentenceRomanForTts = "Raat ke waqt neelay aasmaan par taare chamaktay hain"
        )
    )

    val bhaariLetters: List<BhaariLetter> = listOf(
        BhaariLetter("bh", "ب", "بھ", "Bhay", "Bh", "بھالو", "Bhaa-loo", "Bear", "🐻", 0xFF00897B, ttsSyllableUrdu = "بھا", exampleTtsUrdu = "بھالو"),
        BhaariLetter("ph", "پ", "پھ", "Phay", "Ph", "پھول", "Phool", "Flower", "🌸", 0xFFE91E63, ttsSyllableUrdu = "پھا", exampleTtsUrdu = "پھول"),
        BhaariLetter("th", "ت", "تھ", "Thay", "Th", "تھیلی", "Thai-lee", "Bag", "🛍️", 0xFF26A69A, ttsSyllableUrdu = "تھا", exampleTtsUrdu = "تھیلی"),
        BhaariLetter("tth", "ٹ", "ٹھ", "Tthay", "Tth", "ٹھیلا", "The-la", "Cart", "🛒", 0xFF00796B, ttsSyllableUrdu = "ٹھا", exampleTtsUrdu = "ٹھیلا"),
        BhaariLetter("jh", "ج", "جھ", "Jhay", "Jh", "جھنڈا", "Jhan-da", "Flag", "🇵🇰", 0xFFFB8C00, ttsSyllableUrdu = "جھا", exampleTtsUrdu = "جھَنڈا"),
        BhaariLetter("chh", "چ", "چھ", "Chhay", "Chh", "چھتری", "Chhat-ree", "Umbrella", "☂️", 0xFFF4511E, ttsSyllableUrdu = "چھا", exampleTtsUrdu = "چھَتری"),
        BhaariLetter("dh", "د", "دھ", "Dhay", "Dh", "دھوپ", "Dhoop", "Sunshine", "☀️", 0xFF8E24AA, ttsSyllableUrdu = "دھا", exampleTtsUrdu = "دھوپ"),
        BhaariLetter("ddh", "ڈ", "ڈھ", "Ddhay", "Ddh", "ڈھول", "Dhol", "Drum", "🥁", 0xFF6A1B9A, ttsSyllableUrdu = "ڈھا", exampleTtsUrdu = "ڈھول"),
        BhaariLetter("rrh", "ڑ", "ڑھ", "Rrhay", "Rrh", "پڑھنا", "Parh-na", "Reading", "📖", 0xFF1E88E5, ttsSyllableUrdu = "ڑھا", exampleTtsUrdu = "پَڑھنا"),
        BhaariLetter("kh", "ک", "کھ", "Khay", "Kh", "کھلونا", "Khi-lo-na", "Toy", "🧸", 0xFF00ACC1, ttsSyllableUrdu = "کھا", exampleTtsUrdu = "کھِلونا"),
        BhaariLetter("gh", "گ", "گھ", "Ghay", "Gh", "گھر", "Ghar", "House", "🏠", 0xFF43A047, ttsSyllableUrdu = "گھا", exampleTtsUrdu = "گھَر"),
        BhaariLetter("lh", "ل", "لھ", "Lhay", "Lh", "دلہن", "Dul-han", "Bride", "💐", 0xFF7CB342, ttsSyllableUrdu = "لھا", exampleTtsUrdu = "دُلہَن"),
        BhaariLetter("mh", "م", "مھ", "Mhay", "Mh", "تمھارا", "Tum-haa-ra", "Yours", "💛", 0xFF558B2F, ttsSyllableUrdu = "مھا", exampleTtsUrdu = "تُمھارا"),
        BhaariLetter("nh", "ن", "نھ", "Nhay", "Nh", "ننھا", "Nan-haa", "Little", "🐣", 0xFF009688, ttsSyllableUrdu = "نھا", exampleTtsUrdu = "نَنھا")
    )

    val harkatBaseLetters: List<HarkatBaseLetter> = listOf(
        HarkatBaseLetter(
            char = "ب", romanStemForTts = "b", nameUrdu = "بے", nameRomanForTts = "Bay",
            zabarWordUrdu = "بَس", zabarWordRomanForTts = "Bas", zabarMeaning = "Bus",
            zerWordUrdu = "بِل", zerWordRomanForTts = "Bil", zerMeaning = "Burrow",
            peshWordUrdu = "بُلبُل", peshWordRomanForTts = "Bulbul", peshMeaning = "Nightingale"
        ),
        HarkatBaseLetter(
            char = "ت", romanStemForTts = "t", nameUrdu = "تے", nameRomanForTts = "Tay",
            zabarWordUrdu = "تَل", zabarWordRomanForTts = "Tal", zabarMeaning = "Fry",
            zerWordUrdu = "تِل", zerWordRomanForTts = "Til", zerMeaning = "Sesame",
            peshWordUrdu = "تُم", peshWordRomanForTts = "Tum", peshMeaning = "You"
        ),
        HarkatBaseLetter(
            char = "د", romanStemForTts = "d", nameUrdu = "دال", nameRomanForTts = "Daal",
            zabarWordUrdu = "دَس", zabarWordRomanForTts = "Das", zabarMeaning = "Ten",
            zerWordUrdu = "دِن", zerWordRomanForTts = "Din", zerMeaning = "Day",
            peshWordUrdu = "دُم", peshWordRomanForTts = "Dum", peshMeaning = "Tail"
        ),
        HarkatBaseLetter(
            char = "پ", romanStemForTts = "p", nameUrdu = "پے", nameRomanForTts = "Pay",
            zabarWordUrdu = "پَل", zabarWordRomanForTts = "Pal", zabarMeaning = "Moment",
            zerWordUrdu = "پِن", zerWordRomanForTts = "Pin", zerMeaning = "Pin",
            peshWordUrdu = "پُل", peshWordRomanForTts = "Pul", peshMeaning = "Bridge"
        ),
        HarkatBaseLetter(
            char = "س", romanStemForTts = "s", nameUrdu = "سین", nameRomanForTts = "Seen",
            zabarWordUrdu = "سَب", zabarWordRomanForTts = "Sab", zabarMeaning = "All",
            zerWordUrdu = "سِتارہ", zerWordRomanForTts = "Si-taa-ra", zerMeaning = "Star",
            peshWordUrdu = "سُن", peshWordRomanForTts = "Sun", peshMeaning = "Listen"
        ),
        HarkatBaseLetter(
            char = "ک", romanStemForTts = "k", nameUrdu = "کاف", nameRomanForTts = "Kaaf",
            zabarWordUrdu = "کَل", zabarWordRomanForTts = "Kal", zabarMeaning = "Tomorrow",
            zerWordUrdu = "کِتاب", zerWordRomanForTts = "Ki-taab", zerMeaning = "Book",
            peshWordUrdu = "کُرسی", peshWordRomanForTts = "Kur-see", peshMeaning = "Chair"
        ),
        HarkatBaseLetter(
            char = "گ", romanStemForTts = "g", nameUrdu = "گاف", nameRomanForTts = "Gaaf",
            zabarWordUrdu = "گَرم", zabarWordRomanForTts = "Garm", zabarMeaning = "Warm",
            zerWordUrdu = "گِن", zerWordRomanForTts = "Gin", zerMeaning = "Count",
            peshWordUrdu = "گُل", peshWordRomanForTts = "Gul", peshMeaning = "Flower"
        ),
        HarkatBaseLetter(
            char = "م", romanStemForTts = "m", nameUrdu = "میم", nameRomanForTts = "Meem",
            zabarWordUrdu = "مَن", zabarWordRomanForTts = "Man", zabarMeaning = "Heart",
            zerWordUrdu = "مِل", zerWordRomanForTts = "Mil", zerMeaning = "Meet",
            peshWordUrdu = "مُسکُرا", peshWordRomanForTts = "Mus-ku-raa", peshMeaning = "Smile"
        )
    )

    val longVowelBaseLetters: List<LongVowelBaseLetter> = QaidaExtraContent.longVowelBaseLetters
    val urduNumbers: List<UrduNumberItem> = QaidaExtraContent.urduNumbers
    val urduColors: List<UrduColorItem> = QaidaExtraContent.urduColors
    val urduDays: List<UrduDayItem> = QaidaExtraContent.urduDays
    val urduShapes: List<UrduShapeItem> = QaidaExtraContent.urduShapes
    val stories: List<StoryLesson> = QaidaExtraContent.stories

    val jorhTorhPuzzles: List<JorhTorhPuzzle> = listOf(
        JorhTorhPuzzle(
            id = "aam",
            wordUrdu = "آم",
            wordRomanForTts = "Aam",
            english = "Mango",
            emoji = "🥭",
            letters = listOf("آ", "م"),
            syllabusTagUrdu = "الف مد آ • ۲ حروف",
            colorHex = 0xFFD97706
        ),
        JorhTorhPuzzle(
            id = "seb",
            wordUrdu = "سیب",
            wordRomanForTts = "Saib",
            english = "Apple",
            emoji = "🍎",
            letters = listOf("س", "ی", "ب"),
            syllabusTagUrdu = "جماعت اول • ۳ حروف",
            colorHex = 0xFFE53935
        ),
        JorhTorhPuzzle(
            id = "paani",
            wordUrdu = "پانی",
            wordRomanForTts = "Paani",
            english = "Water",
            emoji = "💧",
            letters = listOf("پ", "ا", "ن", "ی"),
            syllabusTagUrdu = "ابتدائی نصاب • ۴ حروف",
            colorHex = 0xFF039BE5
        ),
        JorhTorhPuzzle(
            id = "kitaab",
            wordUrdu = "کتاب",
            wordRomanForTts = "Ki-taab",
            english = "Book",
            emoji = "📖",
            letters = listOf("ک", "ت", "ا", "ب"),
            syllabusTagUrdu = "جماعت اول • ۴ حروف",
            colorHex = 0xFF00897B,
            ttsUrdu = "کِتاب"
        ),
        JorhTorhPuzzle(
            id = "chaand",
            wordUrdu = "چاند",
            wordRomanForTts = "Chahnd",
            english = "Moon",
            emoji = "🌙",
            letters = listOf("چ", "ا", "ن", "د"),
            syllabusTagUrdu = "جماعت اول • ۴ حروف",
            colorHex = 0xFF5E35B1,
            ttsUrdu = "چاند"
        ),
        JorhTorhPuzzle(
            id = "titli",
            wordUrdu = "تتلی",
            wordRomanForTts = "Tit-lee",
            english = "Butterfly",
            emoji = "🦋",
            letters = listOf("ت", "ت", "ل", "ی"),
            syllabusTagUrdu = "جماعت اول • ۴ حروف",
            colorHex = 0xFFD81B60,
            ttsUrdu = "تِتلی"
        ),
        JorhTorhPuzzle(
            id = "qalam",
            wordUrdu = "قلم",
            wordRomanForTts = "Qa-lam",
            english = "Pen",
            emoji = "🖋️",
            letters = listOf("ق", "ل", "م"),
            syllabusTagUrdu = "ابتدائی نصاب • ۳ حروف",
            colorHex = 0xFFF4511E,
            ttsUrdu = "قَلَم"
        ),
        JorhTorhPuzzle(
            id = "masjid",
            wordUrdu = "مسجد",
            wordRomanForTts = "Mas-jid",
            english = "Mosque",
            emoji = "🕌",
            letters = listOf("م", "س", "ج", "د"),
            syllabusTagUrdu = "ابتدائی نصاب • ۴ حروف",
            colorHex = 0xFF43A047,
            ttsUrdu = "مَسجِد"
        ),
        JorhTorhPuzzle(
            id = "darakht",
            wordUrdu = "درخت",
            wordRomanForTts = "Da-rakht",
            english = "Tree",
            emoji = "🌳",
            letters = listOf("د", "ر", "خ", "ت"),
            syllabusTagUrdu = "جماعت دوم • ۴ حروف",
            colorHex = 0xFF2E7D32,
            ttsUrdu = "دَرَخت"
        ),
        JorhTorhPuzzle(
            id = "ghar",
            wordUrdu = "گھر",
            wordRomanForTts = "Ghar",
            english = "House",
            emoji = "🏠",
            letters = listOf("گ", "ھ", "ر"),
            syllabusTagUrdu = "بھاری حروف • ۳ حروف",
            colorHex = 0xFFFB8C00,
            ttsUrdu = "گھَر"
        ),
        JorhTorhPuzzle(
            id = "taara",
            wordUrdu = "تارا",
            wordRomanForTts = "Taa-ra",
            english = "Star",
            emoji = "⭐",
            letters = listOf("ت", "ا", "ر", "ا"),
            syllabusTagUrdu = "جماعت اول • ۴ حروف",
            colorHex = 0xFF00ACC1
        ),
        JorhTorhPuzzle(
            id = "phool",
            wordUrdu = "پھول",
            wordRomanForTts = "Phool",
            english = "Flower",
            emoji = "🌸",
            letters = listOf("پ", "ھ", "و", "ل"),
            syllabusTagUrdu = "بھاری حروف • ۴ حروف",
            colorHex = 0xFFE91E63,
            ttsUrdu = "پھول"
        ),
        JorhTorhPuzzle(
            id = "gulaab",
            wordUrdu = "گلاب",
            wordRomanForTts = "Gu-laab",
            english = "Rose",
            emoji = "🌹",
            letters = listOf("گ", "ل", "ا", "ب"),
            syllabusTagUrdu = "جماعت اول • ۴ حروف",
            colorHex = 0xFFE11D48,
            ttsUrdu = "گُلاب"
        ),
        JorhTorhPuzzle(
            id = "tota",
            wordUrdu = "طوطا",
            wordRomanForTts = "To-taa",
            english = "Parrot",
            emoji = "🦜",
            letters = listOf("ط", "و", "ط", "ا"),
            syllabusTagUrdu = "جماعت اول • ۴ حروف",
            colorHex = 0xFF16A34A
        ),
        JorhTorhPuzzle(
            id = "mor",
            wordUrdu = "مور",
            wordRomanForTts = "Mor",
            english = "Peacock",
            emoji = "🦚",
            letters = listOf("م", "و", "ر"),
            syllabusTagUrdu = "ابتدائی نصاب • ۳ حروف",
            colorHex = 0xFF00897B
        ),
        JorhTorhPuzzle(
            id = "chaabi",
            wordUrdu = "چابی",
            wordRomanForTts = "Chaa-bee",
            english = "Key",
            emoji = "🔑",
            letters = listOf("چ", "ا", "ب", "ی"),
            syllabusTagUrdu = "جماعت اول • ۴ حروف",
            colorHex = 0xFFF59E0B
        ),
        JorhTorhPuzzle(
            id = "patang",
            wordUrdu = "پتنگ",
            wordRomanForTts = "Pa-tang",
            english = "Kite",
            emoji = "🪁",
            letters = listOf("پ", "ت", "ن", "گ"),
            syllabusTagUrdu = "جماعت دوم • ۴ حروف",
            colorHex = 0xFF1E88E5,
            ttsUrdu = "پَتَنگ"
        ),
        JorhTorhPuzzle(
            id = "anar",
            wordUrdu = "انار",
            wordRomanForTts = "Uh-naar",
            english = "Pomegranate",
            emoji = "",
            letters = listOf("ا", "ن", "ا", "ر"),
            syllabusTagUrdu = "جماعت اول • ۴ حروف",
            colorHex = 0xFFE53935,
            drawableRes = R.drawable.ic_pomegranate,
            ttsUrdu = "اَنار"
        ),
        JorhTorhPuzzle(
            id = "sooraj",
            wordUrdu = "سورج",
            wordRomanForTts = "Soo-raj",
            english = "Sun",
            emoji = "☀️",
            letters = listOf("س", "و", "ر", "ج"),
            syllabusTagUrdu = "جماعت اول • ۴ حروف",
            colorHex = 0xFFEA580C,
            ttsUrdu = "سُورَج"
        ),
        JorhTorhPuzzle(
            id = "baadal",
            wordUrdu = "بادل",
            wordRomanForTts = "Baa-dal",
            english = "Cloud",
            emoji = "☁️",
            letters = listOf("ب", "ا", "د", "ل"),
            syllabusTagUrdu = "جماعت اول • ۴ حروف",
            colorHex = 0xFF0288D1,
            ttsUrdu = "بادَل"
        ),
        JorhTorhPuzzle(
            id = "doodh",
            wordUrdu = "دودھ",
            wordRomanForTts = "Doodh",
            english = "Milk",
            emoji = "🥛",
            letters = listOf("د", "و", "د", "ھ"),
            syllabusTagUrdu = "بھاری حروف • ۴ حروف",
            colorHex = 0xFF00897B,
            ttsUrdu = "دُودھ"
        ),
        JorhTorhPuzzle(
            id = "gaajar",
            wordUrdu = "گاجر",
            wordRomanForTts = "Gaa-jar",
            english = "Carrot",
            emoji = "🥕",
            letters = listOf("گ", "ا", "ج", "ر"),
            syllabusTagUrdu = "جماعت اول • ۴ حروف",
            colorHex = 0xFFD97706,
            ttsUrdu = "گاجَر"
        )
    )

    val sentences: List<SentenceLesson> = listOf(
        SentenceLesson(
            id = "s_khana",
            sentenceUrdu = "میں نے کھانا کھایا۔",
            wordsUrdu = listOf("میں", "نے", "کھانا", "کھایا۔"),
            romanForTts = "Main ne khaana khaya",
            english = "I ate food.",
            emoji = "🍽️",
            colorHex = 0xFF0F766E,
            categoryUrdu = "میرا گھر"
        ),
        SentenceLesson(
            id = "s_doodh",
            sentenceUrdu = "میں نے تازہ دودھ پیا۔",
            wordsUrdu = listOf("میں", "نے", "تازہ", "دودھ", "پیا۔"),
            romanForTts = "Main ne taza doodh piya",
            english = "I drank fresh milk.",
            emoji = "🥛",
            colorHex = 0xFF1E88E5,
            categoryUrdu = "میرا گھر"
        ),
        SentenceLesson(
            id = "s_basta",
            sentenceUrdu = "یہ میرا اسکول کا بستہ ہے۔",
            wordsUrdu = listOf("یہ", "میرا", "اسکول", "کا", "بستہ", "ہے۔"),
            romanForTts = "Yeh mera school ka basta hai",
            english = "This is my school bag.",
            emoji = "🎒",
            colorHex = 0xFFD81B60,
            categoryUrdu = "میرا گھر"
        ),
        SentenceLesson(
            id = "s_ghar",
            sentenceUrdu = "یہ میرا پیارا گھر ہے۔",
            wordsUrdu = listOf("یہ", "میرا", "پیارا", "گھر", "ہے۔"),
            romanForTts = "Yeh mera pyara ghar hai",
            english = "This is my lovely home.",
            emoji = "🏠",
            colorHex = 0xFFFB8C00,
            categoryUrdu = "میرا گھر"
        ),
        SentenceLesson(
            id = "s_sooraj",
            sentenceUrdu = "صبح سورج نکل آیا ہے۔",
            wordsUrdu = listOf("صبح", "سورج", "نکل", "آیا", "ہے۔"),
            romanForTts = "Subah sooraj nikal aaya hai",
            english = "In the morning the sun has risen.",
            emoji = "☀️",
            colorHex = 0xFFE65100,
            categoryUrdu = "جانور و قدرت"
        ),
        SentenceLesson(
            id = "s_titli",
            sentenceUrdu = "تتلی پھول پر بیٹھی ہے۔",
            wordsUrdu = listOf("تتلی", "پھول", "پر", "بیٹھی", "ہے۔"),
            romanForTts = "Titli phool par baithi hai",
            english = "The butterfly is sitting on a flower.",
            emoji = "🦋",
            colorHex = 0xFF8E24AA,
            categoryUrdu = "جانور و قدرت"
        ),
        SentenceLesson(
            id = "s_bakri",
            sentenceUrdu = "بکری ہری گھاس کھاتی ہے۔",
            wordsUrdu = listOf("بکری", "ہری", "گھاس", "کھاتی", "ہے۔"),
            romanForTts = "Bakri hari ghaas khaati hai",
            english = "The goat eats green grass.",
            emoji = "🐐",
            colorHex = 0xFF43A047,
            categoryUrdu = "جانور و قدرت"
        ),
        SentenceLesson(
            id = "s_paani",
            sentenceUrdu = "پانی ہمیشہ صاف پینا چاہیے۔",
            wordsUrdu = listOf("پانی", "ہمیشہ", "صاف", "پینا", "چاہیے۔"),
            romanForTts = "Paani hamesha saaf peena chahiye",
            english = "Always drink clean water.",
            emoji = "💧",
            colorHex = 0xFF0288D1,
            categoryUrdu = "اچھی عادتیں"
        ),
        SentenceLesson(
            id = "s_kitaab",
            sentenceUrdu = "میں روزانہ کتاب پڑھتا ہوں۔",
            wordsUrdu = listOf("میں", "روزانہ", "کتاب", "پڑھتا", "ہوں۔"),
            romanForTts = "Main rozana kitaab parhta hoon",
            english = "I read a book every day.",
            emoji = "📖",
            colorHex = 0xFF5E35B1,
            categoryUrdu = "اچھی عادتیں"
        ),
        SentenceLesson(
            id = "s_ammi",
            sentenceUrdu = "امی جان نے مجھے پیار کیا۔",
            wordsUrdu = listOf("امی", "جان", "نے", "مجھے", "پیار", "کیا۔"),
            romanForTts = "Ammi jaan ne mujhe pyaar kiya",
            english = "Mother showed me affection.",
            emoji = "🏡",
            colorHex = 0xFFD97706,
            categoryUrdu = "میرا گھر"
        ),
        SentenceLesson(
            id = "s_khel",
            sentenceUrdu = "ہم سب مل کر کھیلتے ہیں۔",
            wordsUrdu = listOf("ہم", "سب", "مل", "کر", "کھیلتے", "ہیں۔"),
            romanForTts = "Hum sab mil kar kheltay hain",
            english = "We all play together.",
            emoji = "⚽",
            colorHex = 0xFF059669,
            categoryUrdu = "اچھی عادتیں"
        ),
        SentenceLesson(
            id = "s_sach",
            sentenceUrdu = "ہمیشہ سچ بولنا چاہیے۔",
            wordsUrdu = listOf("ہمیشہ", "سچ", "بولنا", "چاہیے۔"),
            romanForTts = "Hamesha sach bolna chahiye",
            english = "One should always speak the truth.",
            emoji = "🌟",
            colorHex = 0xFFCA8A04,
            categoryUrdu = "اچھی عادتیں"
        ),
        SentenceLesson(
            id = "s_pakistan",
            sentenceUrdu = "میرا پیارا وطن پاکستان ہے۔",
            wordsUrdu = listOf("میرا", "پیارا", "وطن", "پاکستان", "ہے۔"),
            romanForTts = "Mera pyara watan Pakistan hai",
            english = "My beloved homeland is Pakistan.",
            emoji = "🇵🇰",
            colorHex = 0xFF16A34A,
            categoryUrdu = "میرا گھر"
        ),
        SentenceLesson(
            id = "s_salam",
            sentenceUrdu = "بڑوں کو سلام کرنا چاہیے۔",
            wordsUrdu = listOf("بڑوں", "کو", "سلام", "کرنا", "چاہیے۔"),
            romanForTts = "Baron ko salam karna chahiye",
            english = "One should greet elders with salam.",
            emoji = "🤝",
            colorHex = 0xFF00897B,
            categoryUrdu = "اچھی عادتیں"
        ),
        SentenceLesson(
            id = "s_qalam",
            sentenceUrdu = "یہ میرا نیلا قلم ہے۔",
            wordsUrdu = listOf("یہ", "میرا", "نیلا", "قلم", "ہے۔"),
            romanForTts = "Yeh mera neela qalam hai",
            english = "This is my blue pen.",
            emoji = "🖊️",
            colorHex = 0xFF1E88E5,
            categoryUrdu = "میرا گھر"
        ),
        SentenceLesson(
            id = "s_phool",
            sentenceUrdu = "باغ میں سرخ پھول کھلے ہیں۔",
            wordsUrdu = listOf("باغ", "میں", "سرخ", "پھول", "کھلے", "ہیں۔"),
            romanForTts = "Baagh mein surkh phool khilay hain",
            english = "Red flowers have bloomed in the garden.",
            emoji = "🌹",
            colorHex = 0xFFE11D48,
            categoryUrdu = "جانور و قدرت"
        ),
        SentenceLesson(
            id = "s_per",
            sentenceUrdu = "درخت پر ایک طوطا بیٹھا ہے۔",
            wordsUrdu = listOf("درخت", "پر", "ایک", "طوطا", "بیٹھا", "ہے۔"),
            romanForTts = "Darakht par aik tota baitha hai",
            english = "A parrot is sitting on the tree.",
            emoji = "🦜",
            colorHex = 0xFF16A34A,
            categoryUrdu = "جانور و قدرت"
        ),
        SentenceLesson(
            id = "s_billi",
            sentenceUrdu = "بلی مچھلی شوق سے کھاتی ہے۔",
            wordsUrdu = listOf("بلی", "مچھلی", "شوق", "سے", "کھاتی", "ہے۔"),
            romanForTts = "Billi machli shouq se khaati hai",
            english = "The cat eats fish with delight.",
            emoji = "🐱",
            colorHex = 0xFFD97706,
            categoryUrdu = "جانور و قدرت"
        ),
        SentenceLesson(
            id = "s_chand",
            sentenceUrdu = "رات کو آسمان پر چاند چمکتا ہے۔",
            wordsUrdu = listOf("رات", "کو", "آسمان", "پر", "چاند", "چمکتا", "ہے۔"),
            romanForTts = "Raat ko aasman par chaand chamakta hai",
            english = "The moon shines in the sky at night.",
            emoji = "🌙",
            colorHex = 0xFF6366F1,
            categoryUrdu = "جانور و قدرت"
        ),
        SentenceLesson(
            id = "s_kitaab_table",
            sentenceUrdu = "میز پر بہت اچھی کتابیں ہیں۔",
            wordsUrdu = listOf("میز", "پر", "بہت", "اچھی", "کتابیں", "ہیں۔"),
            romanForTts = "Mez par bohat achi kitaabein hain",
            english = "There are very good books on the table.",
            emoji = "📚",
            colorHex = 0xFF8E24AA,
            categoryUrdu = "میرا گھر"
        ),
        SentenceLesson(
            id = "s_thanda_paani",
            sentenceUrdu = "گرمی میں ٹھنڈا پانی پیو۔",
            wordsUrdu = listOf("گرمی", "میں", "ٹھنڈا", "پانی", "پیو۔"),
            romanForTts = "Garmi mein thanda paani piyo",
            english = "Drink cold water in the summer.",
            emoji = "🧊",
            colorHex = 0xFF0288D1,
            categoryUrdu = "اچھی عادتیں"
        ),
        SentenceLesson(
            id = "s_maano",
            sentenceUrdu = "ہماری بلی کا نام مانو ہے۔",
            wordsUrdu = listOf("ہماری", "بلی", "کا", "نام", "مانو", "ہے۔"),
            romanForTts = "Hamari billi ka naam Maano hai",
            english = "Our cat's name is Maano.",
            emoji = "🐾",
            colorHex = 0xFF9333EA,
            categoryUrdu = "جانور و قدرت"
        ),
        SentenceLesson(
            id = "s_safai",
            sentenceUrdu = "صفائی نصف ایمان ہے۔",
            wordsUrdu = listOf("صفائی", "نصف", "ایمان", "ہے۔"),
            romanForTts = "Safai nisf iman hai",
            english = "Cleanliness is half of faith.",
            emoji = "✨",
            colorHex = 0xFF059669,
            categoryUrdu = "اچھی عادتیں"
        ),
        SentenceLesson(
            id = "s_duaa",
            sentenceUrdu = "صبح اٹھ کر دعا مانگنی چاہیے۔",
            wordsUrdu = listOf("صبح", "اٹھ", "کر", "دعا", "مانگنی", "چاہیے۔"),
            romanForTts = "Subah uth kar dua mangni chahiye",
            english = "One should pray after waking up in the morning.",
            emoji = "🤲",
            colorHex = 0xFFCA8A04,
            categoryUrdu = "اچھی عادتیں"
        ),
        SentenceLesson(
            id = "s_school_saaf",
            sentenceUrdu = "میرا اسکول بہت صاف ستھرا ہے۔",
            wordsUrdu = listOf("میرا", "اسکول", "بہت", "صاف", "ستھرا", "ہے۔"),
            romanForTts = "Mera school bohat saaf suthra hai",
            english = "My school is very neat and clean.",
            emoji = "🏫",
            colorHex = 0xFF0F766E,
            categoryUrdu = "میرا اسکول"
        ),
        SentenceLesson(
            id = "s_ustaad",
            sentenceUrdu = "استاد ہمیں پیار سے پڑھاتے ہیں۔",
            wordsUrdu = listOf("استاد", "ہمیں", "پیار", "سے", "پڑھاتے", "ہیں۔"),
            romanForTts = "Ustaad hamein pyaar se parhatay hain",
            english = "The teacher teaches us with kindness.",
            emoji = "👩‍🏫",
            colorHex = 0xFF1E88E5,
            categoryUrdu = "میرا اسکول"
        ),
        SentenceLesson(
            id = "s_kaapi",
            sentenceUrdu = "ہم کاپی پر خوش خط لکھتے ہیں۔",
            wordsUrdu = listOf("ہم", "کاپی", "پر", "خوش", "خط", "لکھتے", "ہیں۔"),
            romanForTts = "Hum kaapi par khush khat likhtay hain",
            english = "We write neatly in our notebook.",
            emoji = "📝",
            colorHex = 0xFF8E24AA,
            categoryUrdu = "میرا اسکول"
        ),
        SentenceLesson(
            id = "s_barish",
            sentenceUrdu = "بارش میں پودے ہرے ہو جاتے ہیں۔",
            wordsUrdu = listOf("بارش", "میں", "پودے", "ہرے", "ہو", "جاتے", "ہیں۔"),
            romanForTts = "Baarish mein pauday haray ho jaatay hain",
            english = "Plants turn green in the rain.",
            emoji = "🌧️",
            colorHex = 0xFF00ACC1,
            categoryUrdu = "جانور و قدرت"
        ),
        SentenceLesson(
            id = "s_daant",
            sentenceUrdu = "سونے سے پہلے دانت صاف کریں۔",
            wordsUrdu = listOf("سونے", "سے", "پہلے", "دانت", "صاف", "کریں۔"),
            romanForTts = "Sonay se pehle daant saaf karein",
            english = "Brush your teeth before sleeping.",
            emoji = "🪥",
            colorHex = 0xFF16A34A,
            categoryUrdu = "اچھی عادتیں"
        ),
        SentenceLesson(
            id = "s_chidiya",
            sentenceUrdu = "ننھی چڑیا درخت پر گیت گاتی ہے۔",
            wordsUrdu = listOf("ننھی", "چڑیا", "درخت", "پر", "گیت", "گاتی", "ہے۔"),
            romanForTts = "Nanhi chiriya darakht par geet gaati hai",
            english = "The little sparrow sings a song on the tree.",
            emoji = "🐦",
            colorHex = 0xFFFB8C00,
            categoryUrdu = "جانور و قدرت"
        )
    )

    val adabItems: List<AdabItem> = listOf(
        AdabItem(
            id = "salam",
            urdu = "السلام علیکم",
            romanForTts = "Assalam-u-Alaikum",
            english = "Peace be upon you",
            emoji = "🤝",
            lessonNoteUrdu = "والدین، اساتذہ اور دوستوں کو مسکرا کر سلام کریں!",
            colorHex = 0xFF00897B,
            ttsUrdu = "السلام علیکم"
        ),
        AdabItem(
            id = "bismillah",
            urdu = "بسم اللہ الرحمن الرحیم",
            romanForTts = "Bismillah hir Rahman nir Raheem",
            english = "In the name of Allah, the Most Merciful",
            emoji = "",
            lessonNoteUrdu = "پڑھنے، کھانے اور ہر اچھے کام سے پہلے بسم اللہ پڑھیں۔",
            colorHex = 0xFF1E88E5,
            ttsUrdu = "بسم اللہ الرحمن الرحیم"
        ),
        AdabItem(
            id = "alhamdulillah",
            urdu = "الحمد للہ",
            romanForTts = "Al-hamdu-lillah",
            english = "All praise is for Allah",
            emoji = "",
            lessonNoteUrdu = "کام مکمل ہونے یا کھانے کے بعد اللہ کا شکر ادا کریں۔",
            colorHex = 0xFF43A047,
            ttsUrdu = "الحمد للہ"
        ),
        AdabItem(
            id = "jazakallah",
            urdu = "جزاک اللہ خیرا",
            romanForTts = "Jazak-Allahu Khairan",
            english = "May Allah reward you with goodness",
            emoji = "",
            lessonNoteUrdu = "جب کوئی دوست آپ کے ساتھ نیکی یا مدد کرے تو یہ پیاری دعا دیں۔",
            colorHex = 0xFF00ACC1,
            ttsUrdu = "جزاک اللہ خیرا"
        ),
        AdabItem(
            id = "mashaallah",
            urdu = "ما شاء اللہ",
            romanForTts = "Masha-Allah",
            english = "As Allah has willed",
            emoji = "",
            lessonNoteUrdu = "جب کوئی اچھی یا خوبصورت چیز دیکھیں تو ما شاء اللہ کہیں۔",
            colorHex = 0xFF0288D1,
            ttsUrdu = "ما شاء اللہ"
        ),
        AdabItem(
            id = "inshaallah",
            urdu = "ان شاء اللہ",
            romanForTts = "Insha-Allah",
            english = "If Allah wills",
            emoji = "",
            lessonNoteUrdu = "آنے والے کل کے کسی بھی اچھے ارادے پر ان شاء اللہ کہیں۔",
            colorHex = 0xFF5E35B1,
            ttsUrdu = "ان شاء اللہ"
        ),
        AdabItem(
            id = "subhanallah",
            urdu = "سبحان اللہ",
            romanForTts = "Subhan-Allah",
            english = "Glory be to Allah",
            emoji = "",
            lessonNoteUrdu = "پھول، چاند، تارے اور قدرت کی خوبصورتی دیکھ کر سبحان اللہ کہیں۔",
            colorHex = 0xFF00796B,
            ttsUrdu = "سبحان اللہ"
        ),
        AdabItem(
            id = "shukriya",
            urdu = "شکریہ",
            romanForTts = "Shukriya",
            english = "Thank you",
            emoji = "🌸",
            lessonNoteUrdu = "جب کوئی مدد کرے یا تحفہ دے تو شکریہ ادا کریں۔",
            colorHex = 0xFFD81B60,
            ttsUrdu = "شکریہ"
        ),
        AdabItem(
            id = "maaf_kijiye",
            urdu = "معاف کیجیے",
            romanForTts = "Maaf kee-ji-ye",
            english = "Excuse me / I am sorry",
            emoji = "💐",
            lessonNoteUrdu = "اگر غلطی ہو جائے تو فوراً نرمی سے معافی مانگ لیں۔",
            colorHex = 0xFF8E24AA,
            ttsUrdu = "معاف کیجیے"
        ),
        AdabItem(
            id = "ammi_abbu",
            urdu = "امی جان اور ابو جان",
            romanForTts = "Ammi Jaan aur Abbu Jaan",
            english = "Dear Mother & Father",
            emoji = "🏡",
            lessonNoteUrdu = "والدین کی بات توجہ سے سنیں اور ہمیشہ نرمی سے بولیں۔",
            colorHex = 0xFFFB8C00,
            ttsUrdu = "اَمّی جان اَور اَبّو جان"
        ),
        AdabItem(
            id = "pakistan",
            urdu = "میرا پیارا پاکستان",
            romanForTts = "Mera Pyara Pakistan",
            english = "My Beloved Pakistan",
            emoji = "🇵🇰",
            lessonNoteUrdu = "اپنے گھر، اسکول اور ماحول کو صاف ستھرا رکھیں!",
            colorHex = 0xFF2E7D32,
            ttsUrdu = "میرا پیارا پاکستان"
        ),
        AdabItem(
            id = "khush_aamdeed",
            urdu = "خوش آمدید",
            romanForTts = "Khush Aamdeed",
            english = "Welcome",
            emoji = "🌼",
            lessonNoteUrdu = "گھر آنے والے مہمان کا مسکرا کر استقبال کریں۔",
            colorHex = 0xFF00ACC1,
            ttsUrdu = "خُوش آمَدید"
        ),
        AdabItem(
            id = "subah_bakhair",
            urdu = "صبح بخیر",
            romanForTts = "Subah Bakhair",
            english = "Good Morning",
            emoji = "🌅",
            lessonNoteUrdu = "صبح اٹھ کر گھر والوں کو مسکرا کر نیا دن مبارک کہیں۔",
            colorHex = 0xFFEA580C,
            ttsUrdu = "صُبح بَخیر"
        ),
        AdabItem(
            id = "allah_hafiz",
            urdu = "اللہ حافظ",
            romanForTts = "Allah Hafiz",
            english = "May Allah protect you",
            emoji = "",
            lessonNoteUrdu = "گھر یا اسکول سے رخصت ہوتے وقت پیار سے اللہ حافظ کہیں۔",
            colorHex = 0xFF0F766E,
            ttsUrdu = "اللہ حافِظ"
        )
    )

    fun generateQuizQuestions(): List<QuizQuestion> {
        val letterQuestions = letters.shuffled().take(3).map { target ->
            val distractors = letters.filter { it.id != target.id }.shuffled().take(3)
            val allOptions = (listOf(target) + distractors).shuffled().map {
                val primaryWord = it.words.first()
                QuizOption(
                    id = it.id,
                    displayUrdu = it.char,
                    englishHint = primaryWord.english,
                    emoji = primaryWord.emoji,
                    colorHex = it.colorHex,
                    drawableRes = primaryWord.drawableRes
                )
            }
            val targetWord = target.words.first()
            QuizQuestion(
                id = "q_letter_${target.id}",
                promptUrdu = "سنی گئی آواز والا حرف «${target.nameUrdu}» چنیں",
                promptHintEmoji = targetWord.emoji,
                spokenUrdu = "${target.ttsNameUrdu}، ${targetWord.ttsUrdu}",
                spokenPhonetic = "${target.nameRomanForTts}, ${target.phonicSoundForTts}, ${targetWord.romanForTts}",
                options = allOptions,
                correctId = target.id,
                promptHintDrawableRes = targetWord.drawableRes
            )
        }

        val wordPool = letters.map { it to it.words.first() }.shuffled().take(3)
        val wordQuestions = wordPool.map { (letter, word) ->
            val distractors = letters.filter { it.id != letter.id }.shuffled().take(3)
            val options = (listOf(letter to word) + distractors.map { it to it.words.first() })
                .shuffled()
                .map { (l, w) ->
                    QuizOption(
                        id = l.id,
                        displayUrdu = w.urdu,
                        englishHint = w.english,
                        emoji = w.emoji,
                        colorHex = l.colorHex,
                        drawableRes = w.drawableRes
                    )
                }
            QuizQuestion(
                id = "q_word_${letter.id}",
                promptUrdu = "تصویر اور آواز کے مطابق درست اُردو لفظ چنیں",
                promptHintEmoji = word.emoji,
                spokenUrdu = word.ttsUrdu,
                spokenPhonetic = "${word.romanForTts}, ${word.english}",
                options = options,
                correctId = letter.id,
                promptHintDrawableRes = word.drawableRes
            )
        }

        val bhaariQuestions = bhaariLetters.shuffled().take(2).map { target ->
            val distractors = bhaariLetters.filter { it.id != target.id }.shuffled().take(3)
            val options = (listOf(target) + distractors).shuffled().map {
                QuizOption(
                    id = it.id,
                    displayUrdu = it.combinedChar,
                    englishHint = it.exampleEnglish,
                    emoji = it.emoji,
                    colorHex = it.colorHex,
                    drawableRes = it.drawableRes
                )
            }
            QuizQuestion(
                id = "q_bhaari_${target.id}",
                promptUrdu = "بھاری حرف چنیں: «${target.exampleUrdu}» کس سے بنتا ہے؟",
                promptHintEmoji = target.emoji,
                spokenUrdu = "${target.ttsSyllableUrdu}، ${target.exampleTtsUrdu}",
                spokenPhonetic = "${target.nameRomanForTts}, ${target.exampleRomanForTts}",
                options = options,
                correctId = target.id,
                promptHintDrawableRes = target.drawableRes
            )
        }

        val shapeQuestions = urduShapes.shuffled().take(2).map { target ->
            val distractors = urduShapes.filter { it.id != target.id }.shuffled().take(3)
            val options = (listOf(target) + distractors).shuffled().map {
                QuizOption(
                    id = it.id,
                    displayUrdu = it.nameUrdu,
                    englishHint = it.english,
                    emoji = "",
                    colorHex = it.colorHex,
                    shapeKind = it.kind
                )
            }
            QuizQuestion(
                id = "q_shape_${target.id}",
                promptUrdu = "آواز اور شکل کے مطابق درست اُردو نام چنیں",
                promptHintEmoji = "",
                spokenUrdu = "${target.ttsUrdu}۔ ${target.ttsHintUrdu}",
                spokenPhonetic = "${target.romanForTts}, ${target.english}",
                options = options,
                correctId = target.id,
                promptShapeKind = target.kind
            )
        }

        return (letterQuestions + wordQuestions + bhaariQuestions + shapeQuestions).shuffled()
    }

    fun generateHarkaatQuizQuestions(): List<QuizQuestion> {
        val harkatQs = harkatBaseLetters.shuffled().take(4).mapIndexed { idx, base ->
            val targetType = HarkatType.entries[idx % HarkatType.entries.size]
            val targetSyllable = "${base.char}${targetType.diacritic}"
            val (exampleUrdu, exampleRoman, meaning) = when (targetType) {
                HarkatType.ZABAR -> Triple(base.zabarWordUrdu, base.zabarWordRomanForTts, base.zabarMeaning)
                HarkatType.ZER -> Triple(base.zerWordUrdu, base.zerWordRomanForTts, base.zerMeaning)
                HarkatType.PESH -> Triple(base.peshWordUrdu, base.peshWordRomanForTts, base.peshMeaning)
            }
            val otherBase = harkatBaseLetters.filter { it.char != base.char }.shuffled().first()
            val candidateOptions = mutableListOf(
                QuizOption(
                    id = "h_${base.char}_${targetType.name}",
                    displayUrdu = targetSyllable,
                    englishHint = meaning,
                    emoji = "",
                    colorHex = targetType.colorHex
                )
            )
            HarkatType.entries.filter { it != targetType }.forEach { otherType ->
                val otherMeaning = when (otherType) {
                    HarkatType.ZABAR -> base.zabarMeaning
                    HarkatType.ZER -> base.zerMeaning
                    HarkatType.PESH -> base.peshMeaning
                }
                candidateOptions.add(
                    QuizOption(
                        id = "h_${base.char}_${otherType.name}",
                        displayUrdu = "${base.char}${otherType.diacritic}",
                        englishHint = otherMeaning,
                        emoji = "",
                        colorHex = otherType.colorHex
                    )
                )
            }
            val distractorMeaning = when (targetType) {
                HarkatType.ZABAR -> otherBase.zabarMeaning
                HarkatType.ZER -> otherBase.zerMeaning
                HarkatType.PESH -> otherBase.peshMeaning
            }
            candidateOptions.add(
                QuizOption(
                    id = "h_${otherBase.char}_${targetType.name}",
                    displayUrdu = "${otherBase.char}${targetType.diacritic}",
                    englishHint = distractorMeaning,
                    emoji = "",
                    colorHex = 0xFF00897B
                )
            )
            QuizQuestion(
                id = "q_harkat_${base.char}_${targetType.name}",
                promptUrdu = "حرکت کی آواز پہچانیں: «$exampleUrdu» کی پہلی آواز کون سی ہے؟",
                promptHintEmoji = "🔊",
                spokenUrdu = "${base.nameUrdu} ${targetType.titleUrdu} $targetSyllable، $exampleUrdu",
                spokenPhonetic = "${base.nameRomanForTts} ${targetType.titleRomanForTts} ${base.romanStemForTts}${targetType.romanSuffixForTts}, $exampleRoman",
                options = candidateOptions.shuffled(),
                correctId = "h_${base.char}_${targetType.name}"
            )
        }

        val longVowelQs = longVowelBaseLetters.shuffled().take(4).mapIndexed { idx, base ->
            val targetType = LongVowelType.entries[idx % LongVowelType.entries.size]
            val targetSyllable = "${base.char}${targetType.vowelChar}"
            val (wordTts, wordRoman, meaning) = when (targetType) {
                LongVowelType.ALIF -> Triple(base.alifWordTts, base.alifWordRoman, base.alifMeaning)
                LongVowelType.WAW -> Triple(base.wawWordTts, base.wawWordRoman, base.wawMeaning)
                LongVowelType.CHOTI_YAY -> Triple(base.chotiYayWordTts, base.chotiYayWordRoman, base.chotiYayMeaning)
                LongVowelType.BARI_YAY -> Triple(base.bariYayWordTts, base.bariYayWordRoman, base.bariYayMeaning)
            }
            val options = LongVowelType.entries.map { vType ->
                val vMeaning = when (vType) {
                    LongVowelType.ALIF -> base.alifMeaning
                    LongVowelType.WAW -> base.wawMeaning
                    LongVowelType.CHOTI_YAY -> base.chotiYayMeaning
                    LongVowelType.BARI_YAY -> base.bariYayMeaning
                }
                QuizOption(
                    id = "lv_${base.char}_${vType.name}",
                    displayUrdu = "${base.char}${vType.vowelChar}",
                    englishHint = vMeaning,
                    emoji = "",
                    colorHex = vType.colorHex
                )
            }.shuffled()
            val vowelNameUrdu = when (targetType) {
                LongVowelType.ALIF -> "الف"
                LongVowelType.WAW -> "واؤ"
                LongVowelType.CHOTI_YAY -> "چھوٹی یے"
                LongVowelType.BARI_YAY -> "بڑی ے"
            }
            QuizQuestion(
                id = "q_lv_${base.char}_${targetType.name}",
                promptUrdu = "آواز سن کر درست حرفِ عِلّت والا جوڑ چنیں",
                promptHintEmoji = "🎵",
                spokenUrdu = "${base.nameUrdu} $vowelNameUrdu $targetSyllable، $wordTts",
                spokenPhonetic = "${base.romanStem}${targetType.romanSuffix}, $wordRoman",
                options = options,
                correctId = "lv_${base.char}_${targetType.name}"
            )
        }

        return (harkatQs + longVowelQs).shuffled()
    }

    fun buildSharartiNauDeck(): List<UrduLetter> {
        val nonJoining = letters.filter { it.isSharartiNau }.shuffled().take(5)
        val joining = letters.filter { it.joinsLeft }.shuffled().take(5)
        return (nonJoining + joining).shuffled()
    }
}
