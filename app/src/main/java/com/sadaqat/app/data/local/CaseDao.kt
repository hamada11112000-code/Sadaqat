package com.sadaqat.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sadaqat.app.data.model.BeneficiaryCase
import kotlinx.coroutines.flow.Flow

@Dao
interface CaseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: BeneficiaryCase): Long

    @Update
    suspend fun update(item: BeneficiaryCase)

    @Delete
    suspend fun delete(item: BeneficiaryCase)

    @Query("SELECT * FROM cases WHERE sectionId = :sectionId ORDER BY createdAt DESC")
    fun getForSection(sectionId: Long): Flow<List<BeneficiaryCase>>

    @Query("SELECT * FROM cases WHERE id = :id")
    fun getById(id: Long): Flow<BeneficiaryCase?>

    @Query("SELECT * FROM cases ORDER BY createdAt")
    fun getAll(): Flow<List<BeneficiaryCase>>
}
