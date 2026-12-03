package com.seeingu.app.ui.parent

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.ui.components.GhostButton
import com.seeingu.app.ui.components.PrimaryButton
import com.seeingu.app.ui.theme.Muted
import com.seeingu.app.ui.theme.Txt

@Composable
fun ParentPairScreen(onBack: () -> Unit, onPaired: () -> Unit) {
    var code by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Txt)
            }
            Text("Connect a child device", color = Txt, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
            Text("Enter pairing code", color = Txt, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(
                "On the child's phone, SeeingU shows a 6-digit code during setup. Enter it here to link the devices.",
                color = Muted, fontSize = 14.sp,
            )
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = code,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) code = it },
                label = { Text("6-digit code") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Connect", onClick = onPaired)
            Spacer(Modifier.height(10.dp))
            GhostButton("Use demo device (Maya)", onClick = onPaired)
        }
    }
}
