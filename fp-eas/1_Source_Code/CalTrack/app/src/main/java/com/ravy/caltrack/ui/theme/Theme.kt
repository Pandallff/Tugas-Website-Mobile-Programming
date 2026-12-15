
package com.ravy.caltrack.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val CalTrackLightColorScheme = lightColorScheme(
    primary = PrimaryGreen,
    onPrimary = SurfaceWhite,
    primaryContainer = GreenContainer,
    onPrimaryContainer = OnGreenContainer,

    secondary = AccentGreen,
    onSecondary = TextPrimary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,

    tertiary = AccentGreen,
    onTertiary = TextPrimary,

    background = BackgroundLight,
    onBackground = TextPrimary,

    surface = SurfaceWhite,
    onSurface = TextPrimary,

    surfaceVariant = BackgroundLight,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest,

    outline = BorderColor,
    outlineVariant = BorderColor,

    error = ErrorRed,
    onError = SurfaceWhite
)

private val CalTrackDarkColorScheme = darkColorScheme(
    primary = AccentGreen,
    onPrimary = TextPrimary,

    secondary = PrimaryGreen,
    onSecondary = SurfaceWhite,

    tertiary = AccentGreen,
    onTertiary = TextPrimary
)

@Composable
fun CalTrackTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        CalTrackDarkColorScheme
    } else {
        CalTrackLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
