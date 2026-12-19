package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.PrayerPosture

private val PostureEmerald = Color(0xFF0B4F38)
private val PostureEmeraldLight = Color(0xFF157555)
private val PostureGold = Color(0xFFC49A2E)
private val PostureIvoryTop = Color(0xFFFCF6E8)
private val PostureIvoryBottom = Color(0xFFF3E6C4)
private val RugGreen = Color(0xFF0E6045)

/**
 * Reverent, minimalist geometric side-profile instructional posture illustration
 * rendered on an Ivory Cream card with antique gold framing and prayer rug (Janamaz).
 */
@Composable
fun PrayerPostureIllustration(
    posture: PrayerPosture,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp),
        shape = RoundedCornerShape(18.dp),
        color = PostureIvoryTop,
        border = BorderStroke(1.2.dp, PostureGold.copy(alpha = 0.72f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(listOf(PostureIvoryTop, PostureIvoryBottom))
                )
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp)
            ) {
                val w = size.width
                val h = size.height
                val cx = w * 0.5f
                val groundY = h * 0.80f

                // Delicate inner antique gold frame border
                drawRoundRect(
                    color = PostureGold.copy(alpha = 0.35f),
                    topLeft = Offset(0f, 0f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 1.6f)
                )

                // Subtle Islamic Rub el Hizb halo behind the figure
                val haloSize = minOf(w, h) * 0.44f
                val haloCenter = Offset(cx, h * 0.42f)
                drawRect(
                    color = PostureGold.copy(alpha = 0.14f),
                    topLeft = Offset(haloCenter.x - haloSize / 2f, haloCenter.y - haloSize / 2f),
                    size = Size(haloSize, haloSize),
                    style = Stroke(width = 1.8f)
                )
                rotate(degrees = 45f, pivot = haloCenter) {
                    drawRect(
                        color = PostureGold.copy(alpha = 0.14f),
                        topLeft = Offset(haloCenter.x - haloSize / 2f, haloCenter.y - haloSize / 2f),
                        size = Size(haloSize, haloSize),
                        style = Stroke(width = 1.8f)
                    )
                }

                // Prayer rug (Janamaz)
                val rugLeft = w * 0.14f
                val rugRight = w * 0.86f
                drawRoundRect(
                    color = RugGreen.copy(alpha = 0.90f),
                    topLeft = Offset(rugLeft, groundY),
                    size = Size(rugRight - rugLeft, h * 0.065f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
                drawLine(
                    color = PostureGold,
                    start = Offset(rugLeft + 6f, groundY + h * 0.032f),
                    end = Offset(rugRight - 6f, groundY + h * 0.032f),
                    strokeWidth = 2.4f
                )

                // Small Qibla directional chevron on the right side
                val arrowX = w * 0.82f
                val arrowY = h * 0.30f
                val chevron = Path().apply {
                    moveTo(arrowX - 10f, arrowY - 12f)
                    lineTo(arrowX + 4f, arrowY)
                    lineTo(arrowX - 10f, arrowY + 12f)
                }
                drawPath(
                    chevron,
                    color = PostureGold.copy(alpha = 0.65f),
                    style = Stroke(width = 3f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Draw silhouette posture facing right
                when (posture) {
                    PrayerPosture.TAKBIR -> drawTakbir(cx, groundY, h)
                    PrayerPosture.QIYAM -> drawQiyam(cx, groundY, h)
                    PrayerPosture.RUKU -> drawRuku(cx, groundY, h)
                    PrayerPosture.QAUMAH -> drawQaumah(cx, groundY, h)
                    PrayerPosture.SAJDAH -> drawSajdah(cx, groundY, h)
                    PrayerPosture.JALSAH -> drawJalsah(cx, groundY, h)
                    PrayerPosture.TASHAHHUD -> drawTashahhud(cx, groundY, h)
                    PrayerPosture.SALAM -> drawSalam(cx, groundY, h)
                }
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = PostureEmerald.copy(alpha = 0.12f),
                    border = BorderStroke(0.8.dp, PostureGold.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = PostureEmerald,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawHeadAndCap(center: Offset, radius: Float) {
    drawCircle(color = PostureEmerald, radius = radius, center = center)
    // Subtle gold crescent/cap line on top of head
    drawArc(
        color = PostureGold,
        startAngle = 195f,
        sweepAngle = 150f,
        useCenter = false,
        topLeft = Offset(center.x - radius * 0.92f, center.y - radius * 0.92f),
        size = Size(radius * 1.84f, radius * 1.5f),
        style = Stroke(width = radius * 0.28f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawLimb(start: Offset, end: Offset, strokeWidth: Float, color: Color = PostureEmerald) {
    drawLine(color = color, start = start, end = end, strokeWidth = strokeWidth, cap = StrokeCap.Round)
}

private fun DrawScope.drawTakbir(cx: Float, gy: Float, h: Float) {
    val s = h * 0.088f
    val head = Offset(cx, gy - h * 0.59f)
    val shoulder = Offset(cx, gy - h * 0.45f)
    val hip = Offset(cx, gy - h * 0.25f)
    drawLimb(hip, Offset(cx - s * 0.35f, gy - s * 0.35f), s * 1.05f)
    drawLimb(Offset(cx - s * 0.35f, gy - s * 0.35f), Offset(cx + s * 0.9f, gy - s * 0.25f), s * 0.72f)
    drawLimb(shoulder, hip, s * 1.45f)
    // Raised hands beside ears/shoulders
    val elbow = Offset(cx + s * 0.85f, gy - h * 0.37f)
    val hand = Offset(cx + s * 1.35f, gy - h * 0.54f)
    drawLimb(shoulder, elbow, s * 0.72f, PostureEmeraldLight)
    drawLimb(elbow, hand, s * 0.65f, PostureEmeraldLight)
    // Subtle gold emphasis arc beside raised hand
    drawCircle(color = PostureGold, radius = s * 0.28f, center = hand)
    drawHeadAndCap(head, h * 0.072f)
}

private fun DrawScope.drawQiyam(cx: Float, gy: Float, h: Float) {
    val s = h * 0.088f
    val head = Offset(cx, gy - h * 0.59f)
    val shoulder = Offset(cx, gy - h * 0.45f)
    val hip = Offset(cx, gy - h * 0.25f)
    drawLimb(hip, Offset(cx - s * 0.2f, gy - s * 0.35f), s * 1.05f)
    drawLimb(Offset(cx - s * 0.2f, gy - s * 0.35f), Offset(cx + s * 1.0f, gy - s * 0.25f), s * 0.72f)
    drawLimb(shoulder, hip, s * 1.45f)
    // Folded arm over abdomen
    val elbow = Offset(cx + s * 0.2f, gy - h * 0.34f)
    val hand = Offset(cx + s * 1.05f, gy - h * 0.33f)
    drawLimb(shoulder, elbow, s * 0.72f, PostureEmeraldLight)
    drawLimb(elbow, hand, s * 0.65f, PostureEmeraldLight)
    drawCircle(color = PostureGold, radius = s * 0.22f, center = hand)
    drawHeadAndCap(head, h * 0.072f)
}

private fun DrawScope.drawQaumah(cx: Float, gy: Float, h: Float) {
    val s = h * 0.088f
    val head = Offset(cx, gy - h * 0.59f)
    val shoulder = Offset(cx, gy - h * 0.45f)
    val hip = Offset(cx, gy - h * 0.25f)
    drawLimb(hip, Offset(cx - s * 0.2f, gy - s * 0.35f), s * 1.05f)
    drawLimb(Offset(cx - s * 0.2f, gy - s * 0.35f), Offset(cx + s * 1.0f, gy - s * 0.25f), s * 0.72f)
    drawLimb(shoulder, hip, s * 1.45f)
    // Arms relaxed straight down at side
    drawLimb(shoulder, Offset(cx + s * 0.28f, gy - h * 0.23f), s * 0.65f, PostureEmeraldLight)
    drawHeadAndCap(head, h * 0.072f)
}

private fun DrawScope.drawRuku(cx: Float, gy: Float, h: Float) {
    val s = h * 0.086f
    val hip = Offset(cx - h * 0.16f, gy - h * 0.33f)
    val knee = Offset(cx - h * 0.14f, gy - h * 0.17f)
    val ankle = Offset(cx - h * 0.16f, gy - s * 0.35f)
    val shoulder = Offset(cx + h * 0.16f, gy - h * 0.34f)
    val head = Offset(cx + h * 0.27f, gy - h * 0.33f)
    // Legs straight
    drawLimb(hip, knee, s * 1.05f)
    drawLimb(knee, ankle, s * 1.0f)
    drawLimb(ankle, Offset(ankle.x + s * 1.0f, gy - s * 0.25f), s * 0.72f)
    // Flat horizontal back
    drawLimb(hip, shoulder, s * 1.4f)
    // Arms down holding knees
    drawLimb(shoulder, Offset(knee.x + s * 0.65f, knee.y), s * 0.68f, PostureEmeraldLight)
    drawCircle(color = PostureGold, radius = s * 0.22f, center = Offset(knee.x + s * 0.65f, knee.y))
    drawHeadAndCap(head, h * 0.070f)
}

private fun DrawScope.drawSajdah(cx: Float, gy: Float, h: Float) {
    val s = h * 0.085f
    val toe = Offset(cx - h * 0.30f, gy - s * 0.3f)
    val knee = Offset(cx - h * 0.12f, gy - s * 0.42f)
    val hip = Offset(cx - h * 0.15f, gy - h * 0.28f)
    val shoulder = Offset(cx + h * 0.11f, gy - h * 0.13f)
    val head = Offset(cx + h * 0.23f, gy - h * 0.078f)
    val palm = Offset(cx + h * 0.20f, gy - s * 0.26f)
    // Feet & shins
    drawLimb(toe, knee, s * 0.85f)
    // Thighs upward
    drawLimb(knee, hip, s * 1.05f)
    // Sloped torso down to prostration
    drawLimb(hip, shoulder, s * 1.38f)
    // Forearm / palm placed beside head on rug
    val elbow = Offset(cx + h * 0.04f, gy - h * 0.11f)
    drawLimb(shoulder, elbow, s * 0.65f, PostureEmeraldLight)
    drawLimb(elbow, palm, s * 0.60f, PostureEmeraldLight)
    // Forehead & nose contact point glow
    drawCircle(color = PostureGold.copy(alpha = 0.7f), radius = s * 0.25f, center = Offset(cx + h * 0.28f, gy - s * 0.2f))
    drawHeadAndCap(head, h * 0.068f)
}

private fun DrawScope.drawJalsah(cx: Float, gy: Float, h: Float) {
    val s = h * 0.086f
    val hip = Offset(cx - h * 0.10f, gy - h * 0.11f)
    val knee = Offset(cx + h * 0.14f, gy - h * 0.075f)
    val shoulder = Offset(cx - h * 0.09f, gy - h * 0.34f)
    val head = Offset(cx - h * 0.08f, gy - h * 0.48f)
    // Folded seated legs
    drawLimb(Offset(cx - h * 0.22f, gy - s * 0.35f), hip, s * 0.9f)
    drawLimb(hip, knee, s * 1.1f)
    drawLimb(knee, Offset(cx - h * 0.04f, gy - s * 0.34f), s * 0.85f)
    // Upright torso
    drawLimb(hip, shoulder, s * 1.42f)
    // Hand resting calmly on thigh
    drawLimb(shoulder, Offset(cx + h * 0.02f, gy - h * 0.17f), s * 0.66f, PostureEmeraldLight)
    drawLimb(Offset(cx + h * 0.02f, gy - h * 0.17f), Offset(cx + h * 0.11f, gy - h * 0.115f), s * 0.60f, PostureEmeraldLight)
    drawHeadAndCap(head, h * 0.072f)
}

private fun DrawScope.drawTashahhud(cx: Float, gy: Float, h: Float) {
    drawJalsah(cx, gy, h)
    // Delicate raised right index finger indicator above knee
    val base = Offset(cx + h * 0.12f, gy - h * 0.13f)
    val tip = Offset(cx + h * 0.19f, gy - h * 0.19f)
    drawLimb(base, tip, h * 0.024f, PostureGold)
    drawCircle(color = PostureGold, radius = h * 0.018f, center = tip)
}

private fun DrawScope.drawSalam(cx: Float, gy: Float, h: Float) {
    drawJalsah(cx, gy, h)
    // Twin golden arcs showing turning head right then left
    val arcCenter = Offset(cx - h * 0.08f, gy - h * 0.48f)
    drawArc(
        color = PostureGold,
        startAngle = -35f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(arcCenter.x - h * 0.15f, arcCenter.y - h * 0.12f),
        size = Size(h * 0.30f, h * 0.24f),
        style = Stroke(width = 3.2f, cap = StrokeCap.Round)
    )
    drawArc(
        color = PostureGold.copy(alpha = 0.55f),
        startAngle = 145f,
        sweepAngle = 70f,
        useCenter = false,
        topLeft = Offset(arcCenter.x - h * 0.15f, arcCenter.y - h * 0.12f),
        size = Size(h * 0.30f, h * 0.24f),
        style = Stroke(width = 3.2f, cap = StrokeCap.Round)
    )
}
