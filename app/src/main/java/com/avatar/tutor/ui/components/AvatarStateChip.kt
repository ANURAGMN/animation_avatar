package com.avatar.tutor.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.avatar.tutor.core.AvatarState
import com.avatar.tutor.ui.theme.StateCelebrating
import com.avatar.tutor.ui.theme.StateConfused
import com.avatar.tutor.ui.theme.StateExplaining
import com.avatar.tutor.ui.theme.StateHappy
import com.avatar.tutor.ui.theme.StateIdle
import com.avatar.tutor.ui.theme.StateListening
import com.avatar.tutor.ui.theme.StateSpeaking
import com.avatar.tutor.ui.theme.StateThinking

@Composable
fun AvatarStateChip(state: AvatarState, modifier: Modifier = Modifier) {
    val targetColor = when (state) {
        AvatarState.Idle -> StateIdle
        AvatarState.Listening -> StateListening
        AvatarState.Thinking -> StateThinking
        AvatarState.Speaking -> StateSpeaking
        AvatarState.Happy -> StateHappy
        AvatarState.Confused -> StateConfused
        AvatarState.Celebrating -> StateCelebrating
        AvatarState.Explaining -> StateExplaining
    }
    val color by animateColorAsState(targetColor, tween(320), label = "chipColor")
    val pulse by animateFloatAsState(
        if (state == AvatarState.Listening || state == AvatarState.Speaking || state == AvatarState.Explaining) 1f else 0.75f,
        tween(380),
        label = "chipPulse"
    )
    val scale by animateFloatAsState(
        if (state == AvatarState.Celebrating || state == AvatarState.Happy) 1.06f else 1f,
        tween(300),
        label = "chipScale"
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = 0.85f + pulse * 0.15f
            }
            .clip(RoundedCornerShape(20.dp))
            .background(color.copy(alpha = 0.18f))
            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = state.teachingLabel(),
            style = MaterialTheme.typography.labelMedium,
            color = color
        )
    }
}

private fun AvatarState.teachingLabel(): String = when (this) {
    AvatarState.Idle -> "👋 Ready"
    AvatarState.Listening -> "⏳ Waiting"
    AvatarState.Thinking -> "🤔 Thinking"
    AvatarState.Speaking -> "💡 Explaining"
    AvatarState.Happy -> "🎉 Great Job"
    AvatarState.Confused -> "😮 Interesting"
    AvatarState.Celebrating -> "🎉 Great Job"
    AvatarState.Explaining -> "💡 Explaining"
}
