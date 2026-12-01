package com.sadaqat.app.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val arLocale = Locale("ar")

/** تنسيق المبلغ: 1200.0 -> "١٬٢٠٠ ج". */
fun formatMoney(amount: Double, withCurrency: Boolean = true): String {
    val rounded = if (amount % 1.0 == 0.0) {
        String.format(Locale("ar", "EG"), "%,.0f", amount)
    } else {
        String.format(Locale("ar", "EG"), "%,.2f", amount)
    }
    return if (withCurrency) "$rounded ج" else rounded
}

/** تاريخ مختصر: "الإثنين ١٦ نوفمبر ٢٠٢٥". */
fun formatDate(millis: Long): String {
    val sdf = SimpleDateFormat("EEEE d MMMM yyyy", arLocale)
    return sdf.format(Date(millis))
}

/** تاريخ قصير: "١٦ نوفمبر". */
fun formatShortDate(millis: Long): String {
    val sdf = SimpleDateFormat("d MMMM", arLocale)
    return sdf.format(Date(millis))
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

/** اسم ملف نسخة احتياطية بالتاريخ. */
fun backupFileName(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd_HHmm", Locale.US)
    return "sadaqat_backup_${sdf.format(Date())}.json"
}
