package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.AudioPlaybackState
import com.example.data.model.HadithBook
import com.example.data.model.PrayerSchedule
import com.example.data.model.Reciter
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.UrduNastaliqFont
import com.example.ui.theme.GoldText
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.PlayfairDisplay
import com.example.ui.theme.SapphireBottom
import com.example.ui.theme.SapphireMid
import com.example.ui.theme.SapphireTop
import kotlin.math.cos
import kotlin.math.sin

enum class MainTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Filled.Home, Icons.Outlined.Home),
    QURAN("quran", "Quran", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    RECITERS("reciters", "Reciters", Icons.Filled.RecordVoiceOver, Icons.Outlined.RecordVoiceOver),
    BOOKS("books", "Books", Icons.Filled.MenuBook, Icons.Outlined.MenuBook),
    SETTINGS("settings", "Settings", Icons.Filled.Settings, Icons.Outlined.Settings)
}

@Composable
fun SakinahBrandMark(modifier: Modifier = Modifier) {
    val gold = LocalSakinahColors.current.gold
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Image(
            painter = painterResource(id = R.drawable.noor_premium_logo_1797614373796),
            contentDescription = "Noor-ul-Hadayah Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .border(1.2.dp, gold.copy(alpha = 0.72f), RoundedCornerShape(12.dp))
        )
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = "NOOR-UL-HADAYAH",
                fontFamily = PlayfairDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 0.6.sp,
                color = gold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "نُورُ الْهِدَايَة · Quran & Hadith",
                fontFamily = AmiriFont,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GoldPlusBadge(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = LocalSakinahColors.current.goldSoft.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, LocalSakinahColors.current.gold.copy(alpha = 0.55f)),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("plus_badge_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.AutoAwesome,
                contentDescription = "Noor-ul-Hadayah Plus",
                tint = LocalSakinahColors.current.gold,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "PLUS",
                style = MaterialTheme.typography.labelMedium,
                color = LocalSakinahColors.current.gold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SakinahSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    val extras = LocalSakinahColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Search",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(extras.gold),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (query.isNotEmpty() && trailing == null) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear search",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            trailing?.invoke()
        }
    }
}

@Composable
fun ReciterAvatar(
    reciter: Reciter,
    size: Dp,
    isCircular: Boolean = true,
    modifier: Modifier = Modifier
) {
    val shape = if (isCircular) CircleShape else RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        reciter.accentColor.copy(alpha = 0.95f),
                        reciter.accentColor.copy(alpha = 0.45f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = GoldPrimary.copy(alpha = 0.35f),
                shape = shape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = this.size.minDimension * 0.44f
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = radius,
                style = Stroke(width = 1.5f)
            )
            drawCircle(
                color = GoldPrimary.copy(alpha = 0.14f),
                radius = radius * 0.78f,
                style = Stroke(width = 1f)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = reciter.initials,
                fontFamily = PlayfairDisplay,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.3f).sp,
                color = Color.White
            )
        }
        if (!reciter.imageUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(reciter.imageUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = reciter.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(shape)
            )
        }
    }
}

