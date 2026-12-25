package com.example.ui.screens

import android.content.Intent
import com.example.BuildConfig
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import android.widget.Toast
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.example.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.AppPreferences
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LocalSakinahColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    preferences: AppPreferences,
    onSelectThemeMode: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectAudioQuality: (String) -> Unit,
    onToggleSurahReminders: (Boolean) -> Unit,
    onOpenPlusSheet: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onReplayTasbeehUnlock: () -> Unit,
    onClearAiHistory: () -> Unit = {},
    onClearHadithCache: () -> Unit = {},
    contentPadding: PaddingValues
) {
    val context = LocalContext.current
    val extras = LocalSakinahColors.current
    var showAppearanceSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }
    var showQualitySheet by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showSecurityDialog by remember { mutableStateOf(false) }

    val appearanceIcon = when (preferences.themeMode) {
        "Night" -> Icons.Rounded.DarkMode
        "Day" -> Icons.Rounded.LightMode
        else -> Icons.Rounded.BrightnessAuto
    }

    val languageDisplay = when {
        preferences.language.contains("Urdu") || preferences.language == "اردو" -> "اردو"
        preferences.language.contains("Arabic") || preferences.language == "العربية" -> "العربية"
        else -> "English"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        // Sakinah Plus Banner
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenPlusSheet() }
                    .testTag("settings_plus_banner"),
                shape = RoundedCornerShape(22.dp),
                color = EmeraldDeep,
                border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(EmeraldDeep, Color(0xFF102A24))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.noor_premium_logo_1797614373796),
                        contentDescription = "Noor-ul-Hadayah Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NOOR-UL-HADAYAH",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                        Text(
                            text = "Quran & Hadith · Plus",
                            style = MaterialTheme.typography.labelSmall,
                            color = extras.gold,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White
                    ) {
                        Text(
                            text = "EXPLORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF0E171D),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Group 1: Appearance & App language (matching grouped card style)
        item {
            SettingsGroupCard {
                GroupedSettingsRow(
                    icon = appearanceIcon,
                    title = "Appearance",
                    trailingValue = preferences.themeMode,
                    isPicker = true,
                    onClick = { showAppearanceSheet = true },
                    testTag = "settings_appearance"
                )
                HorizontalDivider(
                    color = extras.cardBorder.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                GroupedSettingsRow(
                    icon = Icons.Rounded.Language,
                    title = "App language",
                    trailingValue = languageDisplay,
                    isPicker = true,
                    onClick = { showLanguageSheet = true },
                    testTag = "settings_language"
                )
            }
        }

        // Section: Audio & Playback
        item { SectionHeader("Audio & Playback") }
        item {
            SettingsGroupCard {
                GroupedSettingsRow(
                    icon = Icons.Rounded.GraphicEq,
                    title = "Audio Quality",
                    trailingValue = preferences.audioQuality,
                    isPicker = true,
                    onClick = { showQualitySheet = true },
                    testTag = "settings_audio_quality"
                )
                HorizontalDivider(
                    color = extras.cardBorder.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SettingsIconBadge(Icons.Rounded.Notifications)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Surah reminders",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = preferences.surahRemindersEnabled,
                        onCheckedChange = onToggleSurahReminders,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = EmeraldBright,
                            checkedBorderColor = EmeraldBright
                        )
                    )
                }
            }
        }

        // Section: Feedback & Support
        item { SectionHeader("Feedback & Support") }
        item {
            SettingsGroupCard {
                GroupedSettingsRow(
                    icon = Icons.Rounded.Share,
                    title = "Share Noor-ul-Hadayah",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "Discover Noor-ul-Hadayah — read, listen, learn, and practice with Quran recitation, prayer times, Qibla compass, and authentic Hadith."
                            )
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Noor-ul-Hadayah"))
                    }
                )
                HorizontalDivider(
                    color = extras.cardBorder.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                GroupedSettingsRow(
                    icon = Icons.Rounded.BugReport,
                    title = "Report a Bug",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "message/rfc822"
                            putExtra(Intent.EXTRA_EMAIL, arrayOf("support@noorulhadayah.app"))
                            putExtra(Intent.EXTRA_SUBJECT, "Noor-ul-Hadayah Bug Report")
                        }
                        runCatching { context.startActivity(Intent.createChooser(intent, "Email Support")) }
                    }
                )
                HorizontalDivider(
                    color = extras.cardBorder.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                GroupedSettingsRow(
                    icon = Icons.Rounded.Lightbulb,
                    title = "Request New Feature",
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "message/rfc822"
                            putExtra(Intent.EXTRA_EMAIL, arrayOf("support@noorulhadayah.app"))
                            putExtra(Intent.EXTRA_SUBJECT, "Noor-ul-Hadayah Feature Idea")
                        }
                        runCatching { context.startActivity(Intent.createChooser(intent, "Email Suggestion")) }
                    }
                )
            }
        }

        // Section: About
        item { SectionHeader("About") }
        item {
            SettingsGroupCard {
                GroupedSettingsRow(
                    icon = Icons.Rounded.Policy,
                    title = "Privacy Policy",
                    onClick = onOpenPrivacy,
                    testTag = "settings_privacy"
                )
                HorizontalDivider(
                    color = extras.cardBorder.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                GroupedSettingsRow(
                    icon = Icons.Rounded.Description,
                    title = "Terms and Conditions",
                    onClick = onOpenTerms,
                    testTag = "settings_terms"
                )
                HorizontalDivider(
                    color = extras.cardBorder.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                GroupedSettingsRow(
                    icon = Icons.Rounded.TouchApp,
                    title = "7-Bead Physical Tasbeeh",
                    onClick = onReplayTasbeehUnlock,
                    testTag = "settings_physical_tasbeeh"
                )
                HorizontalDivider(
                    color = extras.cardBorder.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                GroupedSettingsRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Privacy & Security",
                    onClick = { showSecurityDialog = true },
                    testTag = "settings_security"
                )
                HorizontalDivider(
                    color = extras.cardBorder.copy(alpha = 0.65f),
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
                GroupedSettingsRow(
                    icon = Icons.Rounded.Info,
                    title = "About app",
                    onClick = { showAboutDialog = true },
                    testTag = "settings_about"
                )
            }
        }

        // Footer
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "NOOR-UL-HADAYAH",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Version ${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.bodySmall,
                    color = extras.subtleText
                )
            }
        }
    }

    // Appearance Modal Bottom Sheet (Night / Day / System)
    if (showAppearanceSheet) {
        OptionPickerBottomSheet(
            title = "Appearance",
            options = listOf("Night", "Day", "System"),
            selectedOption = preferences.themeMode,
            onSelect = { mode ->
                onSelectThemeMode(mode)
                showAppearanceSheet = false
            },
            onDismiss = { showAppearanceSheet = false },
            testTagPrefix = "appearance_option"
        )
    }

    // App Language Modal Bottom Sheet
    if (showLanguageSheet) {
        OptionPickerBottomSheet(
            title = "App language",
            options = listOf("English", "اردو", "العربية"),
            selectedOption = languageDisplay,
            onSelect = { lang ->
                onSelectLanguage(lang)
                showLanguageSheet = false
            },
            onDismiss = { showLanguageSheet = false },
            testTagPrefix = "language_option"
        )
    }

    // Audio Quality Modal Bottom Sheet
    if (showQualitySheet) {
        OptionPickerBottomSheet(
            title = "Audio Quality",
            options = listOf("Standard", "High (Studio HD)"),
            selectedOption = if (preferences.audioQuality.startsWith("High")) "High (Studio HD)" else "Standard",
            onSelect = { quality ->
                onSelectAudioQuality(quality)
                showQualitySheet = false
            },
            onDismiss = { showQualitySheet = false },
            testTagPrefix = "quality_option"
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.AutoAwesome, null, tint = extras.gold)
                    Text("About Noor-ul-Hadayah")
                }
            },
            text = {
                Text(
                    text = "Noor-ul-Hadayah (نُورُ الْهِدَايَة — Quran & Hadith) brings together Quran recitation from 18+ renowned reciters, live astronomical prayer timings, a real sensor Qibla compass, 9 classic Hadith collections, Hifz tracking, and a Digital Tasbih — read, listen, learn, and practice.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = extras.gold)
                }
            }
        )
    }

    if (showSecurityDialog) {
        val status = remember { com.example.security.AppSecurityGuard.inspectStatus(context) }
        AlertDialog(
            onDismissRequest = { showSecurityDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.VerifiedUser, null, tint = extras.emerald)
                    Text("Privacy & Security")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "• HTTPS / TLS 1.2+ enforced for all network traffic\n" +
                            "• Android Keystore AES-256-GCM ready for local secrets\n" +
                            "• No hardcoded API keys or third-party ad trackers\n" +
                            "• Build mode: ${if (status.isDebuggableBuild) "Debug / Preview" else "Hardened Release"}\n" +
                            "• Certificate SHA-256: ${status.signingCertSha256Prefix}\n" +
                            "• Blocked unsafe requests/inputs: ${status.blockedEventsCount}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    HorizontalDivider(color = extras.cardBorder)
                    Surface(
                        onClick = {
                            onClearAiHistory()
                            Toast.makeText(context, "AI chat history cleared", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_clear_ai_history")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, null, tint = extras.gold, modifier = Modifier.size(18.dp))
                            Text("Clear AI Chat History", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    Surface(
                        onClick = {
                            onClearHadithCache()
                            Toast.makeText(context, "Downloaded Hadith cache cleared", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_clear_hadith_cache")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, null, tint = extras.gold, modifier = Modifier.size(18.dp))
                            Text("Clear Downloaded Hadith Cache", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSecurityDialog = false }) {
                    Text("Close", color = extras.gold)
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun OptionPickerBottomSheet(
    title: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
    testTagPrefix: String
) {
    val extras = LocalSakinahColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 8.dp)
                    .width(40.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            options.forEach { option ->
                val isSelected = option == selectedOption
                Surface(
                    onClick = { onSelect(option) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) extras.goldSoft else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) extras.gold else extras.cardBorder.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("${testTagPrefix}_${option.lowercase().replace(" ", "_")}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onSurface
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(content: @Composable ColumnScope.() -> Unit) {
    val extras = LocalSakinahColors.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.cardBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth(), content = content)
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 6.dp, bottom = 0.dp, start = 4.dp)
    )
}

@Composable
private fun SettingsIconBadge(icon: ImageVector) {
    val extras = LocalSakinahColors.current
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(if (extras.isDark) Color(0xFF1D222B) else MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun GroupedSettingsRow(
    icon: ImageVector,
    title: String,
    trailingValue: String? = null,
    isPicker: Boolean = false,
    onClick: () -> Unit,
    testTag: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .let { if (testTag != null) it.testTag(testTag) else it },
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(icon)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        if (trailingValue != null) {
            Text(
                text = trailingValue,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Icon(
            imageVector = if (isPicker) Icons.Rounded.UnfoldMore else Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
