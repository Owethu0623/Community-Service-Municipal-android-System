package com.municipal.msmp.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val MsmpLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = NavyOnPrimary,
    primaryContainer = AccentBlueSoft,
    onPrimaryContainer = NavyPrimary,
    secondary = AccentBlue,
    onSecondary = NavyOnPrimary,
    secondaryContainer = AccentBlueSurface,
    onSecondaryContainer = NavyPrimaryContainer,
    tertiary = NavyPrimaryContainer,
    onTertiary = NavyOnPrimary,
    background = BackgroundLightGrey,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantGrey,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSubtle,
    outlineVariant = DividerLight,
    error = ErrorRed,
    onError = NavyOnPrimary,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorRed
)

@Composable
fun MsmpTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MsmpLightColorScheme,
        typography = MsmpTypography,
        shapes = MsmpShapes,
        content = content
    )
}
