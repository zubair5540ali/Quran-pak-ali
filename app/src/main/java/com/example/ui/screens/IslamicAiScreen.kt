package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Mosque
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.DetectedLanguage
import com.example.data.ai.IslamicChatMessage
import com.example.data.ai.PlaceholderIslamicAiRepository
import com.example.data.local.IslamicAiSessionEntity
import com.example.data.local.NamazGuideSection
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.UrduNastaliqFont

/**
 * Custom premium AI brain icon fused with a subtle 8-point Islamic geometric star.
 * Designed in antique gold for emerald green tile surfaces.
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

        // Subtle outer 8-point Rub el Hizb Islamic geometric halo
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

        // Left brain hemisphere curve
        val left = Path().apply {
            moveTo(cx - w * 0.04f, cy - h * 0.28f)
            cubicTo(cx - w * 0.26f, cy - h * 0.30f, cx - w * 0.34f, cy - h * 0.14f, cx - w * 0.26f, cy - h * 0.02f)
            cubicTo(cx - w * 0.34f, cy + h * 0.06f, cx - w * 0.28f, cy + h * 0.26f, cx - w * 0.04f, cy + h * 0.26f)
        }
        drawPath(left, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Right brain hemisphere curve
        val right = Path().apply {
            moveTo(cx + w * 0.04f, cy - h * 0.28f)
            cubicTo(cx + w * 0.26f, cy - h * 0.30f, cx + w * 0.34f, cy - h * 0.14f, cx + w * 0.26f, cy - h * 0.02f)
            cubicTo(cx + w * 0.34f, cy + h * 0.06f, cx + w * 0.28f, cy + h * 0.26f, cx + w * 0.04f, cy + h * 0.26f)
        }
        drawPath(right, color = tint, style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))

        // Center neural spine
        drawLine(
            color = tint.copy(alpha = 0.85f),
            start = Offset(cx, cy - h * 0.24f),
            end = Offset(cx, cy + h * 0.24f),
            strokeWidth = stroke * 0.72f,
            cap = StrokeCap.Round
        )

        // Subtle neural circuit nodes
        val nodeRadius = w * 0.045f
        val nodes = listOf(
            Offset(cx - w * 0.15f, cy - h * 0.12f),
            Offset(cx + w * 0.15f, cy - h * 0.12f),
            Offset(cx - w * 0.14f, cy + h * 0.11f),
            Offset(cx + w * 0.14f, cy + h * 0.11f)
        )
        nodes.forEach { n ->
            drawLine(color = tint.copy(alpha = 0.55f), start = Offset(cx, n.y), end = n, strokeWidth = stroke * 0.55f)
            drawCircle(color = tint, radius = nodeRadius, center = n)
        }

        // Tiny glowing center spark
        drawCircle(color = accent, radius = w * 0.055f, center = Offset(cx, cy))
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IslamicAiScreen(
    messages: List<IslamicChatMessage>,
    sessions: List<IslamicAiSessionEntity>,
    activeSessionId: String,
    isThinking: Boolean,
    errorMessage: String?,
    remainingRequests: Int,
    maxRequests: Int,
    isLiveBackendEnabled: Boolean,
    suggestedQuestion: String? = null,
    onOpenNamazGuide: (NamazGuideSection) -> Unit = {},
    onSendQuestion: (String) -> Unit,
    onNewChat: () -> Unit,
    onSelectSession: (String) -> Unit,
    onDeleteSession: (String) -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val extras = LocalSakinahColors.current
    var inputText by remember { mutableStateOf(suggestedQuestion?.trim().orEmpty()) }
    var showHistorySheet by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(suggestedQuestion) {
        if (!suggestedQuestion.isNullOrBlank()) {
            inputText = suggestedQuestion.trim()
        }
    }

    LaunchedEffect(messages.size, isThinking) {
        if (messages.isNotEmpty() || isThinking) {
            listState.animateScrollToItem((messages.size + if (isThinking) 1 else 0).coerceAtLeast(0))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding()
            )
            .imePadding()
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("islamic_ai_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(listOf(EmeraldDeep, EmeraldMid))),
                contentAlignment = Alignment.Center
            ) {
                IslamicAiBrainIcon(size = 24.dp)
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Islamic AI",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Ask Islam · Urdu, English, Arabic, Roman Urdu",
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.gold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onNewChat,
                modifier = Modifier.testTag("islamic_ai_new_chat")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddComment,
                    contentDescription = "New Chat",
                    tint = extras.gold
                )
            }
            IconButton(
                onClick = { showHistorySheet = true },
                modifier = Modifier.testTag("islamic_ai_history")
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = "Chat History",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        // Clear Preview Mode / Firebase requirement notice when live backend is not enabled
        if (!isLiveBackendEnabled) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .testTag("islamic_ai_firebase_notice"),
                shape = RoundedCornerShape(12.dp),
                color = extras.goldSoft,
                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        tint = extras.gold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Sample preview mode — live Gemini AI answers require enabling Firebase AI Logic. No API keys are stored in the app.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Error / Rate Limit Banner
        AnimatedVisibility(visible = errorMessage != null) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer
            ) {
                Row(
                    modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = errorMessage.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismissError) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Dismiss error",
                            tint = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Chat Stream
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
                        onPickStarter = { prompt ->
                            onSendQuestion(prompt)
                        }
                    )
                }
            }

            items(messages, key = { "${it.id}_${it.createdAt}" }) { msg ->
                if (msg.isUser) {
                    UserMessageBubble(message = msg)
                } else {
                    AssistantMessageBubble(
                        message = msg,
                        onCopy = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            val refFooter = if (msg.references.isNotEmpty()) {
                                "\n\nReferences:\n${msg.references.joinToString("\n") { "• $it" }}"
                            } else ""
                            clipboard?.setPrimaryClip(
                                ClipData.newPlainText("Islamic AI Answer", "${msg.text}$refFooter")
                            )
                            Toast.makeText(context, "Answer copied", Toast.LENGTH_SHORT).show()
                        },
                        onFollowUp = { q -> onSendQuestion(q) },
                        onOpenNamazGuide = onOpenNamazGuide
                    )
                }
            }

            if (isThinking) {
                item {
                    AiThinkingBubble()
                }
            }
        }

        HorizontalDivider(color = extras.cardBorder)

        // Input Composer Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { if (it.length <= 500) inputText = it },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("islamic_ai_input"),
                    placeholder = {
                        Text(
                            text = "Ask about Quran, Hadith, Salah, Fiqh...",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    maxLines = 4,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = extras.gold,
                        unfocusedBorderColor = extras.cardBorder,
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background
                    )
                )
                Surface(
                    onClick = {
                        val trimmed = inputText.trim()
                        if (trimmed.isNotEmpty() && !isThinking) {
                            inputText = ""
                            onSendQuestion(trimmed)
                        }
                    },
                    enabled = inputText.isNotBlank() && !isThinking,
                    shape = CircleShape,
                    color = if (inputText.isNotBlank() && !isThinking) EmeraldMid else MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, extras.gold.copy(alpha = if (inputText.isNotBlank()) 0.65f else 0.25f)),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("islamic_ai_send")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send question",
                            tint = if (inputText.isNotBlank() && !isThinking) Color(0xFFF5D882) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "For personal fatwas, consult a qualified scholar",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$remainingRequests/$maxRequests left/min",
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.gold
                )
            }
        }
    }

    // Chat History Sheet
    if (showHistorySheet) {
        ModalBottomSheet(
            onDismissRequest = { showHistorySheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Chat History",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        onClick = {
                            onNewChat()
                            showHistorySheet = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = extras.goldSoft,
                        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "+ New Chat",
                            style = MaterialTheme.typography.labelLarge,
                            color = extras.gold,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                if (sessions.isEmpty()) {
                    Text(
                        text = "Your Islamic AI conversations will be saved locally here.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(sessions, key = { it.sessionId }) { session ->
                            val isActive = session.sessionId == activeSessionId
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectSession(session.sessionId)
                                        showHistorySheet = false
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isActive) extras.emeraldDeep else MaterialTheme.colorScheme.surfaceVariant,
                                border = if (isActive) BorderStroke(1.dp, extras.gold) else null
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = session.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (isActive) Color(0xFFF5D882) else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    IconButton(onClick = { onDeleteSession(session.sessionId) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Delete chat",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeIslamicAiHero(
    onPickStarter: (String) -> Unit
) {
    val extras = LocalSakinahColors.current
    val starters = listOf(
        "What are the obligatory acts of Wudu?",
        "نماز میں خشوع کیسے پیدا کریں؟",
        "Zakat kis par farz hoti hai?",
        "ما هي أركان الصلاة؟"
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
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
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    IslamicAiBrainIcon(size = 42.dp)
                }
                Text(
                    text = "Assalamu Alaikum",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFF7E09C)
                )
                Text(
                    text = "Ask about the Holy Quran, Tafsir, Hadith, Salah, Fiqh, Prophets, Islamic History, Halal & Haram, or Arabic grammar in English, Urdu, Arabic, or Roman Urdu.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD9EFE3),
                    textAlign = TextAlign.Center
                )
            }
        }

        Text(
            text = "Try asking",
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
            CompositionLocalProvider(LocalLayoutDirection provides dir) {
                Text(
                    text = message.text,
                    fontFamily = when (message.language) {
                        DetectedLanguage.URDU -> UrduNastaliqFont
                        DetectedLanguage.ARABIC -> AmiriFont
                        else -> MaterialTheme.typography.bodyMedium.fontFamily
                    },
                    fontSize = when (message.language) {
                        DetectedLanguage.URDU -> 14.sp
                        DetectedLanguage.ARABIC -> 16.sp
                        else -> 14.sp
                    },
                    lineHeight = when (message.language) {
                        DetectedLanguage.URDU -> 30.sp
                        DetectedLanguage.ARABIC -> 26.sp
                        else -> 20.sp
                    },
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AssistantMessageBubble(
    message: IslamicChatMessage,
    onCopy: () -> Unit,
    onFollowUp: (String) -> Unit,
    onOpenNamazGuide: (NamazGuideSection) -> Unit
) {
    val extras = LocalSakinahColors.current
    val dir = if (message.language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val suggestedSection = remember(message.text, message.references) {
        PlaceholderIslamicAiRepository.suggestNamazSection(
            message.text + " " + message.references.joinToString(" ")
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 330.dp),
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
                            text = if (message.isPlaceholder) "Islamic AI · Sample" else "Islamic AI",
                            style = MaterialTheme.typography.labelMedium,
                            color = extras.gold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Surface(
                        onClick = onCopy,
                        shape = RoundedCornerShape(8.dp),
                        color = extras.goldSoft,
                        modifier = Modifier.testTag("islamic_ai_copy")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy answer",
                                tint = extras.gold,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Copy",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.gold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                CompositionLocalProvider(LocalLayoutDirection provides dir) {
                    Text(
                        text = message.text,
                        fontFamily = when (message.language) {
                            DetectedLanguage.URDU -> UrduNastaliqFont
                            DetectedLanguage.ARABIC -> AmiriFont
                            else -> MaterialTheme.typography.bodyMedium.fontFamily
                        },
                        fontSize = when (message.language) {
                            DetectedLanguage.URDU -> 14.sp
                            DetectedLanguage.ARABIC -> 16.sp
                            else -> 14.sp
                        },
                        lineHeight = when (message.language) {
                            DetectedLanguage.URDU -> 31.sp
                            DetectedLanguage.ARABIC -> 28.sp
                            else -> 21.sp
                        },
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (message.references.isNotEmpty()) {
                    HorizontalDivider(color = extras.cardBorder)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = extras.emerald,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "References",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.emerald,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        message.references.forEach { ref ->
                            Text(
                                text = "• $ref",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Optional contextual shortcut into the offline Namaz Guide book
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
                    Icon(
                        imageVector = Icons.Rounded.Mosque,
                        contentDescription = null,
                        tint = Color(0xFFF5D882),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Open Namaz Guide · ${suggestedSection.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFF5D882),
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = Color(0xFFF5D882),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Follow-up Suggestion Chips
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
                text = "Preparing answer...",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
