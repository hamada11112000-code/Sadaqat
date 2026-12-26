package com.sadaqat.app.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.sadaqat.app.R
import com.sadaqat.app.data.model.LedgerEntry
import java.io.File

/**
 * يولّد ملف PDF لكشف حساب متبرع، بخط عربي واضح واتجاه RTL.
 */
object PdfExporter {

    // أبعاد صفحة A4 بالنقاط
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 36f
    private val contentRight = PAGE_W - MARGIN
    private val contentLeft = MARGIN
    private val contentWidth = PAGE_W - 2 * MARGIN

    private const val PURPLE = 0xFF6C47D6.toInt()
    private const val GREEN = 0xFF0E9E6E.toInt()
    private const val RED = 0xFFD83A6B.toInt()
    private const val GRAY = 0xFF8A8F9E.toInt()
    private const val LIGHT = 0xFFF0EEFA.toInt()

    fun exportDonorStatement(
        context: Context,
        donorName: String,
        totalDonated: Double,
        totalSpent: Double,
        balance: Double,
        entries: List<LedgerEntry>
    ): File {
        val regular = ResourcesCompat.getFont(context, R.font.cairo_regular) ?: Typeface.DEFAULT
        val bold = ResourcesCompat.getFont(context, R.font.cairo_bold) ?: Typeface.DEFAULT_BOLD

        val doc = PdfDocument()
        var pageNum = 1
        var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
        var canvas = page.canvas
        canvas.drawColor(Color.WHITE)

        var y = drawHeader(canvas, donorName, bold, regular)
        y = drawSummary(canvas, y, totalDonated, totalSpent, balance, bold, regular)

        // عنوان الجدول
        y += 24f
        drawArabic(canvas, "كشف الحساب", bold, 15f, PURPLE, contentRight, y, contentWidth, right = true)
        y += 26f
        y = drawTableHeader(canvas, y, bold)

        // الصفوف
        val rowH = 30f
        for (entry in entries) {
            if (y + rowH > PAGE_H - 50f) {
                drawFooter(canvas, pageNum, regular)
                doc.finishPage(page)
                pageNum++
                page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNum).create())
                canvas = page.canvas
                canvas.drawColor(Color.WHITE)
                y = MARGIN + 10f
                y = drawTableHeader(canvas, y, bold)
            }
            y = drawRow(canvas, y, rowH, entry, regular, bold)
        }

        drawFooter(canvas, pageNum, regular)
        doc.finishPage(page)

        val dir = File(context.cacheDir, "shared").apply { mkdirs() }
        val safeName = donorName.replace(Regex("[^\\p{L}\\p{N}]+"), "_").take(30)
        val file = File(dir, "كشف_${safeName}.pdf")
        file.outputStream().use { doc.writeTo(it) }
        doc.close()
        return file
    }

    private fun drawHeader(canvas: Canvas, name: String, bold: Typeface, regular: Typeface): Float {
        val p = Paint().apply { color = PURPLE; isAntiAlias = true }
        canvas.drawRect(0f, 0f, PAGE_W.toFloat(), 110f, p)
        drawArabic(canvas, "صدقات", bold, 22f, Color.WHITE, contentRight, 44f, contentWidth, right = true)
        drawArabic(canvas, "كشف حساب: $name", regular, 15f, Color.WHITE, contentRight, 74f, contentWidth, right = true)
        drawArabic(canvas, "بتاريخ ${formatDate(System.currentTimeMillis())}", regular, 11f,
            0xFFE5DEFF.toInt(), contentRight, 96f, contentWidth, right = true)
        return 140f
    }

    private fun drawSummary(
        canvas: Canvas, top: Float,
        donated: Double, spent: Double, balance: Double,
        bold: Typeface, regular: Typeface
    ): Float {
        val boxW = (contentWidth - 20f) / 3f
        val boxH = 64f
        val items = listOf(
            Triple("إجمالي التبرع", formatMoney(donated, false), GREEN),
            Triple("إجمالي المصروف", formatMoney(spent, false), RED),
            Triple("الرصيد المتبقي", formatMoney(balance, false), PURPLE)
        )
        // من اليمين لليسار
        items.forEachIndexed { i, (label, value, color) ->
            val right = contentRight - i * (boxW + 10f)
            val left = right - boxW
            val bg = Paint().apply { this.color = LIGHT; isAntiAlias = true }
            canvas.drawRoundRect(left, top, right, top + boxH, 12f, 12f, bg)
            drawArabic(canvas, label, regular, 10f, GRAY, right - 10f, top + 22f, boxW - 20f, right = true)
            drawArabic(canvas, value, bold, 16f, color, right - 10f, top + 48f, boxW - 20f, right = true)
        }
        return top + boxH
    }

    private fun drawTableHeader(canvas: Canvas, top: Float, bold: Typeface): Float {
        val p = Paint().apply { color = 0xFFEDEBF7.toInt(); isAntiAlias = true }
        canvas.drawRoundRect(contentLeft, top, contentRight, top + 28f, 8f, 8f, p)
        // الأعمدة: البيان (يمين عريض) | التاريخ (وسط) | المبلغ (يسار)
        drawArabic(canvas, "البيان", bold, 12f, 0xFF333333.toInt(), contentRight - 10f, top + 19f, contentWidth * 0.45f, right = true)
        drawArabic(canvas, "التاريخ", bold, 12f, 0xFF333333.toInt(), contentLeft + contentWidth * 0.40f, top + 19f, contentWidth * 0.22f, right = true)
        drawArabic(canvas, "المبلغ", bold, 12f, 0xFF333333.toInt(), contentLeft + contentWidth * 0.18f, top + 19f, contentWidth * 0.18f, right = true)
        return top + 36f
    }

    private fun drawRow(canvas: Canvas, top: Float, rowH: Float, e: LedgerEntry, regular: Typeface, bold: Typeface): Float {
        val isDonation = e.type == "donation"
        val color = if (isDonation) GREEN else RED
        val title = if (isDonation) "تبرع" else e.title
        val amount = (if (isDonation) "+ " else "− ") + formatMoney(e.amount, false)

        drawArabic(canvas, title, regular, 12f, 0xFF222222.toInt(), contentRight - 10f, top + 18f, contentWidth * 0.45f, right = true)
        drawArabic(canvas, formatShortDate(e.date), regular, 11f, GRAY, contentLeft + contentWidth * 0.40f, top + 18f, contentWidth * 0.22f, right = true)
        drawArabic(canvas, amount, bold, 12f, color, contentLeft + contentWidth * 0.18f, top + 18f, contentWidth * 0.18f, right = true)

        val line = Paint().apply { this.color = 0xFFECECF2.toInt(); strokeWidth = 1f }
        canvas.drawLine(contentLeft, top + rowH, contentRight, top + rowH, line)
        return top + rowH
    }

    private fun drawFooter(canvas: Canvas, page: Int, regular: Typeface) {
        drawArabic(canvas, "صفحة $page · تطبيق صدقات", regular, 9f, GRAY,
            contentRight, (PAGE_H - 24).toFloat(), contentWidth, right = true)
    }

    /**
     * يرسم نصاً عربياً مع تشكيل صحيح واتجاه RTL.
     * @param anchorRight الحدّ الأيمن للنص، و[width] عرض المساحة المتاحة يساراً منه.
     */
    private fun drawArabic(
        canvas: Canvas, text: String, tf: Typeface, sizeSp: Float, color: Int,
        anchorRight: Float, baselineY: Float, width: Float, right: Boolean
    ) {
        val tp = TextPaint().apply {
            typeface = tf
            textSize = sizeSp * 1.33f   // تقريب sp إلى نقاط
            this.color = color
            isAntiAlias = true
        }
        val w = width.toInt().coerceAtLeast(1)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, w)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(TextDirectionHeuristics.RTL)
            .setIncludePad(false)
            .setMaxLines(1)
            .setEllipsize(android.text.TextUtils.TruncateAt.END)
            .build()
        canvas.save()
        // الحافة اليسرى للمساحة = anchorRight - width
        canvas.translate(anchorRight - width, baselineY - tp.textSize)
        layout.draw(canvas)
        canvas.restore()
    }
}
