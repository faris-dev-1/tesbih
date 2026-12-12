package com.tasbihpro.app.ui.screens.library

import androidx.lifecycle.*
import com.tasbihpro.app.data.local.*
import com.tasbihpro.app.data.model.DhikrEntity
import com.tasbihpro.app.data.repository.DhikrRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

enum class LibrarySort(val label: String) { Created("Date created"), Name("Name (A–Z)"), High("Highest count"), Low("Lowest count") }
fun libraryItems(rows: List<DhikrEntity>, archived: Boolean, query: String, sort: LibrarySort): List<DhikrEntity> {
    val filtered = rows.filter { it.isArchived == archived && !it.isDeleted && listOfNotNull(it.title, it.transliteration, it.notes)
        .any { field -> field.contains(query.trim(), ignoreCase = true) } }
    val order = when (sort) {
        LibrarySort.Created -> compareByDescending<DhikrEntity> { it.createdAt }
        LibrarySort.Name -> compareBy { it.title.lowercase() }
        LibrarySort.High -> compareByDescending { it.currentCount }
        LibrarySort.Low -> compareBy { it.currentCount }
    }
    return filtered.sortedWith(order.thenBy { it.sortOrder }.thenBy { it.id })
}
@HiltViewModel class LibraryViewModel @Inject constructor(private val repo: DhikrRepository, private val prefs: PreferencesRepository) : ViewModel() {
    val rows = repo.items.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    suspend fun select(id: String) = prefs.set(Keys.selected, id)
    suspend fun archive(d: DhikrEntity, value: Boolean) = repo.archive(d.id, value)
    suspend fun save(d: DhikrEntity) = repo.edit(d)
}
