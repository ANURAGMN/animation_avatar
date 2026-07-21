package com.avatar.tutor.renderer.portrait

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.avatar.tutor.core.HandGesture
import com.avatar.tutor.core.Viseme

private val LipFill = Color(0xFFC94A4A)
private val LipHighlight = Color(0xFFE87878)
private val LipStroke = Color(0xFF8B3030)
private val Tongue = Color(0xFFFFE8D6)
private val HandFill = Color(0xFFFFE0C2)
private val HandStroke = Color(0xFFE8B48E)
private val SleeveFill = Color(0xFF2A6B7A)
private val SleeveDark = Color(0xFF1E4F5C)

fun DrawScope.drawPortraitShadow(width: Float, height: Float) {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(0.28f), Color.Transparent),
            center = Offset(width * 0.5f, height * 0.92f),
            radius = width * 0.28f
        ),
        topLeft = Offset(width * 0.22f, height * 0.88f),
        size = Size(width * 0.56f, height * 0.08f)
    )
}

fun DrawScope.drawCheekBlush(layout: PortraitLayout, width: Float, height: Float, intensity: Float) {
    if (intensity <= 0.05f) return
    val alpha = (intensity * 0.35f).coerceIn(0f, 0.35f)
    listOf(layout.leftEyeX - 0.04f, layout.rightEyeX + 0.04f).forEach { xRatio ->
        drawCircle(
            color = layout.cheekBlush.copy(alpha = alpha),
            radius = width * 0.055f,
            center = Offset(width * xRatio, height * layout.cheekY)
        )
    }
}

fun DrawScope.drawViseme(
    viseme: Viseme,
    center: Offset,
    scale: Float,
    smileAmount: Float = 0f
) {
    val s = scale
    when (viseme) {
        Viseme.Rest -> drawIdleMouth(center, s, smileAmount)
        Viseme.Closed -> drawRoundRect(
            LipFill, Offset(center.x - 28f * s, center.y - 5f * s),
            Size(56f * s, 11f * s), CornerRadius(5.5f * s)
        )
        Viseme.Wide -> drawOval(
            LipFill, Offset(center.x - 40f * s, center.y - 8f * s), Size(80f * s, 26f * s)
        )
        Viseme.Open -> {
            drawOval(
                LipFill, Offset(center.x - 34f * s, center.y - 14f * s), Size(68f * s, 42f * s)
            )
            drawOval(
                Color(0xFF6B1515), Offset(center.x - 22f * s, center.y - 6f * s), Size(44f * s, 22f * s)
            )
        }
        Viseme.Round -> drawOval(
            LipFill, Offset(center.x - 20f * s, center.y - 18f * s), Size(40f * s, 48f * s)
        )
        Viseme.FV -> {
            drawPath(
                Path().apply {
                    moveTo(center.x - 26f * s, center.y + 4f * s)
                    quadraticTo(center.x, center.y - 16f * s, center.x + 26f * s, center.y + 4f * s)
                },
                LipStroke, style = Stroke(2.5f * s)
            )
            drawRoundRect(
                LipFill, Offset(center.x - 18f * s, center.y + 1f * s),
                Size(36f * s, 5f * s), CornerRadius(2.5f * s)
            )
        }
        Viseme.Th -> {
            drawRoundRect(
                LipFill, Offset(center.x - 16f * s, center.y),
                Size(32f * s, 7f * s), CornerRadius(3.5f * s)
            )
            drawRoundRect(
                Tongue, Offset(center.x - 5f * s, center.y - 7f * s),
                Size(10f * s, 7f * s), CornerRadius(3f * s)
            )
        }
        Viseme.Smush -> drawOval(
            LipFill, Offset(center.x - 26f * s, center.y - 5f * s), Size(52f * s, 22f * s)
        )
        Viseme.Kiss -> drawOval(
            LipFill, Offset(center.x - 14f * s, center.y - 5f * s), Size(28f * s, 22f * s)
        )
    }
}

private fun DrawScope.drawIdleMouth(center: Offset, scale: Float, smileAmount: Float) {
    val s = scale
    val smile = smileAmount.coerceIn(0f, 1f)
    val curveDepth = 8f + smile * 10f

    val upperLip = Path().apply {
        moveTo(center.x - 24f * s, center.y + 2f * s)
        quadraticTo(center.x, center.y - 4f * s, center.x + 24f * s, center.y + 2f * s)
    }
    drawPath(upperLip, LipHighlight, style = Stroke(2.2f * s))

    val lowerLip = Path().apply {
        moveTo(center.x - 22f * s, center.y + 2f * s)
        quadraticTo(center.x, center.y + curveDepth * s, center.x + 22f * s, center.y + 2f * s)
        close()
    }
    drawPath(lowerLip, LipFill)

    if (smile > 0.2f) {
        drawPath(lowerLip, LipStroke.copy(alpha = 0.35f), style = Stroke(1.2f * s))
    }
}

