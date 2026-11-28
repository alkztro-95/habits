package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = PopIndigoPrimary,
    onPrimary = OnPopIndigo,
    primaryContainer = PopIndigoContainer,
    onPrimaryContainer = OnPopIndigoContainer,
    secondary = PopCoralSecondary,
    onSecondary = OnPopCoral,
    secondaryContainer = PopCoralContainer,
    onSecondaryContainer = OnPopCoralContainer,
    tertiary = PopCyanTertiary,
    onTertiary = OnPopCyan,
    tertiaryContainer = PopCyanContainer,
    onTertiaryContainer = OnPopCyanContainer,
    background = PopLightBg,
    onBackground = PopInkDark,
    surface = PopWhiteSurface,
    onSurface = PopInkDark,
    surfaceVariant = PopLightSurfaceVariant,
    onSurfaceVariant = PopLightMutedText,
    surfaceContainerLowest = PopWhiteSurface,
    surfaceContainerLow = PopLightSurfaceLow,
    surfaceContainer = PopLightSurfaceContainer,
    surfaceContainerHigh = PopLightSurfaceHigh,
    surfaceContainerHighest = PopLightSurfaceHighest,
    outline = PopLightOutline,
    outlineVariant = PopLightDivider,
    error = ErrorRed,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = PopIndigoDark,
    onPrimary = OnPopIndigoDark,
    primaryContainer = PopIndigoContainerDark,
    onPrimaryContainer = OnPopIndigoContainerDark,
    secondary = PopCoralDark,
    onSecondary = OnPopCoralDark,
    secondaryContainer = PopCoralContainerDark,
    onSecondaryContainer = OnPopCoralContainerDark,
    tertiary = PopCyanDark,
    onTertiary = OnPopCyanDark,
    tertiaryContainer = PopCyanContainerDark,
    onTertiaryContainer = OnPopCyanContainerDark,
    background = PopDarkBg,
    onBackground = PopInkLight,
    surface = PopDarkSurfaceLow,
    onSurface = PopInkLight,
    surfaceVariant = PopDarkSurfaceContainer,
    onSurfaceVariant = PopDarkMutedText,
    surfaceContainerLowest = PopDarkBg,
    surfaceContainerLow = PopDarkSurfaceLow,
    surfaceContainer = PopDarkSurfaceContainer,
    surfaceContainerHigh = PopDarkSurfaceHigh,
    surfaceContainerHighest = PopDarkSurfaceHighest,
    outline = PopDarkOutline,
    outlineVariant = PopDarkDivider
)

val RitmoShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RitmoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = RitmoTypography,
        shapes = RitmoShapes,
        content = content
    )
}
