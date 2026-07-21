package com.avatar.tutor.renderer.portrait

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.avatar.tutor.R
import com.avatar.tutor.core.AvatarFrame
import com.avatar.tutor.core.AvatarState
import com.avatar.tutor.core.HandGesture
import com.avatar.tutor.core.TutorCharacter
import com.avatar.tutor.core.Viseme
import com.avatar.tutor.renderer.rememberAvatarInteraction
import com.avatar.tutor.renderer.rememberPopOnChange
import com.avatar.tutor.ui.theme.AuroraTeal
import kotlin.math.abs

@Composable
fun PortraitAvatarRenderer(
    frame: AvatarFrame,
    character: TutorCharacter,
    modifier: Modifier = Modifier
) {
    val interaction = rememberAvatarInteraction()
    val pulse = interaction.pulse

    val drawable = when (character) {
        TutorCharacter.Boy -> R.drawable.avatar_boy
        TutorCharacter.Girl -> R.drawable.avatar_girl
        // Free and Orb never reach the portrait renderer; fallback keeps the when exhaustive.
        TutorCharacter.Free, TutorCharacter.Orb -> R.drawable.avatar_boy
    }

    val layout = PortraitCharacterLayout.forCharacter(character)
    val isIdle = frame.state == AvatarState.Idle && frame.viseme == Viseme.Rest
    val displayViseme = if (isIdle) Viseme.Rest else frame.viseme
    // Softens the otherwise-instant snap between discrete viseme mouth shapes. Kept gentle
    // so rapid speech doesn't read as a vibrating mouth.
    val mouthPop = rememberPopOnChange(displayViseme, restScale = 0.92f, durationMs = 70)
    val smileBoost = (
        (if (isIdle) frame.smileAmount.coerceAtLeast(0.35f) else frame.smileAmount) + pulse * 0.5f
        ).coerceIn(0f, 1f)

    // Continuous close/open + smile squint so eyes aren't a static stare.
    val blinkProgress = (frame.eyeBlinkProgress + frame.eyeSquint * 0.28f).coerceIn(0f, 1f)

    // A tap turns the head slightly toward the touch point and swaps in a quick wave.
    val headMotion = frame.headRotationZ + frame.headRotationY * 0.45f + interaction.gazeX * 6f
    val effectiveRightGesture = if (pulse > 0.15f) HandGesture.Wave else frame.rightHandGesture
    val effectiveRightArmAngle = frame.rightArmAngle + pulse * 26f
    // A wider head turn narrows the portrait a touch, faking perspective on the flat art.
    val turnSqueeze = 1f - (abs(frame.headRotationY) / 90f * 0.12f).coerceIn(0f, 0.12f)

    Box(
        modifier = modifier.then(interaction.modifier),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    rotationZ = headMotion
                    rotationX = frame.headRotationX * 0.12f + frame.bodyLean * 0.04f
                    scaleX = (1f + frame.bodyBreathing * 0.0018f + pulse * 0.05f) * turnSqueeze
                    scaleY = 1f + frame.bodyBreathing * 0.0025f + pulse * 0.05f
                    translationY = frame.bodySway * 0.55f - frame.bodyBounce * 0.85f
                    translationX = frame.bodyLean * 0.35f
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize(layout.imageScale)) {
                drawPortraitShadow(size.width, size.height)
            }

            Image(
                painter = painterResource(drawable),
                contentDescription = "${character.name} tutor avatar",
                modifier = Modifier.fillMaxSize(layout.imageScale),
                contentScale = ContentScale.Fit
            )

            Canvas(modifier = Modifier.fillMaxSize(layout.imageScale)) {
                drawCheekBlush(layout, size.width, size.height, smileBoost)

                val mouthCenter = Offset(
                    size.width * layout.mouthCenterX,
                    size.height * layout.mouthCenterY
                )
                val mouthScale = size.width / 320f
                scale(scaleX = mouthPop, scaleY = mouthPop, pivot = mouthCenter) {
                    drawViseme(displayViseme, mouthCenter, mouthScale, smileAmount = smileBoost)
                }

                if (blinkProgress > 0f) {
                    drawBlinkOverlay(layout, size.width, size.height, blinkProgress)
                }

                drawHandOverlay(
                    layout = layout,
                    width = size.width,
                    height = size.height,
                    leftGesture = frame.leftHandGesture,
                    rightGesture = effectiveRightGesture,
                    leftAngle = frame.leftArmAngle,
                    rightAngle = effectiveRightArmAngle
                )
            }
        }

        // Full-size, untransformed overlay so the tap ripple lands exactly where you touched.
        Canvas(modifier = Modifier.fillMaxSize()) {
            val pos = interaction.tapPosition
            if (pos != null && pulse > 0.01f) {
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
