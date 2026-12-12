package com.tasbihpro.app.data.model

import com.tasbihpro.app.data.repository.Feedback

data class UserPreferences(val selected: String = "", val awake: Boolean = true, val loop: Boolean = false,
    val silent: Boolean = false, val subtle: Boolean = true, val privateMode: Boolean = false,
    val palette: ThemePreset = ThemePreset.Emerald, val night: Night = Night.System,
    val wallpaper: String = "", val dim: Float = .45f, val adFree: Boolean = false,
    val synced: Long = 0, val tapTone: Int = 0, val sounds: Set<Feedback> = Feedback.entries.toSet(),
    val pulses: Set<Feedback> = Feedback.entries.toSet())
