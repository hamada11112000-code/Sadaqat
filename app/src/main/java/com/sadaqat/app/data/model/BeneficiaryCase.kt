package com.sadaqat.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * حالة/مستفيد داخل قسم. لكل حالة اسم ووصف وحالتها (نشطة/مغلقة)
 * ومبلغ المساعدة المطلوب (اختياري).
 */
@Entity(
    tableName = "cases",
    foreignKeys = [
        ForeignKey(
            entity = Section::class,
            parentColumns = ["id"],
            childColumns = ["sectionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sectionId")]
)
data class BeneficiaryCase(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sectionId: Long,
    val name: String,
    val description: String = "",
    val phone: String = "",
    val amountNeeded: Double = 0.0,
    val status: String = CaseStatus.OPEN,
    val createdAt: Long = System.currentTimeMillis()
)

object CaseStatus {
    const val OPEN = "نشطة"
    const val CLOSED = "مغلقة"
    val all = listOf(OPEN, CLOSED)
}
