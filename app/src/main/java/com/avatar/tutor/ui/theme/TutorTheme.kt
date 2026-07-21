package com.avatar.tutor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val TutorColorScheme = darkColorScheme(
    primary = AuroraBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A5F),
    onPrimaryContainer = Color(0xFFBFD4FF),
    secondary = AuroraTeal,
    onSecondary = Color(0xFF003731),
    secondaryContainer = Color(0xFF004D47),
    onSecondaryContainer = AuroraTeal,
    tertiary = AuroraPurple,
    background = DeepSpace,
    onBackground = TextPrimary,
    surface = Midnight,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = Color(0xFF334155)
)

@Composable
fun TutorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TutorColorScheme,
        typography = TutorTypography,
        content = content
    )
}
