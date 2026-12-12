package com.tasbihpro.app.data.repository

import androidx.room.withTransaction
import com.tasbihpro.app.data.local.AppDatabase
import com.tasbihpro.app.data.model.*
import java.time.*
import javax.inject.Inject
import javax.inject.Singleton

enum class Feedback { Tap, Milestone, Target }
data class Step(val item: DhikrEntity, val delta: Int, val feedback: Feedback? = null)
object Counting {
    fun tap(d: DhikrEntity, loop: Boolean): Step? {
        if (d.isDeleted || d.isArchived || d.currentCount == Int.MAX_VALUE ||
            (d.targetCount > 0 && d.currentCount >= d.targetCount)) return null
        val next = d.currentCount + 1
        val target = next == d.targetCount
        val feedback = when {
            target -> Feedback.Target
            d.reminderInterval > 0 && next % d.reminderInterval == 0 -> Feedback.Milestone
            else -> Feedback.Tap
        }
        return Step(d.copy(currentCount = if (target && loop) 0 else next,
            lapsCompleted = d.lapsCompleted + if (target) 1 else 0,
            completedBoundary = target), 1, feedback)
    }
    fun undo(d: DhikrEntity): Step? {
        if (d.isDeleted || d.isArchived || (d.currentCount == 0 && !d.completedBoundary)) return null
        return Step(d.copy(currentCount = (if (d.completedBoundary) d.targetCount - 1 else d.currentCount - 1).coerceAtLeast(0),
            lapsCompleted = (d.lapsCompleted - if (d.completedBoundary) 1 else 0).coerceAtLeast(0),
            completedBoundary = false), -1)
    }
}

@Singleton class DhikrRepository @Inject constructor(private val db: AppDatabase) {
    val items = db.dhikrs().observe()
    val days = db.logs().days()
    val leader = db.logs().leader()

    private suspend fun count(id: String, operation: (DhikrEntity) -> Step?): Feedback? = db.withTransaction {
        val d = db.dhikrs().get(id) ?: return@withTransaction null
        val s = operation(d) ?: return@withTransaction null
        val now = System.currentTimeMillis()
        db.dhikrs().put(s.item.copy(updatedAt = maxOf(now, d.updatedAt + 1)))
        db.logs().insert(DhikrLogEntity(dhikrId = id, countDelta = s.delta, timestamp = now,
            dateKey = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate().toString()))
        s.feedback
    }
    suspend fun tap(id: String, loop: Boolean) = count(id) { Counting.tap(it, loop) }
    suspend fun undo(id: String) = count(id, Counting::undo)

    suspend fun edit(form: DhikrEntity) = db.withTransaction {
        require(form.title.isNotBlank() && form.targetCount >= 0 && form.reminderInterval >= 0)
        val d = db.dhikrs().get(form.id) ?: form
        db.dhikrs().put(d.copy(title = form.title.trim(), arabicText = form.arabicText,
            transliteration = form.transliteration, notes = form.notes, targetCount = form.targetCount,
            reminderInterval = form.reminderInterval, completedBoundary = d.completedBoundary && d.targetCount == form.targetCount,
            updatedAt = maxOf(System.currentTimeMillis(), d.updatedAt + 1)))
    }
    private suspend fun update(id: String, change: (DhikrEntity) -> DhikrEntity) = db.withTransaction {
        db.dhikrs().get(id)?.let { db.dhikrs().put(change(it).copy(updatedAt = maxOf(System.currentTimeMillis(), it.updatedAt + 1))) }
        Unit
    }
    suspend fun archive(id: String, archived: Boolean) = update(id) { it.copy(isArchived = archived) }
    suspend fun nextLap(id: String) = update(id) {
        if (it.targetCount > 0 && it.currentCount >= it.targetCount) it.copy(currentCount = 0, completedBoundary = false) else it
    }
}
