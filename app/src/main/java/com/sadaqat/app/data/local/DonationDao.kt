package com.sadaqat.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.sadaqat.app.data.model.Donation
import kotlinx.coroutines.flow.Flow

@Dao
interface DonationDao {

    @Insert
    suspend fun insert(donation: Donation): Long

    @Update
    suspend fun update(donation: Donation)

    @Delete
    suspend fun delete(donation: Donation)

    @Query("DELETE FROM donations WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM donations WHERE id = :id")
    suspend fun getById(id: Long): Donation?

    @Query("SELECT * FROM donations WHERE donorId = :donorId ORDER BY date DESC")
    fun getForDonor(donorId: Long): Flow<List<Donation>>

    @Query("SELECT * FROM donations ORDER BY date DESC")
    fun getAll(): Flow<List<Donation>>

    @Query("SELECT COALESCE(SUM(amount), 0) FROM donations")
    fun getTotalDonations(): Flow<Double>
}
