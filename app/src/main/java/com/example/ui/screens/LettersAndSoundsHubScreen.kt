package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BhaariLetter
import com.example.data.HarkatBaseLetter
import com.example.data.HarkatType
import com.example.data.LetterFamily
import com.example.data.LongVowelBaseLetter
import com.example.data.LongVowelType
import com.example.data.QaidaProgress
import com.example.data.QaidaWord
import com.example.data.UrduLetter
import com.example.ui.TracingShapeMode
import com.example.ui.components.UrduNastaliqText

/**
 * Tab 2 (حروف) — cohesive foundation hub uniting the alphabet board (حروفِ تہجی)
 * with sounds, aspirated letters, harkaat, and long vowels (بھاری، حرکات و عِلّت).
 */
@Composable
fun LettersAndSoundsHubScreen(
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { onSelectTab(0) },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("letters_hub_tab_alphabet")
                ) {
                    UrduNastaliqText(
                        text = "حروفِ تہجی",
                        fontSize = 14.sp,
                        color = LocalContentColor.current,
                        maxLines = 1,
                        softWrap = false,
                        lineHeightMultiplier = 1.35f
                    )
                }
                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { onSelectTab(1) },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    icon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("letters_hub_tab_sounds")
                ) {
                    UrduNastaliqText(
                        text = "آوازیں اور حرکات",
                        fontSize = 14.sp,
                        color = LocalContentColor.current,
                        maxLines = 1,
                        softWrap = false,
                        lineHeightMultiplier = 1.35f
                    )
                }
            }
        }

        if (selectedTab == 0) {
            HuroofScreen(
                selectedLetterIndex = selectedLetterIndex,
                selectedFamily = selectedFamily,
                progress = progress,
                showAerab = showAerab,
                onSelectFamily = onSelectFamily,
                onSelectLetter = onSelectLetter,
                onSelectNextLetter = onSelectNextLetter,
                onSelectPreviousLetter = onSelectPreviousLetter,
                onSpeakLetter = onSpeakLetter,
                onSpeakPhonic = onSpeakPhonic,
                onSpeakWord = onSpeakWord,
                onSpeakSentence = onSpeakSentence,
                onSpeakJoiningExample = onSpeakJoiningExample,
                onOpenTracing = onOpenTracing,
                modifier = Modifier.weight(1f)
            )
        } else {
            SoundsScreen(
                selectedHarkatBaseIndex = selectedHarkatBaseIndex,
                selectedHarkat = selectedHarkat,
                selectedLongVowelBaseIndex = selectedLongVowelBaseIndex,
                selectedLongVowelType = selectedLongVowelType,
                showAerab = showAerab,
                onSelectHarkatBase = onSelectHarkatBase,
                onSelectHarkatType = onSelectHarkatType,
                onSelectLongVowelBase = onSelectLongVowelBase,
                onSelectLongVowelType = onSelectLongVowelType,
                onSpeakBhaari = onSpeakBhaari,
                onSpeakHarkatCombo = onSpeakHarkatCombo,
                onSpeakLongVowelCombo = onSpeakLongVowelCombo,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
