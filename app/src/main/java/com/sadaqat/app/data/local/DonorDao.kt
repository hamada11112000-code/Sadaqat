package com.sadaqat.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sadaqat.app.data.model.Donor
import com.sadaqat.app.data.model.DonorWithBalance
import kotlinx.coroutines.flow.Flow

@Dao
interface DonorDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(donor: Donor): Long

    @Update
    suspend fun update(donor: Donor)

    @Delete
    suspend fun delete(donor: Donor)

    @Query("SELECT * FROM donors ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<Donor>>

    @Query("SELECT * FROM donors WHERE id = :id")
    fun getById(id: Long): Flow<Donor?>

    @Query("SELECT * FROM donors WHERE id = :id")
    suspend fun getByIdOnce(id: Long): Donor?

    /**
     * كل المتبرعين مع الرصيد المحسوب.
     */
    @Query(
        """
        SELECT d.*,
          COALESCE((SELECT SUM(amount) FROM donations WHERE donorId = d.id), 0) AS totalDonated,
          COALESCE((SELECT SUM(amount) FROM expense_shares WHERE donorId = d.id), 0) AS totalSpent
        FROM donors d
        ORDER BY d.name COLLATE NOCASE
        """
    )
    fun getAllWithBalance(): Flow<List<DonorWithBalance>>

    @Query(
        """
        SELECT d.*,
          COALESCE((SELECT SUM(amount) FROM donations WHERE donorId = d.id), 0) AS totalDonated,
          COALESCE((SELECT SUM(amount) FROM expense_shares WHERE donorId = d.id), 0) AS totalSpent
        FROM donors d
        WHERE d.id = :id
        """
    )
    fun getWithBalanceById(id: Long): Flow<DonorWithBalance?>
}
