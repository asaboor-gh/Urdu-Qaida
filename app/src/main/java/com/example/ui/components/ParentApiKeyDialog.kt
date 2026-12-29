package com.example.ui.components

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.audio.SpeechSpeed
import com.example.audio.SpeechStatusInfo
import com.example.data.ApiKeyConfig
import com.example.data.AppTimerState
import com.example.data.AppTimerStore
import com.example.data.AppUpdateCheckResult
import com.example.data.GitHubUpdateChecker
import com.example.data.PinChangeResult
import com.example.data.PinVerifyResult
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.data.SecureApiKeyStore
import com.example.ui.theme.qaidaSuccessAccent
import kotlinx.coroutines.launch

private fun SpeechSpeed.englishLabel(): String = when (this) {
    SpeechSpeed.SLOW -> "Slow"
    SpeechSpeed.NORMAL -> "Normal"
    SpeechSpeed.FAST -> "Fast"
}

/**
 * Voice & Parent Settings dialog rendered strictly in LTR English to avoid RTL cursor/paste
 * glitches with API keys, URLs, and masked characters.
 * - Kids can adjust reading speed freely.
 * - Gemini API key entry, removal, TTS toggle, and PIN changes require a parent-chosen 4–8 digit PIN
 *   (stored as a salted PBKDF2-HMAC-SHA256 hash on-device).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentApiKeyDialog(
    speechStatus: SpeechStatusInfo,
    apiKeyConfig: ApiKeyConfig,
    onSelectSpeechSpeed: (SpeechSpeed) -> Unit,
    onSaveAndVerifyKey: (String, (Boolean, String) -> Unit) -> Unit,
    onRemoveKey: () -> Unit,
    onToggleGeminiTts: (Boolean) -> Unit,
    onSetParentPin: (String) -> Boolean = { false },
    onVerifyParentPin: (String) -> PinVerifyResult = { PinVerifyResult.Invalid(0) },
    onChangeParentPin: (String, String) -> PinChangeResult = { _, _ -> PinChangeResult.Error("Unavailable") },
    appTimerState: AppTimerState = AppTimerState(),
    onSetAppTimerLimit: (Int) -> Unit = {},
    onResetAppTimer: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val deviceLockAvailable = remember(context) { isDeviceLockAvailable(context) }

    var parentUnlocked by rememberSaveable { mutableStateOf(false) }
    var showPinPrompt by rememberSaveable { mutableStateOf(false) }
    var authError by rememberSaveable { mutableStateOf<String?>(null) }

    val deviceCredentialLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            authError = null
            parentUnlocked = true
        }
    }

    // PIN entry / first-time setup state (automatic fallback if device has no screen lock)
    var pinInput by rememberSaveable { mutableStateOf("") }
    var pinConfirmInput by rememberSaveable { mutableStateOf("") }
    var revealPin by rememberSaveable { mutableStateOf(false) }
    var pinError by rememberSaveable { mutableStateOf<String?>(null) }

    // API key input state
    var apiKeyInput by rememberSaveable { mutableStateOf("") }
    var revealKey by rememberSaveable { mutableStateOf(false) }
    var isVerifying by remember { mutableStateOf(false) }
    var verifyMessage by remember { mutableStateOf<String?>(null) }
    var verifySuccess by remember { mutableStateOf(false) }

    // Change PIN inline state
    var showChangePin by rememberSaveable { mutableStateOf(false) }
    var currentPinInput by rememberSaveable { mutableStateOf("") }
    var newPinInput by rememberSaveable { mutableStateOf("") }
    var confirmNewPinInput by rememberSaveable { mutableStateOf("") }
    var changePinMessage by remember { mutableStateOf<String?>(null) }
    var changePinSuccess by remember { mutableStateOf(false) }

    // In-app GitHub APK update check state (zero extra permissions; opens allowlisted GitHub URL)
    val updateScope = rememberCoroutineScope()
    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateCheckResult by remember { mutableStateOf<AppUpdateCheckResult?>(null) }
    var updateLinkError by remember { mutableStateOf<String?>(null) }

    val isDark = isSystemInDarkTheme()
    val successColor = qaidaSuccessAccent(isDark)
    val activeColor = if (apiKeyConfig.hasKey) MaterialTheme.colorScheme.primary else successColor

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (apiKeyConfig.hasKey) Icons.Filled.Cloud else Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = activeColor,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Voice & Parent Settings",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        text = {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    // Active Voice Status Card
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = activeColor.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, activeColor.copy(alpha = 0.40f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = activeColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = when {
                                        speechStatus.bundledClipCount > 0 && apiKeyConfig.hasKey && apiKeyConfig.useGeminiTts ->
                                            "Bundled Voices + Gemini Chat Voice"
                                        speechStatus.bundledClipCount > 0 && apiKeyConfig.hasKey ->
                                            "Bundled Voices + Device TTS Chat"
                                        speechStatus.bundledClipCount > 0 ->
                                            "Bundled Offline Voices Active"
                                        apiKeyConfig.hasKey && apiKeyConfig.useGeminiTts ->
                                            "Gemini Voice Active (Strict)"
                                        apiKeyConfig.hasKey ->
                                            "Device TTS Active (0 Voice Tokens)"
                                        else ->
                                            "Offline On-Device Voice Active"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = when {
                                        speechStatus.bundledClipCount > 0 && apiKeyConfig.hasKey && apiKeyConfig.useGeminiTts ->
                                            "${speechStatus.bundledClipCount} bundled offline clips play instantly for lessons (0 tokens). Live Gup Shup replies use Gemini Voice (parent-controlled)."
                                        speechStatus.bundledClipCount > 0 && apiKeyConfig.hasKey ->
                                            "${speechStatus.bundledClipCount} bundled offline clips play instantly for lessons (0 tokens). Live Gup Shup replies use Device TTS (parent-controlled)."
                                        speechStatus.bundledClipCount > 0 ->
                                            "${speechStatus.bundledClipCount} bundled offline clips play instantly for lessons (0 tokens). Unlock Parent Settings below to connect Gemini for live Gup Shup."
                                        apiKeyConfig.hasKey && apiKeyConfig.useGeminiTts ->
                                            "Uses ONLY Gemini Urdu voice (never mixes with device TTS). Repeated words play from cache with 0 tokens."
                                        apiKeyConfig.hasKey ->
                                            "Uses ONLY the phone's built-in TTS (instant, offline, 0 voice tokens). Your saved key stays available for گپ شپ."
                                        else ->
                                            "No developer API key is bundled in this app. Reading works offline using your phone's TTS. Parents can optionally connect their own Gemini key below."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }

                    if (apiKeyConfig.hasKey && apiKeyConfig.useGeminiTts && !speechStatus.lastErrorUrdu.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("gemini_tts_error_banner")
                        ) {
                            Text(
                                text = speechStatus.lastErrorUrdu,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                lineHeight = 18.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // Speech Speed Presets (always accessible without PIN)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Reading Speed",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            SpeechSpeed.entries.forEach { preset ->
                                val selected = speechStatus.speed == preset
                                FilterChip(
                                    selected = selected,
                                    onClick = { onSelectSpeechSpeed(preset) },
                                    label = {
                                        Text(
                                            text = preset.englishLabel(),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else LocalContentColor.current,
                                            maxLines = 1
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("speech_speed_${preset.name.lowercase()}")
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // App Updates Card (rate-limit-free GitHub release check; opens allowlisted browser URL)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("app_updates_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SystemUpdate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "App Updates",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Installed: v${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    if (!isCheckingUpdate) {
                                        isCheckingUpdate = true
                                        updateLinkError = null
                                        updateScope.launch {
                                            updateCheckResult = GitHubUpdateChecker.checkForUpdate()
                                            isCheckingUpdate = false
                                        }
                                    }
                                },
                                enabled = !isCheckingUpdate,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("check_app_updates_button")
                            ) {
                                if (isCheckingUpdate) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Checking GitHub...",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Check for Updates",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            when (val res = updateCheckResult) {
                                is AppUpdateCheckResult.UpToDate -> {
                                    Text(
                                        text = "You're up to date (latest: v${res.latestVersionName}).",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = successColor,
                                        modifier = Modifier.testTag("update_status_up_to_date")
                                    )
                                }
                                is AppUpdateCheckResult.UpdateAvailable -> {
                                    val sizeLabel = GitHubUpdateChecker.formatApkSize(res.apkSizeBytes)
                                    val versionMeta = buildString {
                                        append("New version v${res.latestVersionName}")
                                        if (res.latestVersionCode != null) {
                                            append(" (code ${res.latestVersionCode})")
                                        }
                                        if (sizeLabel.isNotBlank()) {
                                            append(" • $sizeLabel")
                                        }
                                    }
                                    Text(
                                        text = versionMeta,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.testTag("update_status_available")
                                    )
                                    if (res.notes.isNotBlank()) {
                                        Text(
                                            text = res.notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 17.sp
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                if (GitHubUpdateChecker.isAllowedGitHubUrl(res.apkUrl)) {
                                                    runCatching {
                                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(res.apkUrl))
                                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                        context.startActivity(intent)
                                                    }.onFailure {
                                                        updateLinkError = "No browser app found to open download link."
                                                    }
                                                } else {
                                                    updateLinkError = "Blocked untrusted download link."
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("download_apk_update_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Download,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Download APK",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (GitHubUpdateChecker.isAllowedGitHubUrl(res.releaseUrl)) {
                                                    runCatching {
                                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(res.releaseUrl))
                                                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                                        context.startActivity(intent)
                                                    }.onFailure {
                                                        updateLinkError = "No browser app found to open release notes."
                                                    }
                                                } else {
                                                    updateLinkError = "Blocked untrusted release link."
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("open_release_notes_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Release Notes",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                }
                                is AppUpdateCheckResult.Error -> {
                                    Text(
                                        text = res.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.testTag("update_status_error")
                                    )
                                }
                                null -> Unit
                            }

                            updateLinkError?.let { err ->
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Device Lock / PIN-Protected Parent Settings Section
                    if (!parentUnlocked) {
                        if (!showPinPrompt) {
                            if (deviceLockAvailable) {
                                Button(
                                    onClick = {
                                        authError = null
                                        val launchedNative = launchNativeParentAuth(
                                            context = context,
                                            onSuccess = {
                                                authError = null
                                                parentUnlocked = true
                                            },
                                            onCancelled = {
                                                // Stay locked quietly when dismissed.
                                            },
                                            onError = { msg ->
                                                authError = msg
                                            }
                                        )
                                        if (!launchedNative) {
                                            val fallbackIntent = createDeviceCredentialFallbackIntent(context)
                                            if (fallbackIntent != null) {
                                                deviceCredentialLauncher.launch(fallbackIntent)
                                            } else {
                                                showPinPrompt = true
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("parent_device_auth_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Fingerprint,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Unlock with Phone Lock",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                authError?.let { err ->
                                    Text(
                                        text = err,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                Text(
                                    text = "Uses your phone's fingerprint, face unlock, or screen lock — nothing extra to remember, and kids can't bypass it.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 17.sp
                                )
                                if (apiKeyConfig.hasParentPin) {
                                    TextButton(
                                        onClick = {
                                            showPinPrompt = true
                                            pinInput = ""
                                            pinError = null
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("parent_settings_unlock_button")
                                    ) {
                                        Text(
                                            text = "Use App PIN Instead",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        showPinPrompt = true
                                        pinInput = ""
                                        pinConfirmInput = ""
                                        pinError = null
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("parent_settings_unlock_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (apiKeyConfig.hasParentPin) {
                                            "Unlock Parent Settings (PIN)"
                                        } else {
                                            "Set Up Parent PIN & API Key"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "No phone screen lock was detected, so Parent Settings use a private App PIN. Tip: turning on a screen lock in Android Settings lets you unlock with fingerprint or face instead.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 17.sp
                                )
                            }
                        } else if (!apiKeyConfig.hasParentPin) {
                            // First-Time Parent PIN Creation
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Key,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Create Parent PIN (4–8 digits)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "Choose a private PIN only you know. It is stored securely as a salted hash on this device.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 17.sp
                                    )
                                    OutlinedTextField(
                                        value = pinInput,
                                        onValueChange = {
                                            pinInput = it.filter { ch -> ch in '0'..'9' }.take(8)
                                            pinError = null
                                        },
                                        singleLine = true,
                                        label = { Text("New PIN") },
                                        visualTransformation = if (revealPin) VisualTransformation.None else PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.NumberPassword,
                                            autoCorrectEnabled = false
                                        ),
                                        trailingIcon = {
                                            IconButton(onClick = { revealPin = !revealPin }) {
                                                Icon(
                                                    imageVector = if (revealPin) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                    contentDescription = if (revealPin) "Hide PIN" else "Show PIN"
                                                )
                                            }
                                        },
                                        textStyle = TextStyle(fontSize = 16.sp, textDirection = TextDirection.Ltr),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("parent_pin_setup_input")
                                    )
                                    OutlinedTextField(
                                        value = pinConfirmInput,
                                        onValueChange = {
                                            pinConfirmInput = it.filter { ch -> ch in '0'..'9' }.take(8)
                                            pinError = null
                                        },
                                        singleLine = true,
                                        label = { Text("Confirm PIN") },
                                        visualTransformation = if (revealPin) VisualTransformation.None else PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.NumberPassword,
                                            autoCorrectEnabled = false
                                        ),
                                        textStyle = TextStyle(fontSize = 16.sp, textDirection = TextDirection.Ltr),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("parent_pin_confirm_input")
                                    )
                                    pinError?.let { err ->
                                        Text(
                                            text = err,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            when {
                                                !SecureApiKeyStore.isValidPinFormat(pinInput) -> {
                                                    pinError = "PIN must be 4 to 8 digits."
                                                }
                                                pinInput != pinConfirmInput -> {
                                                    pinError = "PINs do not match. Please try again."
                                                }
                                                onSetParentPin(pinInput) -> {
                                                    pinInput = ""
                                                    pinConfirmInput = ""
                                                    pinError = null
                                                    parentUnlocked = true
                                                }
                                                else -> {
                                                    pinError = "Could not save PIN. Please try again."
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("parent_pin_create_button")
                                    ) {
                                        Text(
                                            text = "Save PIN & Continue",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else {
                            // Verify Existing Parent PIN
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.50f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Lock,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Enter Parent PIN",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    OutlinedTextField(
                                        value = pinInput,
                                        onValueChange = {
                                            pinInput = it.filter { ch -> ch in '0'..'9' }.take(8)
                                            pinError = null
                                        },
                                        singleLine = true,
                                        label = { Text("PIN") },
                                        visualTransformation = if (revealPin) VisualTransformation.None else PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(
                                            keyboardType = KeyboardType.NumberPassword,
                                            autoCorrectEnabled = false
                                        ),
                                        trailingIcon = {
                                            IconButton(onClick = { revealPin = !revealPin }) {
                                                Icon(
                                                    imageVector = if (revealPin) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                                    contentDescription = if (revealPin) "Hide PIN" else "Show PIN"
                                                )
                                            }
                                        },
                                        textStyle = TextStyle(fontSize = 16.sp, textDirection = TextDirection.Ltr),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("parent_pin_entry_input")
                                    )
                                    pinError?.let { err ->
                                        Text(
                                            text = err,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            when (val result = onVerifyParentPin(pinInput)) {
                                                PinVerifyResult.Success -> {
                                                    pinInput = ""
                                                    pinError = null
                                                    parentUnlocked = true
                                                }
                                                is PinVerifyResult.Invalid -> {
                                                    pinError = "Incorrect PIN (${result.remainingAttempts} attempts left)."
                                                    pinInput = ""
                                                }
                                                is PinVerifyResult.LockedOut -> {
                                                    pinError = "Too many wrong attempts. Try again in ${result.remainingSeconds}s."
                                                    pinInput = ""
                                                }
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("parent_pin_submit_button")
                                    ) {
                                        Text(
                                            text = "Unlock",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "Forgot your PIN? Clear app storage in Android Settings to reset it.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    } else {
                        // Unlocked Parent Settings (Strict LTR English)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("parent_api_key_section"),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Daily App Screen Timer Control
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                border = BorderStroke(
                                    1.dp,
                                    if (appTimerState.isTimeUp) {
                                        MaterialTheme.colorScheme.error.copy(alpha = 0.6f)
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("parent_app_timer_section")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Timer,
                                            contentDescription = null,
                                            tint = if (appTimerState.isTimeUp) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "App Screen Timer",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = if (appTimerState.isEnabled) {
                                                "${appTimerState.limitMinutes}m / day"
                                            } else {
                                                "Off"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (appTimerState.isTimeUp) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            }
                                        )
                                    }

                                    Text(
                                        text = when {
                                            !appTimerState.isEnabled ->
                                                "No daily limit set. Choose a duration below to control screen time."
                                            appTimerState.isTimeUp ->
                                                "Today's limit reached (${AppTimerStore.formatDuration(appTimerState.usedSecondsToday)} used). Reset or pick a longer limit."
                                            else ->
                                                "Used today: ${AppTimerStore.formatDuration(appTimerState.usedSecondsToday)}  •  Remaining: ${AppTimerStore.formatDuration(appTimerState.remainingSeconds)}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (appTimerState.isTimeUp) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        lineHeight = 17.sp
                                    )

                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        AppTimerStore.PRESET_MINUTES.forEach { minutes ->
                                            val selected = appTimerState.limitMinutes == minutes
                                            FilterChip(
                                                selected = selected,
                                                onClick = { onSetAppTimerLimit(minutes) },
                                                label = {
                                                    Text(
                                                        text = if (minutes == 0) "Off" else "${minutes}m",
                                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                },
                                                colors = FilterChipDefaults.filterChipColors(
                                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                                ),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("parent_timer_preset_$minutes")
                                            )
                                        }
                                    }

                                    OutlinedButton(
                                        onClick = onResetAppTimer,
                                        enabled = appTimerState.usedSecondsToday > 0,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("parent_timer_reset_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Reset Today's Timer",
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }

                                    Text(
                                        text = "Counts only while the app is open on screen and resets automatically each day.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                            }

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LockOpen,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Gemini API Key (Bring Your Own Key)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }

                            Text(
                                text = "Get your personal key from aistudio.google.com and paste it below. Your key is encrypted with Android Keystore and never leaves this device except in direct Gemini API requests.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 18.sp
                            )

                            if (apiKeyConfig.hasKey) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = successColor.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, successColor.copy(alpha = 0.40f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Saved Key: ${apiKeyConfig.maskedKey}",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = {
                                                onRemoveKey()
                                                verifyMessage = "API key removed. Only offline on-device voice is active."
                                                verifySuccess = true
                                            },
                                            modifier = Modifier.testTag("parent_remove_key_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = "Remove API key",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (speechStatus.bundledClipCount > 0) {
                                            "Gup Shup / Unbundled Voice (Parent Controlled)"
                                        } else {
                                            "Voice Engine (Parent Controlled)"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val localSelected = !apiKeyConfig.useGeminiTts
                                        val geminiSelected = apiKeyConfig.useGeminiTts
                                        FilterChip(
                                            selected = localSelected,
                                            onClick = { onToggleGeminiTts(false) },
                                            label = {
                                                Text(
                                                    text = "Device TTS (Free)",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (localSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (localSelected) MaterialTheme.colorScheme.onPrimary else LocalContentColor.current,
                                                    maxLines = 1
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("voice_mode_local_chip")
                                        )
                                        FilterChip(
                                            selected = geminiSelected,
                                            onClick = { onToggleGeminiTts(true) },
                                            label = {
                                                Text(
                                                    text = "Gemini Voice",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (geminiSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (geminiSelected) MaterialTheme.colorScheme.onPrimary else LocalContentColor.current,
                                                    maxLines = 1
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("voice_mode_gemini_chip")
                                        )
                                    }
                                    Text(
                                        text = if (speechStatus.bundledClipCount > 0) {
                                            "Static lessons always use the ${speechStatus.bundledClipCount} instant bundled clips (0 tokens). This choice controls live Gup Shup chat voice and stays locked from kids."
                                        } else {
                                            "Switching is strict: the other voice will never interrupt or fall back automatically."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        lineHeight = 16.sp
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = apiKeyInput,
                                onValueChange = { raw ->
                                    // Strip invisible bidi/zero-width marks immediately on paste so RTL copy never corrupts keys.
                                    apiKeyInput = SecureApiKeyStore.sanitizeApiKeyInput(raw)
                                    verifyMessage = null
                                },
                                singleLine = true,
                                label = { Text("Gemini API Key") },
                                placeholder = { Text("Paste AIza... or AQ.... key") },
                                visualTransformation = if (revealKey) VisualTransformation.None else PasswordVisualTransformation(),
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Ascii,
                                    autoCorrectEnabled = false
                                ),
                                trailingIcon = {
                                    IconButton(onClick = { revealKey = !revealKey }) {
                                        Icon(
                                            imageVector = if (revealKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                            contentDescription = if (revealKey) "Hide API key" else "Show API key"
                                        )
                                    }
                                },
                                textStyle = TextStyle(
                                    fontSize = 14.sp,
                                    textDirection = TextDirection.Ltr
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("parent_api_key_input")
                            )

                            verifyMessage?.let { msg ->
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (verifySuccess) successColor else MaterialTheme.colorScheme.error,
                                    lineHeight = 17.sp
                                )
                            }

                            Button(
                                onClick = {
                                    val candidate = SecureApiKeyStore.sanitizeApiKeyInput(apiKeyInput)
                                    if (candidate.isBlank()) {
                                        verifyMessage = "Please paste your Gemini API key first."
                                        verifySuccess = false
                                        return@Button
                                    }
                                    isVerifying = true
                                    verifyMessage = null
                                    onSaveAndVerifyKey(candidate) { ok, msg ->
                                        isVerifying = false
                                        verifySuccess = ok
                                        verifyMessage = msg
                                        if (ok) {
                                            apiKeyInput = ""
                                        }
                                    }
                                },
                                enabled = !isVerifying,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("parent_save_key_button")
                            ) {
                                if (isVerifying) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = if (isVerifying) "Verifying..." else "Save & Verify Key",
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                            if (apiKeyConfig.hasParentPin) {
                                // Optional Change Parent PIN section
                                TextButton(
                                    onClick = {
                                        showChangePin = !showChangePin
                                        changePinMessage = null
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("parent_change_pin_toggle")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Key,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (showChangePin) "Hide PIN Settings" else "Change Parent PIN",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                AnimatedVisibility(visible = showChangePin) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = currentPinInput,
                                            onValueChange = {
                                                currentPinInput = it.filter { ch -> ch in '0'..'9' }.take(8)
                                                changePinMessage = null
                                            },
                                            singleLine = true,
                                            label = { Text("Current PIN") },
                                            visualTransformation = PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.NumberPassword,
                                                autoCorrectEnabled = false
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("parent_current_pin_input")
                                        )
                                        OutlinedTextField(
                                            value = newPinInput,
                                            onValueChange = {
                                                newPinInput = it.filter { ch -> ch in '0'..'9' }.take(8)
                                                changePinMessage = null
                                            },
                                            singleLine = true,
                                            label = { Text("New PIN (4–8 digits)") },
                                            visualTransformation = PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.NumberPassword,
                                                autoCorrectEnabled = false
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("parent_new_pin_input")
                                        )
                                        OutlinedTextField(
                                            value = confirmNewPinInput,
                                            onValueChange = {
                                                confirmNewPinInput = it.filter { ch -> ch in '0'..'9' }.take(8)
                                                changePinMessage = null
                                            },
                                            singleLine = true,
                                            label = { Text("Confirm New PIN") },
                                            visualTransformation = PasswordVisualTransformation(),
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.NumberPassword,
                                                autoCorrectEnabled = false
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("parent_confirm_new_pin_input")
                                        )
                                        changePinMessage?.let { msg ->
                                            Text(
                                                text = msg,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (changePinSuccess) successColor else MaterialTheme.colorScheme.error
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (newPinInput != confirmNewPinInput) {
                                                    changePinSuccess = false
                                                    changePinMessage = "New PINs do not match."
                                                    return@OutlinedButton
                                                }
                                                when (val res = onChangeParentPin(currentPinInput, newPinInput)) {
                                                    PinChangeResult.Success -> {
                                                        changePinSuccess = true
                                                        changePinMessage = "Parent PIN updated."
                                                        currentPinInput = ""
                                                        newPinInput = ""
                                                        confirmNewPinInput = ""
                                                    }
                                                    is PinChangeResult.Error -> {
                                                        changePinSuccess = false
                                                        changePinMessage = res.message
                                                    }
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("parent_update_pin_button")
                                        ) {
                                            Text(
                                                text = "Update PIN",
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = "Protected by your phone's lock screen — no separate App PIN needed.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            HorizontalDivider()

                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = successColor.copy(alpha = 0.10f),
                                border = BorderStroke(1.dp, successColor.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("parent_safety_notice")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = null,
                                        tint = successColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Kid-Safe & Offline Ready",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = successColor
                                        )
                                        Text(
                                            text = if (speechStatus.bundledClipCount > 0) {
                                                "All lessons, stories, and games work offline with ${speechStatus.bundledClipCount} bundled Urdu voice clips. Connecting your own Gemini API key is optional for live Gup Shup chat and voice."
                                            } else {
                                                "All lessons work offline with free device voice. Connecting your own Gemini API key is optional for interactive chat and natural Urdu voice."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("speech_status_dialog_ok")
            ) {
                Text(
                    text = "Done",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}