@Composable
fun PrayerHeroCard(
    schedule: PrayerSchedule,
    onLocationClick: () -> Unit,
    onScheduleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mainTimeline = schedule.prayers.filter { it.name != "Sunrise" }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("prayer_hero_card"),
        shape = RoundedCornerShape(24.dp),
        color = SapphireBottom,
        border = BorderStroke(1.dp, Color(0xFF2B3F72).copy(alpha = 0.7f)),
        shadowElevation = 6.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SapphireTop, SapphireMid, SapphireBottom)
                    )
                )
        ) {
            // Subtle starry night-sky Canvas backdrop
            Canvas(
                modifier = Modifier
                    .matchParentSize()
            ) {
                val stars = listOf(
                    Offset(0.12f, 0.18f) to 1.8f,
                    Offset(0.28f, 0.10f) to 1.4f,
                    Offset(0.45f, 0.22f) to 2.0f,
                    Offset(0.62f, 0.12f) to 1.5f,
                    Offset(0.84f, 0.20f) to 1.6f,
                    Offset(0.75f, 0.44f) to 1.2f,
                    Offset(0.22f, 0.56f) to 1.2f,
                    Offset(0.91f, 0.34f) to 1.8f
                )
                stars.forEach { (norm, r) ->
                    drawCircle(
                        color = GoldText.copy(alpha = 0.35f),
                        radius = r * density,
                        center = Offset(size.width * norm.x, size.height * norm.y)
                    )
                }
                // Soft ambient radial glow behind countdown ring
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            GoldPrimary.copy(alpha = 0.16f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.80f, size.height * 0.38f),
                        radius = size.width * 0.28f
                    ),
                    center = Offset(size.width * 0.80f, size.height * 0.38f),
                    radius = size.width * 0.28f
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                // Top Row: Location chip + Hijri date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onLocationClick,
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("location_chip")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = "Change city",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = schedule.cityName,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.End) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NightsStay,
                                contentDescription = "Hijri date",
                                tint = GoldText,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = schedule.hijriDate,
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                        if (schedule.gregorianDate.isNotBlank()) {
                            Text(
                                text = if (schedule.localTimeText.isNotBlank()) {
                                    "${schedule.gregorianDate} · ${schedule.localTimeText}"
                                } else {
                                    schedule.gregorianDate
                                },
                                fontSize = 10.sp,
                                color = Color.White.copy(alpha = 0.68f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Main Next Prayer + Circular Countdown Ring
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = schedule.nextPrayer.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = schedule.nextPrayer.arabicName,
                                fontFamily = AmiriFont,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = GoldText
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = schedule.nextPrayer.time12,
                            style = MaterialTheme.typography.displayLarge,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(LocalSakinahColors.current.emerald)
                            )
                            Text(
                                text = schedule.currentPrayerLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB5EED6)
                            )
                        }
                    }

                    // Circular Countdown Gauge
                    Box(
                        modifier = Modifier.size(92.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 5.dp.toPx()
                            drawArc(
                                color = Color.White.copy(alpha = 0.14f),
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                                topLeft = Offset(stroke / 2, stroke / 2),
                                size = Size(size.width - stroke, size.height - stroke)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(GoldPrimary, GoldDeep, GoldText, GoldPrimary)
                                ),
                                startAngle = -90f,
                                sweepAngle = 360f * schedule.progressFraction,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round),
                                topLeft = Offset(stroke / 2, stroke / 2),
                                size = Size(size.width - stroke, size.height - stroke)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.WbTwilight,
                                contentDescription = null,
                                tint = GoldText,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = schedule.countdownText,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "left",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Horizontal Prayer Timeline Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    mainTimeline.forEach { prayer ->
                        val icon = when (prayer.name) {
                            "Fajr" -> Icons.Rounded.WbTwilight
                            "Dhuhr", "Jumu'ah" -> Icons.Rounded.WbSunny
                            "Asr" -> Icons.Rounded.WbSunny
                            "Maghrib" -> Icons.Rounded.WbTwilight
                            else -> Icons.Rounded.Bedtime
                        }
                        val tint = if (prayer.isNext) GoldText else Color.White.copy(alpha = 0.72f)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = prayer.name,
                                tint = tint,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(
                                        if (prayer.isNext) GoldPrimary else Color.White.copy(alpha = 0.22f)
                                    )
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = prayer.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (prayer.isNext) GoldText else Color.White.copy(alpha = 0.85f),
                                fontWeight = if (prayer.isNext) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                            Text(
                                text = prayer.time12.replace(" ", ""),
                                fontSize = 9.sp,
                                color = if (prayer.isNext) Color.White else Color.White.copy(alpha = 0.65f),
                                maxLines = 1
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onScheduleClick() }
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("full_schedule_link"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Full prayer schedule ›",
                        style = MaterialTheme.typography.labelMedium,
                        color = GoldText
                    )
                }
            }
        }
    }
}

