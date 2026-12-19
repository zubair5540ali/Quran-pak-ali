package com.example.ui.screens

import android.view.SoundEffectConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.tasbeeh.PhysicalTasbeehController
import com.example.ui.tasbeeh.RotatingDhikrCatalog
import com.example.ui.tasbeeh.RotatingDhikrItem
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.PlayfairDisplay
import com.example.ui.theme.PlusJakartaSans
import com.example.ui.theme.UrduNastaliqFont
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// Luxury Obsidian Black, Forest Green, Emerald & Antique Gold palette
private val ObsidianTop = Color(0xFF040705)
private val ObsidianEmeraldMid = Color(0xFF091B13)
private val ObsidianBottom = Color(0xFF030604)

private val ForestDeep = Color(0xFF062C1E)
private val ForestPrimary = Color(0xFF0E4A32)
private val ForestCard = Color(0xFF0C2218)
private val EmeraldGloss = Color(0xFF42CF94)
private val EmeraldBright = Color(0xFF1EB478)
private val EmeraldMid = Color(0xFF12704B)
private val EmeraldShade = Color(0xFF063A26)

private val GoldLight = Color(0xFFF6DF94)
private val GoldMid = Color(0xFFC99B38)
private val GoldDark = Color(0xFF815E17)
private val CreamText = Color(0xFFF5EFE0)
private val MutedGoldText = Color(0xFFD6BE7F)
private val CordShadow = Color(0xFF000000)

