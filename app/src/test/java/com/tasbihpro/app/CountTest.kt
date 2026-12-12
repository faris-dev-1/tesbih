package com.tasbihpro.app

import com.tasbihpro.app.data.model.DhikrEntity
import com.tasbihpro.app.data.repository.*
import com.tasbihpro.app.ui.screens.library.*
import org.junit.Assert.*
import org.junit.Test

class CountTest {
    private val d = DhikrEntity(title = "A", targetCount = 4, reminderInterval = 2)
    @Test fun normalAndMilestone() {
        val first = Counting.tap(d, false)!!
        assertEquals(Feedback.Tap, first.feedback)
        assertEquals(1, first.delta)
        assertEquals(Feedback.Milestone, Counting.tap(first.item, false)!!.feedback)
        assertEquals(d, Counting.undo(first.item)!!.item)
        assertNull(Counting.undo(d))
    }
    @Test fun targetWinsAndPausedTapsAreIgnored() {
        val prior = d.copy(currentCount = 3)
        val end = Counting.tap(prior, false)!!
        assertEquals(Feedback.Target, end.feedback)
        assertEquals(4, end.item.currentCount)
        assertEquals(1, end.item.lapsCompleted)
        assertNull(Counting.tap(end.item, false))
        assertEquals(prior, Counting.undo(end.item)!!.item)
    }
    @Test fun autoLoopCanUndoCompletion() {
        val prior = d.copy(currentCount = 3, lapsCompleted = 8)
        val end = Counting.tap(prior, true)!!
        assertEquals(0, end.item.currentCount)
        assertEquals(9, end.item.lapsCompleted)
        val undo = Counting.undo(end.item)!!
        assertEquals(-1, undo.delta)
        assertEquals(prior, undo.item)
    }
    @Test fun unlimitedAndDisabledMilestones() {
        val next = Counting.tap(d.copy(currentCount = 99, targetCount = 0, reminderInterval = 0), true)!!
        assertEquals(100, next.item.currentCount)
        assertEquals(Feedback.Tap, next.feedback)
    }
    @Test fun sortAndSearch() {
        val b = d.copy(title = "B", id = "b", currentCount = 5, createdAt = 1, notes = "morning")
        val a = d.copy(id = "a", createdAt = 2, transliteration = "Morning")
        val rows = listOf(b, a, b.copy(isArchived = true), a.copy(isDeleted = true))
        fun result(sort: LibrarySort) = libraryItems(rows, false, "mOrNiNg", sort)
        assertEquals(listOf(a,b), result(LibrarySort.Name))
        assertEquals(listOf(a,b), result(LibrarySort.Created))
        assertEquals(listOf(a,b), result(LibrarySort.Low))
        assertEquals(listOf(b,a), result(LibrarySort.High))
    }
}
