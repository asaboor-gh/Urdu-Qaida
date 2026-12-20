package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.QaidaRepository
import com.example.data.UrduLetter
import com.example.ui.TracingShapeMode
import com.example.ui.TracingStroke
import com.example.ui.components.LocalSpeechStatus
import com.example.ui.components.QaidaAnimatedSpeakerIcon
import com.example.ui.components.UrduCenteredGlyph
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.UrduNumberText
import com.example.ui.components.formatUrduFractionPlain
import com.example.ui.theme.QaidaEmeraldBg
import com.example.ui.theme.QaidaEmeraldSuccess
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaSuccessAccent
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun TracingScreen(
    letterIndex: Int,
    strokes: List<TracingStroke>,
    tracedLetterIds: Set<String>,
    showGuide: Boolean,
    isSlantedQalam: Boolean,
    tracingShapeMode: TracingShapeMode,
    onSelectLetter: (Int) -> Unit,
    onPreviousLetter: () -> Unit,
    onNextLetter: () -> Unit,
    onToggleSlantedQalam: (Boolean) -> Unit,
    onSelectTracingShapeMode: (TracingShapeMode) -> Unit,
    onAddStroke: (TracingStroke) -> Unit,
    onUndoStroke: () -> Unit,
    onClearStrokes: () -> Unit,
    onToggleGuide: () -> Unit,
    onMarkDone: () -> Unit,
    onSpeakLetter: (UrduLetter) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val activeLetter = QaidaRepository.letters[letterIndex.coerceIn(0, QaidaRepository.letters.lastIndex)]
    val rawAccentColor = Color(activeLetter.colorHex)
    val accentColor = rawAccentColor.adaptiveAccent(isDark)
    val isTraced = activeLetter.id in tracedLetterIds

    val inkPalette = remember {
        listOf(
            Color(0xFF0F766E),
            Color(0xFFE11D48),
            Color(0xFFD97706),
            Color(0xFF1E88E5),
            Color(0xFF8E24AA),
            Color(0xFF16A34A)
        )
    }
    var selectedInk by remember { mutableStateOf(inkPalette.first()) }
    var selectedNibWidth by remember { mutableStateOf(26f) }
    val activePoints = remember { mutableStateListOf<Offset>() }
    val watermarkGlyph = when (tracingShapeMode) {
        TracingShapeMode.FULL -> activeLetter.char
        TracingShapeMode.INITIAL -> activeLetter.displayInitialShape
        TracingShapeMode.MEDIAL -> activeLetter.displayMedialShape
        TracingShapeMode.FINAL -> activeLetter.displayFinalShape
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val isTwoPane = maxWidth >= 600.dp
        val isCompactHeight = maxHeight < 500.dp

        if (isTwoPane) {
            // Adaptive 2-Pane Layout for Tablets & Landscape Phones
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = if (isCompactHeight) 14.dp else 24.dp, vertical = if (isCompactHeight) 8.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 6.dp else 10.dp)
            ) {
                // Top Header Row
                TracingHeader(
                    activeLetter = activeLetter,
                    letterIndex = letterIndex,
                    totalLetters = QaidaRepository.letters.size,
                    tracingShapeMode = tracingShapeMode,
                    accentColor = accentColor,
                    onBack = onBack,
                    onSpeakLetter = onSpeakLetter,
                    onPreviousLetter = onPreviousLetter,
                    onNextLetter = onNextLetter
                )

                // Horizontal Letter Selector
                TracingLetterRow(
                    letterIndex = letterIndex,
                    tracedLetterIds = tracedLetterIds,
                    onSelectLetter = onSelectLetter
                )

                // 2-Pane: Controls & Tools on Right, Slate Canvas on Left in Urdu RTL
                val parentDir = LocalLayoutDirection.current
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TracingWritingTip(
                                    activeLetter = activeLetter,
                                    tracingShapeMode = tracingShapeMode,
                                    accentColor = accentColor
                                )

                                TracingShapeSwitcher(
                                    tracingShapeMode = tracingShapeMode,
                                    onSelectTracingShapeMode = onSelectTracingShapeMode
                                )

                                TracingPenSwitcher(
                                    isSlantedQalam = isSlantedQalam,
                                    onToggleSlantedQalam = onToggleSlantedQalam
                                )

                                TracingInkPalette(
                                    inkPalette = inkPalette,
                                    selectedInk = selectedInk,
                                    onSelectInk = { selectedInk = it }
                                )

                                TracingNibSizeSelector(
                                    selectedNibWidth = selectedNibWidth,
                                    onSelectNibWidth = { selectedNibWidth = it }
                                )

                                TracingActionButtons(
                                    showGuide = showGuide,
                                    onUndoStroke = onUndoStroke,
                                    onClearStrokes = onClearStrokes,
                                    onToggleGuide = onToggleGuide
                                )

                                TracingMarkDoneButton(onMarkDone = onMarkDone)

                                Spacer(modifier = Modifier.height(8.dp))
                            }
                        }

                        CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                            TakhtiCanvas(
                                watermarkGlyph = watermarkGlyph,
                                accentColor = rawAccentColor,
                                letterIndex = letterIndex,
                                showGuide = showGuide,
                                isSlantedQalam = isSlantedQalam,
                                isTraced = isTraced,
                                selectedInk = selectedInk,
                                selectedNibWidth = selectedNibWidth,
                                strokes = strokes,
                                activePoints = activePoints,
                                onAddStroke = onAddStroke,
                                modifier = Modifier
                                    .weight(1.3f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }
            }
        } else {
            // Phone Portrait LazyColumn Layout
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    TracingHeader(
                        activeLetter = activeLetter,
                        letterIndex = letterIndex,
                        totalLetters = QaidaRepository.letters.size,
                        tracingShapeMode = tracingShapeMode,
                        accentColor = accentColor,
                        onBack = onBack,
                        onSpeakLetter = onSpeakLetter,
                        onPreviousLetter = onPreviousLetter,
                        onNextLetter = onNextLetter
                    )
                }

                item {
                    TracingLetterRow(
                        letterIndex = letterIndex,
                        tracedLetterIds = tracedLetterIds,
                        onSelectLetter = onSelectLetter
                    )
                }

                item {
                    TracingWritingTip(
                        activeLetter = activeLetter,
                        tracingShapeMode = tracingShapeMode,
                        accentColor = accentColor
                    )
                }

                item {
                    TracingShapeSwitcher(
                        tracingShapeMode = tracingShapeMode,
                        onSelectTracingShapeMode = onSelectTracingShapeMode
                    )
                }

                item {
                    TracingPenSwitcher(
                        isSlantedQalam = isSlantedQalam,
                        onToggleSlantedQalam = onToggleSlantedQalam
                    )
                }

                item {
                    TakhtiCanvas(
                        watermarkGlyph = watermarkGlyph,
                        accentColor = rawAccentColor,
                        letterIndex = letterIndex,
                        showGuide = showGuide,
                        isSlantedQalam = isSlantedQalam,
                        isTraced = isTraced,
                        selectedInk = selectedInk,
                        selectedNibWidth = selectedNibWidth,
                        strokes = strokes,
                        activePoints = activePoints,
                        onAddStroke = onAddStroke,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                    )
                }

                item {
                    TracingInkPalette(
                        inkPalette = inkPalette,
                        selectedInk = selectedInk,
                        onSelectInk = { selectedInk = it }
                    )
                }

                item {
                    TracingNibSizeSelector(
                        selectedNibWidth = selectedNibWidth,
                        onSelectNibWidth = { selectedNibWidth = it }
                    )
                }

                item {
                    TracingActionButtons(
                        showGuide = showGuide,
                        onUndoStroke = onUndoStroke,
                        onClearStrokes = onClearStrokes,
                        onToggleGuide = onToggleGuide
                    )
                }

                item {
                    TracingMarkDoneButton(onMarkDone = onMarkDone)
                }

                item { Spacer(modifier = Modifier.height(14.dp)) }
            }
        }
    }
}

