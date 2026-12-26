package com.sadaqat.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** يتيح الوصول لتدرّج البطاقة الرئيسي من أي مكان. */
val LocalGradient = staticCompositionLocalOf { Palettes[0].gradient }

@Composable
fun SadaqatTheme(
    darkMode: Int,         // 0=نظام، 1=فاتح، 2=داكن
    paletteIndex: Int,
    fontIndex: Int = 0,
    content: @Composable () -> Unit
) {
    val dark = when (darkMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val p = paletteAt(paletteIndex)

    val colorScheme = if (dark) {
        darkColorScheme(
            primary = p.darkPrimary,
            onPrimary = Color(0xFF0B0D17),
            secondary = p.darkSecondary,
            onSecondary = Color(0xFF0B0D17),
            background = p.darkBackground,
            onBackground = Color(0xFFECEEF7),
            surface = p.darkSurface,
            onSurface = Color(0xFFECEEF7),
            surfaceVariant = p.darkSurfaceVariant,
            onSurfaceVariant = Color(0xFFA9AFC4),
            outline = Color(0xFF363C52),
            error = NegativeRed
        )
    } else {
        lightColorScheme(
            primary = p.lightPrimary,
            onPrimary = Color.White,
            secondary = p.lightSecondary,
            onSecondary = Color.White,
            background = p.lightBackground,
            onBackground = Color(0xFF1A1C28),
            surface = p.lightSurface,
            onSurface = Color(0xFF1A1C28),
            surfaceVariant = p.lightSurfaceVariant,
            onSurfaceVariant = Color(0xFF5A6075),
            outline = Color(0xFFD6D9E6),
            error = NegativeRed
        )
    }

    val typography = buildTypography(fontAt(fontIndex).family)

    CompositionLocalProvider(LocalGradient provides p.gradient) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content
        )
    }
}
