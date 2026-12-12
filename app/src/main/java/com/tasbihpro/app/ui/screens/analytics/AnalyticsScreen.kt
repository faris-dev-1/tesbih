package com.tasbihpro.app.ui.screens.analytics

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tasbihpro.app.ui.theme.DisplayFace

@Composable fun AnalyticsScreen(vm: AnalyticsViewModel = hiltViewModel()) {
    val period by vm.period.collectAsStateWithLifecycle()
    val stats by vm.stats.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Activity", fontFamily = DisplayFace, fontSize = 34.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { Period.entries.forEach { p ->
            FilterChip(period == p, { vm.period.value = p }, { Text(p.name) })
        } }
        stats?.let { s ->
            ElevatedCard { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) { ActivityChart(s.buckets) } }
            listOf("Today" to s.today.toString(), "Daily streak" to "${s.streak} days",
                "All-time total" to s.total.toString(), "Top dhikr" to s.leader).chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { pair.forEach { (label, value) ->
                    OutlinedCard(Modifier.weight(1f)) { Column(Modifier.padding(14.dp)) {
                        Text(label, style = MaterialTheme.typography.labelLarge)
                        Text(value, fontFamily = DisplayFace, fontSize = 23.sp)
                    } }
                } }
            }
        }
    }
}