fun DrawScope.drawBlinkOverlay(layout: PortraitLayout, width: Float, height: Float, progress: Float) {
    val p = progress.coerceIn(0f, 1f)
    val lidHeight = layout.eyeHeight * height * p
    val eyeY = layout.eyeY * height

    listOf(layout.leftEyeX, layout.rightEyeX).forEach { xRatio ->
        val eyeW = layout.eyeWidth * width
        val left = width * xRatio - eyeW / 2f
        drawRoundRect(
            color = layout.skinTone,
            topLeft = Offset(left, eyeY),
            size = Size(eyeW, lidHeight.coerceAtLeast(1f)),
            cornerRadius = CornerRadius(eyeW * 0.25f)
        )
        if (p > 0.85f) {
            drawLine(
                color = Color(0xFF5C4033).copy(alpha = 0.35f),
                start = Offset(left + eyeW * 0.15f, eyeY + lidHeight - 2f),
                end = Offset(left + eyeW * 0.85f, eyeY + lidHeight - 2f),
                strokeWidth = 1.5f
            )
        }
    }
}

fun DrawScope.drawHandOverlay(
    layout: PortraitLayout,
    width: Float,
    height: Float,
    leftGesture: HandGesture,
    rightGesture: HandGesture,
    leftAngle: Float,
    rightAngle: Float
) {
    drawHand(width * layout.handLeftX, height * layout.handY, leftGesture, leftAngle, isLeft = true, layout = layout)
    drawHand(width * layout.handRightX, height * layout.handY, rightGesture, rightAngle, isLeft = false, layout = layout)
}

private fun DrawScope.drawHand(
    cx: Float,
    cy: Float,
    gesture: HandGesture,
    angle: Float,
    isLeft: Boolean,
    layout: PortraitLayout
) {
    if (gesture == HandGesture.None && angle < -12f) return

    val rotation = if (isLeft) -angle else angle
    rotate(rotation, pivot = Offset(cx, cy - 24f)) {
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(SleeveFill, SleeveDark)),
            topLeft = Offset(cx - 12f, cy - 38f),
            size = Size(24f, 34f),
            cornerRadius = CornerRadius(8f)
        )
        drawRoundRect(
            HandFill,
            Offset(cx - 11f, cy - 8f),
            Size(22f, 14f),
            CornerRadius(6f)
        )
        drawCircle(HandFill, radius = 14f, center = Offset(cx, cy + 10f))
        drawCircle(HandStroke, radius = 14f, center = Offset(cx, cy + 10f), style = Stroke(1.2f))

        when (gesture) {
            HandGesture.Relaxed -> {
                listOf(-8f, 0f, 8f).forEach { offset ->
                    drawLine(
                        HandStroke.copy(alpha = 0.7f),
                        Offset(cx + offset, cy + 10f),
                        Offset(cx + offset * 1.2f, cy + 24f),
                        strokeWidth = 2.5f
                    )
                }
            }
            HandGesture.PointDown -> drawLine(
                HandStroke, Offset(cx, cy + 10f), Offset(cx, cy + 42f), strokeWidth = 3.5f
            )
            HandGesture.PointForward -> {
                val dir = if (isLeft) -24f else 24f
                drawLine(HandStroke, Offset(cx, cy + 10f), Offset(cx + dir, cy), strokeWidth = 3.5f)
            }
            HandGesture.PointLeft -> drawLine(
                HandStroke, Offset(cx, cy + 10f), Offset(cx - 28f, cy + 4f), strokeWidth = 3.5f
            )
            HandGesture.ThumbsUp -> drawLine(
                HandStroke, Offset(cx, cy + 10f), Offset(cx, cy - 12f), strokeWidth = 4.5f
            )
            HandGesture.Think -> drawLine(
                HandStroke, Offset(cx, cy + 10f), Offset(cx - 8f, cy - 18f), strokeWidth = 3.5f
            )
            HandGesture.Wave, HandGesture.Clap, HandGesture.Explain, HandGesture.OpenPalm -> {
                val dir = if (isLeft) -18f else 18f
                drawLine(HandStroke, Offset(cx, cy + 10f), Offset(cx + dir, cy - 2f), strokeWidth = 3.5f)
            }
            HandGesture.None -> Unit
        }
    }
}
