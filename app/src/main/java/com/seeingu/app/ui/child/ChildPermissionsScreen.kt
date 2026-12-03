package com.seeingu.app.ui.child

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.ui.components.PrimaryButton
import com.seeingu.app.ui.components.SectionCard
import com.seeingu.app.ui.theme.Muted
import com.seeingu.app.ui.theme.Txt
import com.seeingu.app.ui.theme.Warn

@Composable
fun ChildPermissionsScreen(onBack: () -> Unit, onContinue: () -> Unit) {
    var notif by remember { mutableStateOf(false) }
    var battery by remember { mutableStateOf(false) }
    var usage by remember { mutableStateOf(false) }
    var calls by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    StepScaffold(title = "Child setup · 2 of 3", onBack = onBack) {
        Text("Grant permissions", color = Txt, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "SeeingU needs these to collect activity. In the real app each opens an Android system dialog.",
            color = Muted, fontSize = 14.sp,
        )
        Spacer(Modifier.height(16.dp))
        SectionCard {
            PermRow("Notification access", "Read notifications from WhatsApp, Instagram, etc.", notif) { notif = it; error = null }
            PermRow("Ignore battery optimization", "Keep running in the background", battery) { battery = it }
            PermRow("Usage access", "See which apps are used and for how long", usage) { usage = it }
            PermRow("Call log access", "See incoming, outgoing, and missed calls", calls) { calls = it }
        }
        error?.let { Spacer(Modifier.height(8.dp)); Text(it, color = Warn, fontSize = 13.sp) }
        Spacer(Modifier.height(16.dp))
        PrimaryButton("Continue") {
            if (notif) onContinue() else error = "Notification access is required"
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun PermRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Txt, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}
