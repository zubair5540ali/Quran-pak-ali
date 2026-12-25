package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.ColorDrawable
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.ai.DetectedLanguage
import com.example.data.ai.ImageAttachmentHelper
import com.example.data.ai.IslamicAiLanguageDetector
import com.example.data.ai.IslamicChatMessage
import com.example.data.ai.TtsVoiceGender
import com.example.data.ai.VoicePlaybackState
import com.example.data.local.IslamicAiSessionEntity
import com.example.data.local.NamazGuideSection
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.SakinahTheme
import com.example.ui.theme.UrduNastaliqFont
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Custom premium AI brain icon fused with a subtle 8-point Islamic geometric star.
 */
@Composable
fun IslamicAiBrainIcon(
    tint: Color = Color(0xFFF5D882),
    accent: Color = Color(0xFF9EE5C3),
    size: Dp = 24.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val stroke = (w * 0.068f).coerceAtLeast(1.4f)

        val starBox = w * 0.72f
        val halfBox = starBox / 2f
        drawRect(
            color = accent.copy(alpha = 0.28f),
            topLeft = Offset(cx - halfBox, cy - halfBox),
            size = Size(starBox, starBox),
            style = Stroke(width = stroke * 0.65f)
        )
        rotate(degrees = 45f, pivot = Offset(cx, cy)) {
            drawRect(
                color = accent.copy(alpha = 0.28f),
                topLeft = Offset(cx - halfBox, cy - halfBox),
                size = Size(starBox, starBox),
                style = Stroke(width = stroke * 0.65f)
            )
        }

        val left = Path().apply {
            moveTo(cx - w * 0.04f, cy - h * 0.28f)
            cubicTo(cx - w * 0.26f, cy - h * 0.30f, cx - w * 0.34f, cy - h * 0.14f, cx - w * 0.26f, cy - h * 0.02f)
            cubicTo(cx - w * 0.34f, cy + h * 0.06f, cx - w * 0.28f, cy + h * 0.26f, cx - w * 0.04f, cy + h * 0.26f)
        }
        drawPath(left, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

        val right = Path().apply {
            moveTo(cx + w * 0.04f, cy - h * 0.28f)
            cubicTo(cx + w * 0.26f, cy - h * 0.30f, cx + w * 0.34f, cy - h * 0.14f, cx + w * 0.26f, cy - h * 0.02f)
            cubicTo(cx + w * 0.34f, cy + h * 0.06f, cx + w * 0.28f, cy + h * 0.26f, cx + w * 0.04f, cy + h * 0.26f)
        }
        drawPath(right, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

        drawLine(
            color = tint.copy(alpha = 0.85f),
            start = Offset(cx, cy - h * 0.24f),
            end = Offset(cx, cy + h * 0.24f),
            strokeWidth = stroke * 0.72f,
            cap = StrokeCap.Round
        )

        val nodeRadius = w * 0.045f
        listOf(
            Offset(cx - w * 0.15f, cy - h * 0.12f),
            Offset(cx + w * 0.15f, cy - h * 0.12f),
            Offset(cx - w * 0.14f, cy + h * 0.11f),
            Offset(cx + w * 0.14f, cy + h * 0.11f)
        ).forEach { n ->
            drawLine(color = tint.copy(alpha = 0.55f), start = Offset(cx, n.y), end = n, strokeWidth = stroke * 0.55f)
            drawCircle(color = tint, radius = nodeRadius, center = n)
        }
        drawCircle(color = accent, radius = w * 0.055f, center = Offset(cx, cy))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IslamicAiScreen(
    messages: List<IslamicChatMessage>,
    sessions: List<IslamicAiSessionEntity>,
    favoriteMessages: List<IslamicChatMessage>,
    activeSessionId: String,
    isThinking: Boolean,
    streamingText: String = "",
    streamingLanguage: DetectedLanguage = DetectedLanguage.ENGLISH,
    preferredLanguage: DetectedLanguage = DetectedLanguage.AUTO,
    beginnerMode: Boolean = false,
    ttsSpeed: Float = 1.0f,
    ttsVoiceGender: TtsVoiceGender = TtsVoiceGender.AUTO,
    voiceState: VoicePlaybackState = VoicePlaybackState(),
    errorMessage: String?,
    canRetry: Boolean = false,
    remainingRequests: Int,
    maxRequests: Int,
    suggestedQuestion: String? = null,
    onOpenNamazGuide: (NamazGuideSection) -> Unit = {},
    onOpenDailyKnowledge: () -> Unit = {},
    onSelectPreferredLanguage: (DetectedLanguage) -> Unit = {},
    onToggleBeginnerMode: (Boolean) -> Unit = {},
    onSelectTtsSpeed: (Float) -> Unit = {},
    onSelectTtsVoiceGender: (TtsVoiceGender) -> Unit = {},
    onStartVoiceInput: ((String) -> Unit, (String) -> Unit, (String) -> Unit) -> Unit = { _, _, _ -> },
    onStopVoiceInput: () -> Unit = {},
    onPlayPauseMessageAudio: (IslamicChatMessage) -> Unit = {},
    onStopMessageAudio: () -> Unit = {},
    onToggleFavoriteMessage: (IslamicChatMessage) -> Unit = {},
    onSubmitFeedback: (Long, String, String) -> Unit = { _, _, _ -> },
    onSendQuestion: (String, Bitmap?) -> Unit,
    onRetryLastQuestion: () -> Unit = {},
    onNewChat: () -> Unit,
    onClearCurrentChat: () -> Unit = {},
    onRenameSession: (String, String) -> Unit = { _, _ -> },
    onSelectSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onClearAllHistory: () -> Unit = {},
    onDismissError: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val extras = LocalSakinahColors.current
    val screenBgColor = MaterialTheme.colorScheme.background

    // Keep the Activity window background matched to the screen theme while Islamic AI is active
    // so IME resize/animation frames can never expose a blank white window flash.
    if (!view.isInEditMode) {
        val bgArgb = screenBgColor.toArgb()
        DisposableEffect(view, bgArgb) {
            val window = (view.context as? Activity)?.window
            val previousDrawable = window?.decorView?.background
            window?.setBackgroundDrawable(ColorDrawable(bgArgb))
            onDispose {
                window?.setBackgroundDrawable(previousDrawable)
            }
        }
    }

    var inputText by rememberSaveable { mutableStateOf(suggestedQuestion?.trim().orEmpty()) }
    var attachedImage by remember { mutableStateOf<Bitmap?>(null) }
    var pendingCameraFile by remember { mutableStateOf<File?>(null) }
    var pendingCameraUri by remember { mutableStateOf<android.net.Uri?>(null) }

    var showHistorySheet by remember { mutableStateOf(false) }
    var showSavedSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showAttachMenu by remember { mutableStateOf(false) }
    var showClearChatConfirm by remember { mutableStateOf(false) }
    var showMicRationale by remember { mutableStateOf(false) }
    var showCameraRationale by remember { mutableStateOf(false) }
    var reportTargetMessageId by remember { mutableStateOf<Long?>(null) }

    val listState = rememberLazyListState()

    val startVoiceNow = {
        onStartVoiceInput(
            { partial -> inputText = partial },
            { finalText -> inputText = finalText },
            { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceNow()
        } else {
            Toast.makeText(context, "Microphone permission is needed to ask questions by voice.", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    ImageAttachmentHelper.decodeScaledBitmapFromUri(context, uri)
                }
                if (decoded != null) {
                    attachedImage = decoded
                } else {
                    Toast.makeText(context, "Unable to read the selected image.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        val file = pendingCameraFile
        pendingCameraUri = null
        pendingCameraFile = null
        if (success && uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    val bmp = ImageAttachmentHelper.decodeScaledBitmapFromUri(context, uri)
                    ImageAttachmentHelper.deleteTempFileSafely(file)
                    bmp
                }
                if (decoded != null) {
                    attachedImage = decoded
                } else {
                    Toast.makeText(context, "Could not load captured photo.", Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            ImageAttachmentHelper.deleteTempFileSafely(file)
        }
    }

    val launchCameraNow = {
        runCatching {
            val (uri, file) = ImageAttachmentHelper.createCameraCaptureUri(context)
            pendingCameraUri = uri
            pendingCameraFile = file
            cameraLauncher.launch(uri)
        }.onFailure {
            Toast.makeText(context, "Camera is not available on this device.", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraNow()
        } else {
            Toast.makeText(context, "Camera permission is needed to capture book pages.", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(suggestedQuestion) {
        if (!suggestedQuestion.isNullOrBlank()) {
            inputText = suggestedQuestion.trim()
        }
    }

    LaunchedEffect(messages.size, isThinking, streamingText.length) {
        val totalItems = messages.size + if (isThinking) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    // Scroll to the latest message when the keyboard opens without recomposing on every IME frame.
    val imeInsets = WindowInsets.ime
    val latestTotalItems by rememberUpdatedState(messages.size + if (isThinking) 1 else 0)
    LaunchedEffect(imeInsets, density) {
        snapshotFlow { imeInsets.getBottom(density) > 0 }
            .distinctUntilChanged()
            .collect { isImeVisible ->
                if (isImeVisible && latestTotalItems > 0) {
                    listState.animateScrollToItem(latestTotalItems - 1)
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(screenBgColor)
            .padding(contentPadding)
            .windowInsetsPadding(
                WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
            )
            .windowInsetsPadding(
                WindowInsets.navigationBars.union(WindowInsets.ime).only(WindowInsetsSides.Bottom)
            )
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("islamic_ai_back")
            ) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = MaterialTheme.colorScheme.onBackground)
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMid))),
                contentAlignment = Alignment.Center
            ) {
                IslamicAiBrainIcon(size = 22.dp)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Islamic AI",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1
                )
                Text(
                    text = buildString {
                        append(if (preferredLanguage == DetectedLanguage.AUTO) "Auto-detect" else preferredLanguage.nativeLabel)
                        if (beginnerMode) append(" · Beginner")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.gold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { showSettingsSheet = true },
                modifier = Modifier.testTag("islamic_ai_language_settings")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Translate,
                    contentDescription = "AI Settings and Language",
                    tint = if (preferredLanguage == DetectedLanguage.AUTO && !beginnerMode) {
                        MaterialTheme.colorScheme.onBackground
                    } else extras.gold
                )
            }
            IconButton(
                onClick = onNewChat,
                modifier = Modifier.testTag("islamic_ai_new_chat")
            ) {
                Icon(Icons.Rounded.AddComment, "New Chat", tint = extras.gold)
            }
            IconButton(
                onClick = { showHistorySheet = true },
                modifier = Modifier.testTag("islamic_ai_history")
            ) {
                Icon(Icons.Rounded.History, "Chat History", tint = MaterialTheme.colorScheme.onBackground)
            }
        }

        // Compact Quick Utility Bar (Saved Answers, Daily Knowledge, Clear Chat)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AiUtilityChip(
                icon = Icons.Rounded.Bookmark,
                label = if (favoriteMessages.isNotEmpty()) "Saved (${favoriteMessages.size})" else "Saved",
                onClick = { showSavedSheet = true },
                testTag = "islamic_ai_saved_chip"
            )
            AiUtilityChip(
                icon = Icons.Rounded.AutoAwesome,
                label = "Daily Knowledge",
                onClick = onOpenDailyKnowledge,
                testTag = "islamic_ai_daily_chip"
            )
            if (messages.isNotEmpty()) {
                AiUtilityChip(
                    icon = Icons.Rounded.DeleteSweep,
                    label = "Clear Chat",
                    onClick = { showClearChatConfirm = true },
                    testTag = "islamic_ai_clear_chat"
                )
            }
        }

        // Clean User-Friendly Error Banner (never shows developer diagnostics)
        AnimatedVisibility(visible = errorMessage != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag("islamic_ai_error_banner"),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    if (canRetry && !isThinking) {
                        Surface(
                            onClick = onRetryLastQuestion,
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("islamic_ai_retry")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, "Retry", tint = MaterialTheme.colorScheme.onError, modifier = Modifier.size(14.dp))
                                Text("Retry", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onError, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    IconButton(onClick = onDismissError) {
                        Icon(Icons.Rounded.Close, "Dismiss", tint = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Voice Listening Banner
        AnimatedVisibility(visible = voiceState.isListening) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = EmeraldDeep,
                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.65f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.GraphicEq, null, tint = Color(0xFFF5D882), modifier = Modifier.size(20.dp))
                    Text(
                        text = voiceState.voiceStatusMessage ?: "Listening...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onStopVoiceInput) {
                        Text("Stop", color = Color(0xFFF5D882), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Chat Messages Stream
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    WelcomeIslamicAiHero(
                        onPickStarter = { prompt -> onSendQuestion(prompt, null) },
                        onOpenDailyKnowledge = onOpenDailyKnowledge
                    )
                }
            }

            items(messages, key = { "${it.id}_${it.createdAt}" }) { msg ->
                if (msg.isUser) {
                    UserMessageBubble(message = msg)
                } else {
                    val isAudioActive = voiceState.activeMessageId == msg.id
                    AssistantMessageBubble(
                        message = msg,
                        isSpeaking = isAudioActive && voiceState.isPlaying,
                        isPaused = isAudioActive && voiceState.isPaused,
                        onPlayPauseAudio = { onPlayPauseMessageAudio(msg) },
                        onStopAudio = onStopMessageAudio,
                        onCopy = {
                            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cb?.setPrimaryClip(ClipData.newPlainText("Islamic AI Answer", formatAnswerForShare(msg)))
                            Toast.makeText(context, "Answer copied", Toast.LENGTH_SHORT).show()
                        },
                        onShare = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, formatAnswerForShare(msg))
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Answer"))
                        },
                        onToggleFavorite = { onToggleFavoriteMessage(msg) },
                        onFeedback = { fb ->
                            if (fb == "REPORTED") {
                                reportTargetMessageId = msg.id
                            } else {
                                onSubmitFeedback(msg.id, fb, "")
                                Toast.makeText(context, "Thank you for your feedback", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onFollowUp = { q -> onSendQuestion(q, null) },
                        onOpenNamazGuide = onOpenNamazGuide
                    )
                }
            }

            if (isThinking) {
                item(key = "streaming_or_loading") {
                    if (streamingText.isNotBlank()) {
                        AiStreamingBubble(text = streamingText, language = streamingLanguage)
                    } else {
                        AiThinkingBubble()
                    }
                }
            }
        }

        HorizontalDivider(color = extras.cardBorder)

        // Composer Bar with Image Preview, Attachment Menu, Voice Input, and Send
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (attachedImage != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box {
                        Image(
                            bitmap = attachedImage!!.asImageBitmap(),
                            contentDescription = "Attached image",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Surface(
                            onClick = { attachedImage = null },
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.72f),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove image",
                                tint = Color.White,
                                modifier = Modifier
                                    .padding(2.dp)
                                    .size(14.dp)
                            )
                        }
                    }
                    listOf("Translate this text", "Explain this verse", "Check reference").forEach { hint ->
                        Surface(
                            onClick = { inputText = hint },
                            shape = RoundedCornerShape(12.dp),
                            color = extras.goldSoft,
                            border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = hint,
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.gold,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box {
                    IconButton(
                        onClick = { showAttachMenu = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("islamic_ai_attach_image")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AddPhotoAlternate,
                            contentDescription = "Ask from Image",
                            tint = if (attachedImage != null) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    DropdownMenu(
                        expanded = showAttachMenu,
                        onDismissRequest = { showAttachMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Choose from Gallery") },
                            leadingIcon = { Icon(Icons.Rounded.PhotoLibrary, null) },
                            onClick = {
                                showAttachMenu = false
                                galleryPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Take Photo") },
                            leadingIcon = { Icon(Icons.Rounded.CameraAlt, null) },
                            onClick = {
                                showAttachMenu = false
                                val hasCam = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                if (hasCam) launchCameraNow() else showCameraRationale = true
                            }
                        )
                    }
                }

                val inputTextColor = MaterialTheme.colorScheme.onBackground
                val inputPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                val inputContainerColor = MaterialTheme.colorScheme.background
                val inputCursorColor = extras.gold
                val inputSelectionColors = remember(extras.gold, extras.isDark) {
                    TextSelectionColors(
                        handleColor = extras.gold,
                        backgroundColor = extras.gold.copy(alpha = if (extras.isDark) 0.34f else 0.28f)
                    )
                }
                val isUrduInput = inputText.any { it in setOf('ٹ', 'ڈ', 'ڑ', 'ں', 'ے', 'ہ', 'ھ', 'چ', 'پ', 'گ') }
                val isArabicInput = !isUrduInput && inputText.any { it in '\u0600'..'\u06FF' }
                val inputTextStyle = TextStyle(
                    color = inputTextColor,
                    fontFamily = when {
                        isUrduInput -> UrduNastaliqFont
                        isArabicInput -> AmiriFont
                        else -> MaterialTheme.typography.bodyLarge.fontFamily
                    },
                    fontSize = when {
                        isUrduInput -> 15.sp
                        isArabicInput -> 16.sp
                        else -> 15.sp
                    },
                    lineHeight = when {
                        isUrduInput -> 30.sp
                        isArabicInput -> 26.sp
                        else -> 22.sp
                    },
                    textDirection = TextDirection.Content,
                    platformStyle = if (isUrduInput || isArabicInput) {
                        PlatformTextStyle(includeFontPadding = true)
                    } else {
                        null
                    }
                )

                CompositionLocalProvider(LocalTextSelectionColors provides inputSelectionColors) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { if (it.length <= 500) inputText = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("islamic_ai_input"),
                        textStyle = inputTextStyle,
                        placeholder = {
                            Text(
                                text = if (attachedImage != null) "Ask about this image..." else "Ask Quran, Hadith, Fiqh...",
                                style = MaterialTheme.typography.bodyMedium.copy(color = inputPlaceholderColor),
                                color = inputPlaceholderColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        singleLine = false,
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            autoCorrectEnabled = true,
                            keyboardType = KeyboardType.Text
                        ),
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = inputTextColor,
                            unfocusedTextColor = inputTextColor,
                            disabledTextColor = inputTextColor.copy(alpha = 0.6f),
                            errorTextColor = MaterialTheme.colorScheme.error,
                            focusedContainerColor = inputContainerColor,
                            unfocusedContainerColor = inputContainerColor,
                            disabledContainerColor = inputContainerColor.copy(alpha = 0.7f),
                            errorContainerColor = inputContainerColor,
                            cursorColor = inputCursorColor,
                            errorCursorColor = MaterialTheme.colorScheme.error,
                            selectionColors = inputSelectionColors,
                            focusedBorderColor = extras.gold,
                            unfocusedBorderColor = extras.cardBorder,
                            focusedPlaceholderColor = inputPlaceholderColor,
                            unfocusedPlaceholderColor = inputPlaceholderColor,
                            disabledPlaceholderColor = inputPlaceholderColor.copy(alpha = 0.6f)
                        )
                    )
                }

                IconButton(
                    onClick = {
                        if (voiceState.isListening) {
                            onStopVoiceInput()
                        } else {
                            val hasMic = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                            if (hasMic) startVoiceNow() else showMicRationale = true
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("islamic_ai_mic")
                ) {
                    Icon(
                        imageVector = if (voiceState.isListening) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                        contentDescription = if (voiceState.isListening) "Stop listening" else "Ask by voice",
                        tint = if (voiceState.isListening) MaterialTheme.colorScheme.error else extras.gold
                    )
                }

                val canSend = (inputText.isNotBlank() || attachedImage != null) && !isThinking
                Surface(
                    onClick = {
                        if (canSend) {
                            val q = inputText.trim()
                            val img = attachedImage
                            inputText = ""
                            attachedImage = null
                            onSendQuestion(q, img)
                        }
                    },
                    enabled = canSend,
                    shape = CircleShape,
                    color = if (canSend) EmeraldMid else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extras.gold.copy(alpha = if (canSend) 0.65f else 0.25f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("islamic_ai_send")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send question",
                            tint = if (canSend) Color(0xFFF5D882) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "For personal fatwas, consult a qualified scholar",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$remainingRequests/$maxRequests left/min",
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.gold
                )
            }
        }
    }

    // Bottom Sheets & Dialogs
    if (showHistorySheet) {
        AiChatHistorySheet(
            sessions = sessions,
            activeSessionId = activeSessionId,
            onNewChat = onNewChat,
            onSelectSession = onSelectSession,
            onRenameSession = onRenameSession,
            onDeleteSession = onDeleteSession,
            onClearAllHistory = onClearAllHistory,
            onDismiss = { showHistorySheet = false }
        )
    }

    if (showSavedSheet) {
        AiSavedAnswersSheet(
            favorites = favoriteMessages,
            onRemoveFavorite = { id ->
                favoriteMessages.firstOrNull { it.id == id }?.let(onToggleFavoriteMessage)
            },
            onDismiss = { showSavedSheet = false }
        )
    }

    if (showSettingsSheet) {
        AiSettingsAndLanguageSheet(
            preferredLanguage = preferredLanguage,
            beginnerMode = beginnerMode,
            ttsSpeed = ttsSpeed,
            ttsVoiceGender = ttsVoiceGender,
            onSelectLanguage = onSelectPreferredLanguage,
            onToggleBeginnerMode = onToggleBeginnerMode,
            onSelectTtsSpeed = onSelectTtsSpeed,
            onSelectTtsVoiceGender = onSelectTtsVoiceGender,
            onDismiss = { showSettingsSheet = false }
        )
    }

    if (showClearChatConfirm) {
        AlertDialog(
            onDismissRequest = { showClearChatConfirm = false },
            title = { Text("Clear Current Chat?") },
            text = { Text("This clears all messages in the current conversation.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearCurrentChat()
                        showClearChatConfirm = false
                    }
                ) {
                    Text("Clear", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearChatConfirm = false }) { Text("Cancel") }
            }
        )
    }

    if (showMicRationale) {
        AlertDialog(
            onDismissRequest = { showMicRationale = false },
            title = { Text("Microphone Permission") },
            text = {
                Text("Noor-ul-Hadayah uses the microphone only when you tap the mic button to convert your spoken Islamic question into text.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showMicRationale = false
                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                ) {
                    Text("Allow Microphone", color = extras.gold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showMicRationale = false }) { Text("Not Now") }
            }
        )
    }

    if (showCameraRationale) {
        AlertDialog(
            onDismissRequest = { showCameraRationale = false },
            title = { Text("Camera Permission") },
            text = {
                Text("Camera access is used only when you choose Take Photo to capture a Quran, Hadith, or Islamic book page to ask questions about it.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCameraRationale = false
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                ) {
                    Text("Allow Camera", color = extras.gold, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCameraRationale = false }) { Text("Not Now") }
            }
        )
    }

    if (reportTargetMessageId != null) {
        val targetId = reportTargetMessageId!!
        ReportAnswerDialog(
            onSubmit = { note ->
                onSubmitFeedback(targetId, "REPORTED", note)
                reportTargetMessageId = null
                Toast.makeText(context, "Answer flagged for review. Thank you.", Toast.LENGTH_SHORT).show()
            },
            onDismiss = { reportTargetMessageId = null }
        )
    }
}

@Composable
private fun AiUtilityChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    val extras = LocalSakinahColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.35f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = extras.gold, modifier = Modifier.size(15.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeIslamicAiHero(
    onPickStarter: (String) -> Unit,
    onOpenDailyKnowledge: () -> Unit
) {
    val extras = LocalSakinahColors.current
    val starters = listOf(
        "What is the meaning of Surah Al-Fatiha?",
        "Explain Ayat-ul-Kursi.",
        "سورۃ الفاتحہ کی تفسیر بتائیں۔",
        "Mujhe namaz ka tareeqa samjhao.",
        "ما معنى بسم الله الرحمن الرحيم؟",
        "What is the difference between Zakat and Sadaqah?"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = EmeraldDeep,
            border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(EmeraldDeep, EmeraldMid.copy(alpha = 0.85f))))
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    IslamicAiBrainIcon(size = 38.dp)
                }
                Text(
                    text = "Assalamu Alaikum",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF7E09C)
                )
                Text(
                    text = "Ask by text, voice, or photo about Quran, Tafsir, Hadith, Seerat-un-Nabi ﷺ, Prophets, Namaz, Wudu, Fiqh, Duas, Azkar, Zakat, and Arabic in your language.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD9EFE3),
                    textAlign = TextAlign.Center
                )
                Surface(
                    onClick = onOpenDailyKnowledge,
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color(0xFFF5D882).copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, null, tint = Color(0xFFF5D882), modifier = Modifier.size(16.dp))
                        Text("Explore Daily Ayah, Hadith & Azkar", style = MaterialTheme.typography.labelMedium, color = Color(0xFFF7E09C), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Text(
            text = "Suggested questions",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.Start)
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            starters.forEach { q ->
                val isUrdu = q.any { it in setOf('ٹ', 'ڈ', 'ڑ', 'ں', 'ے', 'ہ', 'ھ', 'چ', 'پ', 'گ') }
                val isArabic = !isUrdu && q.any { it in '\u0600'..'\u06FF' }
                Surface(
                    onClick = { onPickStarter(q) },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = q,
                        fontFamily = when {
                            isUrdu -> UrduNastaliqFont
                            isArabic -> AmiriFont
                            else -> MaterialTheme.typography.labelLarge.fontFamily
                        },
                        fontSize = if (isUrdu || isArabic) 13.sp else 12.sp,
                        lineHeight = if (isUrdu) 26.sp else 18.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UserMessageBubble(message: IslamicChatMessage) {
    val extras = LocalSakinahColors.current
    val dir = if (message.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            modifier = Modifier.widthIn(max = 290.dp),
            shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp),
            color = EmeraldMid,
            border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.35f))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (message.hasImage) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Image, null, tint = Color(0xFFF5D882), modifier = Modifier.size(14.dp))
                        Text("Image attached", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF5D882))
                    }
                }
                CompositionLocalProvider(LocalLayoutDirection provides dir) {
                    Text(
                        text = message.text,
                        fontFamily = when (message.language) {
                            DetectedLanguage.URDU -> UrduNastaliqFont
                            DetectedLanguage.ARABIC, DetectedLanguage.PERSIAN -> AmiriFont
                            else -> MaterialTheme.typography.bodyMedium.fontFamily
                        },
                        fontSize = when (message.language) {
                            DetectedLanguage.URDU -> 14.sp
                            DetectedLanguage.ARABIC, DetectedLanguage.PERSIAN -> 16.sp
                            else -> 14.sp
                        },
                        lineHeight = when (message.language) {
                            DetectedLanguage.URDU -> 30.sp
                            DetectedLanguage.ARABIC, DetectedLanguage.PERSIAN -> 26.sp
                            else -> 20.sp
                        },
                        color = Color.White
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssistantMessageBubble(
    message: IslamicChatMessage,
    isSpeaking: Boolean,
    isPaused: Boolean,
    onPlayPauseAudio: () -> Unit,
    onStopAudio: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onToggleFavorite: () -> Unit,
    onFeedback: (String) -> Unit,
    onFollowUp: (String) -> Unit,
    onOpenNamazGuide: (NamazGuideSection) -> Unit
) {
    val extras = LocalSakinahColors.current
    val dir = if (message.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val suggestedSection = remember(message.text, message.references) {
        IslamicAiLanguageDetector.suggestNamazSection(
            message.text + " " + message.references.joinToString(" ")
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 338.dp),
            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.38f))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        IslamicAiBrainIcon(size = 18.dp)
                        Text(
                            text = "Islamic AI · ${message.language.label}",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.gold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onPlayPauseAudio,
                            modifier = Modifier.testTag("islamic_ai_speak")
                        ) {
                            Icon(
                                imageVector = when {
                                    isSpeaking -> Icons.Rounded.Pause
                                    isPaused -> Icons.Rounded.PlayArrow
                                    else -> Icons.Rounded.VolumeUp
                                },
                                contentDescription = if (isSpeaking) "Pause reading" else "Read answer aloud",
                                tint = if (isSpeaking || isPaused) extras.emerald else extras.gold,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        if (isSpeaking || isPaused) {
                            IconButton(onClick = onStopAudio) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = "Stop reading",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides dir) {
                    Text(
                        text = message.text,
                        fontFamily = when (message.language) {
                            DetectedLanguage.URDU -> UrduNastaliqFont
                            DetectedLanguage.ARABIC, DetectedLanguage.PERSIAN -> AmiriFont
                            else -> MaterialTheme.typography.bodyMedium.fontFamily
                        },
                        fontSize = when (message.language) {
                            DetectedLanguage.URDU -> 14.sp
                            DetectedLanguage.ARABIC, DetectedLanguage.PERSIAN -> 16.sp
                            else -> 14.sp
                        },
                        lineHeight = when (message.language) {
                            DetectedLanguage.URDU -> 31.sp
                            DetectedLanguage.ARABIC, DetectedLanguage.PERSIAN -> 28.sp
                            else -> 21.sp
                        },
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (message.references.isNotEmpty()) {
                    HorizontalDivider(color = extras.cardBorder)
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Verified, null, tint = extras.emerald, modifier = Modifier.size(14.dp))
                            Text("References", style = MaterialTheme.typography.labelSmall, color = extras.emerald, fontWeight = FontWeight.Bold)
                        }
                        message.references.forEach { ref ->
                            Text("• $ref", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                HorizontalDivider(color = extras.cardBorder)

                // Smart Action Row (Save, Copy, Share, Helpful, Not Helpful, Report)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onToggleFavorite, modifier = Modifier.testTag("islamic_ai_favorite")) {
                            Icon(
                                imageVector = if (message.isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (message.isFavorite) "Remove saved answer" else "Save answer",
                                tint = if (message.isFavorite) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(onClick = onCopy, modifier = Modifier.testTag("islamic_ai_copy")) {
                            Icon(Icons.Rounded.ContentCopy, "Copy answer", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                        }
                        IconButton(onClick = onShare, modifier = Modifier.testTag("islamic_ai_share")) {
                            Icon(Icons.Rounded.Share, "Share answer", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(17.dp))
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onFeedback("HELPFUL") }) {
                            Icon(
                                Icons.Rounded.ThumbUp,
                                "Helpful",
                                tint = if (message.feedback == "HELPFUL") extras.emerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(onClick = { onFeedback("NOT_HELPFUL") }) {
                            Icon(
                                Icons.Rounded.ThumbDown,
                                "Not helpful",
                                tint = if (message.feedback == "NOT_HELPFUL") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(onClick = { onFeedback("REPORTED") }) {
                            Icon(
                                Icons.Rounded.Flag,
                                "Report incorrect answer",
                                tint = if (message.feedback == "REPORTED") MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        if (suggestedSection != null) {
            Surface(
                onClick = { onOpenNamazGuide(suggestedSection) },
                shape = RoundedCornerShape(14.dp),
                color = EmeraldDeep,
                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.65f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("islamic_ai_open_namaz_guide")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Mosque, null, tint = Color(0xFFF5D882), modifier = Modifier.size(18.dp))
                    Text("Open Namaz Guide · ${suggestedSection.label}", style = MaterialTheme.typography.labelLarge, color = Color(0xFFF5D882), fontWeight = FontWeight.Bold)
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Color(0xFFF5D882), modifier = Modifier.size(16.dp))
                }
            }
        }

        if (message.followUps.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                message.followUps.forEach { follow ->
                    val isUrdu = follow.any { it in setOf('ٹ', 'ڈ', 'ڑ', 'ں', 'ے', 'ہ', 'ھ', 'چ', 'پ', 'گ') }
                    val isArabic = !isUrdu && follow.any { it in '\u0600'..'\u06FF' }
                    Surface(
                        onClick = { onFollowUp(follow) },
                        shape = RoundedCornerShape(50),
                        color = extras.emeraldDeep.copy(alpha = 0.55f),
                        border = BorderStroke(0.8.dp, extras.gold.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = follow,
                            fontFamily = when {
                                isUrdu -> UrduNastaliqFont
                                isArabic -> AmiriFont
                                else -> MaterialTheme.typography.labelSmall.fontFamily
                            },
                            fontSize = if (isUrdu || isArabic) 12.sp else 11.sp,
                            lineHeight = if (isUrdu) 24.sp else 16.sp,
                            color = Color(0xFFD9EFE3),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiThinkingBubble() {
    val extras = LocalSakinahColors.current
    val transition = rememberInfiniteTransition(label = "ai_dots")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ai_phase"
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.35f)),
        modifier = Modifier.testTag("islamic_ai_loading")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            IslamicAiBrainIcon(size = 20.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                repeat(3) { idx ->
                    val alpha = if (phase.toInt() == idx) 1f else 0.32f
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(extras.gold.copy(alpha = alpha))
                    )
                }
            }
            Text(
                text = "Thinking...",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AiStreamingBubble(
    text: String,
    language: DetectedLanguage
) {
    val extras = LocalSakinahColors.current
    val dir = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    Surface(
        modifier = Modifier
            .widthIn(max = 338.dp)
            .testTag("islamic_ai_streaming"),
        shape = RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IslamicAiBrainIcon(size = 18.dp)
                Text(
                    text = "Islamic AI · Writing...",
                    style = MaterialTheme.typography.labelMedium,
                    color = extras.gold,
                    fontWeight = FontWeight.Bold
                )
            }
            CompositionLocalProvider(LocalLayoutDirection provides dir) {
                Text(
                    text = text,
                    fontFamily = when (language) {
                        DetectedLanguage.URDU -> UrduNastaliqFont
                        DetectedLanguage.ARABIC, DetectedLanguage.PERSIAN -> AmiriFont
                        else -> MaterialTheme.typography.bodyMedium.fontFamily
                    },
                    fontSize = when (language) {
                        DetectedLanguage.URDU -> 14.sp
                        DetectedLanguage.ARABIC, DetectedLanguage.PERSIAN -> 16.sp
                        else -> 14.sp
                    },
                    lineHeight = when (language) {
                        DetectedLanguage.URDU -> 31.sp
                        DetectedLanguage.ARABIC, DetectedLanguage.PERSIAN -> 28.sp
                        else -> 21.sp
                    },
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(name = "Islamic AI Input (Dark)", showBackground = true, widthDp = 390, heightDp = 780)
@Composable
private fun IslamicAiScreenDarkPreview() {
    SakinahTheme(darkTheme = true) {
        IslamicAiScreen(
            messages = emptyList(),
            sessions = emptyList(),
            favoriteMessages = emptyList(),
            activeSessionId = "preview",
            isThinking = false,
            errorMessage = null,
            remainingRequests = 12,
            maxRequests = 12,
            suggestedQuestion = "What is the meaning of Surah Al-Fatiha?",
            onSendQuestion = { _, _ -> },
            onNewChat = {},
            onSelectSession = {},
            onDeleteSession = {},
            onDismissError = {},
            onBack = {},
            contentPadding = PaddingValues(0.dp)
        )
    }
}

@Preview(name = "Islamic AI Input (Light)", showBackground = true, widthDp = 390, heightDp = 780)
@Composable
private fun IslamicAiScreenLightPreview() {
    SakinahTheme(darkTheme = false) {
        IslamicAiScreen(
            messages = emptyList(),
            sessions = emptyList(),
            favoriteMessages = emptyList(),
            activeSessionId = "preview",
            isThinking = false,
            errorMessage = null,
            remainingRequests = 12,
            maxRequests = 12,
            suggestedQuestion = "سورۃ الفاتحہ کی تفسیر بتائیں۔",
            onSendQuestion = { _, _ -> },
            onNewChat = {},
            onSelectSession = {},
            onDeleteSession = {},
            onDismissError = {},
            onBack = {},
            contentPadding = PaddingValues(0.dp)
        )
    }
}

