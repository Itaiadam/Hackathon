package com.seeingu.app.ui.child

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.ui.components.GhostButton
import com.seeingu.app.ui.components.SectionCard
import com.seeingu.app.ui.theme.*

@Composable
fun ChildDoneScreen(capturedCount: Int, onFinish: () -> Unit) {
    StepScaffold(title = "Child setup · 3 of 3") {
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(72.dp).background(Brand, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) { Text("OK", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 22.sp) }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            "You're all set", color = Txt, fontSize = 20.sp, fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "SeeingU now runs in the background and is hidden from the app drawer. $capturedCount items captured so far (mock).",
            color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(16.dp))
        SectionCard {
            StatusRow("Collecting in background", "WhatsApp + phone notifications")
            StatusRow("Hidden from launcher", "Icon removed after this screen")
            StatusRow("Locked with parent PIN", "Only Stop & Delete is reachable")
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "To reopen later, use the parent PIN. This is the only control available on the child device.",
            color = Warn, fontSize = 13.sp,
        )
        Spacer(Modifier.height(16.dp))
        GhostButton("Finish & hide app", onClick = onFinish)
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun StatusRow(title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Txt, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 12.sp)
        }
        Text("Active", color = Brand2, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
