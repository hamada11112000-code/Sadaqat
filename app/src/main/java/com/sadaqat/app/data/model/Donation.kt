package com.sadaqat.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * تبرع — مبلغ أضافه متبرع إلى رصيده.
 */
@Entity(
    tableName = "donations",
    foreignKeys = [
        ForeignKey(
            entity = Donor::class,
            parentColumns = ["id"],
            childColumns = ["donorId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("donorId")]
)
data class Donation(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val donorId: Long,
    val amount: Double,
    val notes: String = "",
    val method: String = PaymentMethods.CASH,
    val date: Long = System.currentTimeMillis()
)
