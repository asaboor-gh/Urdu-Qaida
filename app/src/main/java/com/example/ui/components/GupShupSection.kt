package com.example.ui.components

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WavingHand
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.ChatMessage
import com.example.audio.GupShupMode
import com.example.audio.LocalUrduAiEngine
import com.example.audio.SpeechSpeed
import com.example.audio.UrduAiState
import com.example.audio.VoiceNoteRecorder
import com.example.ui.theme.NastaliqFontFamily
import com.example.ui.theme.qaidaSuccessAccent
import androidx.compose.foundation.isSystemInDarkTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Fully RTL hybrid Urdu speaking & writing practice section embedded inside مشق (Practice).
 * When a parent's Gemini API key is active, tapping the mic records a short voice clip directly
 * and sends it to Gemini for transcript + reply in one round-trip. When no key is saved,
 * permission is declined, or offline, it automatically falls back to Google voice input.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GupShupSection(
    aiState: UrduAiState,
    onSendMessage: (String) -> Unit,
    onSpeakMessage: (String) -> Unit,
    onStopSpeech: () -> Unit,
    onSelectMode: (GupShupMode) -> Unit,
    onSelectSpeed: (SpeechSpeed) -> Unit,
    onClearConversation: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenParentSettings: () -> Unit = {},
    showInlineInputBar: Boolean = true,
    onSendAudio: (ByteArray, String) -> Unit = { _, _ -> }
) {
    var selectedPackId by rememberSaveable { mutableStateOf(LocalUrduAiEngine.phrasePacks.first().id) }

    val activePack = remember(selectedPackId) {
        LocalUrduAiEngine.phrasePacks.firstOrNull { it.id == selectedPackId }
            ?: LocalUrduAiEngine.phrasePacks.first()
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .testTag("gup_shup_section"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Hybrid Kid-Safe Header Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(text = "🦜", fontSize = 30.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            UrduNastaliqText(
                                text = if (aiState.hasApiKey) {
                                    "مٹھو AI دوست • محفوظ گپ شپ"
                                } else {
                                    "گپ شپ • بولنے اور لکھنے کی مشق"
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                            UrduNastaliqText(
                                text = if (aiState.hasApiKey) {
                                    "مٹھو سے اُردو میں محفوظ بات چیت کریں — بولیں یا لکھیں!"
                                } else {
                                    "اُردو میں بولنے اور لکھنے کی محفوظ آف لائن مشق!"
                                },
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                textAlign = TextAlign.Right,
                                lineHeightMultiplier = 1.45f,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        IconButton(
                            onClick = onClearConversation,
                            modifier = Modifier.testTag("gup_shup_clear_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteSweep,
                                contentDescription = "بات چیت صاف کریں",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val isDark = isSystemInDarkTheme()
                        Icon(
                            imageVector = if (aiState.hasApiKey) Icons.Filled.Cloud else Icons.Filled.VerifiedUser,
                            contentDescription = null,
                            tint = if (aiState.hasApiKey) MaterialTheme.colorScheme.primary else qaidaSuccessAccent(isDark),
                            modifier = Modifier.size(16.dp)
                        )
                        UrduNastaliqText(
                            text = if (aiState.hasApiKey) {
                                "محفوظ AI گپ شپ فعال"
                            } else {
                                "محفوظ آف لائن مشق"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.weight(1f)
                        )
                        if (aiState.isSpeaking) {
                            Button(
                                onClick = onStopSpeech,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("gup_shup_stop_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Stop,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                UrduNastaliqText(
                                    text = "روکیں",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onError,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        } else {
                            Button(
                                onClick = onOpenParentSettings,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("gup_shup_parent_key_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                UrduNastaliqText(
                                    text = "والدین سیٹنگز",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // Mode Toggle (گپ شپ vs دہرائیں Echo Mode)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                GupShupMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = aiState.mode == mode,
                        onClick = { onSelectMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = GupShupMode.entries.size),
                        icon = {
                            Icon(
                                imageVector = if (mode == GupShupMode.REPLY) {
                                    Icons.AutoMirrored.Filled.Chat
                                } else {
                                    Icons.Filled.RecordVoiceOver
                                },
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("gup_shup_mode_${mode.name.lowercase()}")
                    ) {
                        UrduNastaliqText(
                            text = if (mode == GupShupMode.REPLY) "گپ شپ (جواب)" else "دہرائیں (صرف پڑھیں)",
                            fontSize = 13.sp,
                            color = LocalContentColor.current,
                            maxLines = 1,
                            softWrap = false,
                            lineHeightMultiplier = 1.35f
                        )
                    }
                }
            }

            // Speech Speed Chips
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                UrduNastaliqText(
                    text = "رفتار:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.align(Alignment.CenterVertically)
                )
                SpeechSpeed.entries.forEach { preset ->
                    val selected = aiState.speed == preset
                    val speedIcon = when (preset) {
                        SpeechSpeed.SLOW -> Icons.AutoMirrored.Filled.DirectionsWalk
                        SpeechSpeed.NORMAL -> Icons.Filled.Speed
                        SpeechSpeed.FAST -> Icons.Filled.Bolt
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectSpeed(preset) },
                        leadingIcon = {
                            Icon(
                                imageVector = speedIcon,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            UrduNastaliqText(
                                text = preset.labelUrdu,
                                fontSize = 12.sp,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else LocalContentColor.current,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.3f
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("gup_shup_speed_${preset.name.lowercase()}")
                    )
                }
            }

            // Phrase Pack Category Tabs
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(LocalUrduAiEngine.phrasePacks, key = { it.id }) { pack ->
                    val selected = pack.id == activePack.id
                    val packIcon = when (pack.id) {
                        "greetings" -> Icons.Filled.WavingHand
                        "intro" -> Icons.Filled.Face
                        "fruits_colors" -> Icons.Filled.Palette
                        "numbers_story" -> Icons.Filled.AutoStories
                        "adab" -> Icons.Filled.Favorite
                        else -> Icons.AutoMirrored.Filled.Chat
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { selectedPackId = pack.id },
                        leadingIcon = {
                            Icon(
                                imageVector = packIcon,
                                contentDescription = null,
                                tint = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            UrduNastaliqText(
                                text = pack.titleUrdu,
                                fontSize = 13.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                lineHeightMultiplier = 1.3f
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("gup_shup_pack_${pack.id}")
                    )
                }
            }

            // Built-in Kid-Friendly Phrases for Active Pack
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activePack.phrases.forEachIndexed { idx, phrase ->
                    SuggestionChip(
                        onClick = { onSendMessage(phrase) },
                        label = {
                            UrduNastaliqText(
                                text = phrase,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                lineHeightMultiplier = 1.35f
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("gup_shup_phrase_${activePack.id}_$idx")
                    )
                }
            }

            // Conversation Bubbles
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    aiState.messages.forEach { message ->
                        GupShupBubble(
                            message = message,
                            onSpeak = { onSpeakMessage(message.senderUrdu) }
                        )
                    }
                    if (aiState.isThinking) {
                        val isTranscribingVoice = aiState.messages.lastOrNull()?.let {
                            it.isUser && it.isVoiceTranscript && it.id.startsWith("msg_voice_")
                        } == true
                        GupShupThinkingSkeleton(
                            isTranscribingVoice = isTranscribingVoice,
                            modifier = Modifier.testTag("gup_shup_thinking_row")
                        )
                    }
                }
            }

            if (showInlineInputBar) {
                GupShupInputBar(
                    aiState = aiState,
                    onSendMessage = onSendMessage,
                    onSendAudio = onSendAudio,
                    pinned = false
                )
            }
        }
    }
}

/**
 * Fixed-bottom (or inline) RTL Urdu chat composer with direct Gemini voice chat
 * (when a parent API key is saved and mic permission is granted) and automatic fallback
 * to Google's [RecognizerIntent.ACTION_RECOGNIZE_SPEECH] otherwise.
 */
@Composable
fun GupShupInputBar(
    aiState: UrduAiState,
    onSendMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    pinned: Boolean = true,
    onSendAudio: (ByteArray, String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val recorder = remember(context) { VoiceNoteRecorder(context) }
    var inputText by rememberSaveable { mutableStateOf("") }
    var micNoticeUrdu by rememberSaveable { mutableStateOf<String?>(null) }
    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }

    DisposableEffect(recorder) {
        onDispose {
            recorder.cancel()
        }
    }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spoken.isNullOrBlank()) {
                micNoticeUrdu = null
                onSendMessage(spoken)
            }
        }
    }

    fun launchUrduMic() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ur-PK")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "اُردو میں بولیں...")
        }
        val canHandle = intent.resolveActivity(context.packageManager) != null
        if (!canHandle) {
            micNoticeUrdu = "اس فون پر اُردو مائیک سروس دستیاب نہیں۔ آپ کی بورڈ کے مائیک یا نیچے لکھ کر مشق کر سکتے ہیں۔"
            return
        }
        runCatching {
            speechLauncher.launch(intent)
            micNoticeUrdu = null
        }.onFailure {
            micNoticeUrdu = "مائیک شروع نہیں ہو سکا۔ انٹرنیٹ چیک کریں یا نیچے لکھ کر مشق کریں۔"
        }
    }

    fun stopAndSendRecording() {
        if (!isRecording) return
        isRecording = false
        recordingSeconds = 0
        scope.launch {
            val bytes = withContext(Dispatchers.IO) { recorder.stopAndReadBytes() }
            if (bytes != null) {
                micNoticeUrdu = null
                onSendAudio(bytes, VoiceNoteRecorder.MIME_TYPE)
            } else {
                micNoticeUrdu = "آواز بہت مختصر تھی۔ مائیک دبا کر ایک چھوٹا جملہ بولیں اور پھر رکنے کا بٹن دبائیں۔"
            }
        }
    }

    fun cancelRecording() {
        isRecording = false
        recordingSeconds = 0
        recorder.cancel()
        micNoticeUrdu = null
    }

    fun startDirectRecording() {
        micNoticeUrdu = null
        if (recorder.start()) {
            recordingSeconds = 0
            isRecording = true
        } else {
            // Device recorder unavailable; fall back smoothly to Google speech popup.
            launchUrduMic()
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startDirectRecording()
        } else {
            // Gracefully fall back to Google's zero-permission speech popup.
            launchUrduMic()
        }
    }

    val maxSeconds = VoiceNoteRecorder.MAX_DURATION_MS / 1000
    LaunchedEffect(isRecording) {
        if (!isRecording) return@LaunchedEffect
        while (isRecording && recordingSeconds < maxSeconds) {
            delay(1_000L)
            if (isRecording) {
                recordingSeconds += 1
            }
        }
        if (isRecording) {
            stopAndSendRecording()
        }
    }

    fun handleMicTap() {
        if (isRecording) {
            stopAndSendRecording()
        } else if (aiState.hasApiKey) {
            val hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (hasPermission) {
                startDirectRecording()
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        } else {
            launchUrduMic()
        }
    }

    val barContent: @Composable () -> Unit = {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (pinned) {
                            Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        } else {
                            Modifier
                        }
                    ),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                (aiState.lastNoticeUrdu ?: micNoticeUrdu)?.let { notice ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        UrduNastaliqText(
                            text = notice,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            textAlign = TextAlign.Right,
                            lineHeightMultiplier = 1.4f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isRecording) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("gup_shup_recording_bar")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.error)
                                )
                                val secs = recordingSeconds.toString().padStart(2, '0')
                                UrduNastaliqText(
                                    text = "سن رہا ہوں… 0:$secs • رکیں",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    textAlign = TextAlign.Right,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        FilledIconButton(
                            onClick = { cancelRecording() },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("gup_shup_cancel_recording_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "ریکارڈنگ منسوخ کریں",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        FilledIconButton(
                            onClick = { stopAndSendRecording() },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("gup_shup_mic_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = "ریکارڈنگ روکیں اور بھیجیں",
                                tint = MaterialTheme.colorScheme.onError
                            )
                        }
                    } else {
                        val mixedScriptTransformation = remember {
                            VisualTransformation { text ->
                                TransformedText(
                                    buildMixedUrduAnnotatedText(text.text),
                                    OffsetMapping.Identity
                                )
                            }
                        }
                        OutlinedTextField(
                            value = inputText,
                            onValueChange = {
                                inputText = it
                                if (micNoticeUrdu != null) micNoticeUrdu = null
                            },
                            placeholder = {
                                UrduNastaliqText(
                                    text = if (aiState.mode == GupShupMode.ECHO) {
                                        "کوئی لفظ یا جملہ لکھیں تاکہ میں پڑھوں..."
                                    } else {
                                        "یہاں اُردو میں لکھیں..."
                                    },
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            },
                            visualTransformation = mixedScriptTransformation,
                            textStyle = TextStyle(
                                fontFamily = NastaliqFontFamily,
                                fontSize = 16.sp,
                                lineHeight = 28.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Right,
                                textDirection = TextDirection.Rtl
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_input"),
                            shape = RoundedCornerShape(24.dp),
                            maxLines = 3
                        )

                        FilledIconButton(
                            onClick = { handleMicTap() },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("gup_shup_mic_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Mic,
                                contentDescription = if (aiState.hasApiKey) {
                                    "براہِ راست اُردو میں بولیں"
                                } else {
                                    "اُردو میں بولیں"
                                },
                                tint = MaterialTheme.colorScheme.onSecondary
                            )
                        }

                        FilledIconButton(
                            onClick = {
                                val text = inputText.trim()
                                if (text.isNotBlank()) {
                                    micNoticeUrdu = null
                                    onSendMessage(text)
                                    inputText = ""
                                }
                            },
                            colors = IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("send_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "بھیجیں اور سنیں",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    if (pinned) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = modifier
                .fillMaxWidth()
                .testTag("gup_shup_input_bar")
        ) {
            barContent()
        }
    } else {
        Box(modifier = modifier.fillMaxWidth()) {
            barContent()
        }
    }
}

@Composable
private fun GupShupBubble(
    message: ChatMessage,
    onSpeak: () -> Unit
) {
    val bubbleColor = if (message.isUser) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (message.isUser) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    // Inside RTL parent, Arrangement.Start puts bot (مٹھو) on the RIGHT and user on the LEFT
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!message.isUser) {
            Box(
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(34.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🦜",
                    fontSize = 24.sp,
                    maxLines = 1
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = if (message.isUser) 4.dp else 18.dp,
                        bottomEnd = if (message.isUser) 18.dp else 4.dp
                    )
                )
                .background(bubbleColor)
                .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 4.dp)
        ) {
            Column(horizontalAlignment = Alignment.Start) {
                val isPendingVoice = message.isUser &&
                    message.isVoiceTranscript &&
                    message.senderUrdu.startsWith("🎤 آپ کا پیغام سنا جا رہا ہے")
                UrduNastaliqText(
                    text = message.senderUrdu,
                    fontSize = 15.sp,
                    color = textColor,
                    textAlign = TextAlign.Right,
                    lineHeightMultiplier = 1.5f
                )
                if (isPendingVoice) {
                    val shimmer = rememberShimmerBrush(
                        baseColor = textColor.copy(alpha = 0.14f),
                        highlightColor = textColor.copy(alpha = 0.30f)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(170.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(shimmer)
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(110.dp)
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(shimmer)
                    )
                }
                Row(
                    modifier = Modifier.align(Alignment.End),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val label = when {
                        message.isSafetyNotice -> "🛡️ محفوظ یاد دہانی"
                        message.isUser && message.isVoiceTranscript -> "🎤 آواز"
                        !message.isUser && message.isOfflineFallback -> "آف لائن جواب"
                        else -> ""
                    }
                    if (label.isNotEmpty()) {
                        UrduNastaliqText(
                            text = label,
                            fontSize = 11.sp,
                            color = textColor.copy(alpha = 0.72f),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    val bubbleSpeechStatus = LocalSpeechStatus.current
                    IconButton(
                        onClick = onSpeak,
                        modifier = Modifier.testTag("speak_bubble_${message.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(textColor.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            QaidaAnimatedSpeakerIcon(
                                isLoading = bubbleSpeechStatus.isLoadingText(message.senderUrdu),
                                isSpeaking = bubbleSpeechStatus.isSpeakingText(message.senderUrdu),
                                tint = textColor,
                                ringColor = textColor,
                                iconSize = 18.dp,
                                ringSize = 34.dp,
                                contentDescription = "دوبارہ سنیں"
                            )
                        }
                    }
                }
            }
        }

        if (message.isUser) {
            Surface(
                modifier = Modifier
                    .padding(start = 6.dp)
                    .size(34.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberShimmerBrush(
    baseColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.13f),
    highlightColor: Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
): Brush {
    val transition = rememberInfiniteTransition(label = "gup_shup_shimmer")
    val translate by transition.animateFloat(
        initialValue = 900f,
        targetValue = -300f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1250, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_offset"
    )
    return Brush.linearGradient(
        colors = listOf(baseColor, highlightColor, baseColor),
        start = Offset(x = translate - 220f, y = 0f),
        end = Offset(x = translate + 220f, y = 120f)
    )
}

/**
 * Facebook-style shimmer skeleton loading card for Mithu's reply so kids stay engaged
 * while Gemini listens to voice input or prepares a friendly Urdu answer.
 */
@Composable
private fun GupShupThinkingSkeleton(
    isTranscribingVoice: Boolean,
    modifier: Modifier = Modifier
) {
    val statusMessages = remember(isTranscribingVoice) {
        if (isTranscribingVoice) {
            listOf(
                "مٹھو آپ کی آواز سن رہا ہے…",
                "الفاظ لکھے جا رہے ہیں…",
                "پیارا جواب تیار ہو رہا ہے…",
                "بس ایک لمحہ…"
            )
        } else {
            listOf(
                "مٹھو سوچ رہا ہے…",
                "پیارا جواب تیار ہو رہا ہے…",
                "تھوڑا سا انتظار کریں…",
                "بس ایک لمحہ…"
            )
        }
    }
    var statusIndex by remember(isTranscribingVoice) { mutableIntStateOf(0) }
    LaunchedEffect(statusMessages) {
        while (true) {
            delay(2_200L)
            statusIndex = (statusIndex + 1) % statusMessages.size
        }
    }

    val transition = rememberInfiniteTransition(label = "mithu_loading")
    val bobOffsetY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "mithu_bob"
    )
    val dotPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dot_phase"
    )
    val shimmer = rememberShimmerBrush()

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        Box(
            modifier = Modifier
                .padding(end = 6.dp)
                .size(34.dp)
                .graphicsLayer { translationY = bobOffsetY },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🦜",
                fontSize = 24.sp,
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(max = 300.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 18.dp,
                        topEnd = 18.dp,
                        bottomStart = 18.dp,
                        bottomEnd = 4.dp
                    )
                )
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    UrduNastaliqText(
                        text = statusMessages[statusIndex],
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Right,
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(3) { i ->
                            val active = ((dotPhase.toInt()) % 3) == i
                            Box(
                                modifier = Modifier
                                    .size(if (active) 7.dp else 5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        MaterialTheme.colorScheme.primary.copy(
                                            alpha = if (active) 0.95f else 0.3f
                                        )
                                    )
                            )
                        }
                    }
                }

                // Facebook-style shimmering skeleton text lines (aligned right in RTL)
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmer)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmer)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.46f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(shimmer)
                    )
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(shimmer)
                    )
                }
            }
        }
    }
}
