package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.data.local.DailyIslamicKnowledgeCatalog
import com.example.data.local.DailyKnowledgeItem
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldMid
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.UrduNastaliqFont

private enum class DailyKnowledgeTab(val label: String) {
    TODAY("Today"),
    MORNING("Morning Azkar"),
    EVENING("Evening Azkar")
}

@Composable
fun DailyKnowledgeScreen(
    streakDays: Int,
    completedToday: Boolean,
    reminderEnabled: Boolean,
    onMarkCompletedToday: () -> Unit,
    onToggleReminder: (Boolean) -> Unit,
    onAskAi: (String) -> Unit,
    onBack: () -> Unit,
    contentPadding: PaddingValues
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val extras = LocalSakinahColors.current
    var selectedTab by remember { mutableStateOf(DailyKnowledgeTab.TODAY) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleReminder(true)
            Toast.makeText(context, "Daily learning reminder enabled (8:30 AM)", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Notification permission is required for reminders.", Toast.LENGTH_SHORT).show()
        }
    }

    val todayItems = remember {
        listOf(
            DailyIslamicKnowledgeCatalog.dailyAyah(),
            DailyIslamicKnowledgeCatalog.dailyHadith(),
            DailyIslamicKnowledgeCatalog.dailyDua(),
            DailyIslamicKnowledgeCatalog.dailyLesson()
        )
    }

    val visibleItems = when (selectedTab) {
        DailyKnowledgeTab.TODAY -> todayItems
        DailyKnowledgeTab.MORNING -> DailyIslamicKnowledgeCatalog.morningAzkar
        DailyKnowledgeTab.EVENING -> DailyIslamicKnowledgeCatalog.eveningAzkar
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                top = contentPadding.calculateTopPadding(),
                bottom = contentPadding.calculateBottomPadding()
            )
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("daily_knowledge_back")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Daily Islamic Knowledge",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Verified Quran, Hadith, Duas & Azkar",
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.gold
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Streak & Reminder Hero Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = EmeraldDeep,
                    border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(EmeraldDeep, EmeraldMid.copy(alpha = 0.85f))))
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.25f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalFireDepartment,
                                        contentDescription = "Learning streak",
                                        tint = Color(0xFFF7D674),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "$streakDays-Day Learning Streak",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFF7E09C)
                                    )
                                    Text(
                                        text = if (completedToday) "Completed for today — MashaAllah!" else "Read today's knowledge to build your streak.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFD9EFE3)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = {
                                    if (!completedToday) {
                                        onMarkCompletedToday()
                                        Toast.makeText(context, "Daily learning recorded!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (completedToday) Color(0xFF1A5A43) else Color(0xFFE7C46A),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("daily_knowledge_mark_done")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = if (completedToday) Color(0xFF9EE5C3) else EmeraldDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (completedToday) "Completed Today" else "Complete Today",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (completedToday) Color(0xFFD9EFE3) else EmeraldDeep
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = Color(0xFFF7D674),
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "Daily Learning Reminder",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Gentle reminder around 8:30 AM",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD9EFE3)
                                    )
                                }
                            }
                            Switch(
                                checked = reminderEnabled,
                                onCheckedChange = { wantEnabled ->
                                    if (wantEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        onToggleReminder(wantEnabled)
                                    }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = EmeraldDeep,
                                    checkedTrackColor = Color(0xFFE7C46A)
                                ),
                                modifier = Modifier.testTag("daily_knowledge_reminder_switch")
                            )
                        }
                    }
                }
            }

            // Tab Chips
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(DailyKnowledgeTab.entries) { tab ->
                        val selected = tab == selectedTab
                        FilterChip(
                            selected = selected,
                            onClick = { selectedTab = tab },
                            leadingIcon = {
                                when (tab) {
                                    DailyKnowledgeTab.TODAY -> Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(16.dp))
                                    DailyKnowledgeTab.MORNING -> Icon(Icons.Rounded.WbSunny, null, modifier = Modifier.size(16.dp))
                                    DailyKnowledgeTab.EVENING -> Icon(Icons.Rounded.NightsStay, null, modifier = Modifier.size(16.dp))
                                }
                            },
                            label = { Text(tab.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldMid,
                                selectedLabelColor = Color(0xFFF5D882),
                                selectedLeadingIconColor = Color(0xFFF5D882)
                            ),
                            modifier = Modifier.testTag("daily_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }

            items(visibleItems, key = { it.id }) { item ->
                DailyKnowledgeCard(
                    item = item,
                    onCopy = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(
                            ClipData.newPlainText(item.title, DailyIslamicKnowledgeCatalog.formatShareCard(item))
                        )
                        Toast.makeText(context, "Copied with reference", Toast.LENGTH_SHORT).show()
                    },
                    onShare = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, DailyIslamicKnowledgeCatalog.formatShareCard(item))
                        }
                        context.startActivity(Intent.createChooser(intent, "Share ${item.category}"))
                    },
                    onAskAi = { onAskAi(item.askAiPrompt) }
                )
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun DailyKnowledgeCard(
    item: DailyKnowledgeItem,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onAskAi: () -> Unit
) {
    val extras = LocalSakinahColors.current
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = extras.goldSoft
                ) {
                    Text(
                        text = item.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = extras.gold,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (item.repeatLabel.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = EmeraldDeep
                    ) {
                        Text(
                            text = "Recite ${item.repeatLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF5D882),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Original Arabic Text
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extras.emeraldDeep.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = item.arabicText,
                        fontFamily = AmiriFont,
                        fontSize = 22.sp,
                        lineHeight = 40.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }

            // Urdu Translation
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(
                    text = item.urduTranslation,
                    fontFamily = UrduNastaliqFont,
                    fontSize = 14.sp,
                    lineHeight = 31.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // English Translation
            Text(
                text = item.englishTranslation,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider(color = extras.cardBorder)

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Verified,
                    contentDescription = null,
                    tint = EmeraldBright,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = buildString {
                        append(item.reference)
                        if (item.grading.isNotBlank()) append(" · ${item.grading}")
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldBright,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onAskAi,
                    shape = RoundedCornerShape(10.dp),
                    color = EmeraldMid,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFF5D882),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Ask AI",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFF5D882),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                IconButton(onClick = onCopy) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copy card",
                        tint = extras.gold
                    )
                }
                IconButton(onClick = onShare) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share card",
                        tint = extras.gold
                    )
                }
            }
        }
    }
}
