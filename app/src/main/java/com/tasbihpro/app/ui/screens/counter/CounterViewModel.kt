package com.tasbihpro.app.ui.screens.counter

import androidx.lifecycle.*
import com.tasbihpro.app.core.sensory.SensoryFeedbackManager
import com.tasbihpro.app.data.local.*
import com.tasbihpro.app.data.model.*
import com.tasbihpro.app.data.repository.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel class CounterViewModel @Inject constructor(private val repo: DhikrRepository,
    private val prefs: PreferencesRepository, private val sensory: SensoryFeedbackManager) : ViewModel() {
    val state = combine(repo.items, prefs.values) { rows, p ->
        CounterUiState(rows.firstOrNull { !it.isArchived && it.id == p.selected } ?: rows.firstOrNull { !it.isArchived }, p)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    private val alerts = MutableSharedFlow<Feedback>(extraBufferCapacity = 1)
    val milestones = alerts.asSharedFlow()
    fun tap(id: String, loop: Boolean) { viewModelScope.launch {
        repo.tap(id, loop)?.let { tier ->
            sensory.play(tier, prefs.values.first())
            if (tier != Feedback.Tap) alerts.tryEmit(tier)
        }
    } }
    fun undo(id: String) { viewModelScope.launch { repo.undo(id) } }
    fun next(id: String) { viewModelScope.launch { repo.nextLap(id) } }
    fun privacy(value: Boolean) { viewModelScope.launch { prefs.set(Keys.privacy, value) } }
    fun silence(value: Boolean) { if (value) sensory.mute(); viewModelScope.launch { prefs.set(Keys.silent, value) } }
}
