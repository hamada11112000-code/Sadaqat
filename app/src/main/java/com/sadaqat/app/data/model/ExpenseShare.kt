package com.sadaqat.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * سهم متبرع في مصروف — كم شارك هذا المتبرع في هذا الصرف.
 * مجموع أسهم المصروف الواحد = قيمة المصروف.
 */
@Entity(
    tableName = "expense_shares",
    foreignKeys = [
        ForeignKey(
            entity = Expense::class,
            parentColumns = ["id"],
            childColumns = ["expenseId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Donor::class,
            parentColumns = ["id"],
            childColumns = ["donorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("expenseId"), Index("donorId")]
)
data class ExpenseShare(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val expenseId: Long,
    val donorId: Long,
    val amount: Double
)
