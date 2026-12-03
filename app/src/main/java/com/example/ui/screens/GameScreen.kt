package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.localization.AppStrings
import com.example.localization.formatDigit
import com.example.localization.formatNumber
import com.example.localization.formatTime
import com.example.storage.AppSettings
import com.example.ui.GameUiState
import com.example.ui.components.ConfettiOverlay
import com.example.ui.components.SudokuBoard
import com.example.ui.theme.LocalNumberStyle
import com.example.ui.theme.numberFontFamily

@Composable
fun GameScreen(
    strings: AppStrings,
    settings: AppSettings,
    gameState: GameUiState,
    onScreenVisibilityChanged: (Boolean) -> Unit,
    onBack: () -> Unit,
    onCellClick: (Int) -> Unit,
    onDigitClick: (Int) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onErase: () -> Unit,
    onToggleNotes: () -> Unit,
    onAutoNotes: () -> Unit,
    onRequestHint: () -> Unit,
    onApplyHint: () -> Unit,
    onDismissHint: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onKeepPlayingNoLimit: () -> Unit,
    onAbandonAndNewGame: () -> Unit,
    onPlayAgainNewGame: () -> Unit
) {
    DisposableEffect(Unit) {
        onScreenVisibilityChanged(true)
        onDispose { onScreenVisibilityChanged(false) }
    }

    val numberStyle = LocalNumberStyle.current
    val digitFont = numberFontFamily(numberStyle)

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (gameState.isGenerating || gameState.puzzle == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Surface
        }

        val puzzle = gameState.puzzle
        val gridSize = puzzle.size

        // Count how many times each digit 1..gridSize is placed on the board
        val digitCounts = remember(gameState.currentValues) {
            IntArray(gridSize + 1).also { counts ->
                for (i in gameState.currentValues.indices) {
                    val v = gameState.currentValues[i]
                    if (v in 1..gridSize) {
                        // Count toward completion if matching solution or valid placement
                        counts[v]++
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 560.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar with Back, Title, Sound/Music quick toggles, Pause
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("game_back_button")) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.back
                            )
                        }
                        Column {
                            Text(
                                text = if (puzzle.isDaily) strings.dailyChallenge else strings.modeName(puzzle.mode),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = strings.difficultyName(puzzle.difficulty),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("quick_mute_sound")
                        ) {
                            Icon(
                                imageVector = if (settings.soundEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                contentDescription = if (settings.soundEnabled) strings.soundOn else strings.soundOff,
                                tint = if (settings.soundEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onToggleMusic,
                            modifier = Modifier.testTag("quick_mute_music")
                        ) {
                            Icon(
                                imageVector = if (settings.musicEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                contentDescription = if (settings.musicEnabled) strings.musicOn else strings.musicOff,
                                tint = if (settings.musicEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = onTogglePause,
                            modifier = Modifier.testTag("pause_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Pause,
                                contentDescription = strings.pausedTitle
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Status Strip: Mistakes & Timer
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (gameState.mistakes > 0) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = if (gameState.mistakeLimitActive) {
                                strings.mistakesLabel(gameState.mistakes, gameState.maxMistakes)
                            } else {
                                strings.mistakesUnlimited(gameState.mistakes)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (gameState.mistakes > 0) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    if (settings.showTimer) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = formatTime(gameState.elapsedSeconds),
                                fontFamily = digitFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Smart Hint Banner
                AnimatedVisibility(
                    visible = gameState.activeHint != null,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    gameState.activeHint?.let { hint ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp)
                                .testTag("hint_explanation_card"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = strings.hintBannerTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.formatHintExplanation(hint, gridSize, numberStyle),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(onClick = onDismissHint) {
                                        Text(strings.dismissHint)
                                    }
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Button(
                                        onClick = onApplyHint,
                                        modifier = Modifier.testTag("apply_hint_button")
                                    ) {
                                        Text(strings.applyHint)
                                    }
                                }
                            }
                        }
                    }
                }

                // Sudoku Board
                SudokuBoard(
                    gridSize = gridSize,
                    boxRows = puzzle.boxRows,
                    boxCols = puzzle.boxCols,
                    givens = puzzle.givens,
                    currentValues = gameState.currentValues,
                    solution = puzzle.solution,
                    notes = gameState.notes,
                    cages = puzzle.cages,
                    selectedCell = gameState.selectedCell,
                    highlightErrors = settings.highlightErrors,
                    activeHint = gameState.activeHint,
                    interactive = !gameState.isPaused && !gameState.isWon && !gameState.isGameOver,
                    onCellClick = onCellClick,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Action Bar (Undo, Redo, Erase, Notes, Auto-Notes, Hint)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GameActionButton(
                        icon = Icons.AutoMirrored.Rounded.Undo,
                        label = strings.undo,
                        enabled = gameState.undoStack.isNotEmpty(),
                        active = false,
                        onClick = onUndo,
                        modifier = Modifier.weight(1f).testTag("undo_button")
                    )
                    GameActionButton(
                        icon = Icons.AutoMirrored.Rounded.Redo,
                        label = strings.redo,
                        enabled = gameState.redoStack.isNotEmpty(),
                        active = false,
                        onClick = onRedo,
                        modifier = Modifier.weight(1f).testTag("redo_button")
                    )
                    GameActionButton(
                        icon = Icons.Rounded.Backspace,
                        label = strings.erase,
                        enabled = gameState.selectedCell >= 0,
                        active = false,
                        onClick = onErase,
                        modifier = Modifier.weight(1f).testTag("erase_button")
                    )
                    GameActionButton(
                        icon = Icons.Rounded.Edit,
                        label = strings.notes,
                        enabled = true,
                        active = gameState.isNotesMode,
                        onClick = onToggleNotes,
                        modifier = Modifier.weight(1f).testTag("notes_toggle_button")
                    )
                    GameActionButton(
                        icon = Icons.Rounded.AutoAwesome,
                        label = strings.autoNotes,
                        enabled = true,
                        active = false,
                        onClick = onAutoNotes,
                        modifier = Modifier.weight(1f).testTag("auto_notes_button")
                    )
                    GameActionButton(
                        icon = Icons.Rounded.Lightbulb,
                        label = strings.hint,
                        enabled = gameState.hintsRemaining > 0,
                        active = gameState.activeHint != null,
                        badgeCount = gameState.hintsRemaining,
                        onClick = onRequestHint,
                        modifier = Modifier.weight(1f).testTag("hint_button")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Number Pad (1..gridSize); digits disappear when completed gridSize times
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (d in 1..gridSize) {
                        val completedAll = digitCounts[d] >= gridSize
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .alpha(if (completedAll) 0f else 1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .then(
                                    if (!completedAll) {
                                        Modifier
                                            .testTag("numpad_$d")
                                            .clickable { onDigitClick(d) }
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = formatDigit(d, numberStyle),
                                    fontFamily = digitFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (gridSize == 6) 24.sp else 22.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (gameState.isNotesMode) {
                                    Box(
                                        modifier = Modifier
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.secondary)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }

    // Pause Dialog
    if (gameState.isPaused) {
        AlertDialog(
            onDismissRequest = onTogglePause,
            title = { Text(strings.pausedTitle) },
            text = { Text("${strings.modeName(gameState.puzzle?.mode ?: com.example.engine.GameMode.CLASSIC_9X9)} • ${formatTime(gameState.elapsedSeconds)}") },
            confirmButton = {
                Button(onClick = onTogglePause) {
                    Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.resumeGame)
                }
            },
            dismissButton = {
                TextButton(onClick = onBack) {
                    Text(strings.backHome)
                }
            }
        )
    }

    // Game Over (3 Mistakes) Dialog
    if (gameState.isGameOver) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(strings.gameOverTitle) },
            text = { Text(strings.gameOverBody) },
            confirmButton = {
                Button(onClick = onKeepPlayingNoLimit) {
                    Text(strings.keepPlayingNoLimit)
                }
            },
            dismissButton = {
                TextButton(onClick = onAbandonAndNewGame) {
                    Text(strings.tryNewGame)
                }
            }
        )
    }

    // Win Celebration Dialog with Confetti
    if (gameState.isWon) {
        Dialog(onDismissRequest = {}) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                ConfettiOverlay()
                Card(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = strings.winTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.winSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val res = gameState.completionResult
                        if (res?.isNewBestTime == true) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = strings.newBestTimeBadge,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(strings.timeLabel, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(formatTime(gameState.elapsedSeconds), style = MaterialTheme.typography.titleLarge)
                            }
                            if (res != null && res.starsEarned > 0) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Rounded.Star,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = strings.starsEarnedLabel(res.starsEarned),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        if (res != null && res.newlyUnlockedAchievements.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = strings.unlockedAchievementsLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            res.newlyUnlockedAchievements.forEach { ach ->
                                Text(
                                    text = "★ ${strings.achievementTitle(ach)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = onPlayAgainNewGame,
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.playAgain)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.backHome)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameActionButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    active: Boolean,
    badgeCount: Int? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = when {
        active -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val contentColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f)
        active -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (badgeCount != null) {
            BadgedBox(
                badge = {
                    Badge(
                        containerColor = if (badgeCount > 0) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(badgeCount.toString(), fontSize = 10.sp)
                    }
                }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = contentColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        } else {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
