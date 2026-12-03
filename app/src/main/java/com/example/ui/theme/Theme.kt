package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.storage.ColorTheme
import com.example.storage.NumberStyle
import com.example.storage.ThemeMode

val LocalSudokuBoardColors = staticCompositionLocalOf {
    boardColorsFor(colorSchemeFor(ColorTheme.EMERALD, false), false)
}

val LocalNumberStyle = staticCompositionLocalOf { NumberStyle.MODERN }

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SudokuTheme(
    themeMode: ThemeMode = ThemeMode.AUTO,
    colorTheme: ColorTheme = ColorTheme.EMERALD,
    numberStyle: NumberStyle = NumberStyle.MODERN,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.AUTO -> isSystemInDarkTheme()
    }

    val colorScheme = colorSchemeFor(colorTheme, isDark)
    val boardColors = boardColorsFor(colorScheme, isDark)

    CompositionLocalProvider(
        LocalSudokuBoardColors provides boardColors,
        LocalNumberStyle provides numberStyle
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
