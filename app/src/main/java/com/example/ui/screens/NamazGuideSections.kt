package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyPrayerGuide
import com.example.data.local.MasnoonDua
import com.example.data.local.NamazLesson
import com.example.data.local.NamazRuleGroup
import com.example.data.local.PrayerCategoryInfo
import com.example.data.local.WuduStep
import com.example.ui.components.PrayerPostureIllustration
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.UrduNastaliqFont

internal val BookIvory = Color(0xFFFCF6E8)
internal val BookIvoryWarm = Color(0xFFF3E6C6)
internal val BookAntiqueGold = Color(0xFFC49A2E)
internal val BookGoldText = Color(0xFFF5D882)
internal val BookEmerald = Color(0xFF0A4733)
internal val BookEmeraldSoft = Color(0xFFE3F1EA)
internal val BookInk = Color(0xFF1D2620)
internal val BookInkMuted = Color(0xFF4F5D54)

@Composable
internal fun IvoryBookCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = BookIvory,
        border = BorderStroke(1.4.dp, BookAntiqueGold.copy(alpha = 0.78f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(BookIvory, BookIvoryWarm)))
                .padding(5.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(15.dp),
                color = Color.Transparent,
                border = BorderStroke(0.7.dp, BookAntiqueGold.copy(alpha = 0.42f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
internal fun AskIslamicAiChip(
    label: String = "Ask Islamic AI",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = EmeraldDeep,
        border = BorderStroke(1.dp, BookAntiqueGold.copy(alpha = 0.7f)),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IslamicAiBrainIcon(size = 17.dp)
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = BookGoldText,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun CopyTextChip(
    label: String = "Copy",
    textToCopy: String,
    clipTitle: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Surface(
        onClick = {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            clipboard?.setPrimaryClip(ClipData.newPlainText(clipTitle, textToCopy))
            Toast.makeText(context, "$clipTitle copied", Toast.LENGTH_SHORT).show()
        },
        shape = RoundedCornerShape(12.dp),
        color = BookEmeraldSoft,
        border = BorderStroke(0.9.dp, BookEmerald.copy(alpha = 0.35f)),
        modifier = modifier.minimumInteractiveComponentSize()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.ContentCopy,
                contentDescription = "Copy $clipTitle",
                tint = BookEmerald,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = BookEmerald,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
internal fun RtlArabicText(text: String, fontSize: Float = 20f, lineHeight: Float = 36f) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            fontFamily = AmiriFont,
            fontWeight = FontWeight.Bold,
            fontSize = fontSize.sp,
            lineHeight = lineHeight.sp,
            color = BookEmerald,
            textAlign = TextAlign.Right,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun RtlUrduText(
    text: String,
    color: Color = BookInk,
    fontSize: Float = 14f,
    lineHeight: Float = 32f
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            fontFamily = UrduNastaliqFont,
            fontSize = fontSize.sp,
            lineHeight = lineHeight.sp,
            color = color,
            textAlign = TextAlign.Right,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun PrayerGuideCard(
    prayer: DailyPrayerGuide,
    onAskAi: (String) -> Unit
) {
    IvoryBookCard(modifier = Modifier.testTag("namaz_prayer_${prayer.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = prayer.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = BookEmerald
                )
                Text(
                    text = prayer.timingWindow,
                    style = MaterialTheme.typography.labelSmall,
                    color = BookInkMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = prayer.arabicName,
                        fontFamily = AmiriFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = BookAntiqueGold
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BookEmerald
                ) {
                    Text(
                        text = "${prayer.totalRakats} Rakats Total",
                        style = MaterialTheme.typography.labelSmall,
                        color = BookGoldText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = BookAntiqueGold.copy(alpha = 0.35f))

        prayer.rakats.forEach { row ->
            val badgeBg = when (row.badge) {
                "F" -> Color(0xFF0A4733)
                "W" -> Color(0xFF6B2D3E)
                "SM" -> Color(0xFF9A6F18)
                "SGM" -> Color(0xFF285C68)
                else -> Color(0xFF53635A)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg,
                    modifier = Modifier.size(width = 40.dp, height = 28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${row.count} ${row.badge}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${row.count} ${row.category}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = BookInk
                    )
                    Text(
                        text = row.note,
                        style = MaterialTheme.typography.labelSmall,
                        color = BookInkMuted
                    )
                }
            }
        }

        HorizontalDivider(color = BookAntiqueGold.copy(alpha = 0.28f))
        RtlUrduText(text = prayer.summaryUrdu, fontSize = 13.5f, lineHeight = 31f)

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = BookEmeraldSoft,
            border = BorderStroke(0.7.dp, BookEmerald.copy(alpha = 0.25f))
        ) {
            Text(
                text = "School Note: ${prayer.schoolDifference}",
                style = MaterialTheme.typography.labelSmall,
                color = BookInkMuted,
                modifier = Modifier.padding(10.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            AskIslamicAiChip(
                label = "Ask AI about ${prayer.name}",
                onClick = { onAskAi(prayer.askAiPrompt) }
            )
        }
    }
}

@Composable
internal fun MasnoonDuaCard(
    dua: MasnoonDua,
    onAskAi: (String) -> Unit,
    isHighlighted: Boolean = false
) {
    IvoryBookCard(modifier = Modifier.testTag("dua_card_${dua.id}")) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = dua.occasion,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = BookEmerald
                )
                RtlUrduText(
                    text = dua.urduOccasion,
                    color = BookAntiqueGold,
                    fontSize = 13f,
                    lineHeight = 26f
                )
            }
            if (isHighlighted) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BookEmerald
                ) {
                    Text(
                        text = "Witr Wajib",
                        style = MaterialTheme.typography.labelSmall,
                        color = BookGoldText,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = BookEmeraldSoft
                ) {
                    Text(
                        text = dua.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = BookEmerald,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = BookAntiqueGold.copy(alpha = 0.35f))
        RtlArabicText(text = dua.arabicText, fontSize = 20f, lineHeight = 38f)

        Text(
            text = "Urdu Pronunciation / تلفظ",
            style = MaterialTheme.typography.labelSmall,
            color = BookAntiqueGold,
            fontWeight = FontWeight.Bold
        )
        RtlUrduText(text = dua.urduPronunciation, color = BookInk, fontSize = 13.5f, lineHeight = 31f)

        Text(
            text = "Urdu Translation / ترجمہ",
            style = MaterialTheme.typography.labelSmall,
            color = BookEmerald,
            fontWeight = FontWeight.Bold
        )
        RtlUrduText(text = dua.urduTranslation, color = BookInkMuted, fontSize = 13.5f, lineHeight = 31f)

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Verified,
                contentDescription = null,
                tint = BookEmerald,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = dua.reference,
                style = MaterialTheme.typography.labelSmall,
                color = BookEmerald,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CopyTextChip(
                textToCopy = "${dua.occasion} (${dua.urduOccasion})\n\n${dua.arabicText}\n\n${dua.urduPronunciation}\n\n${dua.urduTranslation}\n\nReference: ${dua.reference}",
                clipTitle = dua.occasion
            )
            AskIslamicAiChip(
                label = "Ask AI",
                onClick = { onAskAi("Explain the meaning, virtues, and Hadith reference of ${dua.occasion}.") }
            )
        }
    }
}

@Composable
internal fun NamazLessonSection(
    lessons: List<NamazLesson>,
    selectedLessonIndex: Int,
    completedSteps: Set<Int>,
    onSelectLesson: (Int) -> Unit,
    onToggleComplete: (Int) -> Unit,
    onAskAi: (String) -> Unit
) {
    val safeIndex = selectedLessonIndex.coerceIn(0, lessons.lastIndex)
    val lesson = lessons[safeIndex]
    val isCompleted = completedSteps.contains(lesson.stepNumber)
    val progress = completedSteps.size.toFloat() / lessons.size.toFloat()

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Progress Card
        IvoryBookCard(modifier = Modifier.testTag("namaz_learning_progress_card")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Namaz Learning Progress",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = BookEmerald
                )
                Text(
                    text = "${completedSteps.size}/${lessons.size} Completed",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = BookAntiqueGold
                )
            }
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(50)),
                color = BookEmerald,
                trackColor = BookAntiqueGold.copy(alpha = 0.25f)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                lessons.forEachIndexed { idx, item ->
                    val done = completedSteps.contains(item.stepNumber)
                    val active = idx == safeIndex
                    Surface(
                        onClick = { onSelectLesson(idx) },
                        shape = CircleShape,
                        color = when {
                            active -> BookEmerald
                            done -> BookAntiqueGold.copy(alpha = 0.25f)
                            else -> Color.White.copy(alpha = 0.7f)
                        },
                        border = BorderStroke(
                            width = if (active) 1.5.dp else 1.dp,
                            color = if (active || done) BookAntiqueGold else BookEmerald.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(40.dp)
                            .testTag("namaz_lesson_step_${item.stepNumber}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (done && !active) "✓" else "${item.stepNumber}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (active) BookGoldText else BookEmerald
                            )
                        }
                    }
                }
            }
        }

        // Active Lesson Card
        IvoryBookCard(modifier = Modifier.testTag("namaz_active_lesson_card")) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "STEP ${lesson.stepNumber} OF ${lessons.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BookAntiqueGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = lesson.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BookEmerald
                    )
                    RtlUrduText(
                        text = lesson.urduTitle,
                        color = BookInkMuted,
                        fontSize = 13.5f,
                        lineHeight = 28f
                    )
                }
            }

            PrayerPostureIllustration(
                posture = lesson.posture,
                label = "${lesson.stepNumber}. ${lesson.posture.name.lowercase().replaceFirstChar { it.uppercase() }}"
            )

            RtlArabicText(text = lesson.arabicRecitation, fontSize = 21f, lineHeight = 38f)

            Text(
                text = "Urdu Pronunciation / تلفظ",
                style = MaterialTheme.typography.labelSmall,
                color = BookAntiqueGold,
                fontWeight = FontWeight.Bold
            )
            RtlUrduText(text = lesson.urduPronunciation, fontSize = 13.5f, lineHeight = 31f)

            Text(
                text = "Meaning & Guidance / ترجمہ",
                style = MaterialTheme.typography.labelSmall,
                color = BookEmerald,
                fontWeight = FontWeight.Bold
            )
            RtlUrduText(text = lesson.urduTranslation, color = BookInkMuted, fontSize = 13.5f, lineHeight = 31f)

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BookEmeraldSoft,
                border = BorderStroke(0.7.dp, BookEmerald.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Rakat Guide: ${lesson.rakatInstruction}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BookInk
                    )
                    Text(
                        text = "School Note: ${lesson.schoolNote}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BookInkMuted
                    )
                }
            }

            // Mark Complete Toggle
            Surface(
                onClick = { onToggleComplete(lesson.stepNumber) },
                shape = RoundedCornerShape(14.dp),
                color = if (isCompleted) BookEmerald else Color.White.copy(alpha = 0.78f),
                border = BorderStroke(1.2.dp, if (isCompleted) BookAntiqueGold else BookEmerald.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("namaz_mark_complete_btn")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp, horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (isCompleted) BookGoldText else BookEmerald,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isCompleted) "Lesson Completed (Tap to Undo)" else "Mark Step ${lesson.stepNumber} Complete",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isCompleted) BookGoldText else BookEmerald,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Previous / Next buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { if (safeIndex > 0) onSelectLesson(safeIndex - 1) },
                    enabled = safeIndex > 0,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BookEmeraldSoft,
                        contentColor = BookEmerald
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("namaz_prev_lesson")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Previous", fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { if (safeIndex < lessons.lastIndex) onSelectLesson(safeIndex + 1) },
                    enabled = safeIndex < lessons.lastIndex,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldMid,
                        contentColor = BookGoldText
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("namaz_next_lesson")
                ) {
                    Text("Next", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(17.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                AskIslamicAiChip(
                    label = "Ask AI about this step",
                    onClick = { onAskAi(lesson.askAiPrompt) }
                )
            }
        }
    }
}

