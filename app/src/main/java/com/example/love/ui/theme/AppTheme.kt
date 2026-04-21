package com.example.love.ui.theme

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ── Акценты (одинаковы для обеих тем) ───────────────────────────────────────
val AccentPink = Color(0xFFFF6B9D)
val AccentPurple = Color(0xFFBB77FF)
val AccentTeal = Color(0xFF4ECDC4)
val AccentAmber = Color(0xFFFFB347)

// Для обратной совместимости со старым UI-кодом
val ScreenBackground = Color(0xFF0D0812)
val CardBackground = Color(0xFF17101C)
val IconBoxColor = Color(0xFF221530)

// ── Данные темы для кастомного космического UI ──────────────────────────────
data class AppTheme(
    val screenBg: Color,
    val cardGradient: Brush,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    // Звёзды/частицы
    val starColor: Color,
    val starAlphaMax: Float,
    // Туманности
    val nebula1Color: Color,
    val nebula2Color: Color,
    val isDark: Boolean
)

fun darkTheme() = AppTheme(
    screenBg = Color(0xFF0D0812),
    cardGradient = Brush.verticalGradient(listOf(Color(0xFF1E1228), Color(0xFF110C18))),
    cardBorder = Color(0xFF2A1D35),
    textPrimary = Color.White,
    textSecondary = Color.White.copy(0.5f),
    starColor = Color.White,
    starAlphaMax = 0.85f,
    nebula1Color = Color(0x33BB77FF),
    nebula2Color = Color(0x33FF6B9D),
    isDark = true
)

fun lightTheme() = AppTheme(
    screenBg = Color(0xFFF2EEFF),
    cardGradient = Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFF8F4FF))),
    cardBorder = Color(0xFFDDD3F5),
    textPrimary = Color(0xFF1A0E2E),
    textSecondary = Color(0xFF1A0E2E).copy(0.45f),
    starColor = Color(0xFF6B3FA0),
    starAlphaMax = 0.45f,
    nebula1Color = Color(0x55BB77FF),
    nebula2Color = Color(0x44FF6B9D),
    isDark = false
)

val LocalAppTheme = compositionLocalOf { darkTheme() }

