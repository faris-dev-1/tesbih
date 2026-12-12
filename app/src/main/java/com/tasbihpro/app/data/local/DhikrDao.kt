package com.tasbihpro.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.tasbihpro.app.data.model.DhikrEntity

@Dao interface DhikrDao {
    @Query("SELECT * FROM dhikrs WHERE isDeleted = 0 ORDER BY sortOrder, createdAt, id")
    fun observe(): Flow<List<DhikrEntity>>
    @Query("SELECT * FROM dhikrs") suspend fun all(): List<DhikrEntity>
    @Query("SELECT * FROM dhikrs WHERE id = :id") suspend fun get(id: String): DhikrEntity?
    @Upsert suspend fun put(item: DhikrEntity)
}