@Composable
internal fun WuduAndGhuslSection(
    steps: List<WuduStep>,
    wuduInvalidators: List<String>,
    ghuslFardList: List<String>,
    onAskAi: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        IvoryBookCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Complete Wudu Method",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = BookEmerald
                    )
                    Text(
                        text = "8 Steps · Fard & Sunnah Clearly Marked",
                        style = MaterialTheme.typography.labelSmall,
                        color = BookInkMuted
                    )
                }
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = "طریقۂ وضو",
                        fontFamily = UrduNastaliqFont,
                        fontSize = 14.sp,
                        lineHeight = 28.sp,
                        color = BookAntiqueGold
                    )
                }
            }
            HorizontalDivider(color = BookAntiqueGold.copy(alpha = 0.35f))

            steps.forEach { step ->
                val isFard = step.classification.equals("Fard", ignoreCase = true)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(if (isFard) BookEmerald else BookAntiqueGold.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${step.number}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isFard) BookGoldText else BookEmerald
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = step.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = BookInk,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isFard) BookEmerald else BookEmeraldSoft
                            ) {
                                Text(
                                    text = "${step.classification} · ${step.repeatCount}",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isFard) BookGoldText else BookEmerald,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = step.instruction,
                            style = MaterialTheme.typography.bodySmall,
                            color = BookInkMuted
                        )
                        RtlUrduText(
                            text = step.urduInstruction,
                            color = BookInk,
                            fontSize = 13f,
                            lineHeight = 29f
                        )
                    }
                }
                if (step.number != steps.size) {
                    HorizontalDivider(color = BookAntiqueGold.copy(alpha = 0.2f))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                AskIslamicAiChip(
                    label = "Ask AI about Wudu",
                    onClick = { onAskAi("What are the obligatory acts of Wudu and what breaks it?") }
                )
            }
        }

        IvoryBookCard(modifier = Modifier.testTag("namaz_wudu_invalidators_card")) {
            Text(
                text = "Things That Invalidate Wudu (Nawaqis)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BookEmerald
            )
            RtlUrduText(
                text = "وضو توڑنے والی چیزیں",
                color = BookAntiqueGold,
                fontSize = 14f,
                lineHeight = 28f
            )
            HorizontalDivider(color = BookAntiqueGold.copy(alpha = 0.35f))
            wuduInvalidators.forEachIndexed { idx, item ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Text(
                        text = "${idx + 1}.",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = BookAntiqueGold
                    )
                    Text(
                        text = item,
                        style = MaterialTheme.typography.bodyMedium,
                        color = BookInk,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BookEmeraldSoft,
                border = BorderStroke(0.7.dp, BookEmerald.copy(alpha = 0.25f))
            ) {
                Text(
                    text = "School Note: In Shafi'i, Maliki, and Hanbali schools, flowing blood, vomiting, and audible laughter do not break Wudu (laughter still breaks Salah). Hanafi Fiqh treats all listed items above as invalidators.",
                    style = MaterialTheme.typography.labelSmall,
                    color = BookInkMuted,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                AskIslamicAiChip(
                    label = "Ask AI about Wudu rules",
                    onClick = { onAskAi("What things invalidate Wudu in Hanafi vs Shafi'i Fiqh?") }
                )
            }
        }

        IvoryBookCard(modifier = Modifier.testTag("namaz_ghusl_card")) {
            Text(
                text = "Ghusl — 3 Obligatory Acts (Hanafi Fard)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BookEmerald
            )
            RtlUrduText(
                text = "غسل کے تین فرائض",
                color = BookAntiqueGold,
                fontSize = 14f,
                lineHeight = 28f
            )
            HorizontalDivider(color = BookAntiqueGold.copy(alpha = 0.35f))
            ghuslFardList.forEach { item ->
                Text(
                    text = item,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BookInk
                )
            }
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = BookEmeraldSoft,
                border = BorderStroke(0.7.dp, BookEmerald.copy(alpha = 0.25f))
            ) {
                Text(
                    text = "School Note: Shafi'i, Maliki, and Hanbali schools require intention (Niyyah) and classify mouth/nose rinsing differently. Consult a scholar for personal rulings.",
                    style = MaterialTheme.typography.labelSmall,
                    color = BookInkMuted,
                    modifier = Modifier.padding(10.dp)
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                AskIslamicAiChip(
                    label = "Ask AI about Ghusl",
                    onClick = { onAskAi("Explain the Fard and Sunnah method of Ghusl across Islamic schools.") }
                )
            }
        }
    }
}

