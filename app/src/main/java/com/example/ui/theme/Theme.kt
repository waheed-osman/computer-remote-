package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PcRemoteDarkColorScheme =
  darkColorScheme(
    primary = ElectricCyan,
    onPrimary = VoidObsidian,
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = ElectricCyan,
    secondary = SkyAccent,
    onSecondary = VoidObsidian,
    secondaryContainer = SlateCardElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldOnline,
    onTertiary = VoidObsidian,
    tertiaryContainer = EmeraldContainer,
    onTertiaryContainer = EmeraldOnline,
    error = CrimsonDanger,
    onError = Color.White,
    errorContainer = CrimsonContainer,
    onErrorContainer = Color(0xFFFCA5A5),
    background = VoidObsidian,
    onBackground = TextPrimary,
    surface = SlateSurface,
    onSurface = TextPrimary,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidObsidian,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = SlateCard,
    surfaceContainerHigh = SlateCardElevated,
    outline = SlateBorder,
    outlineVariant = Color(0xFF1A253D),
  )

@Composable
fun PcRemoteTheme(content: @Composable () -> Unit) {
  MaterialTheme(
    colorScheme = PcRemoteDarkColorScheme,
    typography = AppTypography,
    content = content,
  )
}