@Composable
fun PhysicalTasbeehScreen(
    dhikr: RotatingDhikrItem = RotatingDhikrCatalog.dhikrAt(0),
    initialCount: Int,
    soundEnabled: Boolean = true,
    onToggleSound: () -> Unit = {},
    onCountChanged: (Int) -> Unit,
    onCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    val controller = remember(dhikr.index) {
        PhysicalTasbeehController(initialCount.coerceIn(0, PhysicalTasbeehController.TOTAL_BEADS))
    }
    var displayedCount by remember(dhikr.index) { mutableIntStateOf(controller.completedCount) }
    var isCompleted by remember(dhikr.index) {
        mutableStateOf(controller.completedCount >= PhysicalTasbeehController.TOTAL_BEADS)
    }
    var completionDispatched by remember(dhikr.index) { mutableStateOf(false) }
    var activeBeadIndex by remember(dhikr.index) { mutableStateOf<Int?>(null) }

    // Individual Animatable progress [0f = waiting side, 1f = counted side] for ALL 7 beads
    val beadProgresses = remember(dhikr.index) {
        List(PhysicalTasbeehController.TOTAL_BEADS) { idx ->
            Animatable(if (idx < controller.completedCount) 1f else 0f)
        }
    }
    // Individual rotational roll angle (degrees) for each bead so every bead visibly rotates
    val beadRotations = remember(dhikr.index) {
        List(PhysicalTasbeehController.TOTAL_BEADS) { idx ->
            Animatable(if (idx < controller.completedCount) 360f else 0f)
        }
    }
    // Damped pendulum swing angle for the golden silk tassel
    val tasselSwingDeg = remember(dhikr.index) { Animatable(0f) }
    // Soft expanding golden completion halo
    val completionHalo = remember(dhikr.index) { Animatable(0f) }
    val completionShimmer = remember(dhikr.index) { Animatable(0f) }

    // Restore progress from ViewModel safely across screen recreation without duplicate counting
    LaunchedEffect(initialCount, dhikr.index) {
        if (!controller.isAnimating && initialCount > controller.completedCount) {
            controller.restoreCount(initialCount)
            displayedCount = controller.completedCount
            beadProgresses.forEachIndexed { idx, anim ->
                anim.snapTo(if (idx < controller.completedCount) 1f else 0f)
            }
            beadRotations.forEachIndexed { idx, anim ->
                anim.snapTo(if (idx < controller.completedCount) 360f else 0f)
            }
            if (controller.completedCount >= PhysicalTasbeehController.TOTAL_BEADS && !completionDispatched) {
                isCompleted = true
                completionDispatched = true
                completionHalo.snapTo(1f)
                completionShimmer.snapTo(1f)
                delay(450L)
                onCompleted()
            }
        }
    }

    val handleTasbeehTap: () -> Unit = {
        val nextIndex = controller.tryStartNextBead()
        if (nextIndex != null) {
            activeBeadIndex = nextIndex
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            if (soundEnabled) {
                view.playSoundEffect(SoundEffectConstants.CLICK)
            }

            scope.launch {
                // Move and rotate strictly this single bead smoothly downward along the circular cord
                val moveJob = launch {
                    beadProgresses[nextIndex].animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                    )
                }
                val spinJob = launch {
                    beadRotations[nextIndex].animateTo(
                        targetValue = 360f,
                        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                    )
                }
                // Gentle damped sway on the golden silk tassel
                val swayJob = launch {
                    tasselSwingDeg.animateTo(
                        targetValue = if (nextIndex % 2 == 0) 6.5f else -6.5f,
                        animationSpec = tween(durationMillis = 210, easing = FastOutSlowInEasing)
                    )
                    tasselSwingDeg.animateTo(
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    )
                }
                moveJob.join()
                spinJob.join()
                swayJob.join()

                val finishedAllSeven = controller.finishBeadMovement(nextIndex)
                displayedCount = controller.completedCount
                activeBeadIndex = null
                onCountChanged(displayedCount)

                // Soft tactile click as bead settles against the counted stack
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                if (finishedAllSeven && !completionDispatched) {
                    isCompleted = true
                    completionDispatched = true
                    launch {
                        completionHalo.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 1150, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        completionShimmer.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
                        )
                    }
                    launch {
                        tasselSwingDeg.animateTo(9f, tween(240))
                        tasselSwingDeg.animateTo(
                            0f,
                            spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessVeryLow
                            )
                        )
                    }
                    delay(1650L)
                    onCompleted()
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianTop, ObsidianEmeraldMid, ObsidianBottom)
                )
            )
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        awaitPointerEvent().changes.forEach { it.consume() }
                    }
                }
            }
            .testTag("physical_tasbeeh_screen")
    ) {
        // Subtle Islamic geometric Rub el Hizb watermarks + soft radial emerald glow
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ForestPrimary.copy(alpha = 0.28f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.50f),
                    radius = size.minDimension * 0.72f
                ),
                radius = size.minDimension * 0.72f,
                center = Offset(size.width * 0.5f, size.height * 0.50f)
            )

            val watermarkColor = GoldMid.copy(alpha = 0.11f)
            val cornerOffsetX = size.width * 0.08f
            drawEightPointStarOutline(
                center = Offset(cornerOffsetX, size.height * 0.07f),
                radius = 48.dp.toPx(),
                color = watermarkColor,
                strokeWidth = 1.1.dp.toPx()
            )
            drawEightPointStarOutline(
                center = Offset(size.width - cornerOffsetX, size.height * 0.07f),
                radius = 48.dp.toPx(),
                color = watermarkColor,
                strokeWidth = 1.1.dp.toPx()
            )
            drawEightPointStarOutline(
                center = Offset(cornerOffsetX, size.height * 0.93f),
                radius = 44.dp.toPx(),
                color = watermarkColor,
                strokeWidth = 1.1.dp.toPx()
            )
            drawEightPointStarOutline(
                center = Offset(size.width - cornerOffsetX, size.height * 0.93f),
                radius = 44.dp.toPx(),
                color = watermarkColor,
                strokeWidth = 1.1.dp.toPx()
            )

            // Delicate double border frame inset
            val inset = 12.dp.toPx()
            drawRoundRect(
                color = GoldMid.copy(alpha = 0.14f),
                topLeft = Offset(inset, inset),
                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Utility Row: Sequence Badge + Optional Bead Sound Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = ForestCard.copy(alpha = 0.92f),
                    border = BorderStroke(1.dp, GoldMid.copy(alpha = 0.42f)),
                    modifier = Modifier.testTag("dhikr_sequence_badge")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Dhikr ${dhikr.index + 1} of ${RotatingDhikrCatalog.TOTAL_COUNT}",
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = GoldLight,
                            letterSpacing = 0.4.sp
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            repeat(RotatingDhikrCatalog.TOTAL_COUNT) { dotIdx ->
                                Box(
                                    modifier = Modifier
                                        .size(if (dotIdx == dhikr.index) 6.dp else 4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                dotIdx == dhikr.index -> GoldLight
                                                else -> GoldMid.copy(alpha = 0.28f)
                                            }
                                        )
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onToggleSound,
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ForestCard.copy(alpha = 0.85f))
                        .border(1.dp, GoldMid.copy(alpha = 0.35f), CircleShape)
                        .testTag("dhikr_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (soundEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = stringResource(
                            if (soundEnabled) R.string.dhikr_unlock_sound_on
                            else R.string.dhikr_unlock_sound_off
                        ),
                        tint = if (soundEnabled) GoldLight else GoldMid.copy(alpha = 0.55f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Sacred Calligraphy & Active Rotating Dhikr Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .padding(top = 4.dp)
            ) {
                Text(
                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    fontFamily = AmiriFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MutedGoldText.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))

                // Delicate divider ornament
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(0.52f)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, GoldMid.copy(alpha = 0.7f))
                                )
                            )
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(GoldLight)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(GoldMid.copy(alpha = 0.7f), Color.Transparent)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Primary Arabic Dhikr text (RTL)
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(
                        text = dhikr.arabicText,
                        fontFamily = AmiriFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 33.sp,
                        lineHeight = 46.sp,
                        color = GoldLight,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("dhikr_arabic_title")
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dhikr.urduText,
                        fontFamily = UrduNastaliqFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = 32.sp,
                        color = EmeraldGloss,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("dhikr_urdu_title")
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dhikr.englishTitle,
                    fontFamily = PlayfairDisplay,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = CreamText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("dhikr_english_title")
                )
                Text(
                    text = dhikr.meaning,
                    fontFamily = PlusJakartaSans,
                    fontSize = 12.sp,
                    color = CreamText.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 2.dp, start = 12.dp, end = 12.dp)
                )
            }

            // Centerpiece: Connected Realistic Circular 7-Bead Emerald & Antique-Gold Tasbih
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                val tasbeehSize = minOf(maxWidth, maxHeight, 360.dp)
                Box(
                    modifier = Modifier
                        .widthIn(max = 360.dp)
                        .size(tasbeehSize)
                        .aspectRatio(1f)
                        .clickable(
                            enabled = !isCompleted,
                            role = Role.Button,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = handleTasbeehTap
                        )
                        .semantics {
                            contentDescription = "Physical Tasbeeh for ${dhikr.englishTitle}, $displayedCount of 7 beads completed. Tap to move next bead."
                        }
                        .testTag("physical_tasbeeh_canvas"),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height * 0.43f
                        val radius = size.minDimension * 0.34f
                        val beadRadius = radius * 0.148f
                        val sepRadius = radius * 0.068f

                        // Ambient emerald halo behind the prayer strand
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    EmeraldBright.copy(alpha = 0.18f),
                                    ForestPrimary.copy(alpha = 0.10f),
                                    Color.Transparent
                                ),
                                center = Offset(cx, cy),
                                radius = radius * 1.38f
                            ),
                            radius = radius * 1.38f,
                            center = Offset(cx, cy)
                        )

                        // Golden completion celebration halo after 7/7
                        if (completionHalo.value > 0f) {
                            val haloAlpha = (1f - completionHalo.value * 0.50f) * 0.55f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        GoldLight.copy(alpha = haloAlpha),
                                        GoldMid.copy(alpha = haloAlpha * 0.42f),
                                        Color.Transparent
                                    ),
                                    center = Offset(cx, cy),
                                    radius = radius * (1.15f + completionHalo.value * 0.48f)
                                ),
                                radius = radius * (1.15f + completionHalo.value * 0.48f),
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = GoldLight.copy(alpha = (1f - completionHalo.value) * 0.7f),
                                radius = radius * (1.02f + completionHalo.value * 0.28f),
                                center = Offset(cx, cy),
                                style = Stroke(width = 2.6.dp.toPx())
                            )
                        }

                        // Soft deep shadow beneath the prayer cord
                        drawCircle(
                            color = CordShadow.copy(alpha = 0.45f),
                            radius = radius,
                            center = Offset(cx + 2.dp.toPx(), cy + 5.dp.toPx()),
                            style = Stroke(width = 8.dp.toPx())
                        )

                        // Continuous circular antique-gold braided string connecting ALL beads
                        drawCircle(
                            color = GoldDark,
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 4.8.dp.toPx())
                        )
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    GoldLight,
                                    GoldMid,
                                    GoldDark,
                                    GoldLight,
                                    GoldMid,
                                    GoldLight
                                ),
                                center = Offset(cx, cy)
                            ),
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Stroke(width = 3.2.dp.toPx())
                        )
                        // Twisted silk-braid texture along the cord
                        drawCircle(
                            color = GoldLight.copy(alpha = 0.75f),
                            radius = radius,
                            center = Offset(cx, cy),
                            style = Stroke(
                                width = 1.2.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                            )
                        )

                        // Golden decorative separators anchored directly on the circular cord
                        val separatorAngles = listOf(56f, 124f, PhysicalTasbeehController.TOP_SEPARATOR_DEG)
                        separatorAngles.forEach { angleDeg ->
                            val rad = Math.toRadians(angleDeg.toDouble())
                            val sx = cx + radius * cos(rad).toFloat()
                            val sy = cy + radius * sin(rad).toFloat()
                            drawGoldenSeparatorBead(
                                center = Offset(sx, sy),
                                radius = sepRadius,
                                tangentAngleDeg = angleDeg + 90f
                            )
                        }

                        // Traditional Imam finial + swaying golden silk tassel at 6 o'clock (90°)
                        drawImamBeadAndTassel(
                            anchor = Offset(cx, cy + radius),
                            scale = radius / 120f,
                            swingDeg = tasselSwingDeg.value
                        )

                        // Draw all 7 glossy emerald-green beads connected ON the circular cord
                        val drawOrder = (0 until PhysicalTasbeehController.TOTAL_BEADS).sortedBy {
                            if (it == activeBeadIndex) 1 else 0
                        }
                        drawOrder.forEach { index ->
                            val p = beadProgresses[index].value
                            val spinDeg = beadRotations[index].value
                            val isActive = index == activeBeadIndex
                            val isCounted = p >= 0.99f
                            val angleDeg = PhysicalTasbeehController.beadAngleOnStringDeg(index, p)
                            val rad = Math.toRadians(angleDeg.toDouble())
                            val bx = cx + radius * cos(rad).toFloat()
                            val by = cy + radius * sin(rad).toFloat()

                            drawEmeraldPrayerBead(
                                center = Offset(bx, by),
                                radius = beadRadius * (if (isActive) 1.08f else 1.0f),
                                tangentAngleDeg = angleDeg + 90f,
                                spinDeg = spinDeg,
                                isActive = isActive,
                                isCounted = isCounted,
                                completionGlow = completionShimmer.value
                            )
                        }
                    }

                    // Centered progress counter inside the Tasbih ring
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(bottom = tasbeehSize * 0.14f)
                    ) {
                        Text(
                            text = if (isCompleted) "مَا شَاءَ اللَّهُ" else "$displayedCount/7",
                            fontFamily = if (isCompleted) AmiriFont else PlayfairDisplay,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (isCompleted) 28.sp else 36.sp,
                            color = if (isCompleted) GoldLight else CreamText,
                            modifier = Modifier.testTag("tasbeeh_progress_text")
                        )
                        Text(
                            text = if (isCompleted) "7 / 7 Complete" else "beads completed",
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            letterSpacing = 0.6.sp,
                            color = EmeraldGloss.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            // Bottom Progress Dots, Tactile Tap Button / Completion Card & Honest Optional Note
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .padding(bottom = 8.dp)
            ) {
                // 7 connected visual indicator dots reflecting 0/7 .. 7/7
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(PhysicalTasbeehController.TOTAL_BEADS) { idx ->
                        val filled = idx < displayedCount
                        Box(
                            modifier = Modifier
                                .size(if (filled) 12.dp else 9.dp)
                                .clip(CircleShape)
                                .background(
                                    if (filled) {
                                        Brush.radialGradient(listOf(GoldLight, EmeraldBright))
                                    } else {
                                        Brush.radialGradient(
                                            listOf(
                                                ForestPrimary.copy(alpha = 0.65f),
                                                ForestDeep
                                            )
                                        )
                                    }
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (filled) GoldLight else GoldMid.copy(alpha = 0.35f),
                                    shape = CircleShape
                                )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                AnimatedVisibility(
                    visible = isCompleted,
                    enter = fadeIn(tween(420)) + scaleIn(
                        initialScale = 0.90f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                    ),
                    exit = fadeOut(tween(200))
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = ForestPrimary,
                        border = BorderStroke(1.5.dp, GoldLight),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tasbeeh_completion_banner")
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = GoldLight,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "ماشاءاللہ، ذکر مکمل ہوگیا!",
                                    fontFamily = UrduNastaliqFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = GoldLight,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Text(
                                text = stringResource(R.string.dhikr_unlock_entering_app),
                                fontFamily = PlusJakartaSans,
                                fontSize = 12.sp,
                                color = CreamText.copy(alpha = 0.9f),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }

                if (!isCompleted) {
                    Surface(
                        onClick = handleTasbeehTap,
                        shape = RoundedCornerShape(18.dp),
                        color = ForestPrimary,
                        border = BorderStroke(1.2.dp, GoldMid.copy(alpha = 0.85f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .testTag("tasbeeh_tap_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = null,
                                tint = GoldLight,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Tap Bead · ${dhikr.englishTitle} (${displayedCount + 1}/7)",
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = GoldLight,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.dhikr_unlock_optional_note),
                    fontFamily = PlusJakartaSans,
                    fontSize = 11.sp,
                    color = CreamText.copy(alpha = 0.56f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private fun DrawScope.drawEmeraldPrayerBead(
    center: Offset,
    radius: Float,
    tangentAngleDeg: Float,
    spinDeg: Float,
    isActive: Boolean,
    isCounted: Boolean,
    completionGlow: Float
) {
    val shadowOffset = if (isActive) Offset(4.dp.toPx(), 7.dp.toPx()) else Offset(2.dp.toPx(), 4.dp.toPx())

    // Deep grounding shadow on the dark emerald canvas
    drawOval(
        color = CordShadow.copy(alpha = 0.45f),
        topLeft = Offset(center.x - radius * 0.96f + shadowOffset.x, center.y - radius * 0.82f + shadowOffset.y),
        size = Size(radius * 1.92f, radius * 1.68f)
    )

    // Subtle emerald glow halo around active or counted beads
    if (isActive || isCounted || completionGlow > 0.1f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (completionGlow > 0.1f) GoldLight else EmeraldGloss).copy(
                        alpha = if (isActive) 0.42f else 0.24f
                    ),
                    Color.Transparent
                ),
                center = center,
                radius = radius * 1.55f
            ),
            radius = radius * 1.55f,
            center = center
        )
    }

    // Antique-gold bead caps aligned along the cord tangent
    rotate(degrees = tangentAngleDeg, pivot = center) {
        val capW = radius * 0.34f
        val capH = radius * 0.68f
        listOf(-radius * 0.94f, radius * 0.94f - capW).forEach { ox ->
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(GoldLight, GoldMid, GoldDark),
                    startY = center.y - capH / 2f,
                    endY = center.y + capH / 2f
                ),
                topLeft = Offset(center.x + ox, center.y - capH / 2f),
                size = Size(capW, capH),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
    }

    // 3D glossy emerald sphere body
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                EmeraldGloss,
                EmeraldBright,
                EmeraldMid,
                EmeraldShade,
                ForestDeep
            ),
            center = Offset(center.x - radius * 0.32f, center.y - radius * 0.34f),
            radius = radius * 1.40f
        ),
        radius = radius,
        center = center
    )

    // Rotating gold meridian sheen so physical rotation on every tap reads unmistakably
    val phaseRad = Math.toRadians(spinDeg.toDouble())
    val meridianX = center.x + (radius * 0.56f * sin(phaseRad).toFloat())
    val bandAlpha = 0.28f + 0.16f * cos(phaseRad).toFloat().coerceAtLeast(0f)
    withTransform({
        rotate(degrees = tangentAngleDeg, pivot = center)
    }) {
        drawOval(
            color = GoldLight.copy(alpha = bandAlpha),
            topLeft = Offset(meridianX - radius * 0.10f, center.y - radius * 0.72f),
            size = Size(radius * 0.20f, radius * 1.44f)
        )
    }

    // Crisp lower bounce reflection
    drawArc(
        color = EmeraldGloss.copy(alpha = 0.40f),
        startAngle = 25f,
        sweepAngle = 115f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.86f, center.y - radius * 0.86f),
        size = Size(radius * 1.72f, radius * 1.72f),
        style = Stroke(width = radius * 0.10f, cap = StrokeCap.Round)
    )

    // Upper-left lacquered glass specular highlight
    drawOval(
        color = Color.White.copy(alpha = if (isActive) 0.78f else 0.62f),
        topLeft = Offset(center.x - radius * 0.56f, center.y - radius * 0.62f),
        size = Size(radius * 0.52f, radius * 0.28f)
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.86f),
        radius = radius * 0.08f,
        center = Offset(center.x - radius * 0.32f, center.y - radius * 0.50f)
    )

    // Antique-gold rim highlight for counted & moving beads
    val rimColor = when {
        completionGlow > 0.1f -> GoldLight.copy(alpha = 0.55f + completionGlow * 0.40f)
        isActive -> GoldLight.copy(alpha = 0.92f)
        isCounted -> GoldMid.copy(alpha = 0.72f)
        else -> EmeraldGloss.copy(alpha = 0.35f)
    }
    drawCircle(
        color = rimColor,
        radius = radius,
        center = center,
        style = Stroke(width = if (isActive || completionGlow > 0.2f) 1.7.dp.toPx() else 1.1.dp.toPx())
    )
}

private fun DrawScope.drawGoldenSeparatorBead(
    center: Offset,
    radius: Float,
    tangentAngleDeg: Float
) {
    drawCircle(
        color = CordShadow.copy(alpha = 0.45f),
        radius = radius,
        center = Offset(center.x + 2.dp.toPx(), center.y + 3.dp.toPx())
    )
    rotate(degrees = tangentAngleDeg, pivot = center) {
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(GoldLight, GoldMid, GoldDark),
                center = Offset(center.x - radius * 0.3f, center.y - radius * 0.3f),
                radius = radius * 1.4f
            ),
            topLeft = Offset(center.x - radius * 0.85f, center.y - radius * 1.2f),
            size = Size(radius * 1.7f, radius * 2.4f)
        )
        drawLine(
            color = GoldLight.copy(alpha = 0.82f),
            start = Offset(center.x, center.y - radius * 1.05f),
            end = Offset(center.x, center.y + radius * 1.05f),
            strokeWidth = 1.3.dp.toPx()
        )
        drawOval(
            color = GoldDark.copy(alpha = 0.72f),
            topLeft = Offset(center.x - radius * 0.85f, center.y - radius * 1.2f),
            size = Size(radius * 1.7f, radius * 2.4f),
            style = Stroke(width = 0.8.dp.toPx())
        )
    }
}

