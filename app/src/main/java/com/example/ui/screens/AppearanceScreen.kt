package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.AppStrings
import com.example.localization.formatDigit
import com.example.storage.AppSettings
import com.example.storage.ColorTheme
import com.example.storage.NumberStyle
import com.example.storage.ThemeMode
import com.example.ui.components.SudokuBoard
import com.example.ui.theme.numberFontFamily
import com.example.ui.theme.swatchColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceScreen(
    strings: AppStrings,
    settings: AppSettings,
    onBack: () -> Unit,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onColorThemeSelected: (ColorTheme) -> Unit,
    onNumberStyleSelected: (NumberStyle) -> Unit
) {
    // 6x6 mini live preview board
    val previewGivens = remember {
        intArrayOf(
            0, 2, 0, 0, 5, 0,
            5, 0, 1, 2, 0, 4,
            0, 5, 0, 0, 4, 0,
            0, 1, 0, 0, 6, 0,
            4, 0, 6, 3, 0, 1,
            0, 3, 0, 0, 2, 0
        )
    }
    val previewValues = remember {
        intArrayOf(
            3, 2, 4, 1, 5, 6,
            5, 6, 1, 2, 3, 4,
            2, 5, 3, 6, 4, 1,
            0, 1, 2, 4, 6, 5,
            4, 0, 6, 3, 0, 1,
            1, 3, 5, 0, 2, 0
        )
    }
    val previewSolution = remember {
        intArrayOf(
            3, 2, 4, 1, 5, 6,
            5, 6, 1, 2, 3, 4,
            2, 5, 3, 6, 4, 1,
            3, 1, 2, 4, 6, 5,
            4, 2, 6, 3, 5, 1,
            1, 3, 5, 4, 2, 6
        )
    }
    val previewNotes = remember {
        IntArray(36).apply {
            this[18] = (1 shl 3) or (1 shl 6)
            this[25] = (1 shl 2) or (1 shl 5)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(strings.appearance, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("appearance_back_button")) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = strings.back
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth()) {
                Text(
                    text = strings.livePreviewTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    SudokuBoard(
                        gridSize = 6,
                        boxRows = 2,
                        boxCols = 3,
                        givens = previewGivens,
                        currentValues = previewValues,
                        solution = previewSolution,
                        notes = previewNotes,
                        cages = emptyList(),
                        selectedCell = 8,
                        highlightErrors = true,
                        activeHint = null,
                        interactive = false,
                        modifier = Modifier.widthIn(max = 260.dp).fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Theme Mode: Light / Dark / Auto
                Text(
                    text = strings.themeModeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { idx, mode ->
                        SegmentedButton(
                            selected = settings.themeMode == mode,
                            onClick = { onThemeModeSelected(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = ThemeMode.entries.size),
                            modifier = Modifier.testTag("theme_mode_${mode.name}")
                        ) {
                            Text(strings.themeModeName(mode))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // 6 Color Themes
                Text(
                    text = strings.colorThemeTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ColorTheme.entries.chunked(3).forEach { rowThemes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowThemes.forEach { theme ->
                                val selected = settings.colorTheme == theme
                                val swatch = swatchColor(theme)
                                Card(
                                    onClick = { onColorThemeSelected(theme) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("color_theme_${theme.name}"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                                        else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(swatch)
                                                .then(
                                                    if (selected) Modifier.border(2.dp, Color.White, CircleShape)
                                                    else Modifier
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = strings.colorThemeName(theme),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Number Style Selector
                Text(
                    text = strings.numberStyleTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NumberStyle.entries.forEach { style ->
                        val selected = settings.numberStyle == style
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onNumberStyleSelected(style) }
                                .testTag("number_style_${style.name}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                            )
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = formatDigit(9, style),
                                    fontFamily = numberFontFamily(style),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.numberStyleName(style),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
