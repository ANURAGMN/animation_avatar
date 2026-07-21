package com.avatar.tutor.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.avatar.tutor.core.TutorCharacter
import com.avatar.tutor.ui.theme.AuroraBlue
import com.avatar.tutor.ui.theme.AuroraPink
import com.avatar.tutor.ui.theme.AuroraPurple
import com.avatar.tutor.ui.theme.AuroraTeal
import com.avatar.tutor.ui.theme.SurfaceCard
import com.avatar.tutor.ui.theme.TextPrimary
import com.avatar.tutor.ui.theme.TextSecondary

@Composable
fun CharacterSelector(
    selected: TutorCharacter,
    onSelect: (TutorCharacter) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CharacterChip(
            label = "Boy",
            selected = selected == TutorCharacter.Boy,
            accent = AuroraBlue,
            onClick = { onSelect(TutorCharacter.Boy) },
            modifier = Modifier.weight(1f)
        )
        CharacterChip(
            label = "Girl",
            selected = selected == TutorCharacter.Girl,
            accent = AuroraPink,
            onClick = { onSelect(TutorCharacter.Girl) },
            modifier = Modifier.weight(1f)
        )
        CharacterChip(
            label = "Free",
            selected = selected == TutorCharacter.Free,
            accent = AuroraTeal,
            onClick = { onSelect(TutorCharacter.Free) },
            modifier = Modifier.weight(1f)
        )
        CharacterChip(
            label = "Orb",
            selected = selected == TutorCharacter.Orb,
            accent = AuroraPurple,
            onClick = { onSelect(TutorCharacter.Orb) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CharacterChip(
    label: String,
    selected: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text(
        text = label,
        style = MaterialTheme.typography.titleMedium,
        color = if (selected) TextPrimary else TextSecondary,
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) accent.copy(0.22f) else SurfaceCard)
            .border(
                1.dp,
                if (selected) accent.copy(0.55f) else TextSecondary.copy(0.2f),
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        textAlign = androidx.compose.ui.text.style.TextAlign.Center
    )
}
