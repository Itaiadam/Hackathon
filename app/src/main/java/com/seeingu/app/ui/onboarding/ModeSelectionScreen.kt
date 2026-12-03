package com.seeingu.app.ui.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.seeingu.app.ui.theme.*

@Composable
fun ModeSelectionScreen(onChild: () -> Unit, onParent: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(84.dp).background(Brand, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center,
        ) { Text("U", color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold) }
        Spacer(Modifier.height(16.dp))
        Text("Welcome to SeeingU", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Txt)
        Spacer(Modifier.height(6.dp))
        Text(
            "Choose how this device will be used. You only do this once.",
            color = Muted, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        ModeChoice("This is my child's phone", "Install protection in the background", Brand, onChild)
        Spacer(Modifier.height(12.dp))
        ModeChoice("This is my phone (parent)", "Connect to a child device & view dashboard", Brand2, onParent)
    }
}

@Composable
private fun ModeChoice(title: String, subtitle: String, accent: Color, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(18.dp), color = Panel,
        border = BorderStroke(1.dp, Line),
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
    ) {
        Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(46.dp).background(accent.copy(alpha = 0.25f), RoundedCornerShape(12.dp)))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, color = Txt, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Muted, fontSize = 12.sp)
            }
        }
    }
}
