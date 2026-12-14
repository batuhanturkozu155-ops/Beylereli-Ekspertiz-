package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BeylereliDarkColorScheme = darkColorScheme(
    primary = GoldColor,
    onPrimary = Color(0xFF14110d),
    background = BgDark,
    onBackground = TextLight,
    surface = CardDark,
    onSurface = TextLight,
    surfaceVariant = CardSubDark,
    onSurfaceVariant = MutedText,
    outline = BorderDark
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BeylereliDarkColorScheme,
        typography = Typography,
        content = content
    )
}
