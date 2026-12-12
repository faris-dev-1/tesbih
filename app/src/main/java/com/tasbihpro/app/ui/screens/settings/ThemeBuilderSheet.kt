package com.tasbihpro.app.ui.screens.settings

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.*
import coil.compose.AsyncImage
import com.tasbihpro.app.data.local.Keys
import com.tasbihpro.app.data.model.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable fun ThemeBuilderSheet(p: UserPreferences, vm: SettingsViewModel, close: () -> Unit) {
    val activity = LocalContext.current as Activity
    val pick = rememberLauncherForActivityResult(PickVisualMedia()) { uri -> uri?.let { vm.wallpaper(activity, it) } }
    var dim by remember { mutableFloatStateOf(p.dim) }
    ModalBottomSheet(close, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.verticalScroll(rememberScrollState()).fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Appearance", style = MaterialTheme.typography.headlineMedium)
            Text("Night mode")
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Night.entries.forEach { FilterChip(p.night == it, { vm.set(Keys.night, it.name) }, { Text(it.name) }) }
            }
            Text("Palette")
            ThemePreset.entries.forEach {
                FilterChip(p.palette == it, { vm.set(Keys.palette, it.name) }, { Text(it.label) },
                    leadingIcon = { Spacer(Modifier.size(16.dp).background(Color(it.accent), androidx.compose.foundation.shape.CircleShape)) })
            }
            if (p.wallpaper.isNotEmpty()) {
                Box(Modifier.fillMaxWidth().height(110.dp), contentAlignment = Alignment.Center) {
                    AsyncImage(p.wallpaper, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
                    Spacer(Modifier.matchParentSize().background(Color.Black.copy(alpha = dim)))
                    Text("٣٣", Modifier.background(Color.Black.copy(alpha = .82f)).padding(6.dp), color = Color.White, fontSize = 26.sp)
                }
            }
            Row {
                OutlinedButton({ pick.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }) { Text("Choose wallpaper") }
                if (p.wallpaper.isNotEmpty()) TextButton({ vm.wallpaper(activity, null) }) { Text("Clear") }
            }
            Text("Wallpaper dimmer · ${(dim * 100).roundToInt()}%")
            Slider(dim, { dim = it }, valueRange = 0f..0.85f, onValueChangeFinished = { vm.set(Keys.dim, dim) })
            Button(close) { Text("Done") }
        }
    }
}
