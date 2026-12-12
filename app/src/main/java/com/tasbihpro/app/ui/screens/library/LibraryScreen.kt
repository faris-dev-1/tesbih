package com.tasbihpro.app.ui.screens.library

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tasbihpro.app.data.model.DhikrEntity
import com.tasbihpro.app.ui.theme.DisplayFace
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun LibraryScreen(openCounter: () -> Unit, vm: LibraryViewModel = hiltViewModel()) {
    val rows by vm.rows.collectAsStateWithLifecycle()
    var archived by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(LibrarySort.Created) }
    var menu by remember { mutableStateOf(false) }
    var form by remember { mutableStateOf<DhikrEntity?>(null) }
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    fun archive(d: DhikrEntity) {
        scope.launch {
            vm.archive(d, !d.isArchived)
            snackbar.currentSnackbarData?.dismiss()
            if (snackbar.showSnackbar(if (d.isArchived) "Moved to active" else "Archived", "Undo",
                    duration = SnackbarDuration.Short) == SnackbarResult.ActionPerformed) vm.archive(d, d.isArchived)
        }
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Library", fontFamily = DisplayFace, fontSize = 34.sp)
            Button({ form = DhikrEntity() }) { Text("Add dhikr") }
        }
        Row {
            FilterChip(!archived, { archived = false }, { Text("Active") })
            Spacer(Modifier.width(8.dp))
            FilterChip(archived, { archived = true }, { Text("Archived") })
        }
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, label = { Text("Search library") })
        Box {
            TextButton({ menu = true }) { Text("Sort · ${sort.label}") }
            DropdownMenu(menu, { menu = false }) { LibrarySort.entries.forEach {
                DropdownMenuItem({ Text(it.label) }, { sort = it; menu = false })
            } }
        }
        val filtered = remember(rows, archived, query, sort) { libraryItems(rows, archived, query, sort) }
        LazyColumn(Modifier.weight(1f)) {
            if (filtered.isEmpty()) item { Text("No matching dhikr", Modifier.padding(16.dp)) }
            items(filtered, key = { it.id }) { d ->
                val dismiss = rememberSwipeToDismissBoxState(confirmValueChange = {
                    if (it != SwipeToDismissBoxValue.Settled) archive(d)
                    false
                })
                SwipeToDismissBox(dismiss, backgroundContent = { Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(12.dp), contentAlignment = Alignment.Center) { Text(if (archived) "Restore" else "Archive") } }) {
                    Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).clickable {
                        if (archived) archive(d) else scope.launch { vm.select(d.id); openCounter() }
                    }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(d.title, style = MaterialTheme.typography.titleMedium)
                            Text("${d.currentCount}  /  ${if (d.targetCount > 0) d.targetCount else "∞"}", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TextButton({ form = d }) { Text("Edit") }
                        TextButton({ archive(d) }) { Text(if (archived) "Restore" else "Archive") }
                    }
                }
                HorizontalDivider()
            }
        }
        SnackbarHost(snackbar)
    }
    form?.let { d -> AddEditDhikrSheet(d, { form = null }) { edited -> scope.launch { vm.save(edited); form = null } } }
}
