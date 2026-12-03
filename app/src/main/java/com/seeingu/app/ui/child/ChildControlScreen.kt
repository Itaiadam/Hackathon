package com.seeingu.app.ui.child

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.data.mock.MockData
import com.seeingu.app.ui.components.GhostButton
import com.seeingu.app.ui.components.PrimaryButton
import com.seeingu.app.ui.components.SectionCard
import com.seeingu.app.ui.theme.*

/** The only screen available on the child device after unlocking: stop or wipe. */
@Composable
fun ChildControlScreen(capturedCount: Int, onWipe: () -> Unit, onHide: () -> Unit) {
    var confirmWipe by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }

    StepScaffold(title = "SeeingU — Child") {
        Spacer(Modifier.height(8.dp))
        SectionCard {
            Text("${MockData.child.name}'s device", color = Txt, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(MockData.child.device, color = Muted, fontSize = 13.sp)
            Spacer(Modifier.height(10.dp))
            InfoRow("Status", if (paused) "Paused" else "Syncing every 15 min", if (paused) Warn else Brand2)
            InfoRow("Captured today", "$capturedCount items", Muted)
        }
        Spacer(Modifier.height(16.dp))
        Text("The only actions allowed on the child device:", color = Muted, fontSize = 14.sp)
        Spacer(Modifier.height(12.dp))
        PrimaryButton(if (paused) "Resume monitoring" else "Stop monitoring", color = Warn) { paused = !paused }
        Spacer(Modifier.height(10.dp))
        GhostButton("Delete app & wipe all child data") { confirmWipe = true }
        Spacer(Modifier.height(12.dp))
        Text(
            "Deleting removes SeeingU and permanently clears everything collected about ${MockData.child.name} from this phone.",
            color = Warn, fontSize = 13.sp,
        )
        Spacer(Modifier.height(10.dp))
        GhostButton("Hide app", onClick = onHide)
        Spacer(Modifier.height(24.dp))
    }

    if (confirmWipe) {
        AlertDialog(
            onDismissRequest = { confirmWipe = false },
            title = { Text("Delete everything?") },
            text = { Text("This uninstalls SeeingU and erases all collected data for ${MockData.child.name}. This cannot be undone.") },
            confirmButton = { TextButton(onClick = { confirmWipe = false; onWipe() }) { Text("Delete & wipe", color = Warn) } },
            dismissButton = { TextButton(onClick = { confirmWipe = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = Txt, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(value, color = valueColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}
