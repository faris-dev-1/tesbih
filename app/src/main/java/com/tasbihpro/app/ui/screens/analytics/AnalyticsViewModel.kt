package com.tasbihpro.app.ui.screens.analytics

import androidx.lifecycle.*
import com.tasbihpro.app.data.repository.DhikrRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import java.time.*
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

enum class Period { Daily, Weekly, Monthly }
data class Bucket(val label: String, val value: Long)
data class Stats(val today: Long, val streak: Int, val total: Long, val leader: String, val buckets: List<Bucket>)
fun summarize(days: Map<LocalDate, Long>, now: LocalDate, period: Period, leader: String): Stats {
    var cursor = if ((days[now] ?: 0) > 0) now else now.minusDays(1)
    var streak = 0
    while ((days[cursor] ?: 0) > 0) { streak++; cursor = cursor.minusDays(1) }
    val start = when (period) {
        Period.Daily -> now.minusDays(6)
        Period.Weekly -> now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).minusWeeks(7)
        Period.Monthly -> now.withDayOfMonth(1).minusMonths(5)
    }
    var date = start
    val bars = mutableListOf<Bucket>()
    while (date <= now) {
        val next = when (period) {
            Period.Daily -> date.plusDays(1)
            Period.Weekly -> date.plusWeeks(1)
            Period.Monthly -> date.plusMonths(1)
        }
        val label = date.format(DateTimeFormatter.ofPattern(when (period) {
            Period.Daily -> "EEE"; Period.Weekly -> "d MMM"; Period.Monthly -> "MMM"
        }))
        var sum = 0L
        while (date < next) { sum += days[date] ?: 0; date = date.plusDays(1) }
        bars += Bucket(label, sum)
    }
    return Stats(days[now] ?: 0, streak, days.values.sum(), leader, bars)
}
@HiltViewModel class AnalyticsViewModel @Inject constructor(repo: DhikrRepository) : ViewModel() {
    val period = MutableStateFlow(Period.Daily)
    private val today = flow { while (true) { emit(LocalDate.now()); delay(30000) } }.distinctUntilChanged()
    val stats = combine(repo.days, repo.leader, period, today) { days, best, p, date ->
        summarize(days.associate { LocalDate.parse(it.dateKey) to it.total }, date, p, best?.title ?: "—")
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
}
