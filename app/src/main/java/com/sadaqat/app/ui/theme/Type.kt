package com.sadaqat.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sadaqat.app.R

// ===== عائلات الخطوط العربية المتاحة =====

val CairoFont = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_medium, FontWeight.Medium),
    Font(R.font.cairo_semibold, FontWeight.SemiBold),
    Font(R.font.cairo_bold, FontWeight.Bold)
)

val TajawalFont = FontFamily(
    Font(R.font.tajawal_regular, FontWeight.Normal),
    Font(R.font.tajawal_medium, FontWeight.Medium),
    Font(R.font.tajawal_bold, FontWeight.SemiBold),
    Font(R.font.tajawal_bold, FontWeight.Bold)
)

val AlmaraiFont = FontFamily(
    Font(R.font.almarai_regular, FontWeight.Normal),
    Font(R.font.almarai_regular, FontWeight.Medium),
    Font(R.font.almarai_bold, FontWeight.SemiBold),
    Font(R.font.almarai_bold, FontWeight.Bold)
)

val ReadexFont = FontFamily(
    Font(R.font.readex_regular, FontWeight.Normal),
    Font(R.font.readex_medium, FontWeight.Medium),
    Font(R.font.readex_semibold, FontWeight.SemiBold),
    Font(R.font.readex_semibold, FontWeight.Bold)
)

val PlexArabicFont = FontFamily(
    Font(R.font.plex_regular, FontWeight.Normal),
    Font(R.font.plex_medium, FontWeight.Medium),
    Font(R.font.plex_semibold, FontWeight.SemiBold),
    Font(R.font.plex_semibold, FontWeight.Bold)
)

data class AppFont(val id: Int, val name: String, val family: FontFamily)

/** الخطوط المتاحة للاختيار — الافتراضي «ريدكس» (مريح للعين). */
val AppFonts = listOf(
    AppFont(0, "ريدكس برو", ReadexFont),
    AppFont(1, "تجوال", TajawalFont),
    AppFont(2, "المراعي", AlmaraiFont),
    AppFont(3, "IBM بلكس", PlexArabicFont),
    AppFont(4, "القاهرة", CairoFont)
)

fun fontAt(index: Int): AppFont = AppFonts[((index % AppFonts.size) + AppFonts.size) % AppFonts.size]

/** يبني نظام الخطوط لعائلة محدّدة. */
fun buildTypography(family: FontFamily): Typography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = family, fontWeight = FontWeight.Bold),
        displayMedium = displayMedium.copy(fontFamily = family, fontWeight = FontWeight.Bold),
        displaySmall = displaySmall.copy(fontFamily = family, fontWeight = FontWeight.Bold),
        headlineLarge = headlineLarge.copy(fontFamily = family, fontWeight = FontWeight.Bold),
        headlineMedium = headlineMedium.copy(fontFamily = family, fontWeight = FontWeight.Bold),
        headlineSmall = headlineSmall.copy(fontFamily = family, fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontFamily = family, fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.copy(fontFamily = family, fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontFamily = family, fontWeight = FontWeight.Medium),
        bodyLarge = bodyLarge.copy(fontFamily = family),
        bodyMedium = bodyMedium.copy(fontFamily = family),
        bodySmall = bodySmall.copy(fontFamily = family),
        labelLarge = labelLarge.copy(fontFamily = family, fontWeight = FontWeight.SemiBold),
        labelMedium = labelMedium.copy(fontFamily = family, fontWeight = FontWeight.Medium),
        labelSmall = labelSmall.copy(fontFamily = family, fontWeight = FontWeight.Medium)
    )
}

val MoneyTextStyle = TextStyle(
    fontFamily = ReadexFont,
    fontWeight = FontWeight.Bold,
    fontSize = 34.sp
)
