package com.sadaqat.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.sadaqat.app.R

/** عائلة خط القاهرة العربي الواضح. */
val CairoFont = FontFamily(
    Font(R.font.cairo_regular, FontWeight.Normal),
    Font(R.font.cairo_medium, FontWeight.Medium),
    Font(R.font.cairo_semibold, FontWeight.SemiBold),
    Font(R.font.cairo_bold, FontWeight.Bold)
)

val SadaqatTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = CairoFont, fontWeight = FontWeight.Bold),
        displayMedium = displayMedium.copy(fontFamily = CairoFont, fontWeight = FontWeight.Bold),
        displaySmall = displaySmall.copy(fontFamily = CairoFont, fontWeight = FontWeight.Bold),
        headlineLarge = headlineLarge.copy(fontFamily = CairoFont, fontWeight = FontWeight.Bold),
        headlineMedium = headlineMedium.copy(fontFamily = CairoFont, fontWeight = FontWeight.Bold),
        headlineSmall = headlineSmall.copy(fontFamily = CairoFont, fontWeight = FontWeight.SemiBold),
        titleLarge = titleLarge.copy(fontFamily = CairoFont, fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.copy(fontFamily = CairoFont, fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontFamily = CairoFont, fontWeight = FontWeight.Medium),
        bodyLarge = bodyLarge.copy(fontFamily = CairoFont),
        bodyMedium = bodyMedium.copy(fontFamily = CairoFont),
        bodySmall = bodySmall.copy(fontFamily = CairoFont),
        labelLarge = labelLarge.copy(fontFamily = CairoFont, fontWeight = FontWeight.SemiBold),
        labelMedium = labelMedium.copy(fontFamily = CairoFont, fontWeight = FontWeight.Medium),
        labelSmall = labelSmall.copy(fontFamily = CairoFont, fontWeight = FontWeight.Medium)
    )
}

/** نمط رقم المبلغ الكبير. */
val MoneyTextStyle = TextStyle(
    fontFamily = CairoFont,
    fontWeight = FontWeight.Bold,
    fontSize = 34.sp
)