@Composable
private fun TracingHeader(
    activeLetter: UrduLetter,
    letterIndex: Int,
    totalLetters: Int,
    tracingShapeMode: TracingShapeMode,
    accentColor: Color,
    onBack: () -> Unit,
    onSpeakLetter: (UrduLetter) -> Unit,
    onPreviousLetter: () -> Unit,
    onNextLetter: () -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tracing_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "واپس"
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    UrduNastaliqText(
                        text = stringResource(R.string.tracing_title),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.4f
                    )
                    UrduNastaliqText(
                        text = "${activeLetter.nameUrdu} • ${tracingShapeMode.labelUrdu}",
                        fontSize = 17.sp,
                        color = accentColor,
                        textAlign = TextAlign.Right,
                        lineHeightMultiplier = 1.4f
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onPreviousLetter,
                    enabled = letterIndex > 0,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tracing_prev_letter_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "پچھلا حرف",
                        tint = if (letterIndex > 0) accentColor else MaterialTheme.colorScheme.outline
                    )
                }
                UrduNumberText(
                    text = formatUrduFractionPlain(letterIndex + 1, totalLetters),
                    fontSize = 15.sp,
                    color = accentColor
                )
                IconButton(
                    onClick = onNextLetter,
                    enabled = letterIndex < totalLetters - 1,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("tracing_next_letter_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "اگلا حرف",
                        tint = if (letterIndex < totalLetters - 1) accentColor else MaterialTheme.colorScheme.outline
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                val speechStatus = LocalSpeechStatus.current
                IconButton(
                    onClick = { onSpeakLetter(activeLetter) },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f))
                        .size(48.dp)
                        .testTag("tracing_speak_button")
                ) {
                    QaidaAnimatedSpeakerIcon(
                        isLoading = speechStatus.isLoadingText(activeLetter.ttsNameUrdu),
                        isSpeaking = speechStatus.isSpeakingText(activeLetter.ttsNameUrdu),
                        tint = accentColor,
                        ringColor = accentColor,
                        iconSize = 22.dp,
                        ringSize = 38.dp,
                        contentDescription = "آواز سنیں"
                    )
                }
            }
        }
    }
}

