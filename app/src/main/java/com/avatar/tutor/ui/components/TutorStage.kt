package com.avatar.tutor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.avatar.tutor.core.AvatarFrame
import com.avatar.tutor.core.TutorCharacter
import com.avatar.tutor.renderer.AvatarDisplay
import com.avatar.tutor.renderer.AvatarRendererMode
import com.avatar.tutor.renderer.RiveAvatarConfig
import com.avatar.tutor.ui.theme.AuroraBlue
import com.avatar.tutor.ui.theme.AuroraPurple
import com.avatar.tutor.ui.theme.AuroraTeal
import com.avatar.tutor.ui.theme.Midnight

@Composable
fun TutorStage(
    frame: AvatarFrame,
    rendererMode: AvatarRendererMode,
    character: TutorCharacter,
    riveConfig: RiveAvatarConfig,
    modifier: Modifier = Modifier,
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Midnight.copy(alpha = 0.85f),
                        Color(0xFF121A28),
                        Midnight.copy(alpha = 0.75f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        AuroraBlue.copy(alpha = 0.25f),
                        AuroraPurple.copy(alpha = 0.12f),
                        AuroraTeal.copy(alpha = 0.2f)
                    )
                ),
                shape = RoundedCornerShape(28.dp)
            )
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraBlue.copy(alpha = 0.22f),
                            AuroraPurple.copy(alpha = 0.1f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.48f),
                        radius = size.minDimension * 0.62f
                    ),
                    center = Offset(size.width / 2f, size.height * 0.48f),
                    radius = size.minDimension * 0.62f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            AuroraTeal.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.72f),
                        radius = size.minDimension * 0.38f
                    ),
                    center = Offset(size.width / 2f, size.height * 0.72f),
                    radius = size.minDimension * 0.38f
                )
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.9f),
                        radius = size.width * 0.22f
                    ),
                    topLeft = Offset(size.width * 0.28f, size.height * 0.86f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.44f, size.height * 0.06f)
                )
            }
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        AvatarDisplay(
            frame = frame,
            mode = rendererMode,
            character = character,
            modifier = Modifier.fillMaxSize(),
            riveConfig = riveConfig,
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
