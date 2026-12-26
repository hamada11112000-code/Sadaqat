package com.sadaqat.app

import com.sadaqat.app.data.model.Donor
import com.sadaqat.app.data.model.DonorWithBalance
import com.sadaqat.app.data.model.Frequency
import com.sadaqat.app.data.model.PaymentMethods
import com.sadaqat.app.util.daysUntil
import com.sadaqat.app.util.nextDueDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar

/**
 * اختبارات منطق الحسابات الأساسية (بدون أندرويد).
 */
class LogicTest {

    @Test
    fun donorBalance_isDonatedMinusSpent() {
        val d = DonorWithBalance(
            donor = Donor(id = 1, name = "أحمد"),
            totalDonated = 10000.0,
            totalSpent = 800.0
        )
        assertEquals(9200.0, d.balance, 0.001)
    }

    @Test
    fun donorBalance_canBeZero() {
        val d = DonorWithBalance(Donor(id = 2, name = "سعيد"), 500.0, 500.0)
        assertEquals(0.0, d.balance, 0.001)
    }

    @Test
    fun nextDue_weekly_addsSevenDays() {
        val start = Calendar.getInstance().apply {
            set(2026, Calendar.JANUARY, 1, 9, 0, 0)
        }.timeInMillis
        val next = nextDueDate(start, Frequency.WEEKLY)
        val c = Calendar.getInstance().apply { timeInMillis = next }
        assertEquals(8, c.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun nextDue_biweekly_addsFourteenDays() {
        val start = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 1, 9, 0, 0) }.timeInMillis
        val next = nextDueDate(start, Frequency.BIWEEKLY)
        val c = Calendar.getInstance().apply { timeInMillis = next }
        assertEquals(15, c.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun nextDue_monthly_advancesMonth() {
        val start = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 15, 9, 0, 0) }.timeInMillis
        val next = nextDueDate(start, Frequency.MONTHLY)
        val c = Calendar.getInstance().apply { timeInMillis = next }
        assertEquals(Calendar.FEBRUARY, c.get(Calendar.MONTH))
    }

    @Test
    fun daysUntil_today_isZero() {
        assertEquals(0, daysUntil(System.currentTimeMillis()))
    }

    @Test
    fun daysUntil_future_isPositive() {
        val future = System.currentTimeMillis() + 5L * 24 * 60 * 60 * 1000
        assertTrue(daysUntil(future) >= 4)
    }

    @Test
    fun daysUntil_past_isNegative() {
        val past = System.currentTimeMillis() - 3L * 24 * 60 * 60 * 1000
        assertTrue(daysUntil(past) <= -2)
    }

    @Test
    fun frequencyLabels_areArabic() {
        assertEquals("أسبوعي", Frequency.label(Frequency.WEEKLY))
        assertEquals("نصف شهري", Frequency.label(Frequency.BIWEEKLY))
        assertEquals("شهري", Frequency.label(Frequency.MONTHLY))
    }

    @Test
    fun paymentMethods_containsAllFour() {
        assertEquals(4, PaymentMethods.all.size)
        assertTrue(PaymentMethods.all.contains(PaymentMethods.INSTAPAY))
    }

    /** محاكاة توزيع صرف بالتساوي مع تصحيح فرق التقريب. */
    @Test
    fun equalSplit_sumsToTotal() {
        val total = 800.0
        val n = 3
        val base = Math.round((total / n) * 100) / 100.0   // 266.67
        val shares = MutableList(n) { base }
        val diff = total - shares.sum()
        shares[0] = Math.round((shares[0] + diff) * 100) / 100.0
        assertEquals(total, shares.sum(), 0.001)
    }
}
