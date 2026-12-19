package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.data.LetterFamily
import com.example.data.QaidaProgress
import com.example.data.QaidaRepository
import com.example.data.QaidaWord
import com.example.data.UrduLetter
import com.example.ui.TracingShapeMode
import com.example.ui.components.BouncyQaidaCard
import com.example.ui.components.LocalSpeechStatus
import com.example.ui.components.QaidaAnimatedSpeakerIcon
import com.example.ui.components.SectionHeaderPill
import com.example.ui.components.UrduCenteredGlyph
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.UrduNumberText
import com.example.ui.components.formatUrduFractionPlain
import com.example.ui.components.withAerab
import com.example.ui.theme.QaidaGoldStar
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaSuccessAccent

@Composable
fun HuroofScreen(
    selectedLetterIndex: Int,
    selectedFamily: LetterFamily?,
    progress: QaidaProgress,
    onSelectFamily: (LetterFamily?) -> Unit,
    onSelectLetter: (UrduLetter) -> Unit,
    onSelectNextLetter: () -> Unit,
    onSelectPreviousLetter: () -> Unit,
    onSpeakLetter: (UrduLetter) -> Unit,
    onSpeakPhonic: (UrduLetter) -> Unit,
    onSpeakWord: (QaidaWord) -> Unit,
    onSpeakSentence: (UrduLetter) -> Unit,
    onSpeakJoiningExample: (UrduLetter, String) -> Unit,
    onOpenTracing: (UrduLetter, TracingShapeMode) -> Unit,
    modifier: Modifier = Modifier,
    showAerab: Boolean = true
) {
    val activeLetter = QaidaRepository.letters[selectedLetterIndex.coerceIn(0, QaidaRepository.letters.lastIndex)]
    val filteredLetters = if (selectedFamily == null) {
        QaidaRepository.letters
    } else {
        QaidaRepository.letters.filter { it.family == selectedFamily }
    }
    val isDark = isSystemInDarkTheme()
    val rawLetterColor = Color(activeLetter.colorHex)
    val letterColor = rawLetterColor.adaptiveAccent(isDark)

    // Mobile view mode: false = Alphabet Board, true = Active Letter Detail Card
    var isDetailMode by rememberSaveable { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWideScreen = maxWidth >= 660.dp
        val isCompactHeight = maxHeight < 500.dp

        if (isWideScreen) {
            val gridColumns = if (maxWidth >= 960.dp) 4 else 3
            val panePadding = if (isCompactHeight) 10.dp else 16.dp
            val parentDir = LocalLayoutDirection.current
            // Tablet & Landscape Two-Pane RTL Layout: Grid on Right, Detail Card on Left
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(panePadding),
                    horizontalArrangement = Arrangement.spacedBy(panePadding)
                ) {
                    // Right Pane: Letter Family Chips + Letter Tiles Grid
                    CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(panePadding),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    SectionHeaderPill(
                                        urduTitle = "حروف چنیں",
                                        accentColor = MaterialTheme.colorScheme.primary
                                    )
                                }
                                item {
                                    FamilyFilterRow(
                                        selectedFamily = selectedFamily,
                                        onSelectFamily = onSelectFamily
                                    )
                                }
                                val chunkedRows = filteredLetters.chunked(gridColumns)
                                items(chunkedRows) { rowLetters ->
                                    LetterTilesRow(
                                        rowLetters = rowLetters,
                                        activeLetterId = activeLetter.id,
                                        learnedLetterIds = progress.learnedLetters,
                                        onSelectLetter = onSelectLetter,
                                        columns = gridColumns,
                                        compact = isCompactHeight
                                    )
                                }
                            }
                        }
                    }

                    // Left Pane: Active Letter Stage, Sound buttons, Sample Sentence, Half Shapes, Vocabulary
                    CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, letterColor.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .weight(1.35f)
                                .fillMaxHeight()
                        ) {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(panePadding),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    ActiveLetterDetailStage(
                                        activeLetter = activeLetter,
                                        activeIndex = selectedLetterIndex,
                                        totalLetters = QaidaRepository.letters.size,
                                        letterColor = letterColor,
                                        rawLetterColor = rawLetterColor,
                                        compact = isCompactHeight,
                                        onSelectSibling = onSelectLetter,
                                        onNextLetter = onSelectNextLetter,
                                        onPreviousLetter = onSelectPreviousLetter,
                                        onSpeakLetter = onSpeakLetter,
                                        onSpeakPhonic = onSpeakPhonic,
                                        onSpeakWord = onSpeakWord,
                                        onSpeakSentence = onSpeakSentence,
                                        onSpeakJoiningExample = onSpeakJoiningExample,
                                        onOpenTracing = onOpenTracing,
                                        onBackToGrid = null,
                                        showAerab = showAerab
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Portrait Phone Layout: BackHandler returns from Detail Card to Grid
            BackHandler(enabled = isDetailMode) {
                isDetailMode = false
            }

            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                ) {
                    // Top RTL View Switcher Bar (Card vs All Letters Board)
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        SingleChoiceSegmentedButtonRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            SegmentedButton(
                                selected = isDetailMode,
                                onClick = { isDetailMode = true },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.ViewCarousel,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("mode_detail_card_button")
                            ) {
                                UrduNastaliqText(
                                    text = "${stringResource(R.string.huroof_mode_card)} (${activeLetter.nameUrdu})",
                                    fontSize = 13.sp,
                                    color = LocalContentColor.current,
                                    maxLines = 1,
                                    softWrap = false,
                                    lineHeightMultiplier = 1.35f
                                )
                            }
                            SegmentedButton(
                                selected = !isDetailMode,
                                onClick = { isDetailMode = false },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                icon = {
                                    Icon(
                                        imageVector = Icons.Filled.GridView,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("mode_all_grid_button")
                            ) {
                                UrduNastaliqText(
                                    text = stringResource(R.string.huroof_mode_grid),
                                    fontSize = 13.sp,
                                    color = LocalContentColor.current,
                                    maxLines = 1,
                                    softWrap = false,
                                    lineHeightMultiplier = 1.35f
                                )
                            }
                        }
                    }

                    AnimatedContent(
                        targetState = isDetailMode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "huroof_view_switch",
                        modifier = Modifier.weight(1f)
                    ) { showDetail ->
                        if (showDetail) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                item {
                                    ActiveLetterDetailStage(
                                        activeLetter = activeLetter,
                                        activeIndex = selectedLetterIndex,
                                        totalLetters = QaidaRepository.letters.size,
                                        letterColor = letterColor,
                                        rawLetterColor = rawLetterColor,
                                        compact = false,
                                        onSelectSibling = onSelectLetter,
                                        onNextLetter = onSelectNextLetter,
                                        onPreviousLetter = onSelectPreviousLetter,
                                        onSpeakLetter = onSpeakLetter,
                                        onSpeakPhonic = onSpeakPhonic,
                                        onSpeakWord = onSpeakWord,
                                        onSpeakSentence = onSpeakSentence,
                                        onSpeakJoiningExample = onSpeakJoiningExample,
                                        onOpenTracing = onOpenTracing,
                                        onBackToGrid = { isDetailMode = false },
                                        showAerab = showAerab
                                    )
                                }
                                item { Spacer(modifier = Modifier.height(16.dp)) }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                            .compositeOver(MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.Start,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .padding(end = 12.dp)
                                                ) {
                                                    UrduNastaliqText(
                                                        text = stringResource(R.string.huroof_grid_title),
                                                        fontSize = 20.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        textAlign = TextAlign.Right,
                                                        lineHeightMultiplier = 1.4f,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                    UrduNastaliqText(
                                                        text = stringResource(R.string.huroof_grid_subtitle),
                                                        fontSize = 13.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        textAlign = TextAlign.Right,
                                                        lineHeightMultiplier = 1.4f,
                                                        modifier = Modifier.fillMaxWidth()
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = QaidaGoldStar.copy(alpha = 0.16f),
                                                    border = BorderStroke(1.dp, QaidaGoldStar.copy(alpha = 0.5f))
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Star,
                                                            contentDescription = null,
                                                            tint = QaidaGoldStar,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        UrduNumberText(
                                                            text = formatUrduFractionPlain(
                                                                progress.learnedLetters.size,
                                                                QaidaRepository.letters.size
                                                            ),
                                                            fontSize = 14.sp,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                item {
                                    FamilyFilterRow(
                                        selectedFamily = selectedFamily,
                                        onSelectFamily = onSelectFamily
                                    )
                                }

                                val letterRows = filteredLetters.chunked(4)
                                items(letterRows) { rowLetters ->
                                    LetterTilesRow(
                                        rowLetters = rowLetters,
                                        activeLetterId = activeLetter.id,
                                        learnedLetterIds = progress.learnedLetters,
                                        onSelectLetter = { tapped ->
                                            onSelectLetter(tapped)
                                            isDetailMode = true
                                        },
                                        columns = 4,
                                        compact = false
                                    )
                                }

                                item { Spacer(modifier = Modifier.height(16.dp)) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FamilyFilterRow(
    selectedFamily: LetterFamily?,
    onSelectFamily: (LetterFamily?) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = modifier.fillMaxWidth()
        ) {
            item {
                FilterChip(
                    selected = selectedFamily == null,
                    onClick = { onSelectFamily(null) },
                    label = {
                        UrduNastaliqText(
                            text = stringResource(R.string.huroof_all_families),
                            fontSize = 14.sp,
                            color = if (selectedFamily == null) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.35f
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.testTag("family_chip_all")
                )
            }
            items(LetterFamily.entries) { family ->
                val rawFamColor = Color(family.colorHex)
                val famDotColor = rawFamColor.adaptiveAccent(isDark)
                val isSelected = selectedFamily == family
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectFamily(family) },
                    label = {
                        UrduNastaliqText(
                            text = family.titleUrdu,
                            fontSize = 14.sp,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.35f
                        )
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color.White else famDotColor)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = rawFamColor,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("family_chip_${family.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun LetterTilesRow(
    rowLetters: List<UrduLetter>,
    activeLetterId: String,
    learnedLetterIds: Set<String>,
    onSelectLetter: (UrduLetter) -> Unit,
    columns: Int = 4,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val successTint = qaidaSuccessAccent(isDark)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            rowLetters.forEach { letter ->
                val isSelected = letter.id == activeLetterId
                val isLearned = letter.id in learnedLetterIds
                val rawColor = Color(letter.colorHex)
                val accentColor = rawColor.adaptiveAccent(isDark)

                BouncyQaidaCard(
                    onClick = { onSelectLetter(letter) },
                    containerColor = if (isSelected) rawColor else accentColor.copy(alpha = 0.12f),
                    borderColor = if (isSelected) accentColor else accentColor.copy(alpha = 0.45f),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .testTag("letter_tile_${letter.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp, vertical = if (compact) 4.dp else 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (compact) 44.dp else 56.dp)
                        ) {
                            if (isLearned) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "سیکھا گیا",
                                    tint = if (isSelected) Color.White else successTint,
                                    modifier = Modifier
                                        .size(14.dp)
                                        .align(Alignment.TopEnd)
                                )
                            }
                            UrduCenteredGlyph(
                                text = letter.char,
                                color = if (isSelected) Color.White else accentColor,
                                fontSize = if (compact) 30.sp else 34.sp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        UrduNastaliqText(
                            text = letter.nameUrdu,
                            fontSize = if (compact) 12.sp else 13.sp,
                            color = if (isSelected) Color.White else accentColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.3f
                        )
                    }
                }
            }
            repeat(columns - rowLetters.size) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ActiveLetterDetailStage(
    activeLetter: UrduLetter,
    activeIndex: Int,
    totalLetters: Int,
    letterColor: Color,
    rawLetterColor: Color,
    compact: Boolean,
    onSelectSibling: (UrduLetter) -> Unit,
    onNextLetter: () -> Unit,
    onPreviousLetter: () -> Unit,
    onSpeakLetter: (UrduLetter) -> Unit,
    onSpeakPhonic: (UrduLetter) -> Unit,
    onSpeakWord: (QaidaWord) -> Unit,
    onSpeakSentence: (UrduLetter) -> Unit,
    onSpeakJoiningExample: (UrduLetter, String) -> Unit,
    onOpenTracing: (UrduLetter, TracingShapeMode) -> Unit,
    onBackToGrid: (() -> Unit)?,
    modifier: Modifier = Modifier,
    showAerab: Boolean = true
) {
    val isDark = isSystemInDarkTheme()
    var selectedShapePos by rememberSaveable(activeLetter.id) { mutableStateOf(0) }
    val popScale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "letter_pop"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 12.dp)
    ) {
        // RTL Navigation Bar: Back to Grid on Right, Prev -> Counter -> Next RTL
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onBackToGrid != null) {
                        OutlinedButton(
                            onClick = onBackToGrid,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("back_to_grid_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.GridView,
                                contentDescription = stringResource(R.string.huroof_back_to_grid),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            UrduNastaliqText(
                                text = stringResource(R.string.huroof_back_to_grid),
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.3f
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onPreviousLetter,
                        enabled = activeIndex > 0,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("prev_letter_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.huroof_prev),
                            tint = if (activeIndex > 0) letterColor else MaterialTheme.colorScheme.outline
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = letterColor.copy(alpha = 0.14f),
                        modifier = Modifier.padding(horizontal = 4.dp)
                    ) {
                        UrduNumberText(
                            text = formatUrduFractionPlain(activeIndex + 1, totalLetters),
                            fontSize = 14.sp,
                            color = letterColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    IconButton(
                        onClick = onNextLetter,
                        enabled = activeIndex < totalLetters - 1,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("next_letter_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = stringResource(R.string.huroof_next),
                            tint = if (activeIndex < totalLetters - 1) letterColor else MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }
        }

        // Family Siblings Quick-Scroll Strip
        val familyLetters = QaidaRepository.letters.filter { it.family == activeLetter.family }
        if (familyLetters.size > 1) {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(familyLetters) { sibling ->
                        val isChosen = sibling.id == activeLetter.id
                        val rawSibColor = Color(sibling.colorHex)
                        val sibAccent = rawSibColor.adaptiveAccent(isDark)
                        FilterChip(
                            selected = isChosen,
                            onClick = { onSelectSibling(sibling) },
                            label = {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        UrduCenteredGlyph(
                                            text = sibling.char,
                                            color = if (isChosen) Color.White else sibAccent,
                                            fontSize = 20.sp,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        UrduNastaliqText(
                                            text = sibling.nameUrdu,
                                            fontSize = 13.sp,
                                            color = if (isChosen) Color.White else MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false,
                                            lineHeightMultiplier = 1.3f
                                        )
                                    }
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = rawSibColor,
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.testTag("sibling_chip_${sibling.id}")
                        )
                    }
                }
            }
        }

        // Main Letter Showcase Card (no useless pills!)
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = letterColor.copy(alpha = 0.08f).compositeOver(MaterialTheme.colorScheme.surface),
            border = BorderStroke(2.dp, letterColor.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { scaleX = popScale; scaleY = popScale }
        ) {
            Column(
                modifier = Modifier.padding(if (compact) 12.dp else 16.dp),
                verticalArrangement = Arrangement.spacedBy(if (compact) 10.dp else 14.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BouncyQaidaCard(
                            onClick = { onSpeakLetter(activeLetter) },
                            containerColor = rawLetterColor,
                            borderColor = letterColor,
                            modifier = Modifier
                                .size(if (compact) 82.dp else 100.dp)
                                .testTag("showcase_letter_tile")
                        ) {
                            UrduCenteredGlyph(
                                text = activeLetter.char,
                                color = Color.White,
                                fontSize = if (compact) 48.sp else 60.sp,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.Start
                        ) {
                            UrduNastaliqText(
                                text = activeLetter.nameUrdu,
                                fontSize = if (compact) 28.sp else 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = letterColor,
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.45f,
                                modifier = Modifier.fillMaxWidth()
                            )
                            UrduNastaliqText(
                                text = activeLetter.urduHint.withAerab(showAerab),
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.48f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                val speechStatus = LocalSpeechStatus.current
                // RTL Sound & Trace Action Buttons
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onSpeakLetter(activeLetter) },
                            colors = ButtonDefaults.buttonColors(containerColor = rawLetterColor),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("hear_letter_button")
                        ) {
                            QaidaAnimatedSpeakerIcon(
                                isLoading = speechStatus.isLoadingText(activeLetter.ttsNameUrdu),
                                isSpeaking = speechStatus.isSpeakingText(activeLetter.ttsNameUrdu),
                                tint = Color.White,
                                ringColor = Color.White,
                                iconSize = 18.dp,
                                ringSize = 30.dp,
                                contentDescription = stringResource(R.string.huroof_listen_letter)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            UrduNastaliqText(
                                text = stringResource(R.string.huroof_listen_letter),
                                fontSize = 14.sp,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }

                        OutlinedButton(
                            onClick = { onSpeakPhonic(activeLetter) },
                            border = BorderStroke(1.5.dp, letterColor),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("hear_phonic_button")
                        ) {
                            QaidaAnimatedSpeakerIcon(
                                isLoading = speechStatus.isLoadingText(activeLetter.ttsPhonicUrdu),
                                isSpeaking = speechStatus.isSpeakingText(activeLetter.ttsPhonicUrdu),
                                tint = letterColor,
                                ringColor = letterColor,
                                iconSize = 18.dp,
                                ringSize = 30.dp,
                                imageVector = Icons.Filled.RecordVoiceOver,
                                contentDescription = stringResource(R.string.huroof_listen_phonic)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            UrduNastaliqText(
                                text = stringResource(R.string.huroof_listen_phonic),
                                fontSize = 14.sp,
                                color = letterColor,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }

                        OutlinedButton(
                            onClick = { onOpenTracing(activeLetter, TracingShapeMode.FULL) },
                            border = BorderStroke(1.5.dp, letterColor),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("trace_letter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Draw,
                                contentDescription = stringResource(R.string.huroof_trace_btn),
                                tint = letterColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Sample Sentence Below Letter Description
                if (activeLetter.sampleSentenceUrdu.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.2.dp, letterColor.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("letter_sentence_card")
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.Start,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.AutoStories,
                                            contentDescription = null,
                                            tint = letterColor,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        UrduNastaliqText(
                                            text = "مثال کا آسان جملہ:",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Right,
                                            lineHeightMultiplier = 1.35f
                                        )
                                    }
                                    UrduNastaliqText(
                                        text = activeLetter.sampleSentenceUrdu.withAerab(showAerab),
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = letterColor,
                                        textAlign = TextAlign.Right,
                                        lineHeightMultiplier = 1.48f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                IconButton(
                                    onClick = { onSpeakSentence(activeLetter) },
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(letterColor.copy(alpha = 0.14f))
                                        .size(48.dp)
                                        .testTag("speak_letter_sentence_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                        contentDescription = "جملہ سنیں",
                                        tint = letterColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Start, Middle, End Shapes using authentic ZWJ shaping (uniform card height)
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                    UrduNastaliqText(
                        text = stringResource(R.string.huroof_half_shapes),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.45f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            JoiningShapeChip(
                                labelUrdu = stringResource(R.string.huroof_initial),
                                form = activeLetter.displayInitialShape,
                                exampleWord = activeLetter.initialExampleUrdu.withAerab(showAerab),
                                isSelected = selectedShapePos == 0,
                                accent = letterColor,
                                onClick = {
                                    selectedShapePos = 0
                                    onSpeakJoiningExample(activeLetter, activeLetter.initialExampleUrdu)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("joining_chip_initial")
                            )
                            JoiningShapeChip(
                                labelUrdu = stringResource(R.string.huroof_medial),
                                form = activeLetter.displayMedialShape,
                                exampleWord = activeLetter.medialExampleUrdu.withAerab(showAerab),
                                isSelected = selectedShapePos == 1,
                                accent = letterColor,
                                onClick = {
                                    selectedShapePos = 1
                                    onSpeakJoiningExample(activeLetter, activeLetter.medialExampleUrdu)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("joining_chip_medial")
                            )
                            JoiningShapeChip(
                                labelUrdu = stringResource(R.string.huroof_final),
                                form = activeLetter.displayFinalShape,
                                exampleWord = activeLetter.finalExampleUrdu.withAerab(showAerab),
                                isSelected = selectedShapePos == 2,
                                accent = letterColor,
                                onClick = {
                                    selectedShapePos = 2
                                    onSpeakJoiningExample(activeLetter, activeLetter.finalExampleUrdu)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("joining_chip_final")
                            )
                        }
                    }

                    val activePosWord = when (selectedShapePos) {
                        0 -> activeLetter.initialExampleUrdu
                        1 -> activeLetter.medialExampleUrdu
                        else -> activeLetter.finalExampleUrdu
                    }
                    val activePosLabel = when (selectedShapePos) {
                        0 -> stringResource(R.string.huroof_initial)
                        1 -> stringResource(R.string.huroof_medial)
                        else -> stringResource(R.string.huroof_final)
                    }
                    val activeShapeMode = when (selectedShapePos) {
                        0 -> TracingShapeMode.INITIAL
                        1 -> TracingShapeMode.MEDIAL
                        else -> TracingShapeMode.FINAL
                    }
                    if (activePosWord.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        BouncyQaidaCard(
                            onClick = { onSpeakJoiningExample(activeLetter, activePosWord) },
                            containerColor = letterColor.copy(alpha = 0.08f),
                            borderColor = letterColor.copy(alpha = 0.35f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        UrduNastaliqText(
                                            text = "$activePosLabel میں مثال:",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Right,
                                            lineHeightMultiplier = 1.4f
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        UrduNastaliqText(
                                            text = activePosWord.withAerab(showAerab),
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = letterColor,
                                            textAlign = TextAlign.Right,
                                            lineHeightMultiplier = 1.45f
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "مثال سنیں",
                                            tint = letterColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        IconButton(
                                            onClick = { onOpenTracing(activeLetter, activeShapeMode) },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("trace_joining_shape_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Draw,
                                                contentDescription = "اس شکل کو لکھیں",
                                                tint = letterColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Vocabulary Words Strip
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    UrduNastaliqText(
                        text = "قاعدے کے الفاظ (سننے کے لیے دبائیں)",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.45f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    activeLetter.words.forEachIndexed { idx, word ->
                        BouncyQaidaCard(
                            onClick = { onSpeakWord(word) },
                            containerColor = MaterialTheme.colorScheme.surface,
                            borderColor = letterColor.copy(alpha = 0.28f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("vocab_word_${activeLetter.id}_$idx")
                        ) {
                            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    UrduNastaliqText(
                                        text = word.urdu.withAerab(showAerab),
                                        fontSize = 28.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = letterColor,
                                        textAlign = TextAlign.Right,
                                        lineHeightMultiplier = 1.45f
                                    )

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (word.drawableRes != null) {
                                            Image(
                                                painter = painterResource(word.drawableRes),
                                                contentDescription = word.english,
                                                modifier = Modifier.size(34.dp)
                                            )
                                            Spacer(modifier = Modifier.width(10.dp))
                                        } else if (word.emoji.isNotEmpty()) {
                                            Text(text = word.emoji, fontSize = 28.sp)
                                            Spacer(modifier = Modifier.width(10.dp))
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "سنیں",
                                            tint = letterColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Tracing Slate CTA Button
                val successBtnColor = qaidaSuccessAccent(isDark)
                Button(
                    onClick = { onOpenTracing(activeLetter, TracingShapeMode.FULL) },
                    colors = ButtonDefaults.buttonColors(containerColor = if (isDark) Color(0xFF15803D) else successBtnColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("open_letter_tracing_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Draw,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    UrduNastaliqText(
                        text = "یہ حرف لکھیں (تختی)",
                        fontSize = 16.sp,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                        lineHeightMultiplier = 1.35f
                    )
                }
            }
        }
    }
}

@Composable
private fun JoiningShapeChip(
    labelUrdu: String,
    form: String,
    exampleWord: String,
    isSelected: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cleanForm = form.replace("\u0640", "").replace("-", "").trim()
    BouncyQaidaCard(
        onClick = onClick,
        containerColor = if (isSelected) accent.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
        borderColor = if (isSelected) accent else accent.copy(alpha = 0.35f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            UrduCenteredGlyph(
                text = cleanForm,
                color = accent,
                fontSize = 38.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                UrduNastaliqText(
                    text = labelUrdu,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    lineHeightMultiplier = 1.3f
                )
                if (exampleWord.isNotBlank()) {
                    UrduNastaliqText(
                        text = exampleWord,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f),
                        maxLines = 1,
                        softWrap = false,
                        lineHeightMultiplier = 1.3f
                    )
                }
            }
        }
    }
}
