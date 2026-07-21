package com.avatar.tutor.renderer

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import com.avatar.tutor.core.AvatarFrame
import com.avatar.tutor.core.AvatarState
import com.avatar.tutor.core.Viseme
import com.avatar.tutor.ui.theme.AuroraTeal
import com.avatar.tutor.ui.theme.CheekBlush
import com.avatar.tutor.ui.theme.EyeBrown
import com.avatar.tutor.ui.theme.HairBrown
import com.avatar.tutor.ui.theme.SkinLight
import com.avatar.tutor.ui.theme.SkinMid
import com.avatar.tutor.ui.theme.SkinShadow
import kotlin.math.abs

/**
 * "Buddy" — a friendly young-adult tutor, drawn in code. Proportioned as an older teen /
 * young adult rather than a chibi toddler: a moderately sized OVAL head on a real (short)
 * neck and WIDE shoulders, smaller almond eyes set high on the face, a defined jaw, tidy
 * side-parted hair, muted cheeks, and glasses — the universal "teacher" read.
 *
 * Consumes the same engine frame (viseme, state, blink, breathing, head rotation, gaze) as
 * every other renderer, and maps state to facial expression so the tutor actually emotes.
 */
private object BuddyLayout {
    // Head: a tall oval (taller than wide) reads mature; a circle reads infantile.
    const val HEAD_CY = -40f
    const val HEAD_RX = 58f
    const val HEAD_RY = 70f
    val CHIN_Y = HEAD_CY + HEAD_RY   // 30

    // Short but present neck, fixed to the body (never rotates with the head).
    const val NECK_TOP = 18f
    const val NECK_BOTTOM = 56f
    const val NECK_HALF_TOP = 18f
    const val NECK_HALF_BOTTOM = 24f

    // Wide shoulders — the single biggest cue that this is an adult, not a baby.
    const val SHOULDER_Y = 56f
    const val SHOULDER_HALF = 100f
    const val BODY_BOTTOM = 178f

    // Features sit in the upper-middle of the face (adults), not low (babies).
    val browY = HEAD_CY - 12f        // -52
    val eyeY = HEAD_CY - 2f          // -42
    const val eyeGapX = 26f
    val noseY = HEAD_CY + 20f        // -20
    val mouthY = HEAD_CY + 42f       // 2
}

private val BuddyTop = Color(0xFF4C63C7)       // knit sweater
private val BuddyTopDark = Color(0xFF35479A)
private val BuddyCollar = Color(0xFFE9ECF6)
private val GlassFrame = Color(0xFF2B2B33)
private val CapBand = Color(0xFF2C3150)
private val CapBoard = Color(0xFF20233A)
private val CapTassel = Color(0xFFF2C14E)
private val BuddyMouthCavity = Color(0xFF7A3B38)
private val BuddyTongue = Color(0xFFF08C86)
private val BuddyTeeth = Color(0xFFFFFFFF)
private val BuddyLip = Color(0xFFC46E62)