private fun DrawScope.drawImamBeadAndTassel(
    anchor: Offset,
    scale: Float,
    swingDeg: Float
) {
    rotate(degrees = swingDeg, pivot = anchor) {
        val imamH = 34f * scale
        val imamTopW = 14f * scale
        val imamBotW = 24f * scale
        val knotR = 7.5f * scale
        val tasselLen = 58f * scale
        val tasselTopY = anchor.y + imamH + knotR * 1.7f

        val shadowPath = Path().apply {
            moveTo(anchor.x + 3f * scale, anchor.y + 4f * scale)
            lineTo(anchor.x + imamBotW * 0.6f + 4f * scale, tasselTopY + tasselLen + 4f * scale)
            lineTo(anchor.x - imamBotW * 0.6f + 4f * scale, tasselTopY + tasselLen + 4f * scale)
            close()
        }
        drawPath(shadowPath, color = CordShadow.copy(alpha = 0.35f))

        // Hanging multi-strand antique-gold silk tassel
        val strandCount = 13
        for (i in 0 until strandCount) {
            val t = (i.toFloat() / (strandCount - 1)) - 0.5f
            val startX = anchor.x + t * 14f * scale
            val endX = anchor.x + t * 38f * scale
            val endY = tasselTopY + tasselLen - abs(t) * 6f * scale
            val strandColor = when (i % 3) {
                0 -> GoldLight
                1 -> GoldMid
                else -> GoldDark
            }
            drawLine(
                color = strandColor,
                start = Offset(startX, tasselTopY),
                end = Offset(endX, endY),
                strokeWidth = 2.4f * scale,
                cap = StrokeCap.Round
            )
        }

        // Tassel binding collar wrap
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(GoldDark, GoldLight, GoldMid, GoldDark),
                startX = anchor.x - 10f * scale,
                endX = anchor.x + 10f * scale
            ),
            topLeft = Offset(anchor.x - 9.5f * scale, tasselTopY - 4f * scale),
            size = Size(19f * scale, 9f * scale),
            cornerRadius = CornerRadius(4f * scale, 4f * scale)
        )

        // Ornate antique-gold Imam finial (alif bead)
        val imamPath = Path().apply {
            moveTo(anchor.x - imamTopW / 2f, anchor.y - 2f * scale)
            lineTo(anchor.x + imamTopW / 2f, anchor.y - 2f * scale)
            cubicTo(
                anchor.x + imamBotW * 0.7f, anchor.y + imamH * 0.35f,
                anchor.x + imamBotW * 0.55f, anchor.y + imamH * 0.85f,
                anchor.x + imamTopW * 0.45f, anchor.y + imamH
            )
            lineTo(anchor.x - imamTopW * 0.45f, anchor.y + imamH)
            cubicTo(
                anchor.x - imamBotW * 0.55f, anchor.y + imamH * 0.85f,
                anchor.x - imamBotW * 0.7f, anchor.y + imamH * 0.35f,
                anchor.x - imamTopW / 2f, anchor.y - 2f * scale
            )
            close()
        }
        drawPath(
            path = imamPath,
            brush = Brush.horizontalGradient(
                colors = listOf(GoldDark, GoldLight, GoldMid, GoldDark),
                startX = anchor.x - imamBotW / 2f,
                endX = anchor.x + imamBotW / 2f
            )
        )
        drawPath(
            path = imamPath,
            color = GoldLight.copy(alpha = 0.35f),
            style = Stroke(width = 0.9.dp.toPx())
        )

        // Emerald accent cabochon bead inset in the Imam finial
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(EmeraldGloss, ForestPrimary),
                center = Offset(anchor.x - 2f * scale, anchor.y + imamH * 0.42f),
                radius = 7f * scale
            ),
            radius = 5.5f * scale,
            center = Offset(anchor.x, anchor.y + imamH * 0.46f)
        )

        // Bottom tassel crown bead
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(GoldLight, GoldMid, GoldDark),
                center = Offset(anchor.x - 2.5f * scale, anchor.y + imamH + knotR * 0.5f),
                radius = knotR * 1.4f
            ),
            radius = knotR,
            center = Offset(anchor.x, anchor.y + imamH + knotR * 0.8f)
        )
    }
}

private fun DrawScope.drawEightPointStarOutline(
    center: Offset,
    radius: Float,
    color: Color,
    strokeWidth: Float
) {
    val s1 = Path()
    val s2 = Path()
    for (i in 0 until 4) {
        val a1 = Math.toRadians((i * 90).toDouble())
        val a2 = Math.toRadians((i * 90 + 45).toDouble())
        val x1 = center.x + radius * cos(a1).toFloat()
        val y1 = center.y + radius * sin(a1).toFloat()
        val x2 = center.x + radius * cos(a2).toFloat()
        val y2 = center.y + radius * sin(a2).toFloat()
        if (i == 0) {
            s1.moveTo(x1, y1)
            s2.moveTo(x2, y2)
        } else {
            s1.lineTo(x1, y1)
            s2.lineTo(x2, y2)
        }
    }
    s1.close()
    s2.close()
    drawPath(s1, color = color, style = Stroke(width = strokeWidth))
    drawPath(s2, color = color, style = Stroke(width = strokeWidth))
}
