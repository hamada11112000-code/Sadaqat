package com.sadaqat.app.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.sadaqat.app.data.model.Section
import kotlinx.coroutines.flow.Flow

@Dao
interface SectionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(section: Section): Long

    @Update
    suspend fun update(section: Section)

    @Delete
    suspend fun delete(section: Section)

    @Query("SELECT * FROM sections WHERE parentId IS NULL ORDER BY name COLLATE NOCASE")
    fun getRootSections(): Flow<List<Section>>

    @Query("SELECT * FROM sections WHERE parentId = :parentId ORDER BY name COLLATE NOCASE")
    fun getSubSections(parentId: Long): Flow<List<Section>>

    @Query("SELECT * FROM sections WHERE id = :id")
    fun getById(id: Long): Flow<Section?>

    @Query("SELECT * FROM sections ORDER BY createdAt")
    fun getAll(): Flow<List<Section>>

    @Query("SELECT COUNT(*) FROM sections WHERE parentId = :parentId")
    fun countSubSections(parentId: Long): Flow<Int>

    @Query("SELECT COUNT(*) FROM cases WHERE sectionId = :sectionId")
    fun countCases(sectionId: Long): Flow<Int>
}
