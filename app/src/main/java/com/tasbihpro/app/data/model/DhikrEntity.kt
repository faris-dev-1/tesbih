package com.tasbihpro.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "dhikrs")
data class DhikrEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val arabicText: String? = null,
    val transliteration: String? = null,
    val notes: String? = null,
    val currentCount: Int = 0,
    val targetCount: Int = 0,
    val reminderInterval: Int = 0,
    val lapsCompleted: Int = 0,
    val isArchived: Boolean = false,
    val isPreset: Boolean = false,
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = createdAt,
    val isDeleted: Boolean = false,
    @androidx.room.ColumnInfo(defaultValue = "0") val completedBoundary: Boolean = false
)

