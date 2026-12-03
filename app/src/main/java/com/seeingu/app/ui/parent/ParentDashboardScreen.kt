package com.seeingu.app.ui.parent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.data.model.CaptureMode
import com.seeingu.app.data.model.CapturedItem
import com.seeingu.app.data.model.DashboardData
import com.seeingu.app.data.model.FlagKind
import com.seeingu.app.data.model.Stage
import com.seeingu.app.ui.AppViewModel
import com.seeingu.app.ui.components.SourceBadge
import com.seeingu.app.ui.theme.*

@Composable
fun ParentDashboardScreen(vm: AppViewModel, onExit: () -> Unit) {
    val data by vm.dashboard.collectAsState()
    LaunchedEffect(Unit) { if (data == null) vm.loadDashboard() }

    val d = data
    if (d == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    DashboardContent(d, vm, onExit)
}

@Composable
private fun DashboardContent(d: DashboardData, vm: AppViewModel, onExit: () -> Unit) {
    var tab by remember { mutableStateOf(0) }
    val feed: List<CapturedItem> = when (tab) {
        0 -> d.messages
        1 -> d.notifications
        2 -> d.calls
        else -> d.flagged
    }
    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        // header
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(d.child.name, color = Txt, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(d.child.device, color = Muted, fontSize = 12.sp)
            }
            // Read-only: mock vs. real is which version of the app is installed, not a setting.
            AssistChip(
                onClick = {},
                label = { Text(if (vm.captureMode == CaptureMode.MOCK) "Mock version" else "Real version") },
            )
            Spacer(Modifier.width(8.dp))
            AssistChip(onClick = {}, label = { Text(if (d.child.online) "Live" else "Offline") })
        }
        // stats
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Stat("${d.messages.size}", "Messages", Modifier.weight(1f))
                Stat("${d.notifications.size}", "Notifications", Modifier.weight(1f))
                Stat("${d.flagged.size}", "Flagged", Modifier.weight(1f), Warn)
            }
            StageBar(d.stage, d.reassuringSignals, Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(12.dp))
        // tabs
        TabRow(selectedTabIndex = tab, containerColor = Panel) {
            listOf("Messages", "Notifications", "Calls", "Alerts").forEachIndexed { i, t ->
                Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t, fontSize = 12.sp) })
            }
        }
        // feed
        if (feed.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text("No items here", color = Muted, fontSize = 14.sp)
            }
        } else {
            LazyColumn(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 16.dp)) {
                items(feed) { FeedRow(it) }
            }
        }
        OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Exit to mode selection")
        }
    }
}

private fun stageColor(stage: Stage): androidx.compose.ui.graphics.Color = when (stage) {
    Stage.GREEN -> Good
    Stage.YELLOW -> Caution
    Stage.RED -> Warn
}

/** Position of the pointer along the green→yellow→red track, as a 0f–1f fraction. */
private fun stageFraction(stage: Stage): Float = when (stage) {
    Stage.GREEN -> 0.16f
    Stage.YELLOW -> 0.50f
    Stage.RED -> 0.84f
}

@Composable
private fun StageBar(stage: Stage, reassuringSignals: List<FlagKind>, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(14.dp), color = Panel, modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("Stage: ", color = Muted, fontSize = 11.sp)
                Text(
                    stage.name.lowercase().replaceFirstChar { it.uppercase() },
                    color = stageColor(stage),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(16.dp))
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val trackWidth = maxWidth
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(Stage.GREEN to Good, Stage.YELLOW to Caution, Stage.RED to Warn).forEach { (seg, color) ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(10.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(color.copy(alpha = if (seg == stage) 1f else 0.35f)),
                        )
                    }
                }
                val pointerSize = 14.dp
                Box(
                    Modifier
                        .offset(x = trackWidth * stageFraction(stage) - pointerSize / 2, y = (-9).dp)
                        .size(pointerSize, 10.dp),
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val path = Path().apply {
                            moveTo(size.width / 2f, size.height)
                            lineTo(0f, 0f)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(path, color = androidx.compose.ui.graphics.Color.White)
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("GREEN", color = Muted, fontSize = 10.sp)
                Text("YELLOW", color = Muted, fontSize = 10.sp)
                Text("RED", color = Muted, fontSize = 10.sp)
            }
            if (reassuringSignals.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    "✓ " + reassuringSignals.joinToString("  ·  ") { it.label },
                    color = Good, fontSize = 11.sp,
                )
            }
        }
    }
}

@Composable
private fun Stat(value: String, label: String, modifier: Modifier, color: androidx.compose.ui.graphics.Color = Txt) {
    Surface(shape = RoundedCornerShape(14.dp), color = Panel, modifier = modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(value, color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun FeedRow(item: CapturedItem) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        SourceBadge(item.source)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(item.title, color = Txt, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Text(item.time, color = Muted, fontSize = 11.sp)
            }
            Text(item.preview, color = Txt.copy(alpha = 0.85f), fontSize = 13.sp, maxLines = 1)
            item.flagReason?.let { Text("⚠ $it", color = Warn, fontSize = 11.sp) }
        }
    }
    HorizontalDivider(color = Line)
}
