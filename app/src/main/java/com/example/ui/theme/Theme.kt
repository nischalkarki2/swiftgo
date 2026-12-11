package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SwiftGoDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = MidnightSlate,
    primaryContainer = ElevatedSlate,
    onPrimaryContainer = CrispWhite,
    secondary = MintEmerald,
    onSecondary = MidnightSlate,
    secondaryContainer = SlateSurface,
    onSecondaryContainer = CrispWhite,
    tertiary = SoftAmber,
    background = MidnightSlate,
    onBackground = CrispWhite,
    surface = DeepNavy,
    onSurface = CrispWhite,
    surfaceVariant = SlateSurface,
    onSurfaceVariant = MutedSlateText,
    outline = GlassBorder,
    error = CoralAlert
)

@Composable
fun SwiftGoTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SwiftGoDarkColorScheme,
        typography = SwiftGoTypography,
        content = content
    )
}
