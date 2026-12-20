package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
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
import com.example.data.QaidaRepository
import com.example.ui.JorhTorhTile
import com.example.ui.JorhTorhUiState
import com.example.ui.components.BouncyQaidaCard
import com.example.ui.components.LocalSpeechStatus
import com.example.ui.components.QaidaAnimatedSpeakerIcon
import com.example.ui.components.UrduCenteredGlyph
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.UrduNumberText
import com.example.ui.components.formatUrduFraction
import com.example.ui.components.formatUrduFractionPlain
import com.example.ui.components.toUrduDigits
import com.example.ui.components.withAerab
import com.example.ui.theme.QaidaEmeraldSuccess
import com.example.ui.theme.QaidaGoldStar
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaAmberContainer
import com.example.ui.theme.qaidaAmberTitle
import com.example.ui.theme.qaidaSuccessAccent
import com.example.ui.theme.qaidaSuccessContainer
import com.example.ui.theme.qaidaSuccessOnContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun JorhTorhScreen(
    state: JorhTorhUiState,
    solvedWordIds: Set<String>,
    onSetMode: (Boolean) -> Unit,
    onTapTile: (JorhTorhTile) -> Unit,
    onSpeakWord: () -> Unit,
    onHint: () -> Unit,
    onReset: () -> Unit,
    onPreviousPuzzle: () -> Unit,
    onNextPuzzle: () -> Unit,
    onNavigateToSentences: () -> Unit,
    modifier: Modifier = Modifier,
    showAerab: Boolean = true
) {
    val isDark = isSystemInDarkTheme()
    val puzzle = state.currentPuzzle
    val rawAccent = Color(puzzle.colorHex)
    val accentColor = rawAccent.adaptiveAccent(isDark)
    val successAccent = qaidaSuccessAccent(isDark)
    val successContainer = qaidaSuccessContainer(isDark)
    val successOnContainer = qaidaSuccessOnContainer(isDark)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 680.dp
        val isCompactHeight = maxHeight < 500.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = if (isWide) 1020.dp else 680.dp),
            contentPadding = PaddingValues(if (isCompactHeight) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 14.dp)
        ) {
            item {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = !state.isTorhMode,
                            onClick = { onSetMode(false) },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Extension,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("mode_jorh_button")
                        ) {
                            UrduNastaliqText(
                                text = stringResource(R.string.mode_jorh),
                                fontSize = 14.sp,
                                color = LocalContentColor.current,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }
                        SegmentedButton(
                            selected = state.isTorhMode,
                            onClick = { onSetMode(true) },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.CallSplit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("mode_torh_button")
                        ) {
                            UrduNastaliqText(
                                text = stringResource(R.string.mode_torh),
                                fontSize = 14.sp,
                                color = LocalContentColor.current,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }
                    }
                }
            }

            if (isWide) {
                // Tablet & Landscape Two-Pane Workshop (Target Right, Slots & Tiles Left in Urdu RTL)
                item {
                    val parentDir = LocalLayoutDirection.current
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                JorhTorhTargetCard(
                                    state = state,
                                    rawAccent = rawAccent,
                                    accentColor = accentColor,
                                    isDark = isDark,
                                    compact = isCompactHeight,
                                    showAerab = showAerab,
                                    onPreviousPuzzle = onPreviousPuzzle,
                                    onNextPuzzle = onNextPuzzle,
                                    onSpeakWord = onSpeakWord,
                                    onHint = onHint,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                Column(
                                    modifier = Modifier.weight(1.15f),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    JorhTorhSlotsCard(
                                        state = state,
                                        accentColor = accentColor,
                                        successAccent = successAccent,
                                        isDark = isDark
                                    )

                                    AnimatedVisibility(visible = state.isSolved) {
                                        JorhTorhCelebrationBanner(
                                            state = state,
                                            successAccent = successAccent,
                                            successContainer = successContainer,
                                            successOnContainer = successOnContainer,
                                            showAerab = showAerab,
                                            onNextPuzzle = onNextPuzzle
                                        )
                                    }

                                    JorhTorhTilesPool(
                                        state = state,
                                        accentColor = accentColor,
                                        isDark = isDark,
                                        onTapTile = onTapTile
                                    )

                                    JorhTorhActionRow(
                                        rawAccent = rawAccent,
                                        onReset = onReset,
                                        onNextPuzzle = onNextPuzzle
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    JorhTorhTargetCard(
                        state = state,
                        rawAccent = rawAccent,
                        accentColor = accentColor,
                        isDark = isDark,
                        compact = isCompactHeight,
                        showAerab = showAerab,
                        onPreviousPuzzle = onPreviousPuzzle,
                        onNextPuzzle = onNextPuzzle,
                        onSpeakWord = onSpeakWord,
                        onHint = onHint,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    JorhTorhSlotsCard(
                        state = state,
                        accentColor = accentColor,
                        successAccent = successAccent,
                        isDark = isDark
                    )
                }

                item {
                    AnimatedVisibility(visible = state.isSolved) {
                        JorhTorhCelebrationBanner(
                            state = state,
                            successAccent = successAccent,
                            successContainer = successContainer,
                            successOnContainer = successOnContainer,
                            showAerab = showAerab,
                            onNextPuzzle = onNextPuzzle
                        )
                    }
                }

                item {
                    JorhTorhTilesPool(
                        state = state,
                        accentColor = accentColor,
                        isDark = isDark,
                        onTapTile = onTapTile
                    )
                }

                item {
                    JorhTorhActionRow(
                        rawAccent = rawAccent,
                        onReset = onReset,
                        onNextPuzzle = onNextPuzzle
                    )
                }
            }

            item {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        UrduNastaliqText(
                            text = "مکمل الفاظ: ${formatUrduFraction(solvedWordIds.size, QaidaRepository.jorhTorhPuzzles.size)}",
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.45f
                        )

                        OutlinedButton(
                            onClick = onNavigateToSentences,
                            border = BorderStroke(1.2.dp, successAccent),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("jorh_to_sentences_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoStories,
                                contentDescription = stringResource(R.string.sentences_title),
                                tint = successAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            UrduNastaliqText(
                                text = stringResource(R.string.sentences_title),
                                fontSize = 14.sp,
                                color = successAccent,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun JorhTorhTargetCard(
    state: JorhTorhUiState,
    rawAccent: Color,
    accentColor: Color,
    isDark: Boolean,
    compact: Boolean,
    showAerab: Boolean,
    onPreviousPuzzle: () -> Unit,
    onNextPuzzle: () -> Unit,
    onSpeakWord: () -> Unit,
    onHint: () -> Unit,
    modifier: Modifier = Modifier
) {
    val puzzle = state.currentPuzzle
    val amberTint = qaidaAmberTitle(isDark)

    Surface(
        shape = RoundedCornerShape(26.dp),
        color = accentColor.copy(alpha = 0.09f).compositeOver(MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, accentColor.copy(alpha = 0.42f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(if (compact) 14.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accentColor.copy(alpha = 0.18f).compositeOver(MaterialTheme.colorScheme.surface)
                    ) {
                        UrduNastaliqText(
                            text = puzzle.syllabusTagUrdu,
                            fontSize = 13.sp,
                            color = accentColor,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.35f,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onPreviousPuzzle,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("jorh_prev_puzzle_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "پچھلا لفظ",
                                tint = accentColor
                            )
                        }
                        UrduNumberText(
                            text = formatUrduFractionPlain(state.puzzleIndex + 1, QaidaRepository.jorhTorhPuzzles.size),
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IconButton(
                            onClick = onNextPuzzle,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("jorh_top_next_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "اگلا لفظ",
                                tint = accentColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            if (puzzle.drawableRes != null) {
                Image(
                    painter = painterResource(id = puzzle.drawableRes),
                    contentDescription = null,
                    modifier = Modifier.size(if (compact) 48.dp else 58.dp)
                )
            } else if (puzzle.emoji.isNotEmpty()) {
                Text(text = puzzle.emoji, fontSize = if (compact) 46.sp else 58.sp)
            }
            Text(
                text = puzzle.english,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (state.isTorhMode || state.isSolved) {
                Spacer(modifier = Modifier.height(4.dp))
                UrduNastaliqText(
                    text = puzzle.wordUrdu.withAerab(showAerab),
                    fontSize = if (compact) 38.sp else 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor,
                    lineHeightMultiplier = 1.45f
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            UrduNastaliqText(
                text = if (state.isTorhMode) {
                    stringResource(R.string.torh_instruction)
                } else {
                    stringResource(R.string.jorh_instruction)
                },
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                lineHeightMultiplier = 1.48f,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onSpeakWord,
                        border = BorderStroke(1.5.dp, accentColor),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("jorh_hear_word_button")
                    ) {
                        val speechStatus = LocalSpeechStatus.current
                        QaidaAnimatedSpeakerIcon(
                            isLoading = speechStatus.isLoadingText(state.currentPuzzle.ttsUrdu),
                            isSpeaking = speechStatus.isSpeakingText(state.currentPuzzle.ttsUrdu),
                            tint = accentColor,
                            ringColor = accentColor,
                            iconSize = 18.dp,
                            ringSize = 30.dp,
                            contentDescription = stringResource(R.string.hear_word)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        UrduNastaliqText(
                            text = stringResource(R.string.hear_word),
                            fontSize = 15.sp,
                            color = accentColor,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.35f
                        )
                    }

                    OutlinedButton(
                        onClick = onHint,
                        enabled = !state.isSolved,
                        border = BorderStroke(1.5.dp, QaidaGoldStar),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("jorh_hint_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "مدد",
                            tint = QaidaGoldStar,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        UrduNastaliqText(
                            text = "مدد",
                            fontSize = 15.sp,
                            color = amberTint,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.35f
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JorhTorhSlotsCard(
    state: JorhTorhUiState,
    accentColor: Color,
    successAccent: Color,
    isDark: Boolean
) {
    val puzzle = state.currentPuzzle
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            1.5.dp,
            if (state.isSolved) successAccent else MaterialTheme.colorScheme.outline
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            UrduNastaliqText(
                text = if (state.isTorhMode) "توڑے گئے حروف" else "دائیں سے بائیں حروف کی جگہ",
                fontSize = 15.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeightMultiplier = 1.45f
            )
            Spacer(modifier = Modifier.height(10.dp))

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
                ) {
                    puzzle.letters.forEachIndexed { idx, _ ->
                        val placed = state.selectedLetters.getOrNull(idx)
                        val slotBg = if (placed != null) {
                            accentColor.copy(alpha = 0.14f).compositeOver(MaterialTheme.colorScheme.surface)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                .compositeOver(MaterialTheme.colorScheme.surface)
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = slotBg,
                            border = BorderStroke(
                                2.dp,
                                if (placed != null) accentColor else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.size(62.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (placed != null) {
                                    UrduCenteredGlyph(
                                        text = placed.letter,
                                        color = accentColor,
                                        fontSize = 32.sp,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    UrduNumberText(
                                        text = (idx + 1).toUrduDigits(),
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.60f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (state.selectedLetters.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = accentColor.copy(alpha = 0.10f).compositeOver(MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f))
                ) {
                    UrduNastaliqText(
                        text = state.selectedLetters.joinToString("") { it.letter },
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        lineHeightMultiplier = 1.45f,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                    )
                }
            }

            if (state.wrongFlash && !state.isSolved) {
                Spacer(modifier = Modifier.height(8.dp))
                UrduNastaliqText(
                    text = "دوبارہ کوشش کریں! مدد کے لیے بلب دبائیں",
                    fontSize = 14.sp,
                    color = qaidaAmberTitle(isDark),
                    lineHeightMultiplier = 1.4f
                )
            }
        }
    }
}

@Composable
private fun JorhTorhCelebrationBanner(
    state: JorhTorhUiState,
    successAccent: Color,
    successContainer: Color,
    successOnContainer: Color,
    showAerab: Boolean,
    onNextPuzzle: () -> Unit
) {
    val puzzle = state.currentPuzzle
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = successContainer,
        border = BorderStroke(1.5.dp, successAccent),
        modifier = Modifier.fillMaxWidth()
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Celebration,
                        contentDescription = "شاباش",
                        tint = successAccent,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        UrduNastaliqText(
                            text = "شاباش! ایک ستارہ مل گیا!",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = successOnContainer,
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.45f,
                            modifier = Modifier.fillMaxWidth()
                        )
                        UrduNastaliqText(
                            text = "${puzzle.letters.joinToString(" + ")} = ${puzzle.wordUrdu.withAerab(showAerab)}",
                            fontSize = 16.sp,
                            color = successOnContainer.copy(alpha = 0.9f),
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.45f,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(
                    onClick = onNextPuzzle,
                    colors = ButtonDefaults.buttonColors(containerColor = QaidaEmeraldSuccess),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("jorh_next_button")
                ) {
                    UrduNastaliqText(
                        text = "اگلا",
                        fontSize = 15.sp,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        lineHeightMultiplier = 1.35f
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = stringResource(R.string.next_word),
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun JorhTorhTilesPool(
    state: JorhTorhUiState,
    accentColor: Color,
    isDark: Boolean,
    onTapTile: (JorhTorhTile) -> Unit
) {
    val amberBg = qaidaAmberContainer(isDark)
    val amberText = qaidaAmberTitle(isDark)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            state.tiles.forEach { tile ->
                val isHinted = !tile.used && state.hintedTileUid == tile.uid
                BouncyQaidaCard(
                    onClick = { onTapTile(tile) },
                    containerColor = when {
                        tile.used -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                        isHinted -> amberBg
                        else -> MaterialTheme.colorScheme.surface
                    },
                    borderColor = when {
                        tile.used -> MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                        isHinted -> QaidaGoldStar
                        else -> accentColor
                    },
                    modifier = Modifier
                        .size(72.dp)
                        .testTag("jorh_tile_${tile.uid}")
                ) {
                    UrduCenteredGlyph(
                        text = tile.letter,
                        color = when {
                            tile.used -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                            isHinted -> amberText
                            else -> accentColor
                        },
                        fontSize = 36.sp,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun JorhTorhActionRow(
    rawAccent: Color,
    onReset: () -> Unit,
    onNextPuzzle: () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onReset,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("jorh_reset_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = stringResource(R.string.clear_word),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                UrduNastaliqText(
                    text = stringResource(R.string.clear_word),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    lineHeightMultiplier = 1.35f
                )
            }

            Button(
                onClick = onNextPuzzle,
                colors = ButtonDefaults.buttonColors(containerColor = rawAccent),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("jorh_skip_next_button")
            ) {
                UrduNastaliqText(
                    text = stringResource(R.string.next_word),
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    lineHeightMultiplier = 1.35f
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = stringResource(R.string.next_word),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
