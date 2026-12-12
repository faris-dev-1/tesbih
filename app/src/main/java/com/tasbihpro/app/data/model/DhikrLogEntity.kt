package com.tasbihpro.app.data.model

import androidx.room.*
import java.util.UUID

@Entity(tableName = "logs", foreignKeys = [ForeignKey(entity = DhikrEntity::class,
    parentColumns = ["id"], childColumns = ["dhikrId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("dhikrId"), Index("dateKey")])
data class DhikrLogEntity(@PrimaryKey val id: String = UUID.randomUUID().toString(),
    val dhikrId: String = "", val dateKey: String = "", val countDelta: Int = 0, val timestamp: Long = 0)
