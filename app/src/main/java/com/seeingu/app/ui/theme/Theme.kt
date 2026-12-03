package com.seeingu.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val Scheme = darkColorScheme(
    primary = Brand,
    secondary = Brand2,
    background = Bg,
    surface = Panel,
    error = Warn,
    onPrimary = Txt,
    onBackground = Txt,
    onSurface = Txt,
)

@Composable
fun SeeingUTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(colorScheme = Scheme, typography = Typography(), content = content)
}
