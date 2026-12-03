package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.storage.ColorTheme

@Immutable
data class SudokuBoardColors(
    val boardSurface: Color,
    val cellSelected: Color,
    val cellPeer: Color,
    val cellSameDigit: Color,
    val cellErrorBg: Color,
    val cellErrorText: Color,
    val cellGivenText: Color,
    val cellPlayerText: Color,
    val cellNoteText: Color,
    val cellHintTarget: Color,
    val cellHintRelated: Color,
    val gridLineThin: Color,
    val gridLineThick: Color,
    val cageBorder: Color,
    val cageSumText: Color
)

fun colorSchemeFor(theme: ColorTheme, isDark: Boolean): ColorScheme {
    return when (theme) {
        ColorTheme.EMERALD -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFF5CD6A8),
                onPrimary = Color(0xFF003826),
                primaryContainer = Color(0xFF0A5139),
                onPrimaryContainer = Color(0xFFB5F5DA),
                secondary = Color(0xFFF5B041),
                onSecondary = Color(0xFF3E2600),
                secondaryContainer = Color(0xFF583A00),
                onSecondaryContainer = Color(0xFFFFDEA8),
                tertiary = Color(0xFF7FD0E8),
                background = Color(0xFF0D1512),
                onBackground = Color(0xFFE6EFEA),
                surface = Color(0xFF131D19),
                onSurface = Color(0xFFE6EFEA),
                surfaceVariant = Color(0xFF1E2C26),
                onSurfaceVariant = Color(0xFFB5C7BE),
                outline = Color(0xFF42544C)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF0F6B4E),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFC5F2DF),
                onPrimaryContainer = Color(0xFF043223),
                secondary = Color(0xFFD98218),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFFFE5C2),
                onSecondaryContainer = Color(0xFF422200),
                tertiary = Color(0xFF1B6B84),
                background = Color(0xFFF6F7F4),
                onBackground = Color(0xFF161D1A),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF161D1A),
                surfaceVariant = Color(0xFFE6ECE8),
                onSurfaceVariant = Color(0xFF43524B),
                outline = Color(0xFFB8C6BE)
            )
        }

        ColorTheme.OCEAN -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFF6EC2FF),
                onPrimary = Color(0xFF003253),
                primaryContainer = Color(0xFF0A4A73),
                onPrimaryContainer = Color(0xFFC8E8FF),
                secondary = Color(0xFF5CD6C2),
                onSecondary = Color(0xFF003730),
                background = Color(0xFF0D141C),
                onBackground = Color(0xFFE4ECF4),
                surface = Color(0xFF141D28),
                onSurface = Color(0xFFE4ECF4),
                surfaceVariant = Color(0xFF1F2B3A),
                onSurfaceVariant = Color(0xFFB4C3D4),
                outline = Color(0xFF425164)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF145DA0),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD1E7FF),
                onPrimaryContainer = Color(0xFF052B4F),
                secondary = Color(0xFF0E8A78),
                onSecondary = Color.White,
                background = Color(0xFFF5F8FC),
                onBackground = Color(0xFF151C24),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF151C24),
                surfaceVariant = Color(0xFFE5ECF5),
                onSurfaceVariant = Color(0xFF445263),
                outline = Color(0xFFB8C4D4)
            )
        }

        ColorTheme.AMETHYST -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFFC8A6FF),
                onPrimary = Color(0xFF331466),
                primaryContainer = Color(0xFF4B288A),
                onPrimaryContainer = Color(0xFFE9DBFF),
                secondary = Color(0xFFF49AC2),
                onSecondary = Color(0xFF4B1230),
                background = Color(0xFF13101A),
                onBackground = Color(0xFFECE6F5),
                surface = Color(0xFF1B1726),
                onSurface = Color(0xFFECE6F5),
                surfaceVariant = Color(0xFF282236),
                onSurfaceVariant = Color(0xFFC4BBD6),
                outline = Color(0xFF4E4563)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF673AB7),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFE8DCFF),
                onPrimaryContainer = Color(0xFF250B56),
                secondary = Color(0xFFC23B75),
                onSecondary = Color.White,
                background = Color(0xFFF8F6FC),
                onBackground = Color(0xFF1A1622),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF1A1622),
                surfaceVariant = Color(0xFFEDE8F6),
                onSurfaceVariant = Color(0xFF4E465E),
                outline = Color(0xFFC5BBD6)
            )
        }

        ColorTheme.SUNSET -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFFFFB469),
                onPrimary = Color(0xFF4A2500),
                primaryContainer = Color(0xFF6B3900),
                onPrimaryContainer = Color(0xFFFFDCBA),
                secondary = Color(0xFFF27D6B),
                onSecondary = Color(0xFF4D1008),
                background = Color(0xFF19120E),
                onBackground = Color(0xFFF5ECE6),
                surface = Color(0xFF221914),
                onSurface = Color(0xFFF5ECE6),
                surfaceVariant = Color(0xFF32251E),
                onSurfaceVariant = Color(0xFFD4C1B6),
                outline = Color(0xFF5D4B41)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFFD66014),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFE1C7),
                onPrimaryContainer = Color(0xFF471B00),
                secondary = Color(0xFFB54132),
                onSecondary = Color.White,
                background = Color(0xFFFCF8F4),
                onBackground = Color(0xFF221A14),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF221A14),
                surfaceVariant = Color(0xFFF5EAE0),
                onSurfaceVariant = Color(0xFF5C4B40),
                outline = Color(0xFFD6C3B6)
            )
        }

        ColorTheme.ROSE -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFFFF8FB1),
                onPrimary = Color(0xFF540A26),
                primaryContainer = Color(0xFF751D3D),
                onPrimaryContainer = Color(0xFFFFD8E3),
                secondary = Color(0xFFA8C5FF),
                onSecondary = Color(0xFF0A2B5B),
                background = Color(0xFF1A1014),
                onBackground = Color(0xFFF5E6EC),
                surface = Color(0xFF24171D),
                onSurface = Color(0xFFF5E6EC),
                surfaceVariant = Color(0xFF34222A),
                onSurfaceVariant = Color(0xFFD4B8C4),
                outline = Color(0xFF5D424D)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFFC2275C),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFD9E4),
                onPrimaryContainer = Color(0xFF47041D),
                secondary = Color(0xFF3E63A8),
                onSecondary = Color.White,
                background = Color(0xFFFCF6F8),
                onBackground = Color(0xFF22151A),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF22151A),
                surfaceVariant = Color(0xFFF5E6EC),
                onSurfaceVariant = Color(0xFF5E4550),
                outline = Color(0xFFD6B9C5)
            )
        }

        ColorTheme.SLATE -> if (isDark) {
            darkColorScheme(
                primary = Color(0xFF9BB4CC),
                onPrimary = Color(0xFF162636),
                primaryContainer = Color(0xFF2B3E52),
                onPrimaryContainer = Color(0xFFD8E5F2),
                secondary = Color(0xFFE0B463),
                onSecondary = Color(0xFF3B2800),
                background = Color(0xFF101316),
                onBackground = Color(0xFFE8ECEF),
                surface = Color(0xFF171C20),
                onSurface = Color(0xFFE8ECEF),
                surfaceVariant = Color(0xFF23292E),
                onSurfaceVariant = Color(0xFFB8C1C9),
                outline = Color(0xFF485159)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF3B5066),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD9E3ED),
                onPrimaryContainer = Color(0xFF14212E),
                secondary = Color(0xFFB68324),
                onSecondary = Color.White,
                background = Color(0xFFF5F6F8),
                onBackground = Color(0xFF181C20),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF181C20),
                surfaceVariant = Color(0xFFE5E9EE),
                onSurfaceVariant = Color(0xFF49525C),
                outline = Color(0xFFBFC6CE)
            )
        }
    }
}

