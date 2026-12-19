package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.QaidaSyllabusContent
import com.example.data.RhymeFamily
import com.example.data.VocabCategory
import com.example.data.VocabItem
import com.example.data.WordPairItem
import com.example.data.WordPairType
import com.example.ui.ClozeUiState
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaAmberBody
import com.example.ui.theme.qaidaAmberBorder
import com.example.ui.theme.qaidaAmberContainer
import com.example.ui.theme.qaidaAmberTitle
import com.example.ui.theme.qaidaErrorAccent
import com.example.ui.theme.qaidaErrorContainer
import com.example.ui.theme.qaidaErrorOnContainer
import com.example.ui.theme.qaidaSuccessAccent
import com.example.ui.theme.qaidaSuccessContainer
import com.example.ui.theme.qaidaSuccessOnContainer

@Composable
fun ClozeGameSection(
    state: ClozeUiState,
    isDark: Boolean,
    isCompactHeight: Boolean,
    showAerab: Boolean,
    onSpeakWord: () -> Unit,
    onSelectChar: (String) -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit
) {
    val successAccent = qaidaSuccessAccent(isDark)
    val successBg = qaidaSuccessContainer(isDark)
    val successText = qaidaSuccessOnContainer(isDark)
    val errorAccent = qaidaErrorAccent(isDark)
    val errorBg = qaidaErrorContainer(isDark)
    val errorText = qaidaErrorOnContainer(isDark)

    if (state.isRoundComplete) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, Color(0xFFF59E0B)),
            shadowElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cloze_complete_card")
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_star_garden_1797532211750),
                    contentDescription = "شاباش",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isCompactHeight) 140.dp else 190.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                UrduNastaliqText(
                    text = "شاباش!",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                UrduNastaliqText(
                    text = "خالی جگہ کا اسکور: ${formatUrduFraction(state.score, state.questions.size)}",
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRestart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("cloze_restart_button")
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            UrduNastaliqText(
                                text = stringResource(R.string.quiz_restart),
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
        return
    }

    val q = state.currentQuestion ?: return
    val rawColor = Color(q.colorHex)
    val accent = rawColor.adaptiveAccent(isDark)
    val answered = state.selectedChar != null
    val isCorrect = state.selectedChar == q.correctChar

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = qaidaAmberContainer(isDark),
            border = BorderStroke(1.5.dp, qaidaAmberBorder(isDark).copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            UrduNastaliqText(
                text = "لفظ کو پورا کرنے کے لیے خالی جگہ کا درست حرف چنیں!".withAerab(showAerab),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = qaidaAmberTitle(isDark),
                textAlign = TextAlign.Right,
                lineHeightMultiplier = 1.45f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            )
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                UrduNastaliqText(
                    text = "اسکور: ${state.score.toUrduDigits()}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                UrduNumberText(
                    text = formatUrduFractionPlain(state.currentIndex + 1, state.questions.size),
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        LinearProgressIndicator(
            progress = { (state.currentIndex + 1).toFloat() / state.questions.size.coerceAtLeast(1).toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        Surface(
            shape = RoundedCornerShape(24.dp),
            color = accent.copy(alpha = 0.09f).compositeOver(MaterialTheme.colorScheme.surface),
            border = BorderStroke(2.dp, accent.copy(alpha = 0.4f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("cloze_question_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (q.drawableRes != null) {
                    Image(
                        painter = painterResource(id = q.drawableRes),
                        contentDescription = q.englishHint,
                        modifier = Modifier.size(if (isCompactHeight) 56.dp else 72.dp)
                    )
                } else if (q.emoji.isNotEmpty()) {
                    Text(text = q.emoji, fontSize = if (isCompactHeight) 44.sp else 56.sp)
                }

                // RTL letter slots showing the missing character slot clearly
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        q.maskedParts.forEachIndexed { idx, part ->
                            val isBlankSlot = idx == q.missingIndex
                            val displayChar = if (isBlankSlot && answered) q.correctChar else part
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    isBlankSlot && answered -> successBg
                                    isBlankSlot -> accent.copy(alpha = 0.16f)
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                border = BorderStroke(
                                    width = if (isBlankSlot) 2.5.dp else 1.5.dp,
                                    color = when {
                                        isBlankSlot && answered -> successAccent
                                        isBlankSlot -> accent
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier.size(width = 50.dp, height = 58.dp)
                            ) {
                                UrduCenteredGlyph(
                                    text = displayChar,
                                    color = if (isBlankSlot) accent else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 30.sp,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                if (answered) {
                    UrduNastaliqText(
                        text = q.wordUrdu.withAerab(showAerab),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = accent
                    )
                }

                Button(
                    onClick = onSpeakWord,
                    colors = ButtonDefaults.buttonColors(containerColor = rawColor),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("cloze_speak_button")
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "لفظ سنیں",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            UrduNastaliqText(
                                text = "لفظ سنیں",
                                fontSize = 15.sp,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }

        // 2x2 RTL choice buttons
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            q.options.chunked(2).forEachIndexed { rowIdx, rowChars ->
                RtlGridRow(items = rowChars, columns = 2, horizontalSpacing = 12.dp) { ch, colIdx ->
                    val isThisCorrect = ch == q.correctChar
                    val isThisSelected = ch == state.selectedChar
                    BouncyQaidaCard(
                        onClick = { onSelectChar(ch) },
                        containerColor = when {
                            answered && isThisCorrect -> successBg
                            answered && isThisSelected && !isThisCorrect -> errorBg
                            else -> MaterialTheme.colorScheme.surface
                        },
                        borderColor = when {
                            answered && isThisCorrect -> successAccent
                            answered && isThisSelected && !isThisCorrect -> errorAccent
                            else -> accent.copy(alpha = 0.4f)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 68.dp)
                            .testTag("cloze_option_${rowIdx}_$colIdx")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            UrduCenteredGlyph(
                                text = ch,
                                fontSize = 36.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(54.dp)
                            )
                        }
                    }
                }
            }
        }

        if (answered) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isCorrect) successBg else errorBg,
                border = BorderStroke(1.5.dp, if (isCorrect) successAccent else errorAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cloze_feedback_banner")
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        UrduNastaliqText(
                            text = if (isCorrect) {
                                "شاباش! درست لفظ «${q.wordUrdu.withAerab(showAerab)}» ہے۔"
                            } else {
                                "درست حرف «${q.correctChar}» ہے، لفظ «${q.wordUrdu.withAerab(showAerab)}» بنتا ہے۔"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCorrect) successText else errorText,
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.45f,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = onNext,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCorrect) Color(0xFF16A34A) else Color(0xFFE11D48)
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("cloze_next_button")
                        ) {
                            UrduNastaliqText(
                                text = "اگلا لفظ",
                                fontSize = 14.sp,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WordPairsLibrarySection(
    items: List<WordPairItem>,
    columns: Int,
    isDark: Boolean,
    showAerab: Boolean,
    onSpeakPair: (WordPairItem, Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        WordPairType.entries.forEach { pairType ->
            val group = items.filter { it.type == pairType }
            if (group.isNotEmpty()) {
                val accent = Color(pairType.colorHex).adaptiveAccent(isDark)
                SectionHeaderPill(urduTitle = pairType.titleUrdu, accentColor = accent)
                group.chunked(columns).forEachIndexed { rowIdx, rowItems ->
                    RtlGridRow(items = rowItems, columns = columns, horizontalSpacing = 10.dp) { item, colIdx ->
                        BouncyQaidaCard(
                            onClick = { onSpeakPair(item, rowIdx * columns + colIdx) },
                            containerColor = accent.copy(alpha = 0.09f),
                            borderColor = accent.copy(alpha = 0.40f),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("word_pair_card_${item.id}")
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (item.emoji.isNotEmpty()) {
                                        Text(text = item.emoji, fontSize = 24.sp)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        val wordSize = if (columns <= 2) 17.sp else 20.sp
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            UrduNastaliqText(
                                                text = pairType.firstLabelUrdu,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                            UrduNastaliqText(
                                                text = item.firstUrdu.withAerab(showAerab),
                                                fontSize = wordSize,
                                                fontWeight = FontWeight.Bold,
                                                color = accent,
                                                maxLines = 1
                                            )
                                        }
                                        UrduNastaliqText(
                                            text = "←",
                                            fontSize = 16.sp,
                                            color = accent
                                        )
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            UrduNastaliqText(
                                                text = pairType.secondLabelUrdu,
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1
                                            )
                                            UrduNastaliqText(
                                                text = item.secondUrdu.withAerab(showAerab),
                                                fontSize = wordSize,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RhymeFamiliesLibrarySection(
    families: List<RhymeFamily>,
    isDark: Boolean,
    showAerab: Boolean,
    onSpeakFamily: (RhymeFamily, Int) -> Unit,
    onSpeakWord: (String, Int) -> Unit = { _, _ -> }
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeaderPill(
            urduTitle = "ہم آواز الفاظ (ایک جیسی آخری آواز)",
            accentColor = Color(0xFF1E88E5).adaptiveAccent(isDark)
        )
        families.forEachIndexed { idx, family ->
            val accent = Color(family.colorHex).adaptiveAccent(isDark)
            BouncyQaidaCard(
                onClick = { onSpeakFamily(family, idx) },
                containerColor = accent.copy(alpha = 0.08f),
                borderColor = accent.copy(alpha = 0.42f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("rhyme_family_card_${family.id}")
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UrduNastaliqText(
                                text = "آواز: «${family.endingLabelUrdu}»",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "سنیں",
                                tint = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            family.wordsUrdu.forEachIndexed { wordIdx, w ->
                                BouncyQaidaCard(
                                    onClick = { onSpeakWord(family.ttsWordsUrdu.getOrElse(wordIdx) { w }, wordIdx) },
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    borderColor = accent.copy(alpha = 0.35f),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        UrduNastaliqText(
                                            text = w.withAerab(showAerab),
                                            fontSize = 19.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun VocabThemeLibrarySection(
    categories: List<VocabCategory>,
    columns: Int,
    isDark: Boolean,
    showAerab: Boolean,
    onSpeakVocab: (VocabItem, Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        categories.forEach { cat ->
            val items = QaidaSyllabusContent.vocabItems.filter { it.category == cat }
            val accent = Color(cat.colorHex).adaptiveAccent(isDark)
            SectionHeaderPill(urduTitle = cat.titleUrdu, accentColor = accent)
            items.chunked(columns).forEachIndexed { rowIdx, rowItems ->
                RtlGridRow(items = rowItems, columns = columns, horizontalSpacing = 10.dp) { item, colIdx ->
                    BouncyQaidaCard(
                        onClick = { onSpeakVocab(item, rowIdx * columns + colIdx) },
                        containerColor = accent.copy(alpha = 0.09f),
                        borderColor = accent.copy(alpha = 0.42f),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("vocab_card_${item.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (item.drawableRes != null) {
                                Image(
                                    painter = painterResource(id = item.drawableRes),
                                    contentDescription = item.english,
                                    modifier = Modifier.size(38.dp)
                                )
                            } else if (item.emoji.isNotEmpty()) {
                                Text(text = item.emoji, fontSize = 32.sp)
                            }
                            UrduNastaliqText(
                                text = item.urdu.withAerab(showAerab),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
