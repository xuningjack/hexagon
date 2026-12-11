package com.example.android_hexagon.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class BoardColors(
    val background: Color,
    val cellFill: Color,
    val cellStroke: Color,
    val cellText: Color,
    val selectedFill: Color,
    val selectedStroke: Color,
    val selectedText: Color,
    val messageFill: Color,
    val messageText: Color,
)

private val LightBoard = BoardColors(
    background = Color(0xFFF3F3F4),
    cellFill = Color.White,
    cellStroke = Color(0xFF8E8E93),
    cellText = Color(0xFF1C1B1A),
    selectedFill = Color(0xFF9A8B7E),
    selectedStroke = Color(0xFF6F6258),
    selectedText = Color(0xFF1C1B1A),
    messageFill = Color(0xFF3C4043),
    messageText = Color.White,
)

private val DarkBoard = BoardColors(
    background = Color(0xFF101114),
    cellFill = Color(0xFF1C1C1F),
    cellStroke = Color(0xFF9A9AA0),
    cellText = Color(0xFFF5F5F5),
    selectedFill = Color(0xFFC4B5A8),
    selectedStroke = Color(0xFFE4D8CE),
    selectedText = Color(0xFF1C1B1A),
    messageFill = Color(0xFFE8EAED),
    messageText = Color(0xFF1C1B1A),
)

val LocalBoardColors = staticCompositionLocalOf { LightBoard }

private val LightColors = lightColorScheme(
    primary = Color(0xFF6F6258),
    onPrimary = Color.White,
    background = LightBoard.background,
    onBackground = Color(0xFF1C1B1A),
    surface = LightBoard.background,
    onSurface = Color(0xFF1C1B1A),
    onSurfaceVariant = Color(0xFF5C5754),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFC4B5A8),
    onPrimary = Color(0xFF1C1B1A),
    background = DarkBoard.background,
    onBackground = Color(0xFFF5F5F5),
    surface = DarkBoard.background,
    onSurface = Color(0xFFF5F5F5),
    onSurfaceVariant = Color(0xFFC4C7C5),
)

@Composable
fun HexagonTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    CompositionLocalProvider(LocalBoardColors provides if (dark) DarkBoard else LightBoard) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            content = content,
        )
    }
}