@Composable
fun BuddyAvatarRenderer(
    frame: AvatarFrame,
    modifier: Modifier = Modifier
) {
    val interaction = rememberAvatarInteraction()
    val mouthPop = rememberPopOnChange(frame.viseme)

    Box(
        modifier = modifier.then(interaction.modifier),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pulse = interaction.pulse
            val scaleFactor = (size.minDimension / 270f) * (1f + pulse * 0.05f)
            val cx = size.width / 2f
            val cy = size.height * 0.52f

            val expr = expressionFor(frame, pulse)

            val effPupilX = frame.pupilOffsetX * 0.6f + interaction.gazeX * 4f
            val effPupilY = frame.pupilOffsetY * 0.6f + interaction.gazeY * 3f + expr.gazeBiasY
            val effHeadY = frame.headRotationY + interaction.gazeX * 6f
            val effHeadX = frame.headRotationX + interaction.gazeY * 3.5f
            val armSway = frame.bodySway * 0.15f
            val breathScaleY = 1f + frame.bodyBreathing * 0.0020f + pulse * 0.035f
            val headTurnSqueeze = 1f - (abs(effHeadY) / 90f * 0.14f).coerceIn(0f, 0.14f)

            translate(left = cx, top = cy) {
                withBuddyScale(scaleFactor, Offset.Zero) {
                    drawBuddyShadow()

                    // Body, arms and neck sway gently together and do NOT track the head.
                    rotate(frame.bodySway * 0.4f + frame.bodyLean * 0.5f, pivot = Offset(0f, BuddyLayout.SHOULDER_Y)) {
                        scale(1f, breathScaleY, pivot = Offset(0f, BuddyLayout.BODY_BOTTOM)) {
                            drawBuddyArm(isLeft = true, sway = armSway)
                            drawBuddyArm(isLeft = false, sway = armSway)
                            drawBuddyBody()
                            drawBuddyNeck()
                        }
                    }

                    // Head + face turn together, pivoting on top of the neck.
                    val headPivot = Offset(0f, BuddyLayout.NECK_TOP)
                    rotate(frame.headRotationZ, pivot = headPivot) {
                        rotate(effHeadX * 0.6f, pivot = headPivot) {
                            rotate(effHeadY, pivot = headPivot) {
                                scale(headTurnSqueeze, 1f, pivot = headPivot) {
                                    drawBuddyEars()
                                    drawBuddyHead()
                                    drawBuddyCap()
                                    drawBuddyCheeks(expr.cheek)
                                    drawBuddyBrows(expr)
                                    drawBuddyEyes(frame, expr, effPupilX, effPupilY)
                                    drawBuddyGlasses()
                                    drawBuddyNose()
                                    scale(mouthPop, mouthPop, pivot = Offset(0f, BuddyLayout.mouthY)) {
                                        drawBuddyMouth(frame, expr)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            interaction.tapPosition?.let { pos ->
                if (pulse > 0.01f) {
                    drawCircle(
                        color = AuroraTeal.copy(alpha = pulse * 0.4f),
                        radius = 26f + (1f - pulse) * 46f,
                        center = pos,
                        style = Stroke(width = 2.5f + pulse * 1.5f)
                    )
                }
            }
        }
    }
}

// ---- Expression model ----------------------------------------------------------------

private enum class MouthMode { Smile, Talk, Grin, Frown, Wavy }

private class BuddyExpr(
    val browLift: Float,
    val browInner: Float,
    val browAsymmetric: Boolean,
    val mouthMode: MouthMode,
    val mouthAmount: Float,
    val eyeOpen: Float,
    val cheek: Float,
    val sparkleEyes: Boolean,
    val gazeBiasY: Float
)

private fun expressionFor(frame: AvatarFrame, pulse: Float): BuddyExpr {
    val smile = (frame.smileAmount + pulse * 0.5f).coerceIn(0f, 1f)
    return when (frame.state) {
        AvatarState.Happy -> BuddyExpr(-5f, -2f, false, MouthMode.Smile, 0.75f, 0.9f, 0.4f, false, 0f)
        AvatarState.Celebrating -> BuddyExpr(-8f, -3f, false, MouthMode.Grin, 1f, 0.8f, 0.5f, true, 0f)
        AvatarState.Thinking -> BuddyExpr(-2f, 1f, true, MouthMode.Smile, 0.2f, 1f, 0.08f, false, -6f)
        AvatarState.Confused -> BuddyExpr(2f, 4f, false, MouthMode.Wavy, 0.5f, 1f, 0.12f, false, 2f)
        AvatarState.Listening -> BuddyExpr(-4f, -1f, false, MouthMode.Smile, 0.4f, 1f, 0.15f, false, 0f)
        AvatarState.Speaking, AvatarState.Explaining ->
            BuddyExpr(-3f + frame.eyebrowOffset * -6f, 0f, false, MouthMode.Talk, 0.5f, 1f, 0.12f + smile * 0.2f, false, 0f)
        AvatarState.Idle -> BuddyExpr(-2f, 0f, false, MouthMode.Smile, 0.35f + smile * 0.3f, 1f, 0.1f + smile * 0.2f, false, 0f)
    }
}

// ---- Body ----------------------------------------------------------------------------

private fun DrawScope.drawBuddyShadow() {
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(Color.Black.copy(alpha = 0.20f), Color.Transparent),
            center = Offset(0f, BuddyLayout.BODY_BOTTOM + 14f),
            radius = 110f
        ),
        topLeft = Offset(-110f, BuddyLayout.BODY_BOTTOM + 2f),
        size = Size(220f, 34f)
    )
}

private fun DrawScope.drawBuddyNeck() {
    val top = BuddyLayout.NECK_TOP
    val bottom = BuddyLayout.NECK_BOTTOM
    val ht = BuddyLayout.NECK_HALF_TOP
    val hb = BuddyLayout.NECK_HALF_BOTTOM
    val path = Path().apply {
        moveTo(-ht, top); lineTo(ht, top); lineTo(hb, bottom); lineTo(-hb, bottom); close()
    }
    drawPath(path, brush = Brush.verticalGradient(listOf(SkinMid, SkinShadow), startY = top, endY = bottom))
    // Under-chin shadow so the neck sits behind the jaw.
    drawArc(
        color = SkinShadow.copy(alpha = 0.45f),
        startAngle = 20f, sweepAngle = 140f, useCenter = false,
        topLeft = Offset(-ht - 4f, top - 6f), size = Size((ht + 4f) * 2f, 18f),
        style = Stroke(width = 5f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawBuddyBody() {
    val neckBase = BuddyLayout.NECK_BOTTOM - 6f
    val shoulderY = BuddyLayout.SHOULDER_Y
    val half = BuddyLayout.SHOULDER_HALF
    val bottom = BuddyLayout.BODY_BOTTOM

    // Broad-shouldered sweater/bust silhouette.
    val body = Path().apply {
        moveTo(-BuddyLayout.NECK_HALF_BOTTOM - 4f, neckBase)
        cubicTo(-half * 0.6f, shoulderY - 10f, -half, shoulderY - 2f, -half, shoulderY + 14f)
        lineTo(-half * 0.97f, bottom - 30f)
        cubicTo(-half * 0.97f, bottom, -half * 0.5f, bottom + 8f, 0f, bottom + 8f)
        cubicTo(half * 0.5f, bottom + 8f, half * 0.97f, bottom, half * 0.97f, bottom - 30f)
        lineTo(half, shoulderY + 14f)
        cubicTo(half, shoulderY - 2f, half * 0.6f, shoulderY - 10f, BuddyLayout.NECK_HALF_BOTTOM + 4f, neckBase)
        // Neckline dip under the chin.
        cubicTo(BuddyLayout.NECK_HALF_BOTTOM, neckBase + 10f, -BuddyLayout.NECK_HALF_BOTTOM, neckBase + 10f, -BuddyLayout.NECK_HALF_BOTTOM - 4f, neckBase)
        close()
    }
    drawPath(body, brush = Brush.verticalGradient(listOf(BuddyTop, BuddyTopDark), startY = shoulderY, endY = bottom))

    // Crew collar trim around the neckline.
    drawArc(
        color = BuddyCollar,
        startAngle = 15f, sweepAngle = 150f, useCenter = false,
        topLeft = Offset(-BuddyLayout.NECK_HALF_BOTTOM - 8f, neckBase - 4f),
        size = Size((BuddyLayout.NECK_HALF_BOTTOM + 8f) * 2f, 26f),
        style = Stroke(width = 5f, cap = StrokeCap.Round)
    )
    // Soft roundness shading on one side.
    drawArc(
        color = Color.White.copy(alpha = 0.08f),
        startAngle = 150f, sweepAngle = 120f, useCenter = false,
        topLeft = Offset(-half * 0.8f, shoulderY + 14f), size = Size(half * 1.0f, bottom - shoulderY),
        style = Stroke(width = 9f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawBuddyArm(isLeft: Boolean, sway: Float) {
    val dir = if (isLeft) -1f else 1f
    val half = BuddyLayout.SHOULDER_HALF
    val topY = BuddyLayout.SHOULDER_Y
    val handY = BuddyLayout.BODY_BOTTOM - 40f
    val attachX = dir * (half - 12f)
    val outerX = dir * (half + 14f)
    val handX = dir * (half + 2f)
    val pivot = Offset(attachX, topY)

    rotate(sway * dir, pivot = pivot) {
        val arm = Path().apply {
            moveTo(attachX, topY - 2f)
            cubicTo(outerX, topY + 8f, outerX, (topY + handY) / 2f, outerX - dir * 3f, handY - 14f)
            cubicTo(outerX - dir * 4f, handY - 2f, attachX + dir * 3f, handY, attachX, handY - 16f)
            cubicTo(attachX - dir * 2f, (topY + handY) / 2f, attachX - dir * 2f, topY + 14f, attachX, topY - 2f)
            close()
        }
        // Sleeve (sweater) up top, skin hand at the end.
        drawPath(
            arm,
            brush = Brush.verticalGradient(
                colors = listOf(BuddyTop, BuddyTopDark, BuddyTopDark, SkinMid),
                startY = topY, endY = handY
            )
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(SkinLight, SkinMid), center = Offset(handX, handY - 4f), radius = 20f),
            radius = 13f, center = Offset(handX, handY)
        )
        drawCircle(color = SkinShadow.copy(alpha = 0.3f), radius = 13f, center = Offset(handX, handY), style = Stroke(width = 1f))
    }
}

// ---- Head & face ---------------------------------------------------------------------

private fun DrawScope.drawBuddyHead() {
    val cy = BuddyLayout.HEAD_CY
    val rx = BuddyLayout.HEAD_RX
    val ry = BuddyLayout.HEAD_RY
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(SkinLight, SkinMid, SkinShadow),
            center = Offset(-rx * 0.22f, cy - ry * 0.3f),
            radius = ry * 1.25f
        ),
        topLeft = Offset(-rx, cy - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    // Jaw definition — a soft shadow along the lower face gives a defined chin/jawline
    // rather than a round baby cheek.
    drawArc(
        color = SkinShadow.copy(alpha = 0.20f),
        startAngle = 30f, sweepAngle = 120f, useCenter = false,
        topLeft = Offset(-rx * 0.86f, cy + ry * 0.05f),
        size = Size(rx * 1.72f, ry * 0.9f),
        style = Stroke(width = rx * 0.16f)
    )
}

private fun DrawScope.drawBuddyEars() {
    val rx = BuddyLayout.HEAD_RX
    val earY = BuddyLayout.eyeY + 10f
    listOf(-rx * 0.99f, rx * 0.99f).forEach { x ->
        drawOval(
            brush = Brush.radialGradient(listOf(SkinMid, SkinShadow), center = Offset(x, earY), radius = 12f),
            topLeft = Offset(x - 7f, earY - 11f), size = Size(14f, 22f)
        )
    }
}

/**
 * A graduation mortarboard in place of hair — an unmistakable "education / tutor" cue: a
 * skull cap hugging the crown, a wide flat board on top, a centre button and a gold tassel
 * hanging off to one side.
 */
private fun DrawScope.drawBuddyCap() {
    val cy = BuddyLayout.HEAD_CY
    val rx = BuddyLayout.HEAD_RX
    val ry = BuddyLayout.HEAD_RY
    val top = cy - ry

    // Skull cap hugging the crown, brim dipping slightly onto the forehead.
    val cap = Path().apply {
        moveTo(-rx * 1.0f, top + ry * 0.58f)
        cubicTo(-rx * 1.06f, top + ry * 0.1f, -rx * 0.5f, top - ry * 0.08f, 0f, top - ry * 0.08f)
        cubicTo(rx * 0.5f, top - ry * 0.08f, rx * 1.06f, top + ry * 0.1f, rx * 1.0f, top + ry * 0.58f)
        cubicTo(rx * 0.55f, top + ry * 0.4f, -rx * 0.55f, top + ry * 0.4f, -rx * 1.0f, top + ry * 0.58f)
        close()
    }
    drawPath(cap, brush = Brush.verticalGradient(listOf(CapBand, CapBoard), startY = top - 6f, endY = top + ry * 0.58f))

    // Flat mortarboard: a wide diamond (board seen at a slight angle), overhanging the head.
    val bcy = top - ry * 0.06f
    val hw = rx * 1.4f
    val hh = ry * 0.26f
    val board = Path().apply {
        moveTo(-hw, bcy)
        lineTo(0f, bcy - hh)
        lineTo(hw, bcy)
        lineTo(0f, bcy + hh)
        close()
    }
    drawPath(board, CapBoard)
    drawLine(Color.White.copy(alpha = 0.12f), Offset(-hw, bcy), Offset(0f, bcy - hh), strokeWidth = 2f)
    drawLine(Color.White.copy(alpha = 0.12f), Offset(0f, bcy - hh), Offset(hw, bcy), strokeWidth = 2f)

    // Centre button + gold tassel draping off the right corner.
    drawCircle(CapTassel, radius = 4f, center = Offset(0f, bcy))
    val corner = Offset(hw, bcy)
    drawLine(CapTassel, Offset(0f, bcy), corner, strokeWidth = 2.4f, cap = StrokeCap.Round)
    val hangBot = Offset(corner.x + 4f, cy - ry * 0.15f)
    drawLine(CapTassel, corner, hangBot, strokeWidth = 2.4f, cap = StrokeCap.Round)
    drawRoundRect(
        color = CapTassel,
        topLeft = Offset(hangBot.x - 4f, hangBot.y),
        size = Size(8f, 12f),
        cornerRadius = CornerRadius(3f)
    )
}

private fun DrawScope.drawBuddyCheeks(strength: Float) {
    if (strength < 0.05f) return
    val cheekY = BuddyLayout.eyeY + 30f
    listOf(-34f, 34f).forEach { x ->
        drawCircle(
            color = CheekBlush.copy(alpha = 0.10f + strength * 0.22f),
            radius = 10f + strength * 3f,
            center = Offset(x, cheekY)
        )
    }
}

private fun DrawScope.drawBuddyBrows(expr: BuddyExpr) {
    val gap = BuddyLayout.eyeGapX
    listOf(-1f, 1f).forEach { side ->
        val raise = if (expr.browAsymmetric && side > 0f) expr.browLift - 7f else expr.browLift
        val y = BuddyLayout.browY + raise
        val innerX = side * (gap - 12f)
        val outerX = side * (gap + 14f)
        drawLine(
            color = HairBrown,
            start = Offset(outerX, y + 1f),
            end = Offset(innerX, y + expr.browInner),
            strokeWidth = 4.5f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawBuddyNose() {
    val y = BuddyLayout.noseY
    val bridge = Path().apply {
        moveTo(-2f, y - 12f)
        quadraticTo(-4f, y, 1f, y + 3f)
    }
    drawPath(bridge, color = SkinShadow.copy(alpha = 0.5f), style = Stroke(width = 1.8f, cap = StrokeCap.Round))
    drawOval(color = SkinShadow.copy(alpha = 0.35f), topLeft = Offset(-4.5f, y + 1f), size = Size(4f, 2.6f))
    drawOval(color = SkinShadow.copy(alpha = 0.35f), topLeft = Offset(0.5f, y + 1f), size = Size(4f, 2.6f))
}

private fun DrawScope.drawBuddyEyes(frame: AvatarFrame, expr: BuddyExpr, pupilX: Float, pupilY: Float) {
    val eyeY = BuddyLayout.eyeY
    val blink = (1f - frame.eyeBlinkProgress * 0.92f).coerceIn(0.06f, 1f)
    val open = expr.eyeOpen * blink
    val surprise = 1f + frame.eyeSurprise * 0.28f
    val gap = BuddyLayout.eyeGapX

    listOf(-gap, gap).forEach { eyeX ->
        // Smaller almond eye (wider than tall) — mature, not the round baby saucer.
        val w = 26f * surprise
        val h = 17f * open * surprise
        drawOval(color = Color.White, topLeft = Offset(eyeX - w / 2f, eyeY - h / 2f), size = Size(w, h))

        if (open > 0.3f) {
            val irisR = 8.6f * surprise
            val ix = eyeX + pupilX
            val iy = eyeY + pupilY
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(lerp(EyeBrown, Color.White, 0.2f), EyeBrown, Color(0xFF1A0F0A)),
                    center = Offset(ix, iy), radius = irisR
                ),
                radius = irisR, center = Offset(ix, iy)
            )
            drawCircle(color = Color(0xFF120A08), radius = irisR * 0.5f, center = Offset(ix, iy))
            drawCircle(color = Color.White.copy(alpha = 0.9f), radius = irisR * 0.3f, center = Offset(ix - irisR * 0.35f, iy - irisR * 0.4f))
            if (expr.sparkleEyes) {
                drawCircle(color = Color.White.copy(alpha = 0.85f), radius = irisR * 0.28f, center = Offset(ix + irisR * 0.3f, iy + irisR * 0.3f))
            }
        }
        // Upper lash line.
        drawArc(
            color = Color(0xFF2A1E18).copy(alpha = 0.55f),
            startAngle = 200f, sweepAngle = 140f, useCenter = false,
            topLeft = Offset(eyeX - w / 2f - 1f, eyeY - h / 2f - 3f),
            size = Size(w + 2f, h + 5f),
            style = Stroke(width = 2f, cap = StrokeCap.Round)
        )
    }
}

/** Rounded rectangular spectacles — the strongest single "tutor / teacher" visual cue. */
private fun DrawScope.drawBuddyGlasses() {
    val eyeY = BuddyLayout.eyeY
    val gap = BuddyLayout.eyeGapX
    val lensW = 34f
    val lensH = 28f
    listOf(-gap, gap).forEach { eyeX ->
        drawRoundRect(
            color = Color.White.copy(alpha = 0.10f),
            topLeft = Offset(eyeX - lensW / 2f, eyeY - lensH / 2f),
            size = Size(lensW, lensH),
            cornerRadius = CornerRadius(9f)
        )
        drawRoundRect(
            color = GlassFrame,
            topLeft = Offset(eyeX - lensW / 2f, eyeY - lensH / 2f),
            size = Size(lensW, lensH),
            cornerRadius = CornerRadius(9f),
            style = Stroke(width = 2.6f)
        )
    }
    // Bridge across the nose.
    drawLine(GlassFrame, Offset(-gap + lensW / 2f - 2f, eyeY - 2f), Offset(gap - lensW / 2f + 2f, eyeY - 2f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    // Temple arms out to the ears.
    val rx = BuddyLayout.HEAD_RX
    drawLine(GlassFrame, Offset(-gap - lensW / 2f, eyeY - 4f), Offset(-rx * 0.96f, eyeY - 2f), strokeWidth = 2.6f, cap = StrokeCap.Round)
    drawLine(GlassFrame, Offset(gap + lensW / 2f, eyeY - 4f), Offset(rx * 0.96f, eyeY - 2f), strokeWidth = 2.6f, cap = StrokeCap.Round)
}

private fun DrawScope.drawBuddyMouth(frame: AvatarFrame, expr: BuddyExpr) {
    val y = BuddyLayout.mouthY
    val speaking = frame.state == AvatarState.Speaking || frame.state == AvatarState.Explaining
    if (speaking && frame.viseme != Viseme.Rest && frame.viseme != Viseme.Closed) {
        drawVisemeMouth(frame.viseme, y)
        return
    }
    when (expr.mouthMode) {
        MouthMode.Smile -> {
            val a = expr.mouthAmount.coerceIn(0f, 1f)
            drawArc(
                color = BuddyLip,
                startAngle = 12f, sweepAngle = 156f, useCenter = false,
                topLeft = Offset(-14f, y - 5f - a * 3f),
                size = Size(28f, 10f + a * 8f),
                style = Stroke(width = 3.4f, cap = StrokeCap.Round)
            )
        }
        MouthMode.Grin -> {
            val mouth = Path().apply {
                moveTo(-17f, y - 3f)
                cubicTo(-8f, y - 9f, 8f, y - 9f, 17f, y - 3f)
                cubicTo(12f, y + 16f, -12f, y + 16f, -17f, y - 3f)
                close()
            }
            drawPath(mouth, BuddyMouthCavity)
            drawArc(color = BuddyTongue, startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(-9f, y + 5f), size = Size(18f, 15f))
            drawRoundRect(color = BuddyTeeth, topLeft = Offset(-14f, y - 5f), size = Size(28f, 6f), cornerRadius = CornerRadius(3f))
        }
        MouthMode.Talk -> drawVisemeMouth(frame.viseme, y)
        MouthMode.Frown -> drawArc(
            color = BuddyLip,
            startAngle = 192f, sweepAngle = 156f, useCenter = false,
            topLeft = Offset(-13f, y + 2f), size = Size(26f, 11f),
            style = Stroke(width = 3.4f, cap = StrokeCap.Round)
        )
        MouthMode.Wavy -> {
            val wave = Path().apply {
                moveTo(-14f, y)
                cubicTo(-7f, y - 5f, -3f, y + 5f, 0f, y)
                cubicTo(3f, y - 5f, 7f, y + 5f, 14f, y)
            }
            drawPath(wave, color = BuddyLip, style = Stroke(width = 3.4f, cap = StrokeCap.Round))
        }
    }
}

private fun DrawScope.drawVisemeMouth(viseme: Viseme, y: Float) {
    when (viseme) {
        Viseme.Rest, Viseme.Closed -> drawRoundRect(
            color = BuddyLip, topLeft = Offset(-12f, y - 2f), size = Size(24f, 6f), cornerRadius = CornerRadius(3f)
        )
        Viseme.Wide -> {
            drawOval(color = BuddyMouthCavity, topLeft = Offset(-16f, y - 5f), size = Size(32f, 12f))
            drawRoundRect(color = BuddyTeeth, topLeft = Offset(-12f, y - 4f), size = Size(24f, 4f), cornerRadius = CornerRadius(2f))
        }
        Viseme.Open -> {
            drawOval(color = BuddyLip, topLeft = Offset(-13f, y - 9f), size = Size(26f, 21f))
            drawOval(color = BuddyMouthCavity, topLeft = Offset(-9f, y - 3f), size = Size(18f, 12f))
            drawArc(color = BuddyTongue, startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(-7f, y + 4f), size = Size(14f, 10f))
        }
        Viseme.Round -> {
            drawOval(color = BuddyLip, topLeft = Offset(-8f, y - 9f), size = Size(16f, 20f))
            drawOval(color = BuddyMouthCavity, topLeft = Offset(-4.5f, y - 3f), size = Size(9f, 10f))
        }
        Viseme.FV -> {
            drawPath(
                Path().apply { moveTo(-12f, y + 3f); cubicTo(-4f, y - 5f, 4f, y - 5f, 12f, y + 3f) },
                color = BuddyLip, style = Stroke(width = 2.6f, cap = StrokeCap.Round)
            )
            drawRoundRect(color = BuddyTeeth, topLeft = Offset(-9f, y - 1f), size = Size(18f, 4f), cornerRadius = CornerRadius(2f))
        }
        Viseme.Th -> {
            drawRoundRect(color = BuddyLip, topLeft = Offset(-8f, y - 1f), size = Size(16f, 7f), cornerRadius = CornerRadius(3.5f))
            drawRoundRect(color = BuddyTongue, topLeft = Offset(-3.5f, y - 6f), size = Size(7f, 7f), cornerRadius = CornerRadius(3f))
        }
        Viseme.Smush -> drawOval(color = BuddyLip, topLeft = Offset(-13f, y - 4f), size = Size(26f, 10f))
        Viseme.Kiss -> drawOval(color = BuddyLip, topLeft = Offset(-7f, y - 4f), size = Size(14f, 10f))
    }
}

private fun DrawScope.withBuddyScale(scaleFactor: Float, pivot: Offset, block: DrawScope.() -> Unit) {
    withTransform({
        translate(pivot.x, pivot.y)
        scale(scaleFactor, scaleFactor, pivot = Offset.Zero)
        translate(-pivot.x, -pivot.y)
    }, block)
}
