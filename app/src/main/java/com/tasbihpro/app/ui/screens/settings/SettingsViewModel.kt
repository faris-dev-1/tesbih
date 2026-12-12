package com.tasbihpro.app.ui.screens.settings

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.*
import com.tasbihpro.app.core.billing.BillingManager
import com.tasbihpro.app.core.sync.CloudSyncManager
import com.tasbihpro.app.data.local.*
import com.tasbihpro.app.data.model.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel class SettingsViewModel @Inject constructor(private val prefs: PreferencesRepository,
    val billing: BillingManager, val cloud: CloudSyncManager) : ViewModel() {
    val state = prefs.values.stateIn(viewModelScope, SharingStarted.Eagerly, null)
    val message = MutableStateFlow("")
    val busy = MutableStateFlow(false)
    fun <T> set(key: Preferences.Key<T>, value: T) { viewModelScope.launch { prefs.set(key, value) } }
    fun wallpaper(activity: Activity, uri: Uri?) { viewModelScope.launch {
        try {
            if (uri != null) activity.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            val prior = state.value?.wallpaper.orEmpty()
            val next = uri?.toString().orEmpty()
            prefs.set(Keys.wallpaper, next)
            if (prior.isNotEmpty() && prior != next) runCatching {
                activity.contentResolver.releasePersistableUriPermission(Uri.parse(prior), Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } catch (e: SecurityException) { message.value = "Unable to keep access to that photo. Choose a different image." }
    } }
    fun sync(activity: Activity) {
        if (busy.value) return
        busy.value = true
        viewModelScope.launch {
            try { if (!cloud.connected) cloud.signIn(activity); cloud.sync(); message.value = "Sync complete" }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { message.value = e.localizedMessage ?: "Could not sync" }
            finally { busy.value = false }
        }
    }
}