@Composable
private fun TracingLetterRow(
    letterIndex: Int,
    tracedLetterIds: Set<String>,
    onSelectLetter: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val successTint = qaidaSuccessAccent(isDark)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = modifier.fillMaxWidth()
        ) {
            itemsIndexed(QaidaRepository.letters) { idx, letter ->
                val selected = idx == letterIndex
                val done = letter.id in tracedLetterIds
                val rawColor = Color(letter.colorHex)
                val chipTextAccent = rawColor.adaptiveAccent(isDark)
                FilterChip(
                    selected = selected,
                    onClick = { onSelectLetter(idx) },
                    label = {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                UrduCenteredGlyph(
                                    text = letter.char,
                                    color = if (selected) Color.White else chipTextAccent,
                                    fontSize = 22.sp,
                                    modifier = Modifier.size(30.dp)
                                )
                                if (done) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = "مکمل",
                                        tint = if (selected) Color.White else successTint,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = rawColor,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("tracing_chip_${letter.id}")
                )
            }
        }
    }
}

@Composable
private fun TracingWritingTip(
    activeLetter: UrduLetter,
    tracingShapeMode: TracingShapeMode,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val exampleWord = when (tracingShapeMode) {
        TracingShapeMode.FULL -> activeLetter.words.firstOrNull()?.urdu.orEmpty()
        TracingShapeMode.INITIAL -> activeLetter.initialExampleUrdu
        TracingShapeMode.MEDIAL -> activeLetter.medialExampleUrdu
        TracingShapeMode.FINAL -> activeLetter.finalExampleUrdu
    }
    val tipDetail = buildString {
        append(tracingShapeMode.hintUrdu)
        if (exampleWord.isNotBlank()) {
            append(" — مثال: ")
            append(exampleWord)
        }
        if (tracingShapeMode == TracingShapeMode.FULL) {
            append("\n")
            append(activeLetter.strokeTipUrdu)
        } else if (!activeLetter.joinsLeft && tracingShapeMode == TracingShapeMode.INITIAL) {
            append("\nیہ الگ رہنے والا حرف ہے، شروع میں پورا لکھا جاتا ہے۔")
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accentColor.copy(alpha = 0.1f).compositeOver(MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
        modifier = modifier.fillMaxWidth()
    ) {
        UrduNastaliqText(
            text = tipDetail,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Right,
            lineHeightMultiplier = 1.55f,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun TracingShapeSwitcher(
    tracingShapeMode: TracingShapeMode,
    onSelectTracingShapeMode: (TracingShapeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val modes = TracingShapeMode.entries
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
            modes.forEachIndexed { idx, mode ->
                val selected = tracingShapeMode == mode
                SegmentedButton(
                    selected = selected,
                    onClick = { onSelectTracingShapeMode(mode) },
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("trace_shape_${mode.name.lowercase()}")
                ) {
                    UrduNastaliqText(
                        text = mode.labelUrdu,
                        fontSize = 13.sp,
                        color = LocalContentColor.current,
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
private fun TracingPenSwitcher(
    isSlantedQalam: Boolean,
    onToggleSlantedQalam: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = isSlantedQalam,
                onClick = { onToggleSlantedQalam(true) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Brush,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("pen_qalam_button")
            ) {
                UrduNastaliqText(
                    text = stringResource(R.string.tracing_pen_qalam),
                    fontSize = 14.sp,
                    color = LocalContentColor.current,
                    maxLines = 1,
                    softWrap = false,
                    lineHeightMultiplier = 1.35f
                )
            }
            SegmentedButton(
                selected = !isSlantedQalam,
                onClick = { onToggleSlantedQalam(false) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("pen_marker_button")
            ) {
                UrduNastaliqText(
                    text = stringResource(R.string.tracing_pen_marker),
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

@Composable
private fun TakhtiCanvas(
    watermarkGlyph: String,
    accentColor: Color,
    letterIndex: Int,
    showGuide: Boolean,
    isSlantedQalam: Boolean,
    isTraced: Boolean,
    selectedInk: Color,
    selectedNibWidth: Float,
    strokes: List<TracingStroke>,
    activePoints: MutableList<Offset>,
    onAddStroke: (TracingStroke) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val takhtiBg = if (isDark) Color(0xFF1E1B18) else Color(0xFFFFFDF8)
    val takhtiBorder = if (isDark) Color(0xFFD97706).copy(alpha = 0.65f) else Color(0xFFB45309).copy(alpha = 0.5f)
    val lineColor = if (isDark) Color(0xFF332922) else Color(0xFFCBD5E1)
    val baseColor = if (isDark) Color(0xFFE11D48).copy(alpha = 0.45f) else Color(0xFFE11D48).copy(alpha = 0.35f)

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = takhtiBg,
        border = BorderStroke(3.dp, takhtiBorder),
        shadowElevation = 4.dp,
        modifier = modifier.testTag("tracing_canvas")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Four-line Urdu notebook guides
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 12f), 0f)

                drawLine(lineColor, Offset(24f, h * 0.22f), Offset(w - 24f, h * 0.22f), strokeWidth = 2f, pathEffect = dash)
                drawLine(lineColor, Offset(24f, h * 0.48f), Offset(w - 24f, h * 0.48f), strokeWidth = 2f, pathEffect = dash)
                drawLine(baseColor, Offset(24f, h * 0.68f), Offset(w - 24f, h * 0.68f), strokeWidth = 3f)
                drawLine(lineColor, Offset(24f, h * 0.88f), Offset(w - 24f, h * 0.88f), strokeWidth = 2f, pathEffect = dash)
            }

            // Optically centered watermark glyph — dots & diacritics NEVER clip!
            if (showGuide) {
                UrduCenteredGlyph(
                    text = watermarkGlyph,
                    color = accentColor.copy(alpha = 0.18f),
                    fontSize = 148.sp,
                    maxWidthFraction = 0.72f,
                    maxHeightFraction = 0.74f,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Finger Drawing Canvas with Slanted Qalam Nib or Round Pen (immediate capture so parent scroll never steals vertical strokes)
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(letterIndex, selectedInk, isSlantedQalam, selectedNibWidth) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            activePoints.clear()
                            activePoints.add(down.position)
                            val pointerId = down.id
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                                if (!change.pressed) {
                                    change.consume()
                                    break
                                }
                                if (change.position != activePoints.lastOrNull()) {
                                    activePoints.add(change.position)
                                }
                                change.consume()
                            }
                            if (activePoints.isNotEmpty()) {
                                onAddStroke(
                                    TracingStroke(
                                        points = activePoints.toList(),
                                        color = selectedInk,
                                        strokeWidth = selectedNibWidth,
                                        isSlantedQalam = isSlantedQalam
                                    )
                                )
                                activePoints.clear()
                            }
                        }
                    }
            ) {
                strokes.forEach { stroke ->
                    drawTracingStroke(
                        points = stroke.points,
                        color = stroke.color,
                        strokeWidth = stroke.strokeWidth,
                        isSlantedQalam = stroke.isSlantedQalam
                    )
                }
                if (activePoints.isNotEmpty()) {
                    drawTracingStroke(
                        points = activePoints,
                        color = selectedInk,
                        strokeWidth = selectedNibWidth,
                        isSlantedQalam = isSlantedQalam
                    )
                }
            }

            if (isTraced) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = QaidaEmeraldBg,
                    border = BorderStroke(1.dp, QaidaEmeraldSuccess),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = QaidaEmeraldSuccess,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            UrduNastaliqText(
                                text = stringResource(R.string.tracing_completed_badge),
                                fontSize = 13.sp,
                                color = Color(0xFF14532D),
                                lineHeightMultiplier = 1.35f
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TracingInkPalette(
    inkPalette: List<Color>,
    selectedInk: Color,
    onSelectInk: (Color) -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            inkPalette.forEachIndexed { idx, inkColor ->
                val isChosen = inkColor == selectedInk
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(inkColor)
                        .border(
                            width = if (isChosen) 3.dp else 1.5.dp,
                            color = if (isChosen) Color(0xFF1E293B) else Color.White,
                            shape = CircleShape
                        )
                        .clickable { onSelectInk(inkColor) }
                        .testTag("ink_swatch_$idx")
                )
            }
        }
    }
}

@Composable
private fun TracingNibSizeSelector(
    selectedNibWidth: Float,
    onSelectNibWidth: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val nibOptions = remember {
        listOf(
            "باریک" to 18f,
            "درمیانہ" to 26f,
            "موٹا" to 36f
        )
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            nibOptions.forEachIndexed { idx, (label, widthPx) ->
                val isSelected = selectedNibWidth == widthPx
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectNibWidth(widthPx) },
                    label = {
                        UrduNastaliqText(
                            text = label,
                            fontSize = 14.sp,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.3f
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("nib_size_$idx")
                )
            }
        }
    }
}

@Composable
private fun TracingActionButtons(
    showGuide: Boolean,
    onUndoStroke: () -> Unit,
    onClearStrokes: () -> Unit,
    onToggleGuide: () -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = onUndoStroke,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("tracing_undo_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Undo,
                    contentDescription = stringResource(R.string.tracing_undo),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                UrduNastaliqText(
                    text = stringResource(R.string.tracing_undo),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    lineHeightMultiplier = 1.3f
                )
            }

            OutlinedButton(
                onClick = onClearStrokes,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("tracing_clear_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = stringResource(R.string.tracing_clear),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                UrduNastaliqText(
                    text = stringResource(R.string.tracing_clear),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    lineHeightMultiplier = 1.3f
                )
            }

            OutlinedButton(
                onClick = onToggleGuide,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("tracing_guide_button")
            ) {
                Icon(
                    imageVector = if (showGuide) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = stringResource(R.string.tracing_guide_toggle),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                UrduNastaliqText(
                    text = stringResource(R.string.tracing_guide_toggle),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    softWrap = false,
                    lineHeightMultiplier = 1.3f
                )
            }
        }
    }
}

@Composable
private fun TracingMarkDoneButton(
    onMarkDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onMarkDone,
        colors = ButtonDefaults.buttonColors(containerColor = QaidaEmeraldSuccess),
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("tracing_done_button")
    ) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        UrduNastaliqText(
            text = stringResource(R.string.tracing_mark_done),
            fontSize = 16.sp,
            color = Color.White,
            maxLines = 1,
            softWrap = false,
            lineHeightMultiplier = 1.35f
        )
    }
}

private fun DrawScope.drawTracingStroke(
    points: List<Offset>,
    color: Color,
    strokeWidth: Float,
    isSlantedQalam: Boolean
) {
    if (points.isEmpty()) return

    if (!isSlantedQalam) {
        if (points.size > 1) {
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { pt -> lineTo(pt.x, pt.y) }
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(
                    width = strokeWidth * 0.72f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        } else {
            drawCircle(
                color = color,
                radius = strokeWidth * 0.36f,
                center = points.first()
            )
        }
        return
    }

    // Authentic 40-degree slanted Nastaliq Qalam (chisel reed pen) nib
    val angleRad = Math.toRadians(-40.0)
    val halfNib = strokeWidth * 0.56f
    val nibDx = (halfNib * cos(angleRad)).toFloat()
    val nibDy = (halfNib * sin(angleRad)).toFloat()
    val nibVec = Offset(nibDx, nibDy)
    // Slight thickness perpendicular to the chisel edge so even strokes aligned with the nib remain visible
    val perpDx = (-halfNib * 0.22f * sin(angleRad)).toFloat()
    val perpDy = (halfNib * 0.22f * cos(angleRad)).toFloat()
    val perpVec = Offset(perpDx, perpDy)

    fun drawNibStamp(center: Offset) {
        val stamp = Path().apply {
            moveTo(center.x - nibVec.x - perpVec.x, center.y - nibVec.y - perpVec.y)
            lineTo(center.x + nibVec.x - perpVec.x, center.y + nibVec.y - perpVec.y)
            lineTo(center.x + nibVec.x + perpVec.x, center.y + nibVec.y + perpVec.y)
            lineTo(center.x - nibVec.x + perpVec.x, center.y - nibVec.y + perpVec.y)
            close()
        }
        drawPath(path = stamp, color = color)
    }

    if (points.size == 1) {
        // Traditional diamond nuqta dot stamp
        val c = points.first()
        val dotHalf = halfNib * 0.85f
        val diamond = Path().apply {
            moveTo(c.x, c.y - dotHalf)
            lineTo(c.x + dotHalf, c.y)
            lineTo(c.x, c.y + dotHalf)
            lineTo(c.x - dotHalf, c.y)
            close()
        }
        drawPath(path = diamond, color = color)
        return
    }

    drawNibStamp(points.first())
    for (i in 0 until points.lastIndex) {
        val a = points[i]
        val b = points[i + 1]
        val dist = hypot((b.x - a.x).toDouble(), (b.y - a.y).toDouble()).toFloat()
        val steps = (dist / 6f).toInt().coerceIn(1, 16)
        var prev = a
        for (s in 1..steps) {
            val t = s.toFloat() / steps.toFloat()
            val cur = Offset(a.x + (b.x - a.x) * t, a.y + (b.y - a.y) * t)
            val quad = Path().apply {
                moveTo(prev.x - nibVec.x, prev.y - nibVec.y)
                lineTo(prev.x + nibVec.x, prev.y + nibVec.y)
                lineTo(cur.x + nibVec.x, cur.y + nibVec.y)
                lineTo(cur.x - nibVec.x, cur.y - nibVec.y)
                close()
            }
            drawPath(path = quad, color = color)
            drawNibStamp(cur)
            prev = cur
        }
    }
}
