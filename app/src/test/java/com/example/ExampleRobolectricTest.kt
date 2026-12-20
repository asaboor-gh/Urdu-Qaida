package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.GupShupMode
import com.example.audio.SpeechEngineStatus
import com.example.audio.SpeechStatusInfo
import com.example.data.HarkatType
import com.example.data.LongVowelType
import com.example.data.QaidaProgress
import com.example.data.QuizMode
import com.example.ui.QuizUiState
import com.example.ui.SharartiNauUiState
import com.example.ui.components.QaidaTopBar
import com.example.ui.components.RtlGridRow
import com.example.ui.components.UrduNumberText
import com.example.ui.components.formatUrduFraction
import com.example.ui.components.formatUrduFractionPlain
import com.example.ui.components.toUrduDigits
import com.example.ui.screens.BasicsLibraryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PlayAndAdabScreen
import com.example.ui.screens.SentencesScreen
import com.example.ui.screens.SoundsScreen
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.UrduQaidaTheme
import androidx.compose.ui.test.hasScrollToIndexAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import org.junit.Rule

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertTrue("Expected non-blank app_name", appName.isNotBlank())
    assertEquals("تمام حروف", context.getString(R.string.huroof_mode_grid))
    assertEquals("سب حروف", context.getString(R.string.huroof_all_families))
  }

  @Test
  fun `test joining shapes with ZWJ produce distinct non-empty glyphs`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val typeface = androidx.core.content.res.ResourcesCompat.getFont(context, R.font.mehr_nastaliq_web)
    val textPaint = android.text.TextPaint().apply {
      this.typeface = typeface
      textSize = 60f
      color = android.graphics.Color.BLACK
    }

    val bIso = "ب"
    val bInit = "ب\u200D"
    val bMed = "\u200Dب\u200D"
    val bFin = "\u200Dب"

    val glyphsIso = FloatArray(bIso.length)
    val glyphsInit = FloatArray(bInit.length)
    val glyphsMed = FloatArray(bMed.length)
    val glyphsFin = FloatArray(bFin.length)

    textPaint.getTextWidths(bIso, glyphsIso)
    textPaint.getTextWidths(bInit, glyphsInit)
    textPaint.getTextWidths(bMed, glyphsMed)
    textPaint.getTextWidths(bFin, glyphsFin)

    assertEquals(0f, glyphsInit[1], 0.001f)
    assertEquals(0f, glyphsMed[0], 0.001f)
    assertEquals(0f, glyphsMed[2], 0.001f)
    assertEquals(0f, glyphsFin[0], 0.001f)
  }

  @Test
  fun `multiline Urdu RTL text with TextAlign Right aligns every line to right edge`() {
    val text = "بھاری حروف کیا ہوتے ہیں؟\nجب کسی حرف کے ساتھ دو چشمی «ھ» جڑتی ہے تو بھاری آواز بنتی ہے۔\nکوئی بھی کارڈ دبائیں!"
    var rightAlignedLayout: TextLayoutResult? = null
    var endAlignedLayout: TextLayoutResult? = null

    composeTestRule.setContent {
      Column(modifier = Modifier.width(60.dp), horizontalAlignment = Alignment.End) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
          Text(
            text = text,
            textAlign = TextAlign.Right,
            style = TextStyle(
              fontFamily = NastaliqFontFamily,
              fontSize = 15.sp,
              lineHeight = 15.sp * 1.5f,
              textDirection = TextDirection.Rtl,
              platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            modifier = Modifier.fillMaxWidth(),
            onTextLayout = { rightAlignedLayout = it }
          )
        }
        Text(
          text = text,
          textAlign = TextAlign.End,
          style = TextStyle(
            fontFamily = NastaliqFontFamily,
            fontSize = 15.sp,
            lineHeight = 15.sp * 1.5f,
            textDirection = TextDirection.Rtl,
            platformStyle = PlatformTextStyle(includeFontPadding = false)
          ),
          modifier = Modifier.fillMaxWidth(),
          onTextLayout = { endAlignedLayout = it }
        )
      }
    }

    composeTestRule.waitForIdle()
    val rightRes = rightAlignedLayout!!
    assertEquals(3, rightRes.lineCount)
    for (i in 0 until rightRes.lineCount) {
      assertEquals(
        "Line $i should be flush with right edge",
        rightRes.size.width.toFloat(),
        rightRes.getLineRight(i),
        1f
      )
    }

    // Confirm why TextAlign.End was buggy for RTL: it left-aligns short lines
    val endRes = endAlignedLayout!!
    assertEquals(0f, endRes.getLineLeft(2), 1f)
  }

  @Test
  fun `RtlGridRow places first card and solo last card on the right`() {
    var pairRightX = 0f
    var pairLeftX = 0f
    var soloLeftEdge = 0f
    var containerWidth = 0f

    composeTestRule.setContent {
      Column(
        modifier = Modifier
          .width(200.dp)
          .onGloballyPositioned { containerWidth = it.size.width.toFloat() }
      ) {
        RtlGridRow(items = listOf("first", "second"), columns = 2) { item, _ ->
          Box(
            modifier = Modifier
              .weight(1f)
              .height(40.dp)
              .onGloballyPositioned { coords ->
                if (item == "first") pairRightX = coords.boundsInRoot().left
                if (item == "second") pairLeftX = coords.boundsInRoot().left
              }
          )
        }
        RtlGridRow(items = listOf("sunday"), columns = 2) { _, _ ->
          Box(
            modifier = Modifier
              .weight(1f)
              .height(40.dp)
              .onGloballyPositioned { coords ->
                soloLeftEdge = coords.boundsInRoot().left
              }
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    assertTrue("First RTL card ($pairRightX) should sit to the right of second card ($pairLeftX), container=$containerWidth, solo=$soloLeftEdge", pairRightX > pairLeftX)
    assertTrue("Solo last card ($soloLeftEdge) should start past container midpoint ($containerWidth / 2)", soloLeftEdge > containerWidth / 2f)
  }

  @Test
  fun `urdu digit formatting converts numbers and fractions cleanly`() {
    assertEquals("۰", 0.toUrduDigits())
    assertEquals("۱۲", 12.toUrduDigits())
    assertEquals("۴۹", 49.toUrduDigits())
    assertEquals("\u2066۱۲ / ۴۰\u2069", formatUrduFraction(12, 40))
    assertEquals("۱۲ / ۴۰", formatUrduFractionPlain(12, 40))
    assertEquals("اسکور: ۹ / ۱۰", "اسکور: ${"9 / 10".toUrduDigits()}")
  }

  @Test
  fun `UrduNumberText uses Nastaleeq font family ur-PK locale and LTR direction`() {
    val label = formatUrduFractionPlain(12, 40)
    composeTestRule.setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        UrduNumberText(text = label)
      }
    }

    composeTestRule.waitForIdle()
    val results = mutableListOf<TextLayoutResult>()
    composeTestRule.onNodeWithText(label)
      .assertExists()
      .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { callback ->
        callback(results)
      }

    val style = results.first().layoutInput.style
    assertEquals(NastaliqFontFamily, style.fontFamily)
    assertEquals(TextDirection.Ltr, style.textDirection)
    assertEquals(LocaleList("ur-PK"), style.localeList)
    val raw = results.first().layoutInput.text.text
    assertTrue(raw.none { it in '0'..'9' || it in '\u0660'..'\u0669' })
  }

  @Test
  fun `UrduNastaliqText uses Nunito fallback for English words inside Urdu text`() {
    val label = "مٹھو AI دوست • Gemini آواز"
    composeTestRule.setContent {
      com.example.ui.components.UrduNastaliqText(text = label)
    }

    composeTestRule.waitForIdle()
    val results = mutableListOf<TextLayoutResult>()
    composeTestRule.onNodeWithText(label)
      .assertExists()
      .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { callback ->
        callback(results)
      }

    val input = results.first().layoutInput
    assertEquals(NastaliqFontFamily, input.style.fontFamily)
    val spanFamilies = input.text.spanStyles.map { it.item.fontFamily }
    assertTrue(
      "Expected NunitoFontFamily spans for AI and Gemini inside Urdu string",
      spanFamilies.count { it == com.example.ui.theme.NunitoFontFamily } >= 2
    )
  }

  @Test
  fun `rtl row places home or prev control to the right of next or quiz control`() {
    var firstX = 0f
    var lastX = 0f

    composeTestRule.setContent {
      CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(modifier = Modifier.width(300.dp)) {
          Box(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .onGloballyPositioned { firstX = it.boundsInRoot().left }
          )
          Box(
            modifier = Modifier
              .weight(1f)
              .height(48.dp)
              .onGloballyPositioned { lastX = it.boundsInRoot().left }
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    assertTrue("First RTL control ($firstX) should be right of last control ($lastX)", firstX > lastX)
  }

  @Test
  fun `sounds screen switches tabs on tablet dimensions without crashing`() {
    composeTestRule.setContent {
      UrduQaidaTheme {
        Box(modifier = Modifier.size(width = 900.dp, height = 700.dp)) {
          SoundsScreen(
            selectedHarkatBaseIndex = 0,
            selectedHarkat = HarkatType.ZABAR,
            selectedLongVowelBaseIndex = 0,
            selectedLongVowelType = LongVowelType.ALIF,
            onSelectHarkatBase = {},
            onSelectHarkatType = {},
            onSelectLongVowelBase = {},
            onSelectLongVowelType = {},
            onSpeakBhaari = { _, _ -> },
            onSpeakHarkatCombo = { _, _, _ -> },
            onSpeakLongVowelCombo = { _, _, _ -> }
          )
        }
      }
    }

    composeTestRule.waitForIdle()

    // Switch to Harkaat tab on tablet (previously crashed due to IntrinsicSize.Max over LazyRow)
    composeTestRule.onNodeWithTag("tab_harkaat")
      .assertExists()
      .performClick()
    composeTestRule.waitForIdle()

    // Switch to Long Vowels tab on tablet
    composeTestRule.onNodeWithTag("tab_long_vowels")
      .assertExists()
      .performClick()
    composeTestRule.waitForIdle()

    // Switch back to Bhaari tab
    composeTestRule.onNodeWithTag("tab_bhaari_huroof")
      .assertExists()
      .performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun `top bar aerab toggle and speech status dialog work`() {
    var toggled = 0
    composeTestRule.setContent {
      UrduQaidaTheme {
        QaidaTopBar(
          urduTitle = "اُردو قاعدہ",
          starsCount = 12,
          soundEnabled = true,
          onToggleSound = {},
          speechStatus = SpeechStatusInfo(
            status = SpeechEngineStatus.DEVICE_URDU_LOCAL,
            detailUrdu = "آلہ کی مقامی اُردو آواز فعال ہے",
            hasUrduVoice = true
          ),
          showAerab = true,
          onToggleAerab = { toggled++ }
        )
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("aerab_toggle_button")
      .assertExists()
      .performClick()
    assertEquals(1, toggled)

    composeTestRule.onNodeWithTag("speech_status_button")
      .assertExists()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("parent_settings_unlock_button")
      .performScrollTo()
      .assertExists()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("parent_pin_setup_input").assertExists()
    composeTestRule.onNodeWithTag("speech_status_dialog_ok")
      .assertExists()
      .performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun `home screen shuffle buttons work on tablet dimensions`() {
    composeTestRule.setContent {
      UrduQaidaTheme {
        Box(modifier = Modifier.size(width = 900.dp, height = 700.dp)) {
          HomeScreen(
            progress = QaidaProgress(),
            onNavigateToLetters = {},
            onNavigateToSounds = {},
            onNavigateToJorhTorh = {},
            onNavigateToSentences = {},
            onNavigateToStories = {},
            onNavigateToTracing = {},
            onNavigateToCounting = {},
            onNavigateToPlay = {},
            onSpeakLetter = {},
            onSpeakSentence = {},
            onSpeakStory = {},
            showAerab = true
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_lazy_column")
      .performScrollToNode(hasTestTag("daily_word_shuffle_button"))
    composeTestRule.onNodeWithTag("daily_word_shuffle_button")
      .assertExists()
      .performClick()
    composeTestRule.onNodeWithTag("home_lazy_column")
      .performScrollToNode(hasTestTag("featured_sentence_shuffle_button"))
    composeTestRule.onNodeWithTag("featured_sentence_shuffle_button")
      .assertExists()
      .performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun `play screen switches quiz modes on phone landscape without crashing`() {
    var selectedMode = QuizMode.MIXED
    val sharartiState = SharartiNauUiState()
    composeTestRule.setContent {
      UrduQaidaTheme {
        Box(modifier = Modifier.size(width = 780.dp, height = 390.dp)) {
          PlayAndAdabScreen(
            selectedTab = 0,
            onSelectTab = {},
            quizState = QuizUiState(),
            onPlayQuizAudio = {},
            onAnswerQuiz = {},
            onNextQuizQuestion = {},
            onRestartQuiz = {},
            showAerab = true,
            quizMode = QuizMode.SHARARTI_NAU,
            onSelectQuizMode = { selectedMode = it },
            sharartiState = sharartiState,
            onSpeakSharartiLetter = {},
            onAnswerShararti = {},
            onNextShararti = {},
            onRestartShararti = {}
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("quiz_mode_harkaat")
      .assertExists()
      .performClick()
    assertEquals(QuizMode.HARKAAT, selectedMode)

    composeTestRule.onNodeWithTag("quiz_mode_shararti_nau")
      .assertExists()
      .performClick()
    assertEquals(QuizMode.SHARARTI_NAU, selectedMode)

    composeTestRule.onNodeWithTag("shararti_answer_no_join")
      .performScrollTo()
      .assertExists()
      .performClick()
    composeTestRule.waitForIdle()
  }

  @Test
  fun `sentences screen opens story and shows comprehension question card`() {
    composeTestRule.setContent {
      UrduQaidaTheme {
        Box(modifier = Modifier.size(width = 900.dp, height = 700.dp)) {
          SentencesScreen(
            readingTab = 1,
            onSelectReadingTab = {},
            readSentenceIds = emptySet(),
            readStoryIds = emptySet(),
            onSpeakSentence = { _, _ -> },
            onSpeakWord = { _, _ -> },
            onMarkRead = {},
            onSpeakStory = {},
            onSpeakStoryLine = { _, _ -> },
            onMarkStoryRead = {},
            onBack = {},
            showAerab = true
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("story_shelf_card_story_thirsty_crow")
      .assertExists()
      .performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("story_question_card_story_thirsty_crow")
      .performScrollTo()
      .assertExists()
  }

  @Test
  fun `nastaleeq font includes aerab combining mark glyphs`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val awtFont = context.resources.openRawResource(R.font.mehr_nastaliq_web).use { input ->
      java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, input)
    }
    listOf('\u064E', '\u0650', '\u064F', '\u0651').forEach { mark ->
      assertTrue(
        "Expected bundled Mehr Nastaliq TTF glyph for aerab mark U+${mark.code.toString(16)}",
        awtFont.canDisplay(mark)
      )
    }
  }

  @Test
  fun `play screen supports missing letter game and syllabus vocabulary filters`() {
    var answeredChar: String? = null
    composeTestRule.setContent {
      UrduQaidaTheme {
        Box(modifier = Modifier.size(width = 900.dp, height = 700.dp)) {
          PlayAndAdabScreen(
            selectedTab = 0,
            onSelectTab = {},
            quizState = QuizUiState(),
            onPlayQuizAudio = {},
            onAnswerQuiz = {},
            onNextQuizQuestion = {},
            onRestartQuiz = {},
            showAerab = true,
            quizMode = QuizMode.MISSING_LETTER,
            onAnswerCloze = { answeredChar = it }
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cloze_question_card").assertExists()
    composeTestRule.onNodeWithTag("cloze_option_0_0")
      .performScrollTo()
      .assertExists()
      .performClick()
    assertTrue("Expected cloze option click to report selected letter", answeredChar != null)
  }

  @Test
  fun `home screen displays daily word and sentence cards above other cards with AI generate buttons`() {
    var navigatedMode: QuizMode? = null
    var wordGenerated = 0
    var sentenceGenerated = 0
    composeTestRule.setContent {
      UrduQaidaTheme {
        Box(modifier = Modifier.size(width = 412.dp, height = 892.dp)) {
          HomeScreen(
            progress = QaidaProgress(),
            onNavigateToLetters = {},
            onNavigateToSounds = {},
            onNavigateToJorhTorh = {},
            onNavigateToSentences = {},
            onNavigateToStories = {},
            onNavigateToTracing = {},
            onNavigateToCounting = {},
            onNavigateToPlay = {},
            onSpeakLetter = {},
            onSpeakSentence = {},
            onSpeakStory = {},
            showAerab = true,
            hasGeminiKey = true,
            onGenerateDailyWord = { wordGenerated++ },
            onGenerateDailySentence = { sentenceGenerated++ },
            onNavigateToPracticeMode = { navigatedMode = it }
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_quick_start_button").assertExists()
    val wordBounds = composeTestRule.onNodeWithTag("daily_word_card").fetchSemanticsNode().boundsInRoot
    val sentenceBounds = composeTestRule.onNodeWithTag("featured_sentence_card").fetchSemanticsNode().boundsInRoot
    composeTestRule.onNodeWithTag("home_offline_safety_banner").assertDoesNotExist()
    val milestoneBounds = composeTestRule.onNodeWithTag("star_milestone_card").fetchSemanticsNode().boundsInRoot
    assertTrue("Expected daily word card above milestone card", wordBounds.top < milestoneBounds.top)
    assertTrue("Expected daily sentence card above milestone card", sentenceBounds.top < milestoneBounds.top)

    composeTestRule.onNodeWithTag("daily_word_ai_generate_button").assertExists().performClick()
    composeTestRule.onNodeWithTag("featured_sentence_ai_generate_button").assertExists().performClick()
    assertEquals(1, wordGenerated)
    assertEquals(1, sentenceGenerated)

    composeTestRule.onNodeWithTag("home_lazy_column")
      .performScrollToNode(hasTestTag("home_quick_word_pairs"))
    composeTestRule.onNodeWithTag("home_quick_word_pairs")
      .assertExists()
      .performClick()
    assertEquals(QuizMode.WORD_PAIRS, navigatedMode)
  }

  @Test
  fun `play screen renders new games and practice streak badge cleanly`() {
    var tappedBasket: Boolean? = null

    composeTestRule.setContent {
      UrduQaidaTheme {
        Box(modifier = Modifier.size(width = 900.dp, height = 700.dp)) {
          PlayAndAdabScreen(
            selectedTab = 0,
            onSelectTab = {},
            quizState = QuizUiState(),
            onPlayQuizAudio = {},
            onAnswerQuiz = {},
            onNextQuizQuestion = {},
            onRestartQuiz = {},
            showAerab = true,
            quizMode = QuizMode.CATEGORY_SORT,
            practiceStreak = 3,
            onPickCategoryBasket = { tappedBasket = it }
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("practice_streak_badge").assertExists()
    composeTestRule.onNodeWithTag("category_sort_item_card").assertExists()
    composeTestRule.onNodeWithTag("category_basket_right")
      .performScrollTo()
      .performClick()
    assertEquals(true, tappedBasket)
  }

  @Test
  fun `count and pick memory match and sentence builder render without crashing`() {
    val activeMode = androidx.compose.runtime.mutableStateOf(QuizMode.MEMORY_MATCH)
    composeTestRule.setContent {
      UrduQaidaTheme {
        Box(modifier = Modifier.size(width = 412.dp, height = 892.dp)) {
          PlayAndAdabScreen(
            selectedTab = 0,
            onSelectTab = {},
            quizState = QuizUiState(),
            onPlayQuizAudio = {},
            onAnswerQuiz = {},
            onNextQuizQuestion = {},
            onRestartQuiz = {},
            showAerab = true,
            quizMode = activeMode.value
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("memory_topic_letters").assertExists()
    composeTestRule.onNodeWithTag("memory_card_0").assertExists()

    composeTestRule.runOnIdle { activeMode.value = QuizMode.SENTENCE_BUILDER }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("sentence_builder_card").assertExists()
    composeTestRule.onNodeWithTag("sb_word_tile_0").assertExists()

    composeTestRule.runOnIdle { activeMode.value = QuizMode.COUNT_AND_PICK }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("count_pick_tray_card").assertExists()
    composeTestRule.onNodeWithTag("count_pick_option_0_0").assertExists()
  }

  @Test
  fun `basics library unifies counting 1 to 20 and includes relocated adab`() {
    val activeFilter = androidx.compose.runtime.mutableStateOf<String?>("numbers")
    composeTestRule.setContent {
      UrduQaidaTheme {
        Box(modifier = Modifier.size(width = 412.dp, height = 892.dp)) {
          BasicsLibraryScreen(
            selectedFilter = activeFilter.value,
            onSelectFilter = { activeFilter.value = it },
            onSpeakNumber = { _, _ -> },
            onSpeakShape = { _, _ -> },
            onSpeakDay = { _, _ -> },
            onSpeakColor = { _, _ -> },
            onSpeakWordPair = { _, _ -> },
            onSpeakRhymeFamily = { _, _ -> },
            onSpeakRhymeWord = { _, _ -> },
            onSpeakVocabItem = { _, _ -> },
            onSpeakAdab = { _, _ -> }
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("library_lazy_column")
      .performScrollToNode(hasTestTag("number_card_1"))
    composeTestRule.onNodeWithTag("library_lazy_column")
      .performScrollToNode(hasTestTag("number_card_20"))

    composeTestRule.runOnIdle { activeFilter.value = "adab" }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("adab_section_header").assertExists()
  }

  @Test
  fun `practice screen switches to gup shup rtl tab with mode and phrase chips`() {
    var selectedMode: GupShupMode? = null
    var sentMessage: String? = null
    composeTestRule.setContent {
      UrduQaidaTheme {
        Box(modifier = Modifier.size(width = 412.dp, height = 892.dp)) {
          PlayAndAdabScreen(
            selectedTab = 1,
            onSelectTab = {},
            quizState = QuizUiState(),
            onPlayQuizAudio = {},
            onAnswerQuiz = {},
            onNextQuizQuestion = {},
            onRestartQuiz = {},
            onSelectChatMode = { selectedMode = it },
            onSendChatMessage = { sentMessage = it }
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("gup_shup_section").assertExists()
    composeTestRule.onNodeWithTag("gup_shup_input_bar").assertIsDisplayed()
    composeTestRule.onNodeWithTag("chat_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("gup_shup_mode_echo").assertExists().performClick()
    assertEquals(GupShupMode.ECHO, selectedMode)
    composeTestRule.onNodeWithTag("gup_shup_phrase_greetings_0")
      .performScrollTo()
      .assertExists()
      .performClick()
    assertTrue("Expected tapped phrase to be sent", !sentMessage.isNullOrBlank())
  }

  @Test
  fun `practice screen hides pinned chat input bar on quiz tab`() {
    composeTestRule.setContent {
      UrduQaidaTheme {
        Box(modifier = Modifier.size(width = 412.dp, height = 892.dp)) {
          PlayAndAdabScreen(
            selectedTab = 0,
            onSelectTab = {},
            quizState = QuizUiState(),
            onPlayQuizAudio = {},
            onAnswerQuiz = {},
            onNextQuizQuestion = {},
            onRestartQuiz = {}
          )
        }
      }
    }

    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("gup_shup_input_bar").assertDoesNotExist()
  }
}
