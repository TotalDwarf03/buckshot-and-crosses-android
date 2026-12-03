package com.example.buckshotandcrosses.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val AppDarkColorScheme = darkColorScheme(
    primary = LogoOffWhite,
    onPrimary = LogoPitchBlack,
    primaryContainer = LogoSteel,
    onPrimaryContainer = LogoOffWhite,
    secondary = LogoBone,
    onSecondary = LogoPitchBlack,
    tertiary = LogoWarmGray,
    background = LogoPitchBlack,
    onBackground = LogoOffWhite,
    surface = LogoCharcoal,
    onSurface = LogoOffWhite,
    surfaceVariant = LogoSteel,
    onSurfaceVariant = LogoBone,
    outline = LogoWarmGrayDark,
)

@Composable
fun BuckshotAndCrossesTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = AppDarkColorScheme,
        typography = Typography,
        content = content,
    )
}
