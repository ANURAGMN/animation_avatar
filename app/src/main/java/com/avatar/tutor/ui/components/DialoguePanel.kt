package com.avatar.tutor.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.avatar.tutor.ui.theme.AuroraBlue
import com.avatar.tutor.ui.theme.AuroraTeal
import com.avatar.tutor.ui.theme.SurfaceCard
import com.avatar.tutor.ui.theme.TextMuted
import com.avatar.tutor.ui.theme.TextPrimary
import com.avatar.tutor.ui.theme.TextSecondary

@Composable
fun DialoguePanel(
    spokenText: String,
    streamingText: String,
    isProcessing: Boolean,
    modifier: Modifier = Modifier
) {
    val displayText = when {
        spokenText.isNotEmpty() -> spokenText
        streamingText.isNotEmpty() -> streamingText
        isProcessing -> "Preparing your lesson..."
        else -> "Tap \"Start Lesson\" and your tutor will guide you through the topic."
    }
    val isSpeaking = spokenText.isNotEmpty()
    val isStreaming = streamingText.isNotEmpty() && spokenText.isEmpty()

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = when {
                isSpeaking -> "Tutor says"
                isStreaming -> "Composing"
                isProcessing -> "Thinking"
                else -> "Lesson"
            },
            style = MaterialTheme.typography.labelMedium,
            color = TextMuted,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            SurfaceCard,
                            Color(0xFF1E2840)
                        )
                    )
                )
                .border(
                    1.dp,
                    Brush.linearGradient(
                        listOf(
                            if (isSpeaking) AuroraTeal.copy(0.4f) else AuroraBlue.copy(0.25f),
                            Color.Transparent
                        )
                    ),
                    RoundedCornerShape(20.dp)
                )
                .padding(20.dp)
        ) {
            AnimatedContent(
                targetState = displayText,
                transitionSpec = {
                    (fadeIn(tween(250)) + slideInVertically { it / 4 })
                        .togetherWith(fadeOut(tween(150)) + slideOutVertically { -it / 4 })
                },
                label = "dialogueText"
            ) { text ->
                Text(
                    text = text,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isSpeaking) TextPrimary else TextSecondary,
                    textAlign = TextAlign.Start,
                    lineHeight = MaterialTheme.typography.bodyLarge.lineHeight
                )
            }
        }
    }
}
