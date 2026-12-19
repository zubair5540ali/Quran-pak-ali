package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmiriFont
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldText
import com.example.ui.theme.PlayfairDisplay
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.sin

private val SplashEmeraldTop = Color(0xFF0A4D35)
private val SplashEmeraldMid = Color(0xFF073E2B)
private val SplashEmeraldDeep = Color(0xFF04261A)
private val SplashGoldLine = Color(0xFFD4AF5A)
private val SplashIvory = Color(0xFFF7F3E8)

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bismillahAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.82f) }
    val logoAlpha = remember { Animatable(0f) }
    val titlesAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            bismillahAlpha.animateTo(1f, tween(durationMillis = 700, easing = FastOutSlowInEasing))
        }
        launch {
            delay(180)
            logoAlpha.animateTo(1f, tween(durationMillis = 550))
        }
        launch {
            delay(180)
            logoScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
        launch {
            delay(480)
            titlesAlpha.animateTo(1f, tween(durationMillis = 650, easing = FastOutSlowInEasing))
        }
        delay(2700)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SplashEmeraldTop, SplashEmeraldMid, SplashEmeraldDeep)
                )
            )
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() }
            ) { onFinished() }
            .testTag("splash_screen")
    ) {
        // Subtle repeating 8-point Islamic star (Rub el Hizb) lattice backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val spacing = 84.dp.toPx()
            val starRadius = 22.dp.toPx()
            val cols = (size.width / spacing).toInt() + 2
            val rows = (size.height / spacing).toInt() + 2
            val strokeColor = Color(0xFF1F6E50).copy(alpha = 0.28f)

            for (r in 0..rows) {
                for (c in 0..cols) {
                    val cx = c * spacing - spacing * 0.25f
                    val cy = r * spacing - spacing * 0.15f
                    drawEightPointStar(
                        center = Offset(cx, cy),
                        radius = starRadius,
                        color = strokeColor,
                        strokeWidth = 1.2.dp.toPx()
                    )
                }
            }

            // Soft golden ambient halo directly behind the centered logo emblem
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GoldPrimary.copy(alpha = 0.24f),
                        GoldPrimary.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.45f),
                    radius = size.minDimension * 0.50f
                ),
                center = Offset(size.width / 2f, size.height * 0.45f),
                radius = size.minDimension * 0.50f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 28.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP: Full Bismillah calligraphy written clearly at the top
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
                    .alpha(bismillahAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                    fontFamily = AmiriFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    lineHeight = 46.sp,
                    color = GoldText,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "In the name of Allah, the Most Gracious, the Most Merciful",
                    fontSize = 11.sp,
                    color = SplashIvory.copy(alpha = 0.72f),
                    textAlign = TextAlign.Center,
                    letterSpacing = 0.2.sp
                )
            }

            // CENTER: Ultra-premium rounded emerald & gold logo emblem + brand typography
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(bottom = 24.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .size(164.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value),
                    shape = RoundedCornerShape(36.dp),
                    color = SplashEmeraldMid,
                    border = BorderStroke(
                        width = 1.8.dp,
                        brush = Brush.linearGradient(
                            colors = listOf(GoldText, SplashGoldLine.copy(alpha = 0.65f), GoldText)
                        )
                    ),
                    shadowElevation = 18.dp
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.noor_premium_logo_1797614373796),
                        contentDescription = "Noor-ul-Hadayah Premium Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(35.dp))
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.alpha(titlesAlpha.value)
                ) {
                    Text(
                        text = "القرآن والحديث",
                        fontFamily = AmiriFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = GoldText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "NOOR-UL-HADAYAH",
                        fontFamily = PlayfairDisplay,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        letterSpacing = 2.0.sp,
                        color = SplashIvory,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "QURAN & HADITH",
                        fontFamily = PlayfairDisplay,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        letterSpacing = 2.6.sp,
                        color = GoldText.copy(alpha = 0.90f),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    // Delicate golden hairline divider with centered 8-point star
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxWidth(0.76f)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, SplashGoldLine.copy(alpha = 0.7f))
                                    )
                                )
                        )
                        Canvas(
                            modifier = Modifier
                                .padding(horizontal = 10.dp)
                                .size(18.dp)
                        ) {
                            drawEightPointStar(
                                center = Offset(size.width / 2f, size.height / 2f),
                                radius = size.minDimension * 0.48f,
                                color = SplashGoldLine,
                                strokeWidth = 1.2.dp.toPx()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(SplashGoldLine.copy(alpha = 0.7f), Color.Transparent)
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Read  •  Listen  •  Learn  •  Practice",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.8.sp,
                        color = SplashIvory.copy(alpha = 0.88f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Subtle bottom hint
            Text(
                text = "Tap anywhere to continue",
                fontSize = 11.sp,
                color = SplashIvory.copy(alpha = 0.42f),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .alpha(titlesAlpha.value)
            )
        }
    }
}

private fun DrawScope.drawEightPointStar(
    center: Offset,
    radius: Float,
    color: Color,
    strokeWidth: Float
) {
    val square1 = Path()
    val square2 = Path()
    for (i in 0 until 4) {
        val a1 = Math.toRadians((i * 90).toDouble())
        val a2 = Math.toRadians((i * 90 + 45).toDouble())
        val x1 = center.x + radius * cos(a1).toFloat()
        val y1 = center.y + radius * sin(a1).toFloat()
        val x2 = center.x + radius * cos(a2).toFloat()
        val y2 = center.y + radius * sin(a2).toFloat()
        if (i == 0) {
            square1.moveTo(x1, y1)
            square2.moveTo(x2, y2)
        } else {
            square1.lineTo(x1, y1)
            square2.lineTo(x2, y2)
        }
    }
    square1.close()
    square2.close()
    drawPath(square1, color = color, style = Stroke(width = strokeWidth))
    drawPath(square2, color = color, style = Stroke(width = strokeWidth))
}
