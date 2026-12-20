package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.graphics.createBitmap
import androidx.core.graphics.withTranslation
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.audio.SpeechEngineStatus
import com.example.audio.SpeechSpeed
import com.example.audio.SpeechStatusInfo
import com.example.audio.UrduPronunciationHelper
import com.example.data.ApiKeyConfig
import com.example.data.AppTimerState
import com.example.data.PinChangeResult
import com.example.data.PinVerifyResult
import com.example.data.ShapeKind
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.QaidaGoldStar
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaSuccessAccent
import androidx.compose.foundation.isSystemInDarkTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val URDU_DIGITS = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

fun Int.toUrduDigits(): String = toString().toUrduDigits()

fun String.toUrduDigits(): String = buildString(length) {
    for (ch in this@toUrduDigits) {
        if (ch in '0'..'9') {
            append(URDU_DIGITS[ch - '0'])
        } else {
            append(ch)
        }
    }
}

fun formatUrduFraction(part: Int, total: Int): String =
    "\u2066${part.toUrduDigits()} / ${total.toUrduDigits()}\u2069"

fun formatUrduFractionPlain(part: Int, total: Int): String =
    "${part.toUrduDigits()} / ${total.toUrduDigits()}"

fun String.withAerab(showAerab: Boolean): String =
    UrduPronunciationHelper.displayWithAerab(this, showAerab)

private data class MeasuredGlyphLayout(
    val layout: StaticLayout,
    val paint: TextPaint,
    val inkCenterX: Float,
    val inkCenterY: Float,
    val inkWidth: Float,
    val inkHeight: Float,
    val baseClipBottomY: Float? = null,
    val markLayout: StaticLayout? = null,
    val markPaint: TextPaint? = null,
    val markClipBottomY: Float? = null,
    val markDx: Float = 0f,
    val markDy: Float = 0f
)

private data class ProbeUpperResult(
    val layout: StaticLayout,
    val paint: TextPaint,
    val upperMinX: Float,
    val upperMinY: Float,
    val upperMaxX: Float,
    val upperMaxY: Float,
    val upperClipBottomY: Float?,
    val fullMinX: Float,
    val fullMinY: Float,
    val fullMaxX: Float,
    val fullMaxY: Float
)

// Standalone ZWJ-only medial tooth glyphs (\u200D<char>\u200D) can lose above-the-line GPOS
// mark positioning when shaped in isolation without surrounding context. Mapping these 5 medial
// forms to their anchored initial forms lets UrduCenteredGlyph pair the clean medial tooth with
// the authentic above-tooth marks.
private val brokenMedialToInitMap = mapOf(
    "\u200Dت\u200D" to "ت\u200D",
    "\u200Dٹ\u200D" to "ٹ\u200D",
    "\u200Dث\u200D" to "ث\u200D",
    "\u200Dن\u200D" to "ن\u200D",
    "\u200Dئ\u200D" to "ئ\u200D"
)

private const val PROBE_CANVAS_SIZE = 360
private const val PROBE_TEXT_PX = 110f

