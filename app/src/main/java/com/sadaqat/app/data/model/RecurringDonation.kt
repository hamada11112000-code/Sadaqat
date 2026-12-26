package com.sadaqat.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * تبرع دوري/التزام متكرر لمؤسسة معيّنة (مثل مؤسسة الإصلاح)
 * بتكرار أسبوعي أو نصف شهري أو شهري. المبلغ المعروض هو المبلغ
 * الافتراضي، ويمكن تعديل قيمة كل دفعة عند تسجيلها.
 */
@Entity(tableName = "recurring_donations")
data class RecurringDonation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val amount: Double,
    val frequency: String = Frequency.MONTHLY,
    val nextDueDate: Long,
    val notes: String = "",
    val colorIndex: Int = 0,
    val active: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

object Frequency {
    const val WEEKLY = "WEEKLY"
    const val BIWEEKLY = "BIWEEKLY"
    const val MONTHLY = "MONTHLY"

    val all = listOf(WEEKLY, BIWEEKLY, MONTHLY)

    fun label(f: String): String = when (f) {
        WEEKLY -> "أسبوعي"
        BIWEEKLY -> "نصف شهري"
        else -> "شهري"
    }
}

/** سجل دفعة واحدة من تبرع دوري (بقيمتها الفعلية وتاريخها). */
@Entity(
    tableName = "recurring_payments",
    foreignKeys = [
        ForeignKey(
            entity = RecurringDonation::class,
            parentColumns = ["id"],
            childColumns = ["recurringId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("recurringId")]
)
data class RecurringPayment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val recurringId: Long,
    val amount: Double,
    val notes: String = "",
    /** الصرف المرتبط بهذه الدفعة (لإتاحة خيارات الإرجاع عند الحذف). */
    val expenseId: Long = 0,
    val date: Long = System.currentTimeMillis()
)
