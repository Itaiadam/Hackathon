package com.seeingu.app.ui.child

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.ui.theme.*
import kotlinx.coroutines.launch

/** Password gate on the child device. Only reachable via the secret entry. */
@Composable
fun ChildLockScreen(verify: suspend (String) -> Boolean, onUnlocked: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun submit(value: String) {
        scope.launch {
            if (verify(value)) onUnlocked() else { error = true; pin = "" }
        }
    }

    Column(
        Modifier.fillMaxSize().background(Color(0xFF05060F)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(60.dp).background(Brand, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center,
        ) { Text("🔒", fontSize = 24.sp) }
        Spacer(Modifier.height(16.dp))
        Text("Enter parent PIN", color = Txt, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        if (error) { Spacer(Modifier.height(6.dp)); Text("Wrong PIN", color = Warn, fontSize = 13.sp) }
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(4) { i ->
                Box(Modifier.size(14.dp).background(if (i < pin.length) Brand2 else Line, CircleShape))
            }
        }
        Spacer(Modifier.height(28.dp))
        Keypad(
            onDigit = { d ->
                if (pin.length < 4) {
                    pin += d; error = false
                    if (pin.length == 4) submit(pin)
                }
            },
            onDelete = { if (pin.isNotEmpty()) pin = pin.dropLast(1) },
        )
    }
}

@Composable
private fun Keypad(onDigit: (String) -> Unit, onDelete: () -> Unit) {
    val rows = listOf(listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"), listOf("", "0", "<"))
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { label ->
                    when (label) {
                        "" -> Spacer(Modifier.size(66.dp))
                        "<" -> KeyButton("⌫") { onDelete() }
                        else -> KeyButton(label) { onDigit(label) }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeyButton(label: String, onClick: () -> Unit) {
    Surface(
        shape = CircleShape, color = Panel, border = BorderStroke(1.dp, Line),
        modifier = Modifier.size(66.dp), onClick = onClick,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = Txt, fontSize = 20.sp)
        }
    }
}
