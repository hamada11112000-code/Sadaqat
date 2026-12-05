package com.sadaqat.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * قسم لتنظيم الحالات/المستفيدين. يدعم التداخل عبر [parentId]
 * (قسم رئيسي parentId = null، وقسم فرعي parentId = معرّف الأب).
 */
@Entity(tableName = "sections")
data class Section(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val parentId: Long? = null,
    val notes: String = "",
    val colorIndex: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
