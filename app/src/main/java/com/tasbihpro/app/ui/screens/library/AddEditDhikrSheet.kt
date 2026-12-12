package com.tasbihpro.app.ui.screens.library

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.*
import com.tasbihpro.app.data.model.DhikrEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun AddEditDhikrSheet(item: DhikrEntity, close: () -> Unit, save: (DhikrEntity) -> Unit) {
    var title by rememberSaveable { mutableStateOf(item.title) }
    var arabic by rememberSaveable { mutableStateOf(item.arabicText.orEmpty()) }
    var latin by rememberSaveable { mutableStateOf(item.transliteration.orEmpty()) }
    var notes by rememberSaveable { mutableStateOf(item.notes.orEmpty()) }
    var target by rememberSaveable { mutableStateOf(item.targetCount.toString()) }
    var interval by rememberSaveable { mutableStateOf(item.reminderInterval.toString()) }
    val t = target.toIntOrNull()
    val r = interval.toIntOrNull()
    ModalBottomSheet(close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(if (item.title.isBlank()) "Add dhikr" else "Edit dhikr", style = MaterialTheme.typography.headlineSmall)
            OutlinedTextField(title, { title = it }, Modifier.fillMaxWidth(), label = { Text("Title") })
            OutlinedTextField(arabic, { arabic = it }, Modifier.fillMaxWidth(), label = { Text("Arabic text") })
            if (arabic.isNotBlank()) CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Text(arabic, Modifier.fillMaxWidth(), fontSize = 25.sp, lineHeight = 38.sp)
            }
            OutlinedTextField(latin, { latin = it }, Modifier.fillMaxWidth(), label = { Text("Transliteration") })
            OutlinedTextField(notes, { notes = it }, Modifier.fillMaxWidth(), label = { Text("Notes") })
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf(33,99,100,1000,0).forEach { n -> FilterChip(t == n, { target = n.toString() }, { Text(if (n == 0) "Unlimited" else "$n") }) }
            }
            OutlinedTextField(target, { target = it }, label = { Text("Target") }, isError = t == null || t < 0, singleLine = true)
            OutlinedTextField(interval, { interval = it }, label = { Text("Reminder interval (0 = off)") }, isError = r == null || r < 0, singleLine = true)
            Button({ save(item.copy(title = title, arabicText = arabic, transliteration = latin, notes = notes,
                targetCount = requireNotNull(t), reminderInterval = requireNotNull(r))) }, Modifier.fillMaxWidth(),
                enabled = title.isNotBlank() && t != null && t >= 0 && r != null && r >= 0) { Text("Save dhikr") }
        }
    }
}
