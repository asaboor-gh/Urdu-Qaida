package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.JoinInner
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AdabItem
import com.example.data.QaidaRepository
import com.example.data.QaidaSyllabusContent
import com.example.data.RhymeFamily
import com.example.data.UrduColorItem
import com.example.data.UrduDayItem
import com.example.data.UrduNumberItem
import com.example.data.UrduShapeItem
import com.example.data.VocabCategory
import com.example.data.VocabItem
import com.example.data.WordPairItem
import com.example.ui.components.BouncyQaidaCard
import com.example.ui.components.RhymeFamiliesLibrarySection
import com.example.ui.components.RtlGridRow
import com.example.ui.components.SectionHeaderPill
import com.example.ui.components.UrduCenteredGlyph
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.UrduNumberText
import com.example.ui.components.UrduShapeIllustration
import com.example.ui.components.VocabThemeLibrarySection
import com.example.ui.components.WordPairsLibrarySection
import com.example.ui.components.toUrduDigits
import com.example.ui.components.withAerab
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaAmberBody
import com.example.ui.theme.qaidaAmberBorder
import com.example.ui.theme.qaidaAmberContainer
import com.example.ui.theme.qaidaAmberTitle
import com.example.ui.theme.qaidaMintBody
import com.example.ui.theme.qaidaMintContainer
import com.example.ui.theme.qaidaMintTitle