private fun probeGlyphUpperComponent(typeface: Typeface, text: String): ProbeUpperResult {
    val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        this.typeface = typeface
        textSize = PROBE_TEXT_PX
        this.color = android.graphics.Color.BLACK
    }
    val staticLayout = StaticLayout.Builder
        .obtain(text, 0, text.length, textPaint, PROBE_CANVAS_SIZE)
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setIncludePad(true)
        .build()

    val layoutTopOffset = ((PROBE_CANVAS_SIZE - staticLayout.height) / 2f).coerceAtLeast(16f)
    val bitmap = createBitmap(PROBE_CANVAS_SIZE, PROBE_CANVAS_SIZE, Bitmap.Config.ARGB_8888)
    val androidCanvas = AndroidCanvas(bitmap)
    androidCanvas.withTranslation(0f, layoutTopOffset) {
        staticLayout.draw(this)
    }

    val pixels = IntArray(PROBE_CANVAS_SIZE * PROBE_CANVAS_SIZE)
    bitmap.getPixels(pixels, 0, PROBE_CANVAS_SIZE, 0, 0, PROBE_CANVAS_SIZE, PROBE_CANVAS_SIZE)
    bitmap.recycle()

    val rowHasInk = BooleanArray(PROBE_CANVAS_SIZE)
    var fullMinX = PROBE_CANVAS_SIZE
    var fullMinY = PROBE_CANVAS_SIZE
    var fullMaxX = -1
    var fullMaxY = -1
    for (y in 0 until PROBE_CANVAS_SIZE) {
        val rowOffset = y * PROBE_CANVAS_SIZE
        for (x in 0 until PROBE_CANVAS_SIZE) {
            if ((pixels[rowOffset + x] ushr 24) > 8) {
                rowHasInk[y] = true
                if (x < fullMinX) fullMinX = x
                if (x > fullMaxX) fullMaxX = x
                if (y < fullMinY) fullMinY = y
                if (y > fullMaxY) fullMaxY = y
            }
        }
    }

    val runs = mutableListOf<IntRange>()
    var runStart = -1
    for (y in 0 until PROBE_CANVAS_SIZE) {
        if (rowHasInk[y] && runStart == -1) {
            runStart = y
        } else if (!rowHasInk[y] && runStart != -1) {
            runs.add(runStart until y)
            runStart = -1
        }
    }
    if (runStart != -1) {
        runs.add(runStart until PROBE_CANVAS_SIZE)
    }

    var upperMinX = PROBE_CANVAS_SIZE
    var upperMinY = PROBE_CANVAS_SIZE
    var upperMaxX = -1
    var upperMaxY = -1
    var clipBottomLayoutY: Float? = null

    if (runs.size >= 2) {
        val prevRun = runs[runs.size - 2]
        val bottomRun = runs.last()
        val gapMidBitmapY = (prevRun.last + bottomRun.first) / 2f
        clipBottomLayoutY = gapMidBitmapY - layoutTopOffset
        val maxUpperRow = gapMidBitmapY.toInt().coerceIn(0, PROBE_CANVAS_SIZE - 1)
        for (y in 0..maxUpperRow) {
            val rowOffset = y * PROBE_CANVAS_SIZE
            for (x in 0 until PROBE_CANVAS_SIZE) {
                if ((pixels[rowOffset + x] ushr 24) > 8) {
                    if (x < upperMinX) upperMinX = x
                    if (x > upperMaxX) upperMaxX = x
                    if (y < upperMinY) upperMinY = y
                    if (y > upperMaxY) upperMaxY = y
                }
            }
        }
    }

    val fMinX = if (fullMaxX >= fullMinX) fullMinX.toFloat() else PROBE_CANVAS_SIZE / 2f - PROBE_TEXT_PX / 2f
    val fMaxX = if (fullMaxX >= fullMinX) fullMaxX.toFloat() else PROBE_CANVAS_SIZE / 2f + PROBE_TEXT_PX / 2f
    val fMinY = if (fullMaxY >= fullMinY) fullMinY - layoutTopOffset else 0f
    val fMaxY = if (fullMaxY >= fullMinY) fullMaxY - layoutTopOffset else staticLayout.height.toFloat()

    return ProbeUpperResult(
        layout = staticLayout,
        paint = textPaint,
        upperMinX = if (upperMaxX >= upperMinX) upperMinX.toFloat() else fMinX,
        upperMinY = if (upperMaxY >= upperMinY) upperMinY - layoutTopOffset else fMinY,
        upperMaxX = if (upperMaxX >= upperMinX) upperMaxX.toFloat() else fMaxX,
        upperMaxY = if (upperMaxY >= upperMinY) upperMaxY - layoutTopOffset else fMaxY,
        upperClipBottomY = clipBottomLayoutY,
        fullMinX = fMinX,
        fullMinY = fMinY,
        fullMaxX = fMaxX,
        fullMaxY = fMaxY
    )
}

