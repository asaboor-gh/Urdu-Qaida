package com.example.ui.components

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.material.icons.filled.JoinInner
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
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
import com.example.ui.CategorySortUiState
import com.example.ui.CountPickUiState
import com.example.ui.MemoryMatchUiState
import com.example.ui.SentenceBuilderUiState
import com.example.ui.theme.QaidaGoldStar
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
private fun PracticeCelebrationCard(
    scoreLineUrdu: String,
    isCompactHeight: Boolean,
    cardTag: String,
    restartTag: String,
    onRestart: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(2.dp, QaidaGoldStar),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(cardTag)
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
                text = scoreLineUrdu,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onRestart,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag(restartTag)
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
}

@Composable
fun MemoryMatchGameSection(
    state: MemoryMatchUiState,
    columns: Int,
    isDark: Boolean,
    isCompactHeight: Boolean,
    showAerab: Boolean,
    onToggleTopic: (Boolean) -> Unit,
    onTapCard: (Int) -> Unit,
    onRestart: () -> Unit
) {
    val matchedPairs = state.cards.count { it.isMatched } / 2
    val totalPairs = (state.cards.size / 2).coerceAtLeast(1)

    if (state.isRoundComplete) {
        PracticeCelebrationCard(
            scoreLineUrdu = "تمام ${totalPairs.toUrduDigits()} جوڑے ${state.moves.toUrduDigits()} چالوں میں ملائے!",
            isCompactHeight = isCompactHeight,
            cardTag = "memory_complete_card",
            restartTag = "memory_restart_button",
            onRestart = onRestart
        )
        return
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Topic Switcher (Letters vs Word Pairs)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = !state.useWordPairs,
                    onClick = { onToggleTopic(false) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Translate,
                            contentDescription = null,
                            tint = if (!state.useWordPairs) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        UrduNastaliqText(
                            text = "حروف اور الفاظ",
                            fontSize = 13.sp,
                            color = if (!state.useWordPairs) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("memory_topic_letters")
                )
                FilterChip(
                    selected = state.useWordPairs,
                    onClick = { onToggleTopic(true) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.JoinInner,
                            contentDescription = null,
                            tint = if (state.useWordPairs) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    label = {
                        UrduNastaliqText(
                            text = "الفاظ کے جوڑے",
                            fontSize = 13.sp,
                            color = if (state.useWordPairs) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("memory_topic_pairs")
                )
            }
        }

        // Progress + Moves
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                UrduNastaliqText(
                    text = "چالیں: ${state.moves.toUrduDigits()}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
                UrduNastaliqText(
                    text = "ملے جوڑے: ${formatUrduFraction(matchedPairs, totalPairs)}",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        LinearProgressIndicator(
            progress = { matchedPairs.toFloat() / totalPairs.coerceAtLeast(1).toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        // Memory Cards Grid (3x4 phone / 4x3 tablet)
        val rows = state.cards.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowCards ->
                RtlGridRow(items = rowCards, columns = columns, horizontalSpacing = 10.dp) { card, _ ->
                    val rawColor = Color(card.colorHex)
                    val accent = rawColor.adaptiveAccent(isDark)
                    val revealed = card.isFaceUp || card.isMatched
                    val bgColor by animateColorAsState(
                        targetValue = when {
                            card.isMatched -> qaidaSuccessContainer(isDark)
                            card.isFaceUp -> accent.copy(alpha = 0.14f).compositeOver(MaterialTheme.colorScheme.surface)
                            else -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        },
                        label = "memory_card_bg"
                    )
                    val borderColor = when {
                        card.isMatched -> qaidaSuccessAccent(isDark)
                        card.isFaceUp -> accent
                        else -> MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    }

                    BouncyQaidaCard(
                        onClick = { onTapCard(card.uid) },
                        containerColor = bgColor,
                        borderColor = borderColor,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = if (isCompactHeight) 74.dp else 94.dp)
                            .testTag("memory_card_${card.uid}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (revealed) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    if (card.emoji.isNotEmpty()) {
                                        Text(text = card.emoji, fontSize = 22.sp)
                                    }
                                    if (card.displayText.length == 1 && card.emoji.isEmpty()) {
                                        UrduCenteredGlyph(
                                            text = card.displayText,
                                            color = if (card.isMatched) qaidaSuccessOnContainer(isDark) else accent,
                                            fontSize = 36.sp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(54.dp)
                                        )
                                    } else {
                                        UrduNastaliqText(
                                            text = card.displayText.withAerab(showAerab),
                                            fontSize = if (card.displayText.length == 1) 30.sp else 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (card.isMatched) qaidaSuccessOnContainer(isDark) else accent,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1
                                        )
                                    }
                                }
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "کارڈ پلٹیں",
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f),
                                    modifier = Modifier.size(28.dp)
                                )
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
fun SentenceBuilderGameSection(
    state: SentenceBuilderUiState,
    isDark: Boolean,
    isCompactHeight: Boolean,
    showAerab: Boolean,
    onSpeakSentence: () -> Unit,
    onTapWordTile: (Int) -> Unit,
    onUndoLast: () -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit
) {
    if (state.isRoundComplete) {
        PracticeCelebrationCard(
            scoreLineUrdu = "آپ کا اسکور: ${formatUrduFraction(state.score, state.questions.size)}",
            isCompactHeight = isCompactHeight,
            cardTag = "sentence_builder_complete_card",
            restartTag = "sentence_builder_restart_button",
            onRestart = onRestart
        )
        return
    }

    val q = state.currentQuestion ?: return
    val accent = Color(q.colorHex).adaptiveAccent(isDark)
    val successAccent = qaidaSuccessAccent(isDark)
    val successBg = qaidaSuccessContainer(isDark)
    val successText = qaidaSuccessOnContainer(isDark)
    val errorBg = qaidaErrorContainer(isDark)
    val errorAccent = qaidaErrorAccent(isDark)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = qaidaAmberContainer(isDark),
            border = BorderStroke(1.5.dp, qaidaAmberBorder(isDark).copy(alpha = 0.6f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            UrduNastaliqText(
                text = "بکھرے ہوئے الفاظ کو دائیں سے بائیں درست ترتیب میں دبائیں!".withAerab(showAerab),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = qaidaAmberTitle(isDark),
                textAlign = TextAlign.Right,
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

        // Sentence Tray Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = when {
                state.isSolved -> successBg
                state.wrongFlash -> errorBg
                else -> accent.copy(alpha = 0.08f).compositeOver(MaterialTheme.colorScheme.surface)
            },
            border = BorderStroke(
                2.dp,
                when {
                    state.isSolved -> successAccent
                    state.wrongFlash -> errorAccent
                    else -> accent.copy(alpha = 0.45f)
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("sentence_builder_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (q.emoji.isNotEmpty()) {
                    Text(text = q.emoji, fontSize = if (isCompactHeight) 36.sp else 48.sp)
                }

                // Built sentence RTL slot row
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        q.targetWords.indices.forEach { slotIdx ->
                            val pickedIdx = state.selectedScrambledIndices.getOrNull(slotIdx)
                            val filled = pickedIdx != null
                            val wordText = pickedIdx?.let { q.scrambledWords[it] }.orEmpty()
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (filled) MaterialTheme.colorScheme.surface else accent.copy(alpha = 0.12f),
                                border = BorderStroke(
                                    width = if (filled) 2.dp else 1.5.dp,
                                    color = if (filled) accent else accent.copy(alpha = 0.4f)
                                )
                            ) {
                                UrduNastaliqText(
                                    text = if (filled) wordText.withAerab(showAerab) else "؟",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (filled) accent else accent.copy(alpha = 0.6f),
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onSpeakSentence,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(q.colorHex)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sentence_builder_speak_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "سنیں", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            UrduNastaliqText(text = "جملہ سنیں", fontSize = 14.sp, color = Color.White, maxLines = 1, softWrap = false)
                        }
                        if (!state.isSolved && state.selectedScrambledIndices.isNotEmpty()) {
                            OutlinedButton(
                                onClick = onUndoLast,
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("sentence_builder_undo_button")
                            ) {
                                UrduNastaliqText(text = "واپس", fontSize = 14.sp, color = accent, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
                if (state.wrongFlash && !state.isSolved) {
                    UrduNastaliqText(
                        text = "پھر کوشش کریں! «جملہ سنیں» دبا کر درست ترتیب سنیں۔",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = errorAccent,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Scrambled Word Bank
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                q.scrambledWords.forEachIndexed { idx, word ->
                    val used = idx in state.selectedScrambledIndices
                    BouncyQaidaCard(
                        onClick = { if (!used && !state.isSolved) onTapWordTile(idx) },
                        containerColor = if (used) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
                        borderColor = if (used) MaterialTheme.colorScheme.outlineVariant else accent,
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("sb_word_tile_$idx")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            UrduNastaliqText(
                                text = word.withAerab(showAerab),
                                fontSize = 21.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (used) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f) else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        if (state.isSolved) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = successBg,
                border = BorderStroke(1.5.dp, successAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("sentence_builder_feedback_banner")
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
                            text = "شاباش! ${q.fullSentenceUrdu.withAerab(showAerab)}",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = successText,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = onNext,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("sentence_builder_next_button")
                        ) {
                            UrduNastaliqText(text = "اگلا جملہ", fontSize = 14.sp, color = Color.White, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategorySortGameSection(
    state: CategorySortUiState,
    isDark: Boolean,
    isCompactHeight: Boolean,
    showAerab: Boolean,
    onSpeakItem: () -> Unit,
    onPickBasket: (Boolean) -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit
) {
    if (state.isRoundComplete) {
        PracticeCelebrationCard(
            scoreLineUrdu = "آپ کا اسکور: ${formatUrduFraction(state.score, state.items.size)}",
            isCompactHeight = isCompactHeight,
            cardTag = "category_sort_complete_card",
            restartTag = "category_sort_restart_button",
            onRestart = onRestart
        )
        return
    }

    val item = state.currentItem ?: return
    val answered = state.pickedRightBasket != null
    val isCorrect = state.pickedRightBasket == item.isRightBasket
    val leftAccent = Color(item.leftColorHex).adaptiveAccent(isDark)
    val rightAccent = Color(item.rightColorHex).adaptiveAccent(isDark)
    val successAccent = qaidaSuccessAccent(isDark)
    val successBg = qaidaSuccessContainer(isDark)
    val successText = qaidaSuccessOnContainer(isDark)
    val errorAccent = qaidaErrorAccent(isDark)
    val errorBg = qaidaErrorContainer(isDark)
    val errorText = qaidaErrorOnContainer(isDark)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                    text = formatUrduFractionPlain(state.currentIndex + 1, state.items.size),
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        LinearProgressIndicator(
            progress = { (state.currentIndex + 1).toFloat() / state.items.size.coerceAtLeast(1).toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )

        // Item Card
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("category_sort_item_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                UrduNastaliqText(
                    text = "یہ کس ٹوکری میں جائے گا؟",
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (item.drawableRes != null) {
                    Image(
                        painter = painterResource(id = item.drawableRes),
                        contentDescription = item.promptUrdu,
                        modifier = Modifier.size(if (isCompactHeight) 60.dp else 76.dp)
                    )
                } else if (item.emoji.isNotEmpty()) {
                    Text(text = item.emoji, fontSize = if (isCompactHeight) 48.sp else 62.sp)
                }
                UrduNastaliqText(
                    text = item.promptUrdu.withAerab(showAerab),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedButton(
                    onClick = onSpeakItem,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("category_sort_speak_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = "سنیں", modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    UrduNastaliqText(text = "نام سنیں", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary, maxLines = 1, softWrap = false)
                }
            }
        }

        // Two Big Baskets (RTL)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BouncyQaidaCard(
                    onClick = { onPickBasket(true) },
                    containerColor = when {
                        answered && item.isRightBasket -> successBg
                        answered && state.pickedRightBasket == true && !item.isRightBasket -> errorBg
                        else -> rightAccent.copy(alpha = 0.12f)
                    },
                    borderColor = when {
                        answered && item.isRightBasket -> successAccent
                        answered && state.pickedRightBasket == true && !item.isRightBasket -> errorAccent
                        else -> rightAccent
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 76.dp)
                        .testTag("category_basket_right")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        UrduNastaliqText(
                            text = item.rightLabelUrdu,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                BouncyQaidaCard(
                    onClick = { onPickBasket(false) },
                    containerColor = when {
                        answered && !item.isRightBasket -> successBg
                        answered && state.pickedRightBasket == false && item.isRightBasket -> errorBg
                        else -> leftAccent.copy(alpha = 0.12f)
                    },
                    borderColor = when {
                        answered && !item.isRightBasket -> successAccent
                        answered && state.pickedRightBasket == false && item.isRightBasket -> errorAccent
                        else -> leftAccent
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 76.dp)
                        .testTag("category_basket_left")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    ) {
                        UrduNastaliqText(
                            text = item.leftLabelUrdu,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        if (answered) {
            val correctBasket = if (item.isRightBasket) item.rightLabelUrdu else item.leftLabelUrdu
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isCorrect) successBg else errorBg,
                border = BorderStroke(1.5.dp, if (isCorrect) successAccent else errorAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("category_sort_feedback_banner")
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
                                "شاباش! «${item.promptUrdu.withAerab(showAerab)}» بالکل درست ٹوکری میں ہے۔"
                            } else {
                                "«${item.promptUrdu.withAerab(showAerab)}» کی درست ٹوکری: $correctBasket"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCorrect) successText else errorText,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = onNext,
                            colors = ButtonDefaults.buttonColors(containerColor = if (isCorrect) Color(0xFF16A34A) else Color(0xFFE11D48)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("category_sort_next_button")
                        ) {
                            UrduNastaliqText(text = "اگلا", fontSize = 14.sp, color = Color.White, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CountAndPickGameSection(
    state: CountPickUiState,
    isDark: Boolean,
    isCompactHeight: Boolean,
    showAerab: Boolean,
    onSelectCount: (Int) -> Unit,
    onNext: () -> Unit,
    onRestart: () -> Unit,
    onSpeakPrompt: () -> Unit = {}
) {
    if (state.isRoundComplete) {
        PracticeCelebrationCard(
            scoreLineUrdu = "آپ کا اسکور: ${formatUrduFraction(state.score, state.questions.size)}",
            isCompactHeight = isCompactHeight,
            cardTag = "count_pick_complete_card",
            restartTag = "count_pick_restart_button",
            onRestart = onRestart
        )
        return
    }

    val q = state.currentQuestion ?: return
    val accent = Color(q.colorHex).adaptiveAccent(isDark)
    val answered = state.selectedCount != null
    val isCorrect = state.selectedCount == q.count
    val successAccent = qaidaSuccessAccent(isDark)
    val successBg = qaidaSuccessContainer(isDark)
    val successText = qaidaSuccessOnContainer(isDark)
    val errorAccent = qaidaErrorAccent(isDark)
    val errorBg = qaidaErrorContainer(isDark)
    val errorText = qaidaErrorOnContainer(isDark)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
            color = accent.copy(alpha = 0.08f).compositeOver(MaterialTheme.colorScheme.surface),
            border = BorderStroke(2.dp, accent.copy(alpha = 0.42f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("count_pick_tray_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                UrduNastaliqText(
                    text = "${com.example.data.QaidaPracticeGamesContent.countPickPromptUrdu(q.itemNameUrdu)} گن کر بتائیں!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent,
                    textAlign = TextAlign.Center
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    repeat(q.count) {
                        Text(
                            text = q.emoji,
                            fontSize = if (isCompactHeight) 30.sp else 38.sp
                        )
                    }
                }
                OutlinedButton(
                    onClick = onSpeakPrompt,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("count_pick_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "سوال سنیں",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    UrduNastaliqText(
                        text = "سوال سنیں",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            q.options.chunked(2).forEachIndexed { rowIdx, rowItems ->
                RtlGridRow(items = rowItems, columns = 2, horizontalSpacing = 12.dp) { opt, colIdx ->
                    val isThisCorrect = opt.count == q.count
                    val isThisSelected = opt.count == state.selectedCount
                    BouncyQaidaCard(
                        onClick = { onSelectCount(opt.count) },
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
                            .heightIn(min = 76.dp)
                            .testTag("count_pick_option_${rowIdx}_$colIdx")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            UrduNumberText(
                                text = opt.numeralUrdu,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            UrduNastaliqText(
                                text = opt.wordUrdu.withAerab(showAerab),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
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
                    .testTag("count_pick_feedback_banner")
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
                                "شاباش! کل ${q.correctItem.numeralUrdu} (${q.correctItem.wordUrdu.withAerab(showAerab)}) ہیں۔"
                            } else {
                                "درست گنتی: ${q.correctItem.numeralUrdu} (${q.correctItem.wordUrdu.withAerab(showAerab)})"
                            },
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCorrect) successText else errorText,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Button(
                            onClick = onNext,
                            colors = ButtonDefaults.buttonColors(containerColor = if (isCorrect) Color(0xFF16A34A) else Color(0xFFE11D48)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("count_pick_next_button")
                        ) {
                            UrduNastaliqText(text = "اگلا", fontSize = 14.sp, color = Color.White, maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }
}