@Composable
internal fun PrayerCategoriesCard(
    categories: List<PrayerCategoryInfo>,
    onAskAi: (String) -> Unit
) {
    IvoryBookCard(modifier = Modifier.testTag("namaz_prayer_categories_card")) {
        Text(
            text = "Prayer Categories (Fard, Wajib, Sunnah, Nafl, Witr)",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = BookEmerald
        )
        RtlUrduText(
            text = "نماز کی اقسام — فرض، واجب، سنت، نفل اور وتر",
            color = BookAntiqueGold,
            fontSize = 13.5f,
            lineHeight = 28f
        )
        HorizontalDivider(color = BookAntiqueGold.copy(alpha = 0.35f))
        categories.forEach { cat ->
            val badgeBg = when (cat.badge) {
                "F" -> Color(0xFF0A4733)
                "W" -> Color(0xFF6B2D3E)
                "SM" -> Color(0xFF9A6F18)
                "SGM" -> Color(0xFF285C68)
                else -> Color(0xFF53635A)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = badgeBg,
                    modifier = Modifier.size(width = 40.dp, height = 28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = cat.badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "${cat.name} · ${cat.urduName}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = BookInk
                    )
                    Text(
                        text = cat.ruling,
                        style = MaterialTheme.typography.bodySmall,
                        color = BookInkMuted
                    )
                    Text(
                        text = "Examples: ${cat.example}",
                        style = MaterialTheme.typography.labelSmall,
                        color = BookEmerald
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            AskIslamicAiChip(
                label = "Ask AI about categories",
                onClick = { onAskAi("What is the difference between Fard, Wajib, Sunnah Muakkadah, Sunnah Ghair Muakkadah, Nafl, and Witr?") }
            )
        }
    }
}

@Composable
internal fun NamazRuleGroupCard(
    group: NamazRuleGroup,
    onAskAi: (String) -> Unit
) {
    IvoryBookCard(modifier = Modifier.testTag("namaz_rule_${group.category.lowercase()}")) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = group.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = BookEmerald
            )
            RtlUrduText(
                text = group.urduTitle,
                color = BookAntiqueGold,
                fontSize = 13.5f,
                lineHeight = 27f
            )
        }
        HorizontalDivider(color = BookAntiqueGold.copy(alpha = 0.35f))
        group.items.forEachIndexed { idx, bullet ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "${idx + 1}.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = BookAntiqueGold
                )
                Text(
                    text = bullet,
                    style = MaterialTheme.typography.bodyMedium,
                    color = BookInk,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = BookEmeraldSoft,
            border = BorderStroke(0.7.dp, BookEmerald.copy(alpha = 0.25f))
        ) {
            Text(
                text = "Note: ${group.schoolNote}",
                style = MaterialTheme.typography.labelSmall,
                color = BookInkMuted,
                modifier = Modifier.padding(10.dp)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            AskIslamicAiChip(
                label = "Ask AI",
                onClick = { onAskAi("Explain the ${group.title} in detail according to Hanafi and other schools.") }
            )
        }
    }
}

@Composable
internal fun DuasFilterHeader(
    query: String,
    selectedCategory: String,
    categories: List<String>,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("namaz_duas_search"),
            placeholder = { Text("Search 18 Masnoon Duas...") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search Duas",
                    tint = BookGoldText
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BookAntiqueGold,
                unfocusedBorderColor = BookAntiqueGold.copy(alpha = 0.45f),
                focusedContainerColor = Color(0xFF101914),
                unfocusedContainerColor = Color(0xFF101914),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { cat ->
                val active = cat == selectedCategory
                Surface(
                    onClick = { onSelectCategory(cat) },
                    shape = RoundedCornerShape(50),
                    color = if (active) EmeraldMid else Color(0xFF121B16),
                    border = BorderStroke(1.dp, if (active) BookAntiqueGold else BookAntiqueGold.copy(alpha = 0.35f)),
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(
                        text = cat,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) BookGoldText else Color(0xFFD5E3DA),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}
