package com.sadaqat.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * مصروف — بند تم صرفه (مثال: ميكروفون مسجد) بتاريخ وملاحظات.
 * يتوزّع المبلغ على عدّة متبرعين عبر جدول [ExpenseShare].
 */
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val notes: String = "",
    /** محذوف من القائمة دون إرجاع المبلغ (يبقى مخصوماً كمصروف فعلي). */
    val archived: Boolean = false,
    val date: Long = System.currentTimeMillis()
)
