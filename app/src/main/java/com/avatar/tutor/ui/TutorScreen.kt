package com.avatar.tutor.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.avatar.tutor.AvatarViewModel
import com.avatar.tutor.core.TutorCharacter
import com.avatar.tutor.renderer.AvatarRendererMode
import com.avatar.tutor.ui.components.AvatarStateChip
import com.avatar.tutor.ui.components.CharacterSelector
import com.avatar.tutor.ui.components.DialoguePanel
import com.avatar.tutor.ui.components.TutorStage
import com.avatar.tutor.ui.theme.AuroraBlue
import com.avatar.tutor.ui.theme.AuroraPurple
import com.avatar.tutor.ui.theme.AuroraTeal
import com.avatar.tutor.ui.theme.DeepSpace
import com.avatar.tutor.ui.theme.Midnight
import com.avatar.tutor.ui.theme.TextSecondary

@Composable
fun TutorScreen(viewModel: AvatarViewModel) {
    val frame by viewModel.frame.collectAsState()
    val currentText by viewModel.currentText.collectAsState()
    val spokenText by viewModel.spokenText.collectAsState()
    val state by viewModel.avatarState.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val rendererMode by viewModel.rendererMode.collectAsState()
    val character by viewModel.character.collectAsState()
    val outfitVariant by viewModel.outfitVariant.collectAsState()
    val hairStyle by viewModel.hairStyle.collectAsState()
    val glassesStyle by viewModel.glassesStyle.collectAsState()
    val hairColor by viewModel.hairColor.collectAsState()
    val glassesColor by viewModel.glassesColor.collectAsState()
    val neckStyle by viewModel.neckStyle.collectAsState()
    val underEyeLine by viewModel.underEyeLine.collectAsState()
    val moodOverride by viewModel.moodOverride.collectAsState()
    val gestureOverride by viewModel.gestureOverride.collectAsState()
    val spinTrigger by viewModel.spinTrigger.collectAsState()
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DeepSpace, Midnight, Color(0xFF0D1320))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AI Tutor",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Learn with a living guide",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                AvatarStateChip(state = state)
            }

            CharacterSelector(
                selected = character,
                onSelect = viewModel::selectCharacter
            )

            TutorStage(
                frame = frame,
                rendererMode = rendererMode,
                character = character,
                riveConfig = viewModel.riveConfig,
                outfitVariant = outfitVariant,
                hairStyle = hairStyle,
                hairColor = hairColor,
                glassesStyle = glassesStyle,
                glassesColor = glassesColor,
                neckStyle = neckStyle,
                underEyeLine = underEyeLine,
                moodOverride = moodOverride,
                gestureOverride = gestureOverride,
                spinTrigger = spinTrigger,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            )

            if (character == TutorCharacter.Free) {
                val outfitLabel = when (outfitVariant) {
                    1 -> "Outfit: Shirt"
                    2 -> "Outfit: Hoodie"
                    3 -> "Outfit: V-neck"
                    else -> "Outfit: Tee"
                }
                val hairLabel = when (hairStyle) {
                    1 -> "Hair: Side-part"
                    2 -> "Hair: Curly"
                    else -> "Hair: Tousled"
                }
                val glassesLabel = when (glassesStyle) {
                    1 -> "Specs: Round"
                    2 -> "Specs: None"
                    else -> "Specs: Classic"
                }
                val neckLabel = when (neckStyle) {
                    1 -> "Neck: Slim"
                    2 -> "Neck: Broad"
                    else -> "Neck: Regular"
                }
                val hairColorLabel = when (hairColor) {
                    1 -> "Color: Black"
                    2 -> "Color: Auburn"
                    else -> "Color: Brown"
                }
                val frameColorLabel = when (glassesColor) {
                    1 -> "Frame: Brown"
                    2 -> "Frame: Navy"
                    else -> "Frame: Black"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CustomizeChip(outfitLabel, { viewModel.toggleOutfit() }, Modifier.weight(1f))
                    CustomizeChip(neckLabel, { viewModel.cycleNeck() }, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CustomizeChip(hairLabel, { viewModel.cycleHairStyle() }, Modifier.weight(1f))
                    CustomizeChip(hairColorLabel, { viewModel.cycleHairColor() }, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CustomizeChip(glassesLabel, { viewModel.cycleGlasses() }, Modifier.weight(1f))
                    CustomizeChip(frameColorLabel, { viewModel.cycleGlassesColor() }, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CustomizeChip(
                        if (underEyeLine) "Eye line: On" else "Eye line: Off",
                        { viewModel.toggleUnderEyeLine() },
                        Modifier.weight(1f)
                    )
                    Spacer(Modifier.weight(1f))
                }

                val moodLabel = when (moodOverride) {
                    1 -> "Mood: Happy"
                    2 -> "Mood: Angry"
                    3 -> "Mood: Thinking"
                    4 -> "Mood: Surprised"
                    5 -> "Mood: Sad"
                    else -> "Mood: Auto"
                }
                val gestureLabel = when (gestureOverride) {
                    1 -> "Gesture: Wave"
                    2 -> "Gesture: Clap"
                    3 -> "Gesture: Point"
                    4 -> "Gesture: Palms"
                    5 -> "Gesture: Think"
                    else -> "Gesture: Auto"
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CustomizeChip(moodLabel, { viewModel.cycleMood() }, Modifier.weight(1f))
                    CustomizeChip(gestureLabel, { viewModel.cycleGestureOverride() }, Modifier.weight(1f))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CustomizeChip("Spin 360°", { viewModel.spin() }, Modifier.weight(1f))
                    Spacer(Modifier.weight(1f))
                }
            }

            DialoguePanel(
                spokenText = spokenText,
                streamingText = currentText,
                isProcessing = isProcessing
            )

            Button(
                onClick = { viewModel.demoStream() },
                enabled = !isProcessing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuroraBlue
                ),
                shape = MaterialTheme.shapes.large
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                Text(
                    text = if (isProcessing) "Lesson in progress..." else "Start Lesson",
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalButton(
                    onClick = { viewModel.setListening(state != com.avatar.tutor.core.AvatarState.Listening) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = AuroraTeal.copy(alpha = 0.2f),
                        contentColor = AuroraTeal
                    )
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("Listen")
                }

                OutlinedButton(
                    onClick = { viewModel.reset() },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                    Text("Reset")
                }
            }

            OutlinedButton(
                onClick = { viewModel.toggleRenderer() },
                modifier = Modifier.fillMaxWidth()
            ) {
                val label = when (character) {
                    TutorCharacter.Free, TutorCharacter.Orb -> "Preview: ${rendererMode.name} (dev)"
                    else -> "Renderer: ${rendererMode.name}"
                }
                Text(label, color = TextSecondary)
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CustomizeChip(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    FilledTonalButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = AuroraTeal.copy(alpha = 0.15f),
            contentColor = AuroraTeal
        )
    ) {
        Text(label)
    }
}
