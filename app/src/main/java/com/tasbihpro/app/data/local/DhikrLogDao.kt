package com.tasbihpro.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow
import com.tasbihpro.app.data.model.DhikrLogEntity

data class DayTotal(val dateKey: String, val total: Long)
data class Leader(val title: String, val total: Long)
@Dao interface DhikrLogDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insert(log: DhikrLogEntity)
    @Query("SELECT * FROM logs") suspend fun all(): List<DhikrLogEntity>
    @Query("SELECT dateKey, MAX(0,SUM(countDelta)) AS total FROM logs GROUP BY dateKey ORDER BY dateKey")
    fun days(): Flow<List<DayTotal>>
    @Query("SELECT d.title, SUM(l.countDelta) AS total FROM logs l JOIN dhikrs d ON d.id=l.dhikrId GROUP BY d.id HAVING SUM(l.countDelta)>0 ORDER BY total DESC, d.title, d.id LIMIT 1")
    fun leader(): Flow<Leader?>
}