private val ASCII_LATIN_RUN_REGEX = Regex("[A-Za-z0-9]+(?:[._:/'\\-+][A-Za-z0-9]+)*")

/**
 * Applies [NunitoFontFamily] to embedded English words and ASCII numbers inside Nastaliq strings
 * so Latin text remains crisp rather than using Mehr Nastaliq's built-in Latin glyphs.
 */
internal fun buildMixedUrduAnnotatedText(text: String): AnnotatedString = buildAnnotatedString {
    append(text)
    if (text.any { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' }) {
        ASCII_LATIN_RUN_REGEX.findAll(text).forEach { match ->
            addStyle(
                style = SpanStyle(fontFamily = NunitoFontFamily),
                start = match.range.first,
                end = match.range.last + 1
            )
        }
    }
}

@Composable
fun UrduNastaliqText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 24.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight = FontWeight.Normal,
    textAlign: TextAlign = TextAlign.Center,
    lineHeightMultiplier: Float = 1.65f,
    maxLines: Int = Int.MAX_VALUE,
    softWrap: Boolean = true
) {
    val effectiveLineHeightMultiplier = lineHeightMultiplier.coerceAtLeast(1.42f)
    val textStyle = TextStyle(
        fontFamily = NastaliqFontFamily,
        fontWeight = fontWeight,
        fontSize = fontSize,
        lineHeight = fontSize * effectiveLineHeightMultiplier,
        localeList = LocaleList("ur-PK"),
        textDirection = TextDirection.Rtl,
        platformStyle = PlatformTextStyle(includeFontPadding = false)
    )
    val hasAsciiAlnum = remember(text) {
        text.any { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        if (hasAsciiAlnum) {
            val annotated = remember(text) { buildMixedUrduAnnotatedText(text) }
            Text(
                text = annotated,
                modifier = modifier,
                color = color,
                textAlign = textAlign,
                maxLines = maxLines,
                softWrap = softWrap,
                overflow = TextOverflow.Ellipsis,
                style = textStyle
            )
        } else {
            Text(
                text = text,
                modifier = modifier,
                color = color,
                textAlign = textAlign,
                maxLines = maxLines,
                softWrap = softWrap,
                overflow = TextOverflow.Ellipsis,
                style = textStyle
            )
        }
    }
}

@Composable
fun UrduNumberText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 14.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight = FontWeight.Bold,
    textAlign: TextAlign = TextAlign.Center,
    lineHeightMultiplier: Float = 1.48f,
    maxLines: Int = 1,
    softWrap: Boolean = false
) {
    Text(
        text = text,
        modifier = modifier,
        color = color,
        textAlign = textAlign,
        maxLines = maxLines,
        softWrap = softWrap,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(
            fontFamily = NastaliqFontFamily,
            fontWeight = fontWeight,
            fontSize = fontSize,
            lineHeight = fontSize * lineHeightMultiplier,
            localeList = LocaleList("ur-PK"),
            textDirection = TextDirection.Ltr,
            platformStyle = PlatformTextStyle(includeFontPadding = false)
        )
    )
}

/**
 * Renders an isolated Urdu letter or syllable (e.g., پ, ن, م, بھ, بَ) optically dead-center
 * inside its container by measuring the exact shaped ink bounding box (including dots and diacritics)
 * and fitting cleanly inside safe margins so glyphs never clip or sink to the bottom.
 */