@Composable
fun HadithBookCover(
    book: HadithBook,
    modifier: Modifier = Modifier,
    showDownloadBadge: Boolean = false,
    isOfflineReady: Boolean = false
) {
    Box(
        modifier = modifier
            .aspectRatio(0.76f)
            .clip(RoundedCornerShape(14.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        book.coverColor.copy(alpha = 0.92f),
                        book.coverColor,
                        book.coverColor.copy(alpha = 0.78f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = book.accentGold.copy(alpha = 0.4f),
                shape = RoundedCornerShape(14.dp)
            )
    ) {
        // Hardcover spine + double gold border + Islamic 8-point star Rub el Hizb
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spineW = size.width * 0.06f
            drawRect(
                color = Color.Black.copy(alpha = 0.25f),
                topLeft = Offset.Zero,
                size = Size(spineW, size.height)
            )
            val pad = size.width * 0.08f
            drawRoundRect(
                color = book.accentGold.copy(alpha = 0.45f),
                topLeft = Offset(pad, pad),
                size = Size(size.width - pad * 2, size.height - pad * 2),
                cornerRadius = CornerRadius(10f, 10f),
                style = Stroke(width = 1.4f)
            )
            // 8-point geometric star center emblem
            val cx = size.width * 0.52f
            val cy = size.height * 0.52f
            val outer = size.width * 0.29f
            val inner = outer * 0.71f
            val path1 = Path()
            val path2 = Path()
            for (i in 0 until 4) {
                val a1 = Math.toRadians((i * 90).toDouble())
                val a2 = Math.toRadians((i * 90 + 45).toDouble())
                val x1 = cx + outer * cos(a1).toFloat()
                val y1 = cy + outer * sin(a1).toFloat()
                val x2 = cx + inner * cos(a2).toFloat()
                val y2 = cy + inner * sin(a2).toFloat()
                if (i == 0) {
                    path1.moveTo(x1, y1)
                    path2.moveTo(x2, y2)
                } else {
                    path1.lineTo(x1, y1)
                    path2.lineTo(x2, y2)
                }
            }
            path1.close()
            path2.close()
            drawPath(path1, color = book.accentGold.copy(alpha = 0.35f), style = Stroke(1.6f))
            drawPath(path2, color = book.accentGold.copy(alpha = 0.35f), style = Stroke(1.6f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(modifier = Modifier.width(18.dp))
                Text(
                    text = book.badge,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    color = Color.White.copy(alpha = 0.78f)
                )
                if (showDownloadBadge) {
                    Icon(
                        imageVector = if (isOfflineReady) Icons.Rounded.OfflinePin else Icons.Rounded.Download,
                        contentDescription = if (isOfflineReady) "Available offline" else "Download for offline",
                        tint = if (isOfflineReady) Color(0xFF9DF0C8) else Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(15.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.width(18.dp))
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = book.arabicTitle,
                        fontFamily = AmiriFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = GoldText,
                        textAlign = TextAlign.Center,
                        lineHeight = 26.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
                if (book.urduTitle.isNotBlank() && book.urduTitle != book.arabicTitle) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = book.urduTitle,
                            fontFamily = UrduNastaliqFont,
                            fontSize = 11.sp,
                            lineHeight = 20.sp,
                            color = Color(0xFFE7F0EA),
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = book.author,
                fontSize = 9.5.sp,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun MiniAudioPlayerBar(
    audioState: AudioPlaybackState,
    onExpand: () -> Unit,
    onPlayPause: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val surah = audioState.currentSurah ?: return
    val reciter = audioState.currentReciter ?: return
    val extras = LocalSakinahColors.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .clickable { onExpand() }
            .testTag("mini_player_bar"),
        shape = RoundedCornerShape(16.dp),
        color = if (extras.isDark) Color(0xFF151B24) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.28f)),
        shadowElevation = 8.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ReciterAvatar(reciter = reciter, size = 40.dp, isCircular = true)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${surah.number}. ${surah.englishName} (${surah.arabicName})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = audioState.errorMessage ?: reciter.name,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (audioState.errorMessage != null) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier.testTag("mini_player_play_pause")
                ) {
                    if (audioState.isBuffering) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = extras.gold,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = if (audioState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (audioState.isPlaying) "Pause" else "Play",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("mini_player_close")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close player",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            if (audioState.durationMs > 0L) {
                val fraction = (audioState.currentPositionMs.toFloat() / audioState.durationMs.toFloat()).coerceIn(0f, 1f)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(extras.cardBorder)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction)
                            .height(2.dp)
                            .background(extras.gold)
                    )
                }
            }
        }
    }
}

@Composable
fun SakinahBottomNavBar(
    currentTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalSakinahColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = extras.navBarBg,
        tonalElevation = 4.dp
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(color = extras.cardBorder.copy(alpha = 0.7f), thickness = 0.8.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val tint = if (selected) extras.gold else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTab(tab) }
                            .padding(vertical = 6.dp)
                            .testTag("nav_${tab.route}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (selected) extras.goldSoft.copy(alpha = 0.55f) else Color.Transparent)
                                .padding(horizontal = 14.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
