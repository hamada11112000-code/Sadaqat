package com.sadaqat.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sadaqat.app.data.model.RecurringDonation
import com.sadaqat.app.data.model.RecurringPayment
import kotlinx.coroutines.flow.Flow

@Dao
interface RecurringDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: RecurringDonation): Long

    @Update
    suspend fun update(item: RecurringDonation)

    @Delete
    suspend fun delete(item: RecurringDonation)

    @Query("SELECT * FROM recurring_donations ORDER BY active DESC, nextDueDate ASC")
    fun getAll(): Flow<List<RecurringDonation>>

    @Query("SELECT * FROM recurring_donations WHERE id = :id")
    fun getById(id: Long): Flow<RecurringDonation?>

    @Query("SELECT * FROM recurring_donations WHERE id = :id")
    suspend fun getByIdOnce(id: Long): RecurringDonation?

    @Query("SELECT * FROM recurring_donations WHERE active = 1")
    suspend fun getActiveOnce(): List<RecurringDonation>

    // ---- الدفعات ----
    @Insert
    suspend fun insertPayment(payment: RecurringPayment): Long

    @Delete
    suspend fun deletePayment(payment: RecurringPayment)

    @Query("SELECT * FROM recurring_payments WHERE recurringId = :recurringId ORDER BY date DESC")
    fun getPayments(recurringId: Long): Flow<List<RecurringPayment>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM recurring_payments WHERE recurringId = :recurringId")
    fun getTotalPaid(recurringId: Long): Flow<Double>
}