@Composable
fun UrduCenteredGlyph(
    text: String,
    color: Color,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    maxWidthFraction: Float = 0.80f,
    maxHeightFraction: Float = 0.78f
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val targetFontPx = with(density) { fontSize.toPx() }
    val typeface = remember(context) {
        runCatching {
            ResourcesCompat.getFont(context, R.font.mehr_nastaliq_web)
        }.getOrNull() ?: Typeface.DEFAULT
    }

    val measured = remember(text, typeface) {
        val initEquivalent = brokenMedialToInitMap[text]
        if (initEquivalent != null) {
            val toothProbe = probeGlyphUpperComponent(typeface, "\u200Dب\u200D")
            val markProbe = probeGlyphUpperComponent(typeface, initEquivalent)
            val toothClip = toothProbe.upperClipBottomY
            val markClip = markProbe.upperClipBottomY
            if (toothClip != null && markClip != null) {
                val toothCenterX = (toothProbe.upperMinX + toothProbe.upperMaxX) / 2f
                val markCenterX = (markProbe.upperMinX + markProbe.upperMaxX) / 2f
                val markDx = toothCenterX - markCenterX
                val markGapPx = PROBE_TEXT_PX * 0.085f
                val markDy = (toothProbe.upperMinY - markGapPx) - markProbe.upperMaxY

                val unionMinX = minOf(toothProbe.upperMinX, markProbe.upperMinX + markDx)
                val unionMaxX = maxOf(toothProbe.upperMaxX, markProbe.upperMaxX + markDx)
                val unionMinY = minOf(toothProbe.upperMinY, markProbe.upperMinY + markDy)
                val unionMaxY = maxOf(toothProbe.upperMaxY, markProbe.upperMaxY + markDy)

                return@remember MeasuredGlyphLayout(
                    layout = toothProbe.layout,
                    paint = toothProbe.paint,
                    inkCenterX = (unionMinX + unionMaxX) / 2f,
                    inkCenterY = (unionMinY + unionMaxY) / 2f,
                    inkWidth = (unionMaxX - unionMinX + 1f).coerceAtLeast(1f),
                    inkHeight = (unionMaxY - unionMinY + 1f).coerceAtLeast(1f),
                    baseClipBottomY = toothClip,
                    markLayout = markProbe.layout,
                    markPaint = markProbe.paint,
                    markClipBottomY = markClip,
                    markDx = markDx,
                    markDy = markDy
                )
            }
        }

        val probe = probeGlyphUpperComponent(typeface, text)
        MeasuredGlyphLayout(
            layout = probe.layout,
            paint = probe.paint,
            inkCenterX = (probe.fullMinX + probe.fullMaxX) / 2f,
            inkCenterY = (probe.fullMinY + probe.fullMaxY) / 2f,
            inkWidth = (probe.fullMaxX - probe.fullMinX + 1f).coerceAtLeast(1f),
            inkHeight = (probe.fullMaxY - probe.fullMinY + 1f).coerceAtLeast(1f)
        )
    }

    Canvas(modifier = modifier) {
        val baseScale = targetFontPx / PROBE_TEXT_PX
        val scaledW = measured.inkWidth * baseScale
        val scaledH = measured.inkHeight * baseScale
        val fitScale = minOf(
            1f,
            (size.width * maxWidthFraction) / scaledW.coerceAtLeast(1f),
            (size.height * maxHeightFraction) / scaledH.coerceAtLeast(1f)
        )
        val finalScale = baseScale * fitScale
        val argb = color.toArgb()
        measured.paint.color = argb
        measured.markPaint?.color = argb

        drawIntoCanvas { canvas ->
            val nc = canvas.nativeCanvas
            nc.save()
            nc.translate(size.width / 2f, size.height / 2f)
            nc.scale(finalScale, finalScale)
            nc.translate(-measured.inkCenterX, -measured.inkCenterY)
            val baseClip = measured.baseClipBottomY
            val markLayout = measured.markLayout
            val markClip = measured.markClipBottomY
            if (baseClip != null && markLayout != null && markClip != null) {
                nc.save()
                nc.clipRect(-500f, -1000f, PROBE_CANVAS_SIZE + 500f, baseClip)
                measured.layout.draw(nc)
                nc.restore()

                nc.withTranslation(measured.markDx, measured.markDy) {
                    clipRect(-500f, -1000f, PROBE_CANVAS_SIZE + 500f, markClip)
                    markLayout.draw(this)
                }
            } else {
                measured.layout.draw(nc)
            }
            nc.restore()
        }
    }
}

