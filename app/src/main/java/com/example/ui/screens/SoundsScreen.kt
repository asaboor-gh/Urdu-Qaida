package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BhaariLetter
import com.example.data.HarkatBaseLetter
import com.example.data.HarkatType
import com.example.data.LongVowelBaseLetter
import com.example.data.LongVowelType
import com.example.data.QaidaRepository
import com.example.ui.components.BouncyQaidaCard
import com.example.ui.components.RtlGridRow
import com.example.ui.components.UrduCenteredGlyph
import com.example.ui.components.UrduNastaliqText
import com.example.ui.components.withAerab
import com.example.ui.theme.adaptiveAccent
import com.example.ui.theme.qaidaAmberBody
import com.example.ui.theme.qaidaAmberBorder
import com.example.ui.theme.qaidaAmberContainer
import com.example.ui.theme.qaidaAmberTitle
import com.example.ui.theme.qaidaSkyBody
import com.example.ui.theme.qaidaSkyContainer
import com.example.ui.theme.qaidaSkyTitle

@Composable
fun SoundsScreen(
    selectedHarkatBaseIndex: Int,
    selectedHarkat: HarkatType,
    selectedLongVowelBaseIndex: Int,
    selectedLongVowelType: LongVowelType,
    onSelectHarkatBase: (Int) -> Unit,
    onSelectHarkatType: (HarkatType) -> Unit,
    onSelectLongVowelBase: (Int) -> Unit,
    onSelectLongVowelType: (LongVowelType) -> Unit,
    onSpeakBhaari: (BhaariLetter, Int) -> Unit,
    onSpeakHarkatCombo: (HarkatBaseLetter, HarkatType, Int) -> Unit,
    onSpeakLongVowelCombo: (LongVowelBaseLetter, LongVowelType, Int) -> Unit,
    modifier: Modifier = Modifier,
    showAerab: Boolean = true
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val isDark = isSystemInDarkTheme()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 700.dp
        val isCompactHeight = maxHeight < 500.dp
        val maxContentWidth = if (isWide) 980.dp else 680.dp

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = maxContentWidth),
            contentPadding = PaddingValues(if (isCompactHeight) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 14.dp)
        ) {
            item {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Air,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tab_bhaari_huroof")
                        ) {
                            UrduNastaliqText(
                                text = "بھاری (بھ)",
                                fontSize = 12.sp,
                                color = LocalContentColor.current,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }
                        SegmentedButton(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tab_harkaat")
                        ) {
                            UrduNastaliqText(
                                text = "حرکات",
                                fontSize = 12.sp,
                                color = LocalContentColor.current,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }
                        SegmentedButton(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                            icon = {
                                Icon(
                                    imageVector = Icons.Filled.GraphicEq,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("tab_long_vowels")
                        ) {
                            UrduNastaliqText(
                                text = "حروفِ عِلّت",
                                fontSize = 12.sp,
                                color = LocalContentColor.current,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.35f
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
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
                                text = "بھاری حروف کیا ہوتے ہیں؟",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = qaidaAmberTitle(isDark),
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.45f,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            UrduNastaliqText(
                                text = "جب کسی حرف کے ساتھ دو چشمی «ھ» جڑتی ہے تو بھاری آواز بنتی ہے۔ سننے کے لیے کوئی بھی کارڈ دبائیں!",
                                fontSize = 15.sp,
                                color = qaidaAmberBody(isDark),
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.5f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                val bhaariCols = if (maxWidth >= 820.dp) 3 else 2
                val bhaariRows = QaidaRepository.bhaariLetters.chunked(bhaariCols)
                items(bhaariRows) { rowItems ->
                    RtlGridRow(
                        items = rowItems,
                        columns = bhaariCols,
                        horizontalSpacing = 12.dp
                    ) { item, _ ->
                        val idx = QaidaRepository.bhaariLetters.indexOf(item)
                        val rawColor = Color(item.colorHex)
                        val cardColor = rawColor.adaptiveAccent(isDark)
                        BouncyQaidaCard(
                            onClick = { onSpeakBhaari(item, idx) },
                            containerColor = cardColor.copy(alpha = 0.10f),
                            borderColor = cardColor.copy(alpha = 0.45f),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("bhaari_card_${item.id}")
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
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                                        ) {
                                            UrduNastaliqText(
                                                text = "${item.baseChar} + ھ",
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                softWrap = false,
                                                lineHeightMultiplier = 1.35f,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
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
                                UrduCenteredGlyph(
                                    text = item.combinedChar,
                                    color = cardColor,
                                    fontSize = 48.sp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(70.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            UrduNastaliqText(
                                                text = item.exampleUrdu.withAerab(showAerab),
                                                fontSize = 21.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                textAlign = TextAlign.Right,
                                                lineHeightMultiplier = 1.45f
                                            )
                                            Column(horizontalAlignment = Alignment.End) {
                                                if (item.emoji.isNotEmpty()) {
                                                    Text(text = item.emoji, fontSize = 22.sp)
                                                }
                                                Text(
                                                    text = item.exampleEnglish,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                // Harkaat Tab
                val baseLetter = QaidaRepository.harkatBaseLetters[
                    selectedHarkatBaseIndex.coerceIn(0, QaidaRepository.harkatBaseLetters.lastIndex)
                ]
                val rawHarkatColor = Color(selectedHarkat.colorHex)
                val harkatColor = rawHarkatColor.adaptiveAccent(isDark)
                val combinedSyllable = "${baseLetter.char}${selectedHarkat.diacritic}"
                val exampleUrdu = when (selectedHarkat) {
                    HarkatType.ZABAR -> baseLetter.zabarWordUrdu
                    HarkatType.ZER -> baseLetter.zerWordUrdu
                    HarkatType.PESH -> baseLetter.peshWordUrdu
                }.withAerab(showAerab)
                val exampleEnglish = when (selectedHarkat) {
                    HarkatType.ZABAR -> baseLetter.zabarMeaning
                    HarkatType.ZER -> baseLetter.zerMeaning
                    HarkatType.PESH -> baseLetter.peshMeaning
                }

                if (isWide) {
                    item {
                        val parentDir = LocalLayoutDirection.current
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                    HarkatControlsPane(
                                        selectedHarkatBaseIndex = selectedHarkatBaseIndex,
                                        selectedHarkat = selectedHarkat,
                                        isDark = isDark,
                                        onSelectHarkatBase = onSelectHarkatBase,
                                        onSelectHarkatType = onSelectHarkatType,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                    HarkatShowcaseCard(
                                        baseLetter = baseLetter,
                                        selectedHarkat = selectedHarkat,
                                        selectedHarkatBaseIndex = selectedHarkatBaseIndex,
                                        rawHarkatColor = rawHarkatColor,
                                        harkatColor = harkatColor,
                                        combinedSyllable = combinedSyllable,
                                        exampleUrdu = exampleUrdu,
                                        exampleEnglish = exampleEnglish,
                                        onSpeakHarkatCombo = onSpeakHarkatCombo,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item {
                        HarkatControlsPane(
                            selectedHarkatBaseIndex = selectedHarkatBaseIndex,
                            selectedHarkat = selectedHarkat,
                            isDark = isDark,
                            onSelectHarkatBase = onSelectHarkatBase,
                            onSelectHarkatType = onSelectHarkatType,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        HarkatShowcaseCard(
                            baseLetter = baseLetter,
                            selectedHarkat = selectedHarkat,
                            selectedHarkatBaseIndex = selectedHarkatBaseIndex,
                            rawHarkatColor = rawHarkatColor,
                            harkatColor = harkatColor,
                            combinedSyllable = combinedSyllable,
                            exampleUrdu = exampleUrdu,
                            exampleEnglish = exampleEnglish,
                            onSpeakHarkatCombo = onSpeakHarkatCombo,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                // Long Vowels (حروفِ عِلّت: ا و ی ے) Tab
                val baseLetter = QaidaRepository.longVowelBaseLetters[
                    selectedLongVowelBaseIndex.coerceIn(0, QaidaRepository.longVowelBaseLetters.lastIndex)
                ]
                val rawVowelColor = Color(selectedLongVowelType.colorHex)
                val vowelColor = rawVowelColor.adaptiveAccent(isDark)
                val combinedSyllable = "${baseLetter.char}${selectedLongVowelType.vowelChar}"
                val (rawExampleUrdu, exampleMeaning) = when (selectedLongVowelType) {
                    LongVowelType.ALIF -> baseLetter.alifWordUrdu to baseLetter.alifMeaning
                    LongVowelType.WAW -> baseLetter.wawWordUrdu to baseLetter.wawMeaning
                    LongVowelType.CHOTI_YAY -> baseLetter.chotiYayWordUrdu to baseLetter.chotiYayMeaning
                    LongVowelType.BARI_YAY -> baseLetter.bariYayWordUrdu to baseLetter.bariYayMeaning
                }
                val exampleUrdu = rawExampleUrdu.withAerab(showAerab)

                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = qaidaSkyContainer(isDark),
                        border = BorderStroke(1.5.dp, qaidaSkyTitle(isDark).copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(if (isCompactHeight) 12.dp else 16.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            UrduNastaliqText(
                                text = "حروفِ عِلّت کیا ہوتے ہیں؟ (ا، و، ی، ے)",
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = qaidaSkyTitle(isDark),
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.45f,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            UrduNastaliqText(
                                text = "جب کوئی حرف الف، واؤ، چھوٹی ی یا بڑی ے سے جڑتا ہے تو لمبی آواز بنتی ہے! حرف اور حرفِ عِلّت چن کر آواز سنیں۔",
                                fontSize = 14.sp,
                                color = qaidaSkyBody(isDark),
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.5f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                if (isWide) {
                    item {
                        val parentDir = LocalLayoutDirection.current
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                    LongVowelControlsPane(
                                        baseLetter = baseLetter,
                                        selectedLongVowelBaseIndex = selectedLongVowelBaseIndex,
                                        selectedLongVowelType = selectedLongVowelType,
                                        isDark = isDark,
                                        onSelectLongVowelBase = onSelectLongVowelBase,
                                        onSelectLongVowelType = onSelectLongVowelType,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                CompositionLocalProvider(LocalLayoutDirection provides parentDir) {
                                    LongVowelShowcaseCard(
                                        baseLetter = baseLetter,
                                        selectedLongVowelType = selectedLongVowelType,
                                        selectedLongVowelBaseIndex = selectedLongVowelBaseIndex,
                                        rawVowelColor = rawVowelColor,
                                        vowelColor = vowelColor,
                                        combinedSyllable = combinedSyllable,
                                        exampleUrdu = exampleUrdu,
                                        exampleMeaning = exampleMeaning,
                                        onSpeakLongVowelCombo = onSpeakLongVowelCombo,
                                        modifier = Modifier.weight(1.1f)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    item {
                        LongVowelControlsPane(
                            baseLetter = baseLetter,
                            selectedLongVowelBaseIndex = selectedLongVowelBaseIndex,
                            selectedLongVowelType = selectedLongVowelType,
                            isDark = isDark,
                            onSelectLongVowelBase = onSelectLongVowelBase,
                            onSelectLongVowelType = onSelectLongVowelType,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        LongVowelShowcaseCard(
                            baseLetter = baseLetter,
                            selectedLongVowelType = selectedLongVowelType,
                            selectedLongVowelBaseIndex = selectedLongVowelBaseIndex,
                            rawVowelColor = rawVowelColor,
                            vowelColor = vowelColor,
                            combinedSyllable = combinedSyllable,
                            exampleUrdu = exampleUrdu,
                            exampleMeaning = exampleMeaning,
                            onSpeakLongVowelCombo = onSpeakLongVowelCombo,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(14.dp)) }
        }
    }
}

@Composable
private fun HarkatControlsPane(
    selectedHarkatBaseIndex: Int,
    selectedHarkat: HarkatType,
    isDark: Boolean,
    onSelectHarkatBase: (Int) -> Unit,
    onSelectHarkatType: (HarkatType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.End
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            UrduNastaliqText(
                text = stringResource(R.string.harkaat_pick_letter),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Right,
                lineHeightMultiplier = 1.45f,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(QaidaRepository.harkatBaseLetters) { idx, item ->
                        val isSelected = idx == selectedHarkatBaseIndex
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectHarkatBase(idx) },
                            label = {
                                UrduCenteredGlyph(
                                    text = item.char,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 22.sp,
                                    modifier = Modifier.size(30.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("harkat_base_$idx")
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            UrduNastaliqText(
                text = stringResource(R.string.harkaat_pick_vowel),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HarkatType.entries.forEach { harkat ->
                        val rawColor = Color(harkat.colorHex)
                        val hColor = rawColor.adaptiveAccent(isDark)
                        val isSelected = harkat == selectedHarkat
                        BouncyQaidaCard(
                            onClick = { onSelectHarkatType(harkat) },
                            containerColor = if (isSelected) rawColor else hColor.copy(alpha = 0.12f),
                            borderColor = hColor,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("harkat_type_${harkat.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                UrduNastaliqText(
                                    text = harkat.titleUrdu,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else hColor,
                                    maxLines = 1,
                                    softWrap = false,
                                    lineHeightMultiplier = 1.4f
                                )
                                UrduNastaliqText(
                                    text = harkat.positionNoteUrdu,
                                    fontSize = 12.sp,
                                    color = if (isSelected) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurfaceVariant,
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
    }
}

@Composable
private fun HarkatShowcaseCard(
    baseLetter: HarkatBaseLetter,
    selectedHarkat: HarkatType,
    selectedHarkatBaseIndex: Int,
    rawHarkatColor: Color,
    harkatColor: Color,
    combinedSyllable: String,
    exampleUrdu: String,
    exampleEnglish: String,
    onSpeakHarkatCombo: (HarkatBaseLetter, HarkatType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = harkatColor.copy(alpha = 0.10f).compositeOver(MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, harkatColor.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = harkatColor.copy(alpha = 0.18f).compositeOver(MaterialTheme.colorScheme.surface)
                ) {
                    UrduNastaliqText(
                        text = "${selectedHarkat.titleUrdu} • ${selectedHarkat.positionNoteUrdu}",
                        fontSize = 14.sp,
                        color = harkatColor,
                        lineHeightMultiplier = 1.4f,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                BouncyQaidaCard(
                    onClick = {
                        onSpeakHarkatCombo(baseLetter, selectedHarkat, selectedHarkatBaseIndex)
                    },
                    containerColor = rawHarkatColor,
                    borderColor = harkatColor,
                    modifier = Modifier.size(134.dp)
                ) {
                    UrduCenteredGlyph(
                        text = combinedSyllable,
                        color = Color.White,
                        fontSize = 70.sp,
                        maxWidthFraction = 0.78f,
                        maxHeightFraction = 0.78f,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                UrduNastaliqText(
                    text = selectedHarkat.ruleUrdu,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeightMultiplier = 1.48f
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, harkatColor.copy(alpha = 0.3f)),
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
                            Column(horizontalAlignment = Alignment.Start) {
                                UrduNastaliqText(
                                    text = "قاعدے کا لفظ:",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.38f
                                )
                                UrduNastaliqText(
                                    text = exampleUrdu,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = harkatColor,
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.48f
                                )
                            }
                            Text(
                                text = exampleEnglish,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        onSpeakHarkatCombo(baseLetter, selectedHarkat, selectedHarkatBaseIndex)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = rawHarkatColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("harkat_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "آواز سنیں",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    UrduNastaliqText(
                        text = "آواز اور لفظ سنیں",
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
private fun LongVowelControlsPane(
    baseLetter: LongVowelBaseLetter,
    selectedLongVowelBaseIndex: Int,
    selectedLongVowelType: LongVowelType,
    isDark: Boolean,
    onSelectLongVowelBase: (Int) -> Unit,
    onSelectLongVowelType: (LongVowelType) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.End
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            UrduNastaliqText(
                text = stringResource(R.string.harkaat_pick_letter),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Right,
                lineHeightMultiplier = 1.45f,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(QaidaRepository.longVowelBaseLetters) { idx, item ->
                        val isSelected = idx == selectedLongVowelBaseIndex
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectLongVowelBase(idx) },
                            label = {
                                UrduCenteredGlyph(
                                    text = item.char,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 22.sp,
                                    modifier = Modifier.size(30.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.testTag("long_vowel_base_$idx")
                        )
                    }
                }
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LongVowelType.entries.forEach { vType ->
                    val rawColor = Color(vType.colorHex)
                    val vColor = rawColor.adaptiveAccent(isDark)
                    val isSelected = vType == selectedLongVowelType
                    val preview = "${baseLetter.char}${vType.vowelChar}"
                    BouncyQaidaCard(
                        onClick = { onSelectLongVowelType(vType) },
                        containerColor = if (isSelected) rawColor else vColor.copy(alpha = 0.10f),
                        borderColor = vColor,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("long_vowel_type_${vType.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 4.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            UrduCenteredGlyph(
                                text = preview,
                                color = if (isSelected) Color.White else vColor,
                                fontSize = 28.sp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                            )
                            UrduNastaliqText(
                                text = vType.titleUrdu,
                                fontSize = 12.sp,
                                color = if (isSelected) Color.White.copy(alpha = 0.92f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.3f
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LongVowelShowcaseCard(
    baseLetter: LongVowelBaseLetter,
    selectedLongVowelType: LongVowelType,
    selectedLongVowelBaseIndex: Int,
    rawVowelColor: Color,
    vowelColor: Color,
    combinedSyllable: String,
    exampleUrdu: String,
    exampleMeaning: String,
    onSpeakLongVowelCombo: (LongVowelBaseLetter, LongVowelType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = vowelColor.copy(alpha = 0.10f).compositeOver(MaterialTheme.colorScheme.surface),
        border = BorderStroke(2.dp, vowelColor.copy(alpha = 0.45f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = vowelColor.copy(alpha = 0.18f).compositeOver(MaterialTheme.colorScheme.surface)
                ) {
                    UrduNastaliqText(
                        text = "${baseLetter.char} + ${selectedLongVowelType.vowelChar} = $combinedSyllable",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = vowelColor,
                        lineHeightMultiplier = 1.4f,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                BouncyQaidaCard(
                    onClick = {
                        onSpeakLongVowelCombo(
                            baseLetter,
                            selectedLongVowelType,
                            selectedLongVowelBaseIndex
                        )
                    },
                    containerColor = rawVowelColor,
                    borderColor = vowelColor,
                    modifier = Modifier.size(134.dp)
                ) {
                    UrduCenteredGlyph(
                        text = combinedSyllable,
                        color = Color.White,
                        fontSize = 62.sp,
                        maxWidthFraction = 0.80f,
                        maxHeightFraction = 0.78f,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                UrduNastaliqText(
                    text = selectedLongVowelType.soundHintUrdu,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    lineHeightMultiplier = 1.48f
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, vowelColor.copy(alpha = 0.3f)),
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
                            Column(horizontalAlignment = Alignment.Start) {
                                UrduNastaliqText(
                                    text = "قاعدے کا لفظ:",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.38f
                                )
                                UrduNastaliqText(
                                    text = exampleUrdu,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = vowelColor,
                                    textAlign = TextAlign.Right,
                                    lineHeightMultiplier = 1.48f
                                )
                            }
                            Text(
                                text = exampleMeaning,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = {
                        onSpeakLongVowelCombo(
                            baseLetter,
                            selectedLongVowelType,
                            selectedLongVowelBaseIndex
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = rawVowelColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("long_vowel_speak_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = "آواز سنیں",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    UrduNastaliqText(
                        text = "آواز اور لفظ سنیں",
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
