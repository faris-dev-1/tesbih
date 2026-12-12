package com.tasbihpro.app.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import com.tasbihpro.app.data.model.*
import com.tasbihpro.app.data.repository.Feedback
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

object Keys {
    val selected = stringPreferencesKey("selected")
    val awake = booleanPreferencesKey("awake")
    val loop = booleanPreferencesKey("loop")
    val silent = booleanPreferencesKey("silent")
    val subtle = booleanPreferencesKey("subtle")
    val privacy = booleanPreferencesKey("private")
    val palette = stringPreferencesKey("palette")
    val night = stringPreferencesKey("night")
    val wallpaper = stringPreferencesKey("wallpaper")
    val dim = floatPreferencesKey("dim")
    val adFree = booleanPreferencesKey("ad_free")
    val synced = longPreferencesKey("synced")
    val tone = intPreferencesKey("tap_tone")
    fun feedback(tier: Feedback, sound: Boolean) = booleanPreferencesKey("${tier.name}_${if (sound) "sound" else "pulse"}")
}
@Singleton class PreferencesRepository @Inject constructor(private val store: DataStore<Preferences>) {
    val values = store.data.map { p -> with(Keys) {
        UserPreferences(p[selected].orEmpty(), p[awake] ?: true, p[loop] ?: false,
            p[silent] ?: false, p[subtle] ?: true, p[privacy] ?: false,
            ThemePreset.entries.find { it.name == p[palette] } ?: ThemePreset.Emerald,
            Night.entries.find { it.name == p[night] } ?: Night.System, p[wallpaper].orEmpty(),
            p[dim] ?: .45f, p[adFree] ?: false, p[synced] ?: 0L, p[tone] ?: 0,
            Feedback.entries.filter { p[feedback(it, true)] != false }.toSet(),
            Feedback.entries.filter { p[feedback(it, false)] != false }.toSet())
    } }
    suspend fun <T> set(key: Preferences.Key<T>, value: T) { store.edit { it[key] = value } }
}
