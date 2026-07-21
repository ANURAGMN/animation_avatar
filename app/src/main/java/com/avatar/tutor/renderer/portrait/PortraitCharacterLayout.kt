package com.avatar.tutor.renderer.portrait

import androidx.compose.ui.graphics.Color
import com.avatar.tutor.core.TutorCharacter

data class PortraitLayout(
    val mouthCenterX: Float = 0.5f,
    val mouthCenterY: Float = 0.48f,
    val leftEyeX: Float = 0.365f,
    val rightEyeX: Float = 0.635f,
    val eyeY: Float = 0.355f,
    val eyeWidth: Float = 0.155f,
    val eyeHeight: Float = 0.048f,
    val cheekY: Float = 0.44f,
    val handLeftX: Float = 0.24f,
    val handRightX: Float = 0.76f,
    val handY: Float = 0.68f,
    val skinTone: Color = Color(0xFFFFE0C2),
    val cheekBlush: Color = Color(0xFFFF9E8E),
    val imageScale: Float = 0.9f
)

object PortraitCharacterLayout {
    fun forCharacter(character: TutorCharacter): PortraitLayout = when (character) {
        TutorCharacter.Boy -> PortraitLayout(
            mouthCenterY = 0.492f,
            eyeY = 0.358f,
            leftEyeX = 0.37f,
            rightEyeX = 0.63f,
            cheekY = 0.445f,
            handY = 0.7f,
            skinTone = Color(0xFFFFDCC4),
            imageScale = 0.9f
        )
        TutorCharacter.Girl -> PortraitLayout(
            mouthCenterY = 0.478f,
            eyeY = 0.348f,
            leftEyeX = 0.362f,
            rightEyeX = 0.638f,
            cheekY = 0.432f,
            handY = 0.67f,
            skinTone = Color(0xFFFFE8D8),
            cheekBlush = Color(0xFFFFB0C0),
            imageScale = 0.92f
        )
        // Free and Orb don't use the portrait pipeline; default layout keeps the when exhaustive.
        TutorCharacter.Free, TutorCharacter.Orb -> PortraitLayout()
    }
}
