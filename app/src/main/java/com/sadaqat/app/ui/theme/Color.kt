package com.sadaqat.app.ui.theme

import androidx.compose.ui.graphics.Color

// ===== ألوان المتبرعين (لتمييز كل شخص) =====
val DonorColors = listOf(
    Color(0xFF7C4DFF), // بنفسجي
    Color(0xFF4F6DF5), // أزرق
    Color(0xFFEF4068), // أحمر وردي
    Color(0xFFF4512C), // برتقالي محمر
    Color(0xFFF5A623), // كهرماني
    Color(0xFF14B87A), // أخضر
    Color(0xFF2F8FED), // أزرق سماوي
    Color(0xFF17B3A3), // تركوازي
    Color(0xFFEC4899), // وردي
    Color(0xFF8B5CF6)  // أرجواني
)

fun donorColor(index: Int): Color = DonorColors[((index % DonorColors.size) + DonorColors.size) % DonorColors.size]

// ===== ألوان مساعدة ثابتة =====
val PositiveGreen = Color(0xFF16B877)   // إضافة رصيد / تبرع
val NegativeRed = Color(0xFFF2506B)     // صرف / خصم
val WarningAmber = Color(0xFFF5A623)

// ===== درجات الثيمات (Palettes) =====
// كل درجة تحتوي ألوان الوضع الفاتح والداكن وألوان تدرّج البطاقة الرئيسية.

data class AppPalette(
    val id: Int,
    val name: String,
    // الوضع الداكن
    val darkPrimary: Color,
    val darkSecondary: Color,
    val darkBackground: Color,
    val darkSurface: Color,
    val darkSurfaceVariant: Color,
    // الوضع الفاتح
    val lightPrimary: Color,
    val lightSecondary: Color,
    val lightBackground: Color,
    val lightSurface: Color,
    val lightSurfaceVariant: Color,
    // تدرّج البطاقة (3 ألوان)
    val gradient: List<Color>
)

val Palettes = listOf(
    // 0 — بنفسجي/أزرق (زي التصميم)
    AppPalette(
        id = 0, name = "بنفسجي",
        darkPrimary = Color(0xFF9B7DFF), darkSecondary = Color(0xFF5B8DEF),
        darkBackground = Color(0xFF0B0D17), darkSurface = Color(0xFF151827),
        darkSurfaceVariant = Color(0xFF1E2235),
        lightPrimary = Color(0xFF6C47D6), lightSecondary = Color(0xFF3E63DD),
        lightBackground = Color(0xFFF5F4FB), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFEDEBF7),
        gradient = listOf(Color(0xFF7C4DFF), Color(0xFF5566E8), Color(0xFF2EA6C7))
    ),
    // 1 — أزرق محيطي
    AppPalette(
        id = 1, name = "أزرق",
        darkPrimary = Color(0xFF59A8FF), darkSecondary = Color(0xFF3ED9D0),
        darkBackground = Color(0xFF0A0F1A), darkSurface = Color(0xFF131A28),
        darkSurfaceVariant = Color(0xFF1C2638),
        lightPrimary = Color(0xFF2C6FE0), lightSecondary = Color(0xFF159C94),
        lightBackground = Color(0xFFF2F6FC), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFE6EEF9),
        gradient = listOf(Color(0xFF2F6BE6), Color(0xFF2EA6C7), Color(0xFF17B3A3))
    ),
    // 2 — أخضر زمردي
    AppPalette(
        id = 2, name = "أخضر",
        darkPrimary = Color(0xFF3FD69B), darkSecondary = Color(0xFF59A8FF),
        darkBackground = Color(0xFF071310), darkSurface = Color(0xFF10211C),
        darkSurfaceVariant = Color(0xFF172E27),
        lightPrimary = Color(0xFF0E9E6E), lightSecondary = Color(0xFF2C6FE0),
        lightBackground = Color(0xFFF0F8F4), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFE2F2EA),
        gradient = listOf(Color(0xFF14B87A), Color(0xFF17B3A3), Color(0xFF2EA6C7))
    ),
    // 3 — وردي غروب
    AppPalette(
        id = 3, name = "وردي",
        darkPrimary = Color(0xFFFF7BA6), darkSecondary = Color(0xFFB98BFF),
        darkBackground = Color(0xFF14090F), darkSurface = Color(0xFF23131C),
        darkSurfaceVariant = Color(0xFF301A26),
        lightPrimary = Color(0xFFD83A6B), lightSecondary = Color(0xFF8B5CF6),
        lightBackground = Color(0xFFFDF2F6), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFF8E3EC),
        gradient = listOf(Color(0xFFEC4899), Color(0xFFBE5CF0), Color(0xFF8B5CF6))
    ),
    // 4 — كهرماني دافئ
    AppPalette(
        id = 4, name = "كهرماني",
        darkPrimary = Color(0xFFFFBB55), darkSecondary = Color(0xFFFF8A5B),
        darkBackground = Color(0xFF130E07), darkSurface = Color(0xFF221A10),
        darkSurfaceVariant = Color(0xFF2E2417),
        lightPrimary = Color(0xFFD98A1A), lightSecondary = Color(0xFFE85D2A),
        lightBackground = Color(0xFFFCF6EC), lightSurface = Color(0xFFFFFFFF),
        lightSurfaceVariant = Color(0xFFF6E9D5),
        gradient = listOf(Color(0xFFF5A623), Color(0xFFF4772C), Color(0xFFEF4068))
    )
)

fun paletteAt(index: Int): AppPalette = Palettes[((index % Palettes.size) + Palettes.size) % Palettes.size]