@Composable
fun UrduShapeIllustration(
    kind: ShapeKind,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val minDim = minOf(w, h)
        val cx = w / 2f
        val cy = h / 2f
        val strokeWidth = (minDim * 0.065f).coerceIn(2.5f, 6f)
        val fillColor = color.copy(alpha = 0.24f)
        val strokeStyle = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        when (kind) {
            ShapeKind.CIRCLE -> {
                val radius = minDim * 0.38f
                drawCircle(color = fillColor, radius = radius, center = Offset(cx, cy))
                drawCircle(color = color, radius = radius, center = Offset(cx, cy), style = strokeStyle)
            }
            ShapeKind.TRIANGLE -> {
                val r = minDim * 0.38f
                val path = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r * 0.96f, cy + r * 0.78f)
                    lineTo(cx - r * 0.96f, cy + r * 0.78f)
                    close()
                }
                drawPath(path = path, color = fillColor, style = Fill)
                drawPath(path = path, color = color, style = strokeStyle)
            }
            ShapeKind.SQUARE -> {
                val side = minDim * 0.68f
                val topLeft = Offset(cx - side / 2f, cy - side / 2f)
                val corner = CornerRadius(minDim * 0.08f, minDim * 0.08f)
                drawRoundRect(color = fillColor, topLeft = topLeft, size = Size(side, side), cornerRadius = corner)
                drawRoundRect(color = color, topLeft = topLeft, size = Size(side, side), cornerRadius = corner, style = strokeStyle)
            }
            ShapeKind.RECTANGLE -> {
                val rw = minDim * 0.84f
                val rh = minDim * 0.50f
                val topLeft = Offset(cx - rw / 2f, cy - rh / 2f)
                val corner = CornerRadius(minDim * 0.07f, minDim * 0.07f)
                drawRoundRect(color = fillColor, topLeft = topLeft, size = Size(rw, rh), cornerRadius = corner)
                drawRoundRect(color = color, topLeft = topLeft, size = Size(rw, rh), cornerRadius = corner, style = strokeStyle)
            }
            ShapeKind.OVAL -> {
                val ow = minDim * 0.84f
                val oh = minDim * 0.54f
                val topLeft = Offset(cx - ow / 2f, cy - oh / 2f)
                drawOval(color = fillColor, topLeft = topLeft, size = Size(ow, oh))
                drawOval(color = color, topLeft = topLeft, size = Size(ow, oh), style = strokeStyle)
            }
            ShapeKind.STAR -> {
                val outerR = minDim * 0.42f
                val innerR = minDim * 0.19f
                val path = Path().apply {
                    for (i in 0 until 10) {
                        val radius = if (i % 2 == 0) outerR else innerR
                        val angle = -PI / 2.0 + i * (PI / 5.0)
                        val px = cx + (radius * cos(angle)).toFloat()
                        val py = cy + (radius * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(path = path, color = fillColor, style = Fill)
                drawPath(path = path, color = color, style = strokeStyle)
            }
            ShapeKind.CRESCENT -> {
                val rOuter = minDim * 0.39f
                val outerCircle = Path().apply {
                    addOval(androidx.compose.ui.geometry.Rect(cx - rOuter, cy - rOuter, cx + rOuter, cy + rOuter))
                }
                val innerOffsetX = cx - rOuter * 0.34f
                val innerOffsetY = cy - rOuter * 0.14f
                val rInner = rOuter * 0.82f
                val cutout = Path().apply {
                    addOval(
                        androidx.compose.ui.geometry.Rect(
                            innerOffsetX - rInner,
                            innerOffsetY - rInner,
                            innerOffsetX + rInner,
                            innerOffsetY + rInner
                        )
                    )
                }
                val crescent = Path.combine(PathOperation.Difference, outerCircle, cutout)
                drawPath(path = crescent, color = fillColor, style = Fill)
                drawPath(path = crescent, color = color, style = strokeStyle)
            }
            ShapeKind.HEART -> {
                val hw = minDim * 0.42f
                val hh = minDim * 0.40f
                val topY = cy - hh * 0.25f
                val path = Path().apply {
                    moveTo(cx, cy + hh * 0.88f)
                    cubicTo(
                        cx - hw * 1.15f, cy + hh * 0.22f,
                        cx - hw * 1.05f, topY - hh * 0.65f,
                        cx, topY - hh * 0.10f
                    )
                    cubicTo(
                        cx + hw * 1.05f, topY - hh * 0.65f,
                        cx + hw * 1.15f, cy + hh * 0.22f,
                        cx, cy + hh * 0.88f
                    )
                    close()
                }
                drawPath(path = path, color = fillColor, style = Fill)
                drawPath(path = path, color = color, style = strokeStyle)
            }
        }
    }
}