fun boardColorsFor(colorScheme: ColorScheme, isDark: Boolean): SudokuBoardColors {
    return if (isDark) {
        SudokuBoardColors(
            boardSurface = colorScheme.surface,
            cellSelected = colorScheme.primary.copy(alpha = 0.34f),
            cellPeer = colorScheme.primary.copy(alpha = 0.12f),
            cellSameDigit = colorScheme.primary.copy(alpha = 0.22f),
            cellErrorBg = Color(0xFF5C1922),
            cellErrorText = Color(0xFFFF8A98),
            cellGivenText = colorScheme.onSurface,
            cellPlayerText = colorScheme.primary,
            cellNoteText = colorScheme.onSurfaceVariant,
            cellHintTarget = Color(0xFF1D4B3A),
            cellHintRelated = Color(0xFF453B16),
            gridLineThin = colorScheme.outline.copy(alpha = 0.38f),
            gridLineThick = colorScheme.onSurface.copy(alpha = 0.72f),
            cageBorder = colorScheme.secondary.copy(alpha = 0.75f),
            cageSumText = colorScheme.secondary
        )
    } else {
        SudokuBoardColors(
            boardSurface = colorScheme.surface,
            cellSelected = colorScheme.primary.copy(alpha = 0.24f),
            cellPeer = colorScheme.primary.copy(alpha = 0.08f),
            cellSameDigit = colorScheme.primary.copy(alpha = 0.16f),
            cellErrorBg = Color(0xFFFFE0E4),
            cellErrorText = Color(0xFFC62828),
            cellGivenText = colorScheme.onSurface,
            cellPlayerText = colorScheme.primary,
            cellNoteText = colorScheme.onSurfaceVariant,
            cellHintTarget = Color(0xFFC8F5DC),
            cellHintRelated = Color(0xFFFFF0C2),
            gridLineThin = colorScheme.outline.copy(alpha = 0.45f),
            gridLineThick = colorScheme.onSurface.copy(alpha = 0.80f),
            cageBorder = colorScheme.secondary.copy(alpha = 0.75f),
            cageSumText = colorScheme.secondary
        )
    }
}

fun swatchColor(theme: ColorTheme): Color = when (theme) {
    ColorTheme.EMERALD -> Color(0xFF0F6B4E)
    ColorTheme.OCEAN -> Color(0xFF145DA0)
    ColorTheme.AMETHYST -> Color(0xFF673AB7)
    ColorTheme.SUNSET -> Color(0xFFD66014)
    ColorTheme.ROSE -> Color(0xFFC2275C)
    ColorTheme.SLATE -> Color(0xFF3B5066)
}
