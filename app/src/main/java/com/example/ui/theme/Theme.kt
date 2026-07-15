package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = CosmicPrimary,
    secondary = CosmicSecondary,
    tertiary = CosmicTertiary,
    background = CosmicDarkBg,
    surface = CosmicDarkSurface,
    surfaceVariant = CosmicDarkCard,
    onPrimary = CosmicOnSurface,
    onSecondary = CosmicDarkBg,
    onTertiary = CosmicDarkBg,
    onBackground = CosmicOnBg,
    onSurface = CosmicOnSurface,
    onSurfaceVariant = CosmicOnSurfaceMuted,
    outline = CosmicDarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = CosmicPrimary,
    secondary = CosmicSecondary,
    tertiary = CosmicTertiary,
    background = CosmicLightBg,
    surface = CosmicLightSurface,
    surfaceVariant = CosmicLightCard,
    onPrimary = CosmicOnSurface,
    onSecondary = CosmicLightOnBg,
    onTertiary = CosmicLightOnBg,
    onBackground = CosmicLightOnBg,
    onSurface = CosmicLightOnBg,
    onSurfaceVariant = CosmicLightOnSurfaceMuted,
    outline = CosmicLightCard
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep dynamicColor false by default to preserve curated brand identity
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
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
        typography = Typography,
        content = content
    )
}