@Composable
fun QaidaTopBar(
    urduTitle: String,
    starsCount: Int,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    speechStatus: SpeechStatusInfo = SpeechStatusInfo(),
    apiKeyConfig: ApiKeyConfig = ApiKeyConfig(),
    onSelectSpeechSpeed: (SpeechSpeed) -> Unit = {},
    onSaveAndVerifyKey: (String, (Boolean, String) -> Unit) -> Unit = { _, cb -> cb(false, "") },
    onRemoveKey: () -> Unit = {},
    onToggleGeminiTts: (Boolean) -> Unit = {},
    onSetParentPin: (String) -> Boolean = { false },
    onVerifyParentPin: (String) -> PinVerifyResult = { PinVerifyResult.Invalid(0) },
    onChangeParentPin: (String, String) -> PinChangeResult = { _, _ -> PinChangeResult.Error("Unavailable") },
    appTimerState: AppTimerState = AppTimerState(),
    onSetAppTimerLimit: (Int) -> Unit = {},
    onResetAppTimer: () -> Unit = {},
    showAerab: Boolean = true,
    onToggleAerab: () -> Unit = {},
    onDismissTtsError: () -> Unit = {},
    showStatusDialogExternal: Boolean = false,
    onDismissExternalDialog: () -> Unit = {}
) {
    var showStatusDialog by remember { mutableStateOf(false) }
    val dialogVisible = showStatusDialog || showStatusDialogExternal

    val statusIcon = when (speechStatus.status) {
        SpeechEngineStatus.GEMINI_BYO_ACTIVE -> Icons.Filled.Cloud
        SpeechEngineStatus.DEVICE_URDU_LOCAL -> Icons.Filled.VerifiedUser
        SpeechEngineStatus.DEVICE_PHONETIC_FALLBACK -> Icons.Filled.OfflinePin
        SpeechEngineStatus.INITIALIZING -> Icons.Filled.Sync
    }
    val isDark = isSystemInDarkTheme()
    val statusTint = when (speechStatus.status) {
        SpeechEngineStatus.GEMINI_BYO_ACTIVE -> MaterialTheme.colorScheme.primary
        SpeechEngineStatus.DEVICE_URDU_LOCAL -> qaidaSuccessAccent(isDark)
        SpeechEngineStatus.DEVICE_PHONETIC_FALLBACK -> Color(0xFFD97706).adaptiveAccent(isDark)
        SpeechEngineStatus.INITIALIZING -> MaterialTheme.colorScheme.secondary
    }
    val statusHeading = when {
        speechStatus.status == SpeechEngineStatus.GEMINI_BYO_ACTIVE -> "صرف Gemini آواز"
        speechStatus.hasApiKey && !speechStatus.useGeminiTts -> "مقامی آواز (0 ٹوکن)"
        speechStatus.status == SpeechEngineStatus.DEVICE_URDU_LOCAL -> "مقامی محفوظ آواز"
        speechStatus.status == SpeechEngineStatus.DEVICE_PHONETIC_FALLBACK -> "آف لائن صوتی آواز"
        else -> "مقامی آواز تیار ہو رہی ہے"
    }

    if (dialogVisible) {
        ParentApiKeyDialog(
            speechStatus = speechStatus,
            apiKeyConfig = apiKeyConfig,
            onSelectSpeechSpeed = onSelectSpeechSpeed,
            onSaveAndVerifyKey = onSaveAndVerifyKey,
            onRemoveKey = onRemoveKey,
            onToggleGeminiTts = onToggleGeminiTts,
            onSetParentPin = onSetParentPin,
            onVerifyParentPin = onVerifyParentPin,
            onChangeParentPin = onChangeParentPin,
            appTimerState = appTimerState,
            onSetAppTimerLimit = onSetAppTimerLimit,
            onResetAppTimer = onResetAppTimer,
            onDismiss = {
                showStatusDialog = false
                onDismissExternalDialog()
            }
        )
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 2.dp
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = if (compact) 4.dp else 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                UrduNastaliqText(
                    text = urduTitle,
                    fontSize = if (compact) 18.sp else 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = TextAlign.Right,
                    lineHeightMultiplier = 1.38f,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 4.dp, end = 6.dp)
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onToggleAerab)
                            .testTag("aerab_toggle_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (showAerab) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            border = BorderStroke(
                                1.dp,
                                if (showAerab) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                        ) {
                            UrduNastaliqText(
                                text = "اِعراب",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showAerab) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.3f,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { showStatusDialog = true },
                        modifier = Modifier.testTag("speech_status_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(statusTint.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = statusHeading,
                                tint = statusTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleSound,
                        modifier = Modifier.testTag("sound_toggle_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            QaidaAnimatedSpeakerIcon(
                                isLoading = soundEnabled && speechStatus.isSynthesizing,
                                isSpeaking = soundEnabled && speechStatus.isSpeaking && !speechStatus.isSynthesizing,
                                tint = MaterialTheme.colorScheme.primary,
                                ringColor = MaterialTheme.colorScheme.primary,
                                iconSize = 19.dp,
                                ringSize = 36.dp,
                                imageVector = if (soundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                contentDescription = stringResource(if (soundEnabled) R.string.sound_on else R.string.sound_off)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(2.dp))

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = QaidaGoldStar.copy(alpha = 0.16f).compositeOver(MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, QaidaGoldStar.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "ستارے",
                                tint = QaidaGoldStar,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            UrduNumberText(
                                text = starsCount.toUrduDigits(),
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                }
                if (soundEnabled && speechStatus.isSynthesizing) {
                    LinearProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .testTag("topbar_speech_loading_bar")
                    )
                }
                val ttsError = speechStatus.lastErrorUrdu
                if (speechStatus.useGeminiTts && !ttsError.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("topbar_gemini_tts_error_strip")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            UrduNastaliqText(
                                text = ttsError,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                textAlign = TextAlign.Right,
                                maxLines = 2,
                                lineHeightMultiplier = 1.3f,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable {
                                        onToggleGeminiTts(false)
                                    }
                                    .testTag("topbar_switch_local_tts_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                ) {
                                    UrduNastaliqText(
                                        text = "مقامی آواز",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                        softWrap = false,
                                        lineHeightMultiplier = 1.25f,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = onDismissTtsError,
                                modifier = Modifier.testTag("topbar_dismiss_tts_error_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "بند کریں",
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BouncyQaidaCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "card_bounce"
    )
    // Always composite onto opaque surface so shadowElevation never bleeds dark gray through pastel cards
    val opaqueContainer = if (containerColor.alpha < 1f) {
        containerColor.compositeOver(MaterialTheme.colorScheme.surface)
    } else {
        containerColor
    }

    Surface(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(22.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            ),
        shape = RoundedCornerShape(22.dp),
        color = opaqueContainer,
        border = BorderStroke(1.5.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 2.dp
    ) {
        Column(content = content)
    }
}

@Composable
fun SectionHeaderPill(
    urduTitle: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            UrduNastaliqText(
                text = urduTitle,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                textAlign = TextAlign.Right,
                lineHeightMultiplier = 1.4f
            )
        }
    }
}

@Composable
fun <T> RtlGridRow(
    items: List<T>,
    columns: Int,
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = 12.dp,
    itemContent: @Composable RowScope.(T, Int) -> Unit
) {
    val parentDirection = LocalLayoutDirection.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Max),
            horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
        ) {
            items.forEachIndexed { colIdx, item ->
                CompositionLocalProvider(LocalLayoutDirection provides parentDirection) {
                    itemContent(item, colIdx)
                }
            }
            repeat((columns - items.size).coerceAtLeast(0)) {
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

val LocalSpeechStatus = compositionLocalOf { SpeechStatusInfo() }

/**
 * Reusable speaker icon with a cheerful animated halo while waiting for Gemini TTS
 * and a calm pulsing ring while audio is actively playing. Allocates zero infinite
 * animations when idle.
 */
@Composable
fun QaidaAnimatedSpeakerIcon(
    isLoading: Boolean,
    isSpeaking: Boolean = false,
    tint: Color = MaterialTheme.colorScheme.primary,
    ringColor: Color = tint,
    iconSize: Dp = 18.dp,
    ringSize: Dp = iconSize + 14.dp,
    imageVector: ImageVector = Icons.AutoMirrored.Filled.VolumeUp,
    contentDescription: String? = "سنیں",
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.size(if (isLoading || isSpeaking) ringSize else iconSize),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            val transition = rememberInfiniteTransition(label = "speaker_loading")
            val spin by transition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 900, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "speaker_spin"
            )
            val pulse by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 820, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "speaker_pulse"
            )
            Canvas(modifier = Modifier.size(ringSize)) {
                val strokePx = 2.4.dp.toPx()
                val inset = strokePx / 2f + 1.dp.toPx()
                val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)
                val topLeft = Offset(inset, inset)
                val center = Offset(size.width / 2f, size.height / 2f)

                // Soft breathing halo behind the spinner
                drawCircle(
                    color = ringColor.copy(alpha = 0.08f + 0.14f * pulse),
                    radius = (size.minDimension / 2f) * (0.76f + 0.22f * pulse),
                    center = center
                )
                // Faint circular track
                drawArc(
                    color = ringColor.copy(alpha = 0.24f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                // Main spinning arc
                drawArc(
                    color = ringColor.copy(alpha = 0.95f),
                    startAngle = spin,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
                // Trailing accent arc for playful motion
                drawArc(
                    color = ringColor.copy(alpha = 0.55f),
                    startAngle = spin + 185f,
                    sweepAngle = 42f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        val s = 0.92f + 0.12f * pulse
                        scaleX = s
                        scaleY = s
                    }
            )
        } else if (isSpeaking) {
            val transition = rememberInfiniteTransition(label = "speaker_playing")
            val wave by transition.animateFloat(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "speaker_wave"
            )
            Canvas(modifier = Modifier.size(ringSize)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = size.minDimension / 2f
                drawCircle(
                    color = ringColor.copy(alpha = 0.12f + 0.18f * wave),
                    radius = maxR * (0.72f + 0.24f * wave),
                    center = center
                )
                drawCircle(
                    color = ringColor.copy(alpha = 0.25f + 0.35f * wave),
                    radius = maxR * (0.80f + 0.15f * wave),
                    center = center,
                    style = Stroke(width = 1.6.dp.toPx())
                )
            }
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier
                    .size(iconSize)
                    .graphicsLayer {
                        val s = 1f + 0.08f * wave
                        scaleX = s
                        scaleY = s
                    }
            )
        } else {
            Icon(
                imageVector = imageVector,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(iconSize)
            )
        }
    }
}

