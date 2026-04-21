package com.example.love.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = LovePrimaryDark,
    onPrimary = LoveOnPrimaryDark,
    primaryContainer = LovePrimaryContainerDark,
    onPrimaryContainer = LoveOnPrimaryContainerDark,
    secondary = LoveSecondaryDark,
    onSecondary = LoveOnSecondaryDark,
    secondaryContainer = LoveSecondaryContainerDark,
    onSecondaryContainer = LoveOnSecondaryContainerDark,
    tertiary = LoveTertiaryDark,
    onTertiary = LoveOnTertiaryDark,
    tertiaryContainer = LoveTertiaryContainerDark,
    onTertiaryContainer = LoveOnTertiaryContainerDark,
    background = LoveBackgroundDark,
    onBackground = LoveOnBackgroundDark,
    surface = LoveSurfaceDark,
    onSurface = LoveOnSurfaceDark,
    surfaceVariant = LoveSurfaceVariantDark,
    onSurfaceVariant = LoveOnSurfaceVariantDark,
    outline = LoveOutlineDark
)

private val LightColorScheme = lightColorScheme(
    primary = LovePrimaryLight,
    onPrimary = LoveOnPrimaryLight,
    primaryContainer = LovePrimaryContainerLight,
    onPrimaryContainer = LoveOnPrimaryContainerLight,
    secondary = LoveSecondaryLight,
    onSecondary = LoveOnSecondaryLight,
    secondaryContainer = LoveSecondaryContainerLight,
    onSecondaryContainer = LoveOnSecondaryContainerLight,
    tertiary = LoveTertiaryLight,
    onTertiary = LoveOnTertiaryLight,
    tertiaryContainer = LoveTertiaryContainerLight,
    onTertiaryContainer = LoveOnTertiaryContainerLight,
    background = LoveBackgroundLight,
    onBackground = LoveOnBackgroundLight,
    surface = LoveSurfaceLight,
    onSurface = LoveOnSurfaceLight,
    surfaceVariant = LoveSurfaceVariantLight,
    onSurfaceVariant = LoveOnSurfaceVariantLight,
    outline = LoveOutlineLight
)

@Composable
fun LoveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Для фирменного романтичного стиля по умолчанию отключаем динамические цвета.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}