package com.tasbihpro.app.ui.screens.settings

import android.app.Activity
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tasbihpro.app.data.local.Keys
import com.tasbihpro.app.data.repository.Feedback
import com.tasbihpro.app.ui.theme.DisplayFace
import java.text.DateFormat
import java.util.Date

@Composable private fun Toggle(label: String, checked: Boolean, change: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = change).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f)); Switch(checked, null)
    }
}
@Composable fun SettingsScreen(vm: SettingsViewModel = hiltViewModel(), privacyOptions: (() -> Unit)? = null) {
    val state by vm.state.collectAsStateWithLifecycle()
    val p = state ?: return
    val activity = LocalContext.current as Activity
    var theme by rememberSaveable { mutableStateOf(false) }
    val message by vm.message.collectAsStateWithLifecycle()
    val billing by vm.billing.status.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Settings", fontFamily = DisplayFace, fontSize = 34.sp)
        OutlinedButton({ theme = true }) { Text("Appearance · ${p.palette.label}") }
        Toggle("Keep screen awake", p.awake) { vm.set(Keys.awake, it) }
        Toggle("Auto-loop on target", p.loop) { vm.set(Keys.loop, it) }
        Toggle("Subtle vibration in silent mode", p.subtle) { vm.set(Keys.subtle, it) }
        HorizontalDivider()
        Text("Feedback", style = MaterialTheme.typography.titleLarge)
        for (tier in Feedback.entries) {
            Toggle("${tier.name} sound", tier in p.sounds) { vm.set(Keys.feedback(tier, true), it) }
            Toggle("${tier.name} vibration", tier in p.pulses) { vm.set(Keys.feedback(tier, false), it) }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Wood", "Click", "Water").forEachIndexed { i, s -> FilterChip(i == p.tapTone, { vm.set(Keys.tone, i) }, { Text(s) }) }
        }
        HorizontalDivider()
        Text("Cloud sync", style = MaterialTheme.typography.titleLarge)
        vm.cloud.email?.let { Text(it) }
        Text(if (p.synced == 0L) "No sync yet" else "Last synced ${DateFormat.getDateTimeInstance().format(Date(p.synced))}")
        Button({ vm.sync(activity) }, enabled = !busy) { Text(if (busy) "Syncing…" else if (vm.cloud.connected) "Sync now" else "Sign in with Google") }
        if (message.isNotBlank()) Text(message)
        ElevatedCard { Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(if (p.adFree) "Ad-free upgrade active" else "Remove Ads Forever", style = MaterialTheme.typography.titleLarge)
            if (!p.adFree) Button({ vm.billing.purchase(activity) }) { Text("One-time upgrade") }
            TextButton({ vm.billing.restorePurchases() }) { Text("Restore purchases") }
            if (billing.isNotBlank()) Text(billing)
        } }
        privacyOptions?.let { TextButton(it) { Text("Ad privacy choices") } }
    }
    if (theme) ThemeBuilderSheet(p, vm) { theme = false }
}
