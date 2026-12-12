package com.tasbihpro.app

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.tasbihpro.app.core.sensory.SensoryFeedbackManager
import com.tasbihpro.app.data.local.*
import com.tasbihpro.app.data.model.DhikrEntity
import com.tasbihpro.app.data.repository.*
import com.tasbihpro.app.ui.screens.counter.*
import com.tasbihpro.app.ui.screens.library.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.io.File
import java.util.UUID
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

@RunWith(AndroidJUnit4::class)
class CounterIntegrationTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    private val repo = DhikrRepository(db)
    private val prefs = PreferencesRepository(PreferenceDataStoreFactory.create {
        File(context.cacheDir, "${UUID.randomUUID()}.preferences_pb")
    })
    private val item = DhikrEntity(title = "Evening", targetCount = 3, reminderInterval = 2)
    @Before fun seed() = runBlocking { repo.edit(item) }
    @After fun close() = db.close()

    @Test fun tapsUndoAndPrivacy() {
        val vm = CounterViewModel(repo, prefs, SensoryFeedbackManager(context))
        compose.setContent { MaterialTheme { CounterScreen(false, {}, {}, vm) } }
        compose.waitUntil(5000) { compose.onAllNodesWithText("Evening").fetchSemanticsNodes().isNotEmpty() }
        val tap = compose.onNodeWithText("Evening")
        tap.performClick()
        tap.performClick()
        tap.performClick()
        compose.waitUntil(5000) { runBlocking { db.dhikrs().get(item.id)?.lapsCompleted == 1 } }
        compose.onNodeWithText("Undo").performClick()
        compose.waitUntil(5000) { runBlocking { db.logs().all().size == 4 } }
        runBlocking { assertEquals(2L, db.logs().days().first().single().total) }
        compose.onNodeWithText("Private").performClick()
        compose.waitUntil(5000) { compose.onAllNodesWithText("Evening").fetchSemanticsNodes().isEmpty() }
        compose.onNodeWithText("Private session", useUnmergedTree = true).assertExists()
    }
    @Test fun committedMilestoneAndTarget() = runBlocking {
        assertEquals(Feedback.Tap, repo.tap(item.id, false))
        assertEquals(Feedback.Milestone, repo.tap(item.id, false))
        assertEquals(Feedback.Target, repo.tap(item.id, true))
        repo.undo(item.id)
        assertEquals(2, db.dhikrs().get(item.id)!!.currentCount)
        assertEquals(2, db.logs().all().sumOf { it.countDelta })
    }
    @Test fun sortingFromLibraryMenu() {
        runBlocking { repo.edit(DhikrEntity(title = "Morning", currentCount = 10)) }
        val vm = LibraryViewModel(repo, prefs)
        compose.setContent { MaterialTheme { LibraryScreen({}, vm) } }
        compose.onNodeWithText("Sort · Date created").performClick()
        compose.onNodeWithText("Highest count").performClick()
        compose.waitForIdle()
        val morning = compose.onNodeWithText("Morning", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val evening = compose.onNodeWithText("Evening", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue(morning.top < evening.top)
    }

    @Test fun completedLapSurvivesDatabaseReopen() = runBlocking {
        val name = "reopen-${UUID.randomUUID()}.db"
        fun open() = Room.databaseBuilder(context, AppDatabase::class.java, name)
            .addCallback(AppDatabase.seed).build()
        try {
            val first = open()
            val id = try {
                val presets = first.dhikrs().all()
                assertEquals(7, presets.size)
                val preset = presets.first { it.title == "SubhanAllah" }
                val repository = DhikrRepository(first)
                repeat(33) { repository.tap(preset.id, true) }
                preset.id
            } finally { first.close() }
            val second = open()
            try {
                assertEquals(1, second.dhikrs().get(id)!!.lapsCompleted)
                DhikrRepository(second).undo(id)
                assertEquals(32, second.dhikrs().get(id)!!.currentCount)
                assertEquals(32L, second.logs().days().first().single().total)
            } finally { second.close() }
        } finally {
            context.deleteDatabase(name)
        }
    }
}

