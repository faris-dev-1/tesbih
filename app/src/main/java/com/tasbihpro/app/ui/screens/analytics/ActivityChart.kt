package com.tasbihpro.app.ui.screens.analytics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*

@Composable fun ActivityChart(buckets: List<Bucket>) {
    var index by remember(buckets.size) { mutableIntStateOf(buckets.lastIndex) }
    val active = buckets.getOrNull(index) ?: return
    val max = buckets.maxOf { it.value }.coerceAtLeast(1)
    val color = MaterialTheme.colorScheme.primary
    Text("${active.label}  ·  ${active.value} repetitions", style = MaterialTheme.typography.titleMedium)
    Row(Modifier.fillMaxWidth().height(164.dp), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        buckets.forEachIndexed { i, b ->
            Column(Modifier.weight(1f).fillMaxHeight().clickable { index = i }
                .semantics { contentDescription = "${b.label}, ${b.value} repetitions"; selected = index == i },
                horizontalAlignment = Alignment.CenterHorizontally) {
                Canvas(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 3.dp, vertical = 6.dp)) {
                    val h = (size.height * b.value / max).coerceAtLeast(2.dp.toPx())
                    drawRoundRect(if (i == index) color else color.copy(alpha = .42f), Offset(0f, size.height - h),
                        Size(size.width, h), CornerRadius(4.dp.toPx()))
                }
                Text(b.label, fontSize = 10.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            }
        }
    }
}
