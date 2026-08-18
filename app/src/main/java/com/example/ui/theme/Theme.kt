package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val BentoLightColorScheme = lightColorScheme(
    primary = BentoHeroNavyMuted,
    onPrimary = Color.White,
    primaryContainer = BentoHeroLavender,
    onPrimaryContainer = BentoHeroNavy,
    secondary = BentoHeroNavyMuted,
    onSecondary = Color.White,
    secondaryContainer = BentoSurfaceLight,
    onSecondaryContainer = BentoTextPrimary,
    tertiary = BentoGreen,
    onTertiary = Color.White,
    background = BentoBackground,
    onBackground = BentoTextPrimary,
    surface = BentoSurfaceWhite,
    onSurface = BentoTextPrimary,
    surfaceVariant = BentoSurfaceLight,
    onSurfaceVariant = BentoTextSecondary,
    error = BentoRed,
    onError = Color.White,
    errorContainer = BentoRedContainer,
    onErrorContainer = BentoRedDark,
    outline = BentoBorder,
    outlineVariant = BentoBorderStrong
)

private val BentoDarkColorScheme = darkColorScheme(
    primary = BentoHeroGlow,
    onPrimary = BentoHeroNavy,
    primaryContainer = BentoHeroNavyMuted,
    onPrimaryContainer = BentoHeroLavender,
    secondary = BentoHeroGlow,
    onSecondary = Color.Black,
    secondaryContainer = BentoDarkSurfaceVariant,
    onSecondaryContainer = BentoDarkTextPrimary,
    tertiary = BentoGreen,
    onTertiary = Color.White,
    background = BentoDarkBackground,
    onBackground = BentoDarkTextPrimary,
    surface = BentoDarkSurface,
    onSurface = BentoDarkTextPrimary,
    surfaceVariant = BentoDarkSurfaceVariant,
    onSurfaceVariant = BentoDarkTextSecondary,
    error = BentoRed,
    onError = Color.White,
    errorContainer = BentoRedDark,
    onErrorContainer = BentoRedContainer,
    outline = BentoDarkBorder,
    outlineVariant = BentoDarkBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BentoDarkColorScheme else BentoLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
