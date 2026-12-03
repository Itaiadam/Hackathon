package com.seeingu.app.ui.child

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.ui.components.PrimaryButton
import com.seeingu.app.ui.components.SectionCard
import com.seeingu.app.ui.theme.Muted
import com.seeingu.app.ui.theme.Txt
import com.seeingu.app.ui.theme.Warn

@Composable
fun ChildSetupScreen(onBack: () -> Unit, onContinue: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    StepScaffold(title = "Child setup · 1 of 3", onBack = onBack) {
        Text("Set a parent password", color = Txt, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Only you (the parent) will know this PIN. It is the single way to stop or remove SeeingU from this device later.",
            color = Muted, fontSize = 14.sp,
        )
        Spacer(Modifier.height(16.dp))
        SectionCard {
            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 4 && it.all(Char::isDigit)) { pin = it; error = null } },
                label = { Text("4-digit PIN") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                isError = error != null,
                modifier = Modifier.fillMaxWidth(),
            )
            error?.let { Text(it, color = Warn, fontSize = 12.sp) }
            Spacer(Modifier.height(12.dp))
            PrimaryButton("Continue") {
                if (pin.length == 4) onContinue(pin) else error = "Enter 4 digits"
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Write this PIN down. After setup the app hides itself and this PIN is the only way back in.",
            color = Warn, fontSize = 13.sp,
        )
    }
}
