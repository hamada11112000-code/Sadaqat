package com.sadaqat.app.data.model

import androidx.room.Embedded

/** متبرع مع رصيده المحسوب (تبرعات − مشاركات في الصرف). */
data class DonorWithBalance(
    @Embedded val donor: Donor,
    val totalDonated: Double,
    val totalSpent: Double
) {
    val balance: Double get() = totalDonated - totalSpent
}

/** عنصر في كشف حساب المتبرع: إمّا تبرع (+) أو مشاركة في مصروف (−). */
data class LedgerEntry(
    val type: String,          // "donation" أو "expense"
    val refId: Long,           // معرّف التبرع أو المصروف المصدر
    val title: String,         // وصف التبرع أو عنوان المصروف
    val amount: Double,        // موجب للتبرع، نفس القيمة للمشاركة
    val date: Long,
    val notes: String,
    val method: String = ""    // طريقة الدفع (للتبرعات فقط)
)

/** إجمالي الصرف لشهر معيّن. */
data class MonthlyTotal(
    val year: Int,
    val month: Int,            // 1..12
    val total: Double,
    val count: Int
)
