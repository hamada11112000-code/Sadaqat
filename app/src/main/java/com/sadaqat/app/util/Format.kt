package com.sadaqat.app.util

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val arLocale = Locale("ar")

/** رمز العملة الحالي (قابل للتغيير من الإعدادات). */
object AppCurrency {
    var symbol by mutableStateOf("ج.م")
}

/** نمط الأرقام: عربية (١٢٣) أو إنجليزية (123). */
object AppNumberStyle {
    var useArabicDigits by mutableStateOf(true)
}

/** خيارات العملة المتاحة. */
val CurrencyOptions = listOf("ج.م", "جنيه", "جنيه مصري")

/** يحوّل أرقام النص إلى النمط المختار (عربية/إنجليزية). */
fun localizeDigits(s: String): String {
    val arabic = "٠١٢٣٤٥٦٧٨٩"
    val sb = StringBuilder(s.length)
    for (ch in s) {
        sb.append(
            when {
                ch in '0'..'9' -> if (AppNumberStyle.useArabicDigits) arabic[ch - '0'] else ch
                ch in '٠'..'٩' -> if (AppNumberStyle.useArabicDigits) ch else ('0' + (ch - '٠'))
                else -> ch
            }
        )
    }
    return sb.toString()
}

/** تنسيق المبلغ حسب نمط الأرقام المختار. */
fun formatMoney(amount: Double, withCurrency: Boolean = true): String {
    val rounded = if (amount % 1.0 == 0.0) {
        String.format(Locale.US, "%,.0f", amount)
    } else {
        String.format(Locale.US, "%,.2f", amount)
    }
    val localized = localizeDigits(rounded)
    return if (withCurrency) "$localized ${AppCurrency.symbol}" else localized
}

/** تاريخ مختصر: "الإثنين ١٦ نوفمبر ٢٠٢٥". */
fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("EEEE d MMMM yyyy", arLocale)
    return localizeDigits(sdf.format(Date(millis)))
}

/** تاريخ قصير: "١٦ نوفمبر". */
fun formatShortDate(millis: Long): String {
    val sdf = SimpleDateFormat("d MMMM", arLocale)
    return localizeDigits(sdf.format(Date(millis)))
}

val arabicMonths = listOf(
    "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
    "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
)

/** اسم الشهر بالعربي من رقم (1..12). */
fun monthName(month: Int): String = arabicMonths.getOrElse(month - 1) { "" }

/** يحوّل ملّي ثانية إلى (سنة، شهر، يوم). */
fun ymd(millis: Long): Triple<Int, Int, Int> {
    val c = Calendar.getInstance().apply { timeInMillis = millis }
    return Triple(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH))
}

/** يبني ملّي ثانية من سنة/شهر(1..12)/يوم مع الحفاظ على وقت الآن. */
fun millisFrom(year: Int, month: Int, day: Int): Long {
    val c = Calendar.getInstance()
    c.set(Calendar.YEAR, year)
    c.set(Calendar.MONTH, month - 1)
    c.set(Calendar.DAY_OF_MONTH, day)
    return c.timeInMillis
}

/** يحسب الميعاد التالي من تاريخ وحسب التكرار. */
fun nextDueDate(from: Long, frequency: String): Long {
    val c = Calendar.getInstance().apply { timeInMillis = from }
    when (frequency) {
        "WEEKLY" -> c.add(Calendar.DAY_OF_MONTH, 7)
        "BIWEEKLY" -> c.add(Calendar.DAY_OF_MONTH, 14)
        else -> c.add(Calendar.MONTH, 1)   // MONTHLY
    }
    return c.timeInMillis
}

/** عدد الأيام المتبقية حتى تاريخ (سالب = متأخّر). */
fun daysUntil(target: Long): Int {
    val now = Calendar.getInstance()
    now.set(Calendar.HOUR_OF_DAY, 0); now.set(Calendar.MINUTE, 0)
    now.set(Calendar.SECOND, 0); now.set(Calendar.MILLISECOND, 0)
    val t = Calendar.getInstance().apply { timeInMillis = target }
    t.set(Calendar.HOUR_OF_DAY, 0); t.set(Calendar.MINUTE, 0)
    t.set(Calendar.SECOND, 0); t.set(Calendar.MILLISECOND, 0)
    val diff = t.timeInMillis - now.timeInMillis
    return Math.round(diff / (1000.0 * 60 * 60 * 24)).toInt()
}

/** اسم ملف نسخة احتياطية بالتاريخ. */
fun backupFileName(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US)
    return "sadaqat_backup_${sdf.format(Date())}.json"
}
