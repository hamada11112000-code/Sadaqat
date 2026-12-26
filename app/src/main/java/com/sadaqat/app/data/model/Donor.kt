package com.sadaqat.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * المتبرع — الشخص الذي يتبرع بالمال.
 * الرصيد الحالي = مجموع تبرعاته − مجموع ما شارك به في المصروفات.
 */
@Entity(tableName = "donors")
data class Donor(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val notes: String = "",
    /** لون المتبرع (فهرس داخل لوحة الألوان) */
    val colorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
