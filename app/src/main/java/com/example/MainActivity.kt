package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.engine.Difficulty
import com.example.engine.GameMode
import com.example.localization.stringsFor
import com.example.storage.AppLanguage
import com.example.ui.SudokuViewModel
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.AppearanceScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NewGameScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.SudokuTheme

private object Routes {
    const val HOME = "home"
    const val NEW_GAME = "new_game"
    const val GAME = "game"
    const val STATS = "stats"
    const val APPEARANCE = "appearance"
    const val SETTINGS = "settings"
    const val ABOUT = "about"
}

class MainActivity : ComponentActivity() {
    private val viewModel: SudokuViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val savedGame by viewModel.savedGame.collectAsStateWithLifecycle()
            val history by viewModel.history.collectAsStateWithLifecycle()
            val todayDailyStatus by viewModel.todayDailyStatus.collectAsStateWithLifecycle()
            val achievements by viewModel.achievements.collectAsStateWithLifecycle()
            val gameState by viewModel.gameState.collectAsStateWithLifecycle()

            val strings = stringsFor(settings.language)
            val layoutDirection = if (settings.language == AppLanguage.EGYPTIAN_ARABIC) {
                LayoutDirection.Rtl
            } else {
                LayoutDirection.Ltr
            }

            CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
                SudokuTheme(
                    themeMode = settings.themeMode,
                    colorTheme = settings.colorTheme,
                    numberStyle = settings.numberStyle
                ) {
                    val navController = rememberNavController()

                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                strings = strings,
                                settings = settings,
                                savedGame = savedGame,
                                todayDailyStatus = todayDailyStatus,
                                onContinueGame = {
                                    if (viewModel.resumeSavedGame()) {
                                        navController.navigate(Routes.GAME)
                                    }
                                },
                                onNewGameClick = {
                                    navController.navigate(Routes.NEW_GAME)
                                },
                                onStartDailyChallenge = {
                                    viewModel.startNewGame(GameMode.CLASSIC_9X9, Difficulty.MEDIUM, isDaily = true)
                                    navController.navigate(Routes.GAME)
                                },
                                onOpenStats = { navController.navigate(Routes.STATS) },
                                onOpenAppearance = { navController.navigate(Routes.APPEARANCE) },
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                onOpenAbout = { navController.navigate(Routes.ABOUT) }
                            )
                        }

                        composable(Routes.NEW_GAME) {
                            NewGameScreen(
                                strings = strings,
                                history = history,
                                hasActiveSavedGame = savedGame != null,
                                onBack = { navController.popBackStack() },
                                onStartGame = { mode, diff ->
                                    viewModel.startNewGame(mode, diff, isDaily = false)
                                    navController.navigate(Routes.GAME) {
                                        popUpTo(Routes.HOME)
                                    }
                                }
                            )
                        }

                        composable(Routes.GAME) {
                            GameScreen(
                                strings = strings,
                                settings = settings,
                                gameState = gameState,
                                onScreenVisibilityChanged = { visible ->
                                    viewModel.setGameScreenVisible(visible)
                                },
                                onBack = { navController.popBackStack(Routes.HOME, inclusive = false) },
                                onCellClick = viewModel::selectCell,
                                onDigitClick = viewModel::enterDigit,
                                onUndo = viewModel::undo,
                                onRedo = viewModel::redo,
                                onErase = viewModel::eraseSelected,
                                onToggleNotes = viewModel::toggleNotesMode,
                                onAutoNotes = viewModel::autoFillNotes,
                                onRequestHint = viewModel::requestHint,
                                onApplyHint = viewModel::applyActiveHint,
                                onDismissHint = viewModel::dismissHint,
                                onTogglePause = viewModel::togglePause,
                                onToggleSound = { viewModel.setSoundEnabled(!settings.soundEnabled) },
                                onToggleMusic = { viewModel.setMusicEnabled(!settings.musicEnabled) },
                                onKeepPlayingNoLimit = viewModel::keepPlayingAfterLimit,
                                onAbandonAndNewGame = {
                                    viewModel.abandonGameAsLoss()
                                    navController.navigate(Routes.NEW_GAME) {
                                        popUpTo(Routes.HOME)
                                    }
                                },
                                onPlayAgainNewGame = {
                                    navController.navigate(Routes.NEW_GAME) {
                                        popUpTo(Routes.HOME)
                                    }
                                }
                            )
                        }

                        composable(Routes.STATS) {
                            StatsScreen(
                                strings = strings,
                                settings = settings,
                                history = history,
                                achievements = achievements,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.APPEARANCE) {
                            AppearanceScreen(
                                strings = strings,
                                settings = settings,
                                onBack = { navController.popBackStack() },
                                onThemeModeSelected = viewModel::setThemeMode,
                                onColorThemeSelected = viewModel::setColorTheme,
                                onNumberStyleSelected = viewModel::setNumberStyle
                            )
                        }

                        composable(Routes.SETTINGS) {
                            SettingsScreen(
                                strings = strings,
                                settings = settings,
                                onBack = { navController.popBackStack() },
                                onLanguageSelected = viewModel::setLanguage,
                                onHighlightErrorsChanged = viewModel::setHighlightErrors,
                                onMistakeLimitChanged = viewModel::setMistakeLimitEnabled,
                                onShowTimerChanged = viewModel::setShowTimer,
                                onSoundEnabledChanged = viewModel::setSoundEnabled,
                                onMusicEnabledChanged = viewModel::setMusicEnabled,
                                onHapticsEnabledChanged = viewModel::setHapticsEnabled,
                                onResetStats = viewModel::resetAllStats
                            )
                        }

                        composable(Routes.ABOUT) {
                            AboutScreen(
                                strings = strings,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPause()
    }

    override fun onResume() {
        super.onResume()
        viewModel.onAppResume()
    }
}
