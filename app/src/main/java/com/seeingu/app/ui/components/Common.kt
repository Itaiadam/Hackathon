package com.seeingu.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.data.model.Source
import com.seeingu.app.ui.theme.*

@Composable
fun PrimaryButton(text: String, modifier: Modifier = Modifier, color: Color = Brand, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.White),
    ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun GhostButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Line),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Txt),
    ) { Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold) }
}

@Composable
fun SectionCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Panel,
        border = BorderStroke(1.dp, Line),
        modifier = Modifier.fillMaxWidth(),
    ) { Column(Modifier.padding(16.dp), content = content) }
}

fun Source.color(): Color = when (this) {
    Source.WHATSAPP -> WhatsApp
    Source.INSTAGRAM -> Instagram
    Source.FACEBOOK -> Facebook
    else -> Brand
}

fun Source.emoji(): String = when (this) {
    Source.WHATSAPP -> "W"
    Source.INSTAGRAM -> "IG"
    Source.FACEBOOK -> "F"
    Source.SYSTEM -> "S"
    Source.PHONE -> "☎"
    else -> "•"
}

@Composable
fun SourceBadge(source: Source) {
    Box(
        Modifier.size(38.dp).background(source.color(), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) { Text(source.emoji(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
}
