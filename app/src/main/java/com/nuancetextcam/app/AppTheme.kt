package com.nuancetextcam.app

import androidx.compose.ui.graphics.Color

data class AppPalette(
    val isDark: Boolean,
    val screenBg: Color,
    val surface: Color,
    val capsuleBg: Color,
    val card: Color,
    val cardElevated: Color,
    val mediaCardBg: Color,
    val inputBg: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val border: Color,
    val accentGreen: Color,
    val accentCyan: Color,
    val accentPurple: Color,
    val accentBlue: Color,
    val accentAmber: Color,
    val dangerRed: Color,
    val onAccentDark: Color
)

val DarkAppPalette = AppPalette(
    isDark = true,
    screenBg = Color(0xFF0A0D12),
    surface = Color(0xF2111827),
    capsuleBg = Color(0xE00D1117),
    card = Color(0xFF1F2937),
    cardElevated = Color(0xFF131924),
    mediaCardBg = Color(0xFF1A1426),
    inputBg = Color(0xFF0D1117),
    textPrimary = Color(0xFFF9FAFB),
    textSecondary = Color(0xFFCBD5E1),
    textMuted = Color(0xFF9CA3AF),
    border = Color(0xFF374151),
    accentGreen = Color(0xFF22C55E),
    accentCyan = Color(0xFF38BDF8),
    accentPurple = Color(0xFFC084FC),
    accentBlue = Color(0xFF3B82F6),
    accentAmber = Color(0xFFF59E0B),
    dangerRed = Color(0xFFF87171),
    onAccentDark = Color(0xFF081018)
)

val LightAppPalette = AppPalette(
    isDark = false,
    screenBg = Color(0xFFF4F6FA),
    surface = Color(0xF5FFFFFF),
    capsuleBg = Color(0xEBFFFFFF),
    card = Color(0xFFE8EDF5),
    cardElevated = Color(0xFFFFFFFF),
    mediaCardBg = Color(0xFFF3ECFF),
    inputBg = Color(0xFFFFFFFF),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF334155),
    textMuted = Color(0xFF64748B),
    border = Color(0xFFCBD5E1),
    accentGreen = Color(0xFF16A34A),
    accentCyan = Color(0xFF0284C7),
    accentPurple = Color(0xFF9333EA),
    accentBlue = Color(0xFF2563EB),
    accentAmber = Color(0xFFD97706),
    dangerRed = Color(0xFFDC2626),
    onAccentDark = Color(0xFFFFFFFF)
)

fun appPalette(isDark: Boolean): AppPalette = if (isDark) DarkAppPalette else LightAppPalette
