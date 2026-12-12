package com.tasbihpro.app.ui.screens.counter

import android.app.Activity
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.tasbihpro.app.ui.theme.*
import kotlin.math.*
import com.tasbihpro.app.data.repository.Feedback
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

@Composable fun CounterScreen(focus: Boolean, setFocus: (Boolean) -> Unit, library: () -> Unit,
    vm: CounterViewModel = hiltViewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val s = state ?: return
    val p = s.preferences
    val item = s.item
    val window = (LocalContext.current as Activity).window
    DisposableEffect(p.awake) {
        if (p.awake) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { if (p.awake) window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
    BackHandler(focus) { setFocus(false) }
    if (item == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Button(library) { Text("Choose a dhikr in Library") } }
        return
    }
    val masked = p.privateMode
    var alert by remember(item.id) { mutableStateOf<String?>(null) }
    LaunchedEffect(item.id) {
        vm.milestones.collectLatest {
            alert = if (it == Feedback.Target) "Target reached" else "Interval reached"
            delay(900)
            alert = null
        }
    }
    val title = if (masked) "Private session" else item.title
    val hasImage = p.wallpaper.isNotEmpty()
    val ink = if (hasImage) Color.White else MaterialTheme.colorScheme.onSurface
    val plate = if (hasImage) Color.Black.copy(alpha = .82f) else Color.Transparent
    val fraction = if (item.targetCount == 0) 0f else (item.currentCount.toFloat() / item.targetCount).coerceIn(0f, 1f)
    Box(Modifier.fillMaxSize()) {
        if (hasImage) {
            AsyncImage(p.wallpaper, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
            Spacer(Modifier.matchParentSize().background(Color.Black.copy(alpha = p.dim)))
        }
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            AnimatedVisibility(!focus) {
                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Tasbih", fontFamily = DisplayFace, fontSize = 26.sp)
                    TextButton({ vm.silence(!p.silent) }) { Text(if (p.silent) "Silent on" else "Silent") }
                    TextButton({ vm.privacy(!masked) }) { Text(if (masked) "Private on" else "Private") }
                    TextButton({ setFocus(true) }) { Text("Focus") }
                }
            }
            Column(Modifier.weight(1f).fillMaxWidth().clickable(interactionSource = null, indication = null,
                onClickLabel = "Count one repetition") { vm.tap(item.id, p.loop) }.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Column(Modifier.clip(RoundedCornerShape(24.dp)).background(plate).padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!focus && !masked && !item.arabicText.isNullOrBlank()) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Text(item.arabicText, color = ink, fontSize = 30.sp, lineHeight = 46.sp, textAlign = TextAlign.Center)
                        }
                    }
                    Text(title, color = ink, fontFamily = DisplayFace, fontSize = 29.sp, textAlign = TextAlign.Center)
                    if (!masked && !focus) item.transliteration?.takeIf { it.isNotBlank() }?.let { Text(it, color = ink) }
                }
                Spacer(Modifier.height(12.dp))
                Box(Modifier.weight(1f, fill = false).widthIn(max = 320.dp).aspectRatio(1f),
                    contentAlignment = Alignment.Center) {
                    Dial(fraction, if (hasImage) Color.White else MaterialTheme.colorScheme.primary, plate)
                    if (!masked) Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(item.currentCount.toString(), color = ink, style = TextStyle(fontFamily = DisplayFace,
                            fontSize = if (item.currentCount < 10000) 66.sp else 34.sp, fontFeatureSettings = "tnum"))
                        if (!focus) Text(if (item.targetCount > 0) "OF ${item.targetCount}" else "UNLIMITED",
                            color = ink, letterSpacing = 2.sp, fontSize = 12.sp)
                    }
                }
                if (!focus) Column(Modifier.background(plate, RoundedCornerShape(12.dp)).padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (masked) "Tap anywhere to count" else alert ?: "Tap anywhere to count", color = ink)
                    if (!masked && !item.notes.isNullOrBlank()) Text(item.notes, color = ink, maxLines = 2)
                }
            }
            if (focus) TextButton({ setFocus(false) }, Modifier.background(plate, CircleShape)) { Text("Exit focus", color = ink.copy(alpha = .78f)) }
            else Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                OutlinedButton({ vm.undo(item.id) }, enabled = item.currentCount > 0 || item.completedBoundary) { Text("Undo") }
                if (item.targetCount > 0 && item.currentCount >= item.targetCount)
                    Button({ vm.next(item.id) }) { Text("Next lap") }
                else if (!masked) Text("Laps  ·  ${item.lapsCompleted}", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable private fun Dial(progress: Float, accent: Color, plate: Color) {
    Canvas(Modifier.fillMaxSize().padding(8.dp)) {
        val r = size.minDimension * .45f
        drawCircle(plate, r)
        drawCircle(accent.copy(alpha = .22f), r, style = Stroke(1.dp.toPx()))
        drawCircle(accent.copy(alpha = .12f), r * .89f, style = Stroke(5.dp.toPx()))
        val arc = r * .89f
        drawArc(accent, -90f, 360 * progress, false, Offset(center.x - arc, center.y - arc),
            Size(2 * arc, 2 * arc), style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
        repeat(33) { i ->
            val angle = 2 * PI * i / 33 - PI / 2
            drawCircle(if (i / 33f <= progress) Gold else accent.copy(alpha = .35f),
                if (i % 11 == 0) 3.dp.toPx() else 1.5.dp.toPx(),
                Offset(center.x + (r * cos(angle)).toFloat(), center.y + (r * sin(angle)).toFloat()))
        }
    }
}