/**
 * Pure reference library tab (خزانہ) — zero quiz games mixed in.
 * Unifies Urdu Counting 1–20 into ONE contiguous section and houses Good Manners (آداب)
 * moved cleanly out of Practice (مشق).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BasicsLibraryScreen(
    selectedFilter: String?,
    onSelectFilter: (String?) -> Unit,
    onSpeakNumber: (UrduNumberItem, Int) -> Unit,
    onSpeakShape: (UrduShapeItem, Int) -> Unit,
    onSpeakDay: (UrduDayItem, Int) -> Unit,
    onSpeakColor: (UrduColorItem, Int) -> Unit,
    onSpeakWordPair: (WordPairItem, Int) -> Unit,
    onSpeakRhymeFamily: (RhymeFamily, Int) -> Unit,
    onSpeakRhymeWord: (String, Int) -> Unit,
    onSpeakVocabItem: (VocabItem, Int) -> Unit,
    onSpeakAdab: (AdabItem, Int) -> Unit,
    modifier: Modifier = Modifier,
    showAerab: Boolean = true
) {
    val isDark = isSystemInDarkTheme()
    val allNumbers = QaidaRepository.urduNumbers + QaidaSyllabusContent.extendedUrduNumbers
    val listState = rememberLazyListState()
    LaunchedEffect(selectedFilter) {
        listState.scrollToItem(0)
    }

    val filterOptions = listOf(
        null to "سب",
        "numbers" to "گنتی ۱-۲۰",
        "shapes" to "اشکال",
        "colors" to "رنگ",
        "days" to "دن",
        "vocab" to "الفاظ",
        "pairs" to "جوڑے و ہم آواز",
        "adab" to "آداب"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 680.dp
        val isCompactHeight = maxHeight < 500.dp
        val maxContentWidth = if (isWide) 980.dp else 680.dp

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = maxContentWidth)
                .testTag("library_lazy_column"),
            contentPadding = PaddingValues(if (isCompactHeight) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 14.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = qaidaAmberContainer(isDark),
                    border = BorderStroke(1.5.dp, qaidaAmberBorder(isDark).copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(if (isCompactHeight) 12.dp else 16.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        UrduNastaliqText(
                            text = "بنیادی خزانہ: گنتی، اشکال، رنگ، الفاظ اور آداب",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = qaidaAmberTitle(isDark),
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.45f,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        UrduNastaliqText(
                            text = "ہر کارڈ کو دبا کر اُس کا صاف اُردو تلفظ اور مثال سنیں۔",
                            fontSize = 14.sp,
                            color = qaidaAmberBody(isDark),
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.48f,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Clean RTL Filter Chips
            item {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(filterOptions) { _, (key, label) ->
                            val isSel = selectedFilter == key
                            val filterIcon = when (key) {
                                "numbers" -> Icons.Filled.Pin
                                "shapes" -> Icons.Filled.Category
                                "colors" -> Icons.Filled.Palette
                                "days" -> Icons.Filled.CalendarMonth
                                "vocab" -> Icons.AutoMirrored.Filled.MenuBook
                                "pairs" -> Icons.Filled.JoinInner
                                "adab" -> Icons.Filled.Favorite
                                else -> Icons.Filled.Apps
                            }
                            FilterChip(
                                selected = isSel,
                                onClick = { onSelectFilter(key) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = filterIcon,
                                        contentDescription = null,
                                        tint = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = {
                                    UrduNastaliqText(
                                        text = label,
                                        fontSize = 14.sp,
                                        color = if (isSel) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        lineHeightMultiplier = 1.35f
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("library_filter_${key ?: "all"}")
                            )
                        }
                    }
                }
            }

            // 1. UNIFIED Urdu Counting (۱ تا ۲۰) — Single Contiguous Section
            if (selectedFilter == null || selectedFilter == "numbers") {
                item {
                    SectionHeaderPill(
                        urduTitle = "اُردو گنتی (۱ تا ۲۰)",
                        accentColor = Color(0xFF0F766E).adaptiveAccent(isDark)
                    )
                }

                val numberCols = if (maxWidth >= 780.dp) 3 else 2
                val numberRows = allNumbers.chunked(numberCols)
                itemsIndexed(numberRows) { rowIdx, rowItems ->
                    RtlGridRow(
                        items = rowItems,
                        columns = numberCols,
                        horizontalSpacing = 12.dp
                    ) { item, colIdx ->
                        val itemIdx = rowIdx * numberCols + colIdx
                        val rawColor = Color(item.colorHex)
                        val cardColor = rawColor.adaptiveAccent(isDark)
                        BouncyQaidaCard(
                            onClick = { onSpeakNumber(item, itemIdx) },
                            containerColor = cardColor.copy(alpha = 0.10f),
                            borderColor = cardColor.copy(alpha = 0.45f),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("number_card_${item.count}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = rawColor,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                UrduCenteredGlyph(
                                                    text = item.numeralUrdu,
                                                    color = Color.White,
                                                    fontSize = 18.sp,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                        Text(
                                            text = item.english,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "سنیں",
                                            tint = cardColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                UrduNastaliqText(
                                    text = item.wordUrdu.withAerab(showAerab),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = cardColor,
                                    lineHeightMultiplier = 1.42f
                                )
                                if (item.count <= 10 && item.emoji.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.CenterHorizontally),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        repeat(item.count) {
                                            Text(text = item.emoji, fontSize = 15.sp)
                                        }
                                    }
                                } else {
                                    UrduNumberText(
                                        text = item.numeralUrdu,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = cardColor.copy(alpha = 0.85f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 2. Shapes (بنیادی اشکال)
            if (selectedFilter == null || selectedFilter == "shapes") {
                item {
                    SectionHeaderPill(
                        urduTitle = "بنیادی اشکال",
                        accentColor = Color(0xFF7C3AED).adaptiveAccent(isDark)
                    )
                }

                val shapeCols = if (maxWidth >= 780.dp) 4 else 2
                val shapeRows = QaidaRepository.urduShapes.chunked(shapeCols)
                itemsIndexed(shapeRows) { rowIdx, rowShapes ->
                    RtlGridRow(
                        items = rowShapes,
                        columns = shapeCols,
                        horizontalSpacing = 12.dp
                    ) { shape, colIdx ->
                        val itemIdx = rowIdx * shapeCols + colIdx
                        val rawColor = Color(shape.colorHex)
                        val cardColor = rawColor.adaptiveAccent(isDark)
                        BouncyQaidaCard(
                            onClick = { onSpeakShape(shape, itemIdx) },
                            containerColor = cardColor.copy(alpha = 0.10f),
                            borderColor = cardColor.copy(alpha = 0.45f),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("shape_card_${shape.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = rawColor,
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                UrduCenteredGlyph(
                                                    text = (itemIdx + 1).toUrduDigits(),
                                                    color = Color.White,
                                                    fontSize = 15.sp,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "سنیں",
                                            tint = cardColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                UrduShapeIllustration(
                                    kind = shape.kind,
                                    color = cardColor,
                                    modifier = Modifier.size(64.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    UrduNastaliqText(
                                        text = shape.nameUrdu.withAerab(showAerab),
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = cardColor,
                                        textAlign = TextAlign.Right,
                                        lineHeightMultiplier = 1.42f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    UrduNastaliqText(
                                        text = shape.hintUrdu.toUrduDigits().withAerab(showAerab),
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Right,
                                        lineHeightMultiplier = 1.4f,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = shape.english,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Colors (خوبصورت رنگ)
            if (selectedFilter == null || selectedFilter == "colors") {
                item {
                    SectionHeaderPill(
                        urduTitle = "خوبصورت رنگ",
                        accentColor = Color(0xFFE11D48).adaptiveAccent(isDark)
                    )
                }

                val colorCols = if (maxWidth >= 780.dp) 3 else 2
                val colorRows = QaidaRepository.urduColors.chunked(colorCols)
                itemsIndexed(colorRows) { rowIdx, rowItems ->
                    RtlGridRow(
                        items = rowItems,
                        columns = colorCols,
                        horizontalSpacing = 12.dp
                    ) { item, colIdx ->
                        val itemIdx = rowIdx * colorCols + colIdx
                        val swatchColor = Color(item.colorHex)
                        val borderSwatch = when (item.id) {
                            "white" -> Color(0xFF94A3B8)
                            "black" -> if (isDark) Color(0xFF94A3B8) else swatchColor
                            else -> swatchColor.adaptiveAccent(isDark)
                        }
                        val cardContainer = when (item.id) {
                            "white" -> Color(0xFFF8FAFC)
                            else -> swatchColor.adaptiveAccent(isDark).copy(alpha = 0.12f)
                        }
                        val titleColor = when (item.id) {
                            "white" -> Color(0xFF1E293B)
                            "yellow" -> if (isDark) Color(0xFFFDE047) else Color(0xFFA16207)
                            "black" -> if (isDark) Color(0xFFE2E8F0) else swatchColor
                            "brown" -> if (isDark) Color(0xFFFDBA74) else swatchColor
                            else -> swatchColor.adaptiveAccent(isDark)
                        }
                        val subtitleColor = if (item.id == "white") Color(0xFF334155) else MaterialTheme.colorScheme.onSurface
                        val englishColor = if (item.id == "white") Color(0xFF475569) else MaterialTheme.colorScheme.onSurfaceVariant

                        BouncyQaidaCard(
                            onClick = { onSpeakColor(item, itemIdx) },
                            containerColor = cardContainer,
                            borderColor = borderSwatch.copy(alpha = 0.55f),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("color_card_${item.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = swatchColor,
                                            border = BorderStroke(2.dp, borderSwatch),
                                            modifier = Modifier.size(34.dp)
                                        ) {}
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(text = item.emoji, fontSize = 24.sp)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "سنیں",
                                                tint = if (item.id == "yellow" && !isDark) Color(0xFFA16207) else borderSwatch,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                UrduNastaliqText(
                                    text = item.nameUrdu.withAerab(showAerab),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = titleColor,
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.4f,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        UrduNastaliqText(
                                            text = item.exampleUrdu.withAerab(showAerab),
                                            fontSize = 15.sp,
                                            color = subtitleColor,
                                            lineHeightMultiplier = 1.4f
                                        )
                                        Text(
                                            text = item.english,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = englishColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Days of the Week (ہفتے کے سات دن)
            if (selectedFilter == null || selectedFilter == "days") {
                item {
                    SectionHeaderPill(
                        urduTitle = "ہفتے کے سات دن",
                        accentColor = Color(0xFF1E88E5).adaptiveAccent(isDark)
                    )
                }

                val dayCols = if (maxWidth >= 820.dp) 4 else 2
                val dayRows = QaidaRepository.urduDays.chunked(dayCols)
                itemsIndexed(dayRows) { rowIdx, rowDays ->
                    RtlGridRow(
                        items = rowDays,
                        columns = dayCols,
                        horizontalSpacing = 12.dp
                    ) { day, colIdx ->
                        val itemIdx = rowIdx * dayCols + colIdx
                        val rawColor = Color(day.colorHex)
                        val cardColor = rawColor.adaptiveAccent(isDark)
                        BouncyQaidaCard(
                            onClick = { onSpeakDay(day, itemIdx) },
                            containerColor = cardColor.copy(alpha = 0.10f),
                            borderColor = cardColor.copy(alpha = 0.45f),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("day_card_${day.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = rawColor,
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                UrduCenteredGlyph(
                                                    text = day.orderNumberUrdu,
                                                    color = Color.White,
                                                    fontSize = 15.sp,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                            contentDescription = "سنیں",
                                            tint = cardColor,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                UrduNastaliqText(
                                    text = day.nameUrdu.withAerab(showAerab),
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = cardColor,
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.45f,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = day.english,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // 5. Thematic Vocabulary (ذخیرہ الفاظ)
            if (selectedFilter == null || selectedFilter == "vocab") {
                item {
                    VocabThemeLibrarySection(
                        categories = VocabCategory.entries,
                        columns = if (maxWidth >= 780.dp) 4 else 2,
                        isDark = isDark,
                        showAerab = showAerab,
                        onSpeakVocab = onSpeakVocabItem
                    )
                }
            }

            // 6. Word Pairs & Rhymes (جوڑے اور ہم آواز)
            if (selectedFilter == null || selectedFilter == "pairs") {
                item {
                    WordPairsLibrarySection(
                        items = QaidaSyllabusContent.wordPairs,
                        columns = if (maxWidth >= 780.dp) 3 else 2,
                        isDark = isDark,
                        showAerab = showAerab,
                        onSpeakPair = onSpeakWordPair
                    )
                }
                item {
                    RhymeFamiliesLibrarySection(
                        families = QaidaSyllabusContent.rhymeFamilies,
                        isDark = isDark,
                        showAerab = showAerab,
                        onSpeakFamily = onSpeakRhymeFamily,
                        onSpeakWord = onSpeakRhymeWord
                    )
                }
            }

            // 7. Everyday Urdu Adab & Good Manners (آداب — moved cleanly out of Practice!)
            if (selectedFilter == null || selectedFilter == "adab") {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = qaidaMintContainer(isDark),
                        border = BorderStroke(1.5.dp, qaidaMintTitle(isDark).copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("adab_section_header")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(if (isCompactHeight) 12.dp else 16.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            UrduNastaliqText(
                                text = "اچھے اُردو آداب اور اخلاق",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = qaidaMintTitle(isDark),
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.45f,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            UrduNastaliqText(
                                text = "اچھے اخلاق اور روزمرہ کے پیارے اُردو جملے۔ سننے کے لیے کارڈ دبائیں!",
                                fontSize = 14.sp,
                                color = qaidaMintBody(isDark),
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.5f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                val adabCols = if (isWide) 2 else 1
                val adabChunks = QaidaRepository.adabItems.chunked(adabCols)
                itemsIndexed(adabChunks) { rowIdx, rowItems ->
                    RtlGridRow(
                        items = rowItems,
                        columns = adabCols,
                        horizontalSpacing = 14.dp
                    ) { item, colIdx ->
                        val cardColor = Color(item.colorHex).adaptiveAccent(isDark)
                        val itemIdx = rowIdx * adabCols + colIdx
                        BouncyQaidaCard(
                            onClick = { onSpeakAdab(item, itemIdx) },
                            containerColor = cardColor.copy(alpha = 0.10f),
                            borderColor = cardColor.copy(alpha = 0.45f),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("adab_card_${item.id}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.End,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (item.emoji.isNotEmpty()) {
                                                Text(text = item.emoji, fontSize = 26.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                            }
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                                contentDescription = "سنیں",
                                                tint = cardColor
                                            )
                                        }
                                        Text(
                                            text = item.english,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                UrduNastaliqText(
                                    text = item.urdu.withAerab(showAerab),
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = cardColor,
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.5f,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                UrduNastaliqText(
                                    text = item.lessonNoteUrdu.withAerab(showAerab),
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.5f,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}
