package com.avatar.tutor.renderer

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.avatar.tutor.core.AvatarFrame
import com.avatar.tutor.core.TutorCharacter
import com.avatar.tutor.renderer.portrait.PortraitAvatarRenderer

enum class AvatarRendererMode {
    Portrait,
    Compose,
    Rive
}

@Composable
fun AvatarDisplay(
    frame: AvatarFrame,
    mode: AvatarRendererMode,
    character: TutorCharacter = TutorCharacter.Boy,
    modifier: Modifier = Modifier,
    riveConfig: RiveAvatarConfig = RiveAvatarConfig.Default,
    outfitVariant: Int = 0,
    hairStyle: Int = 0,
    hairColor: Int = 0,
    glassesStyle: Int = 0,
    glassesColor: Int = 0,
    neckStyle: Int = 0,
    underEyeLine: Boolean = false,
    moodOverride: Int = 0,
    gestureOverride: Int = 0,
    spinTrigger: Int = 0
) {
    val isComposeCharacter = character == TutorCharacter.Free || character == TutorCharacter.Orb
    val effectiveMode = when {
        isComposeCharacter && mode != AvatarRendererMode.Rive -> AvatarRendererMode.Compose
        character.usesPortrait && mode == AvatarRendererMode.Compose -> AvatarRendererMode.Portrait
        else -> mode
    }

    when (effectiveMode) {
        AvatarRendererMode.Portrait -> PortraitAvatarRenderer(
            frame = frame,
            character = character,
            modifier = modifier
        )
        AvatarRendererMode.Rive -> RiveAvatarRenderer(
            frame = frame,
            modifier = modifier,
            config = riveConfig
        )
        // Two Compose-drawn characters: Free is the code-drawn character, Orb is the
        // reactive glowing visual.
        AvatarRendererMode.Compose ->
            if (character == TutorCharacter.Orb) {
                OrbAvatarRenderer(frame = frame, modifier = modifier)
            } else {
                AvatarRenderer(
                    frame = frame,
                    modifier = modifier,
                    outfitVariant = outfitVariant,
                    hairStyle = hairStyle,
                    hairColor = hairColor,
                    glassesStyle = glassesStyle,
                    glassesColor = glassesColor,
                    neckStyle = neckStyle,
                    underEyeLine = underEyeLine,
                    moodOverride = moodOverride,
                    gestureOverride = gestureOverride,
                    spinTrigger = spinTrigger
                )
            }
    }
}
