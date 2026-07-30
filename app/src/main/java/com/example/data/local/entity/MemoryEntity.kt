package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val factKey: String,
    val factValue: String,
    val category: String = "Şəxsi",
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
