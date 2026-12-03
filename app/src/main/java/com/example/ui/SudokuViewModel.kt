package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.HapticManager
import com.example.audio.SoundManager
import com.example.engine.Difficulty
import com.example.engine.GameMode
import com.example.engine.HintResult
import com.example.engine.MoveRecord
import com.example.engine.SudokuGenerator
import com.example.engine.SudokuHintEngine
import com.example.engine.SudokuPuzzle
import com.example.storage.AchievementEntity
import com.example.storage.ActiveGameSnapshot
import com.example.storage.AppDatabase
import com.example.storage.AppLanguage
import com.example.storage.AppSettings
import com.example.storage.ColorTheme
import com.example.storage.DailyChallengeEntity
import com.example.storage.GameCompletionResult
import com.example.storage.GameHistoryEntity
import com.example.storage.NumberStyle
import com.example.storage.SettingsPreferences
import com.example.storage.SudokuRepository
import com.example.storage.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class GameUiState(
    val isGenerating: Boolean = false,
    val puzzle: SudokuPuzzle? = null,
    val currentValues: IntArray = IntArray(0),
    val notes: IntArray = IntArray(0),
    val selectedCell: Int = -1,
    val isNotesMode: Boolean = false,
    val undoStack: List<MoveRecord> = emptyList(),
    val redoStack: List<MoveRecord> = emptyList(),
    val elapsedSeconds: Long = 0L,
    val mistakes: Int = 0,
    val maxMistakes: Int = 3,
    val mistakeLimitActive: Boolean = true,
    val hintsUsed: Int = 0,
    val activeHint: HintResult? = null,
    val isPaused: Boolean = false,
    val isWon: Boolean = false,
    val isGameOver: Boolean = false,
    val completionResult: GameCompletionResult? = null
) {
    val hintsRemaining: Int
        get() = ((puzzle?.maxHints ?: 0) - hintsUsed).coerceAtLeast(0)

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GameUiState) return false
        return isGenerating == other.isGenerating &&
            puzzle == other.puzzle &&
            currentValues.contentEquals(other.currentValues) &&
            notes.contentEquals(other.notes) &&
            selectedCell == other.selectedCell &&
            isNotesMode == other.isNotesMode &&
            undoStack == other.undoStack &&
            redoStack == other.redoStack &&
            elapsedSeconds == other.elapsedSeconds &&
            mistakes == other.mistakes &&
            maxMistakes == other.maxMistakes &&
            mistakeLimitActive == other.mistakeLimitActive &&
            hintsUsed == other.hintsUsed &&
            activeHint == other.activeHint &&
            isPaused == other.isPaused &&
            isWon == other.isWon &&
            isGameOver == other.isGameOver &&
            completionResult == other.completionResult
    }

    override fun hashCode(): Int = System.identityHashCode(this)
}

class SudokuViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getInstance(application)
    private val preferences = SettingsPreferences(application)
    private val repository = SudokuRepository(database.sudokuDao(), preferences)

    val soundManager = SoundManager()
    val hapticManager = HapticManager(application)

    val settings: StateFlow<AppSettings> = preferences.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val savedGame: StateFlow<ActiveGameSnapshot?> = repository.savedGameFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val history: StateFlow<List<GameHistoryEntity>> = repository.historyFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyChallenges: StateFlow<List<DailyChallengeEntity>> = repository.dailyChallengesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayDailyStatus: StateFlow<DailyChallengeEntity?> = repository.observeTodayDailyStatus()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val achievements: StateFlow<List<AchievementEntity>> = repository.achievementsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _gameState = MutableStateFlow(GameUiState())
    val gameState: StateFlow<GameUiState> = _gameState.asStateFlow()

    private var timerJob: Job? = null
    private var gameScreenVisible = false

    init {
        viewModelScope.launch {
            settings.collect { s ->
                soundManager.soundEnabled = s.soundEnabled
                soundManager.setMusicEnabled(s.musicEnabled)
                hapticManager.hapticsEnabled = s.hapticsEnabled
            }
        }
    }

    fun startNewGame(mode: GameMode, difficulty: Difficulty, isDaily: Boolean = false) {
        viewModelScope.launch {
            _gameState.update { GameUiState(isGenerating = true) }
            val puzzle = withContext(Dispatchers.Default) {
                if (isDaily) {
                    SudokuGenerator.generateDailyPuzzle()
                } else {
                    SudokuGenerator.generatePuzzle(mode, difficulty)
                }
            }
            val currentSettings = settings.value
            val initialValues = puzzle.givens.copyOf()
            val initialNotes = IntArray(puzzle.totalCells)
            val newState = GameUiState(
                isGenerating = false,
                puzzle = puzzle,
                currentValues = initialValues,
                notes = initialNotes,
                selectedCell = -1,
                isNotesMode = false,
                undoStack = emptyList(),
                redoStack = emptyList(),
                elapsedSeconds = 0L,
                mistakes = 0,
                maxMistakes = 3,
                mistakeLimitActive = currentSettings.mistakeLimitEnabled,
                hintsUsed = 0,
                activeHint = null,
                isPaused = false,
                isWon = false,
                isGameOver = false,
                completionResult = null
            )
            _gameState.value = newState
            persistSnapshot(newState)
            updateTimerRunning()
        }
    }

    fun resumeSavedGame(): Boolean {
        val snap = savedGame.value ?: return false
        val currentSettings = settings.value
        val resumed = GameUiState(
            isGenerating = false,
            puzzle = snap.puzzle,
            currentValues = snap.currentValues.copyOf(),
            notes = snap.notes.copyOf(),
            selectedCell = -1,
            isNotesMode = false,
            undoStack = snap.undoStack,
            redoStack = snap.redoStack,
            elapsedSeconds = snap.elapsedSeconds,
            mistakes = snap.mistakes,
            maxMistakes = snap.maxMistakes,
            mistakeLimitActive = currentSettings.mistakeLimitEnabled,
            hintsUsed = snap.hintsUsed,
            activeHint = null,
            isPaused = false,
            isWon = false,
            isGameOver = false,
            completionResult = null
        )
        _gameState.value = resumed
        updateTimerRunning()
        return true
    }

    fun setGameScreenVisible(visible: Boolean) {
        gameScreenVisible = visible
        if (!visible) {
            persistCurrentStateAsync()
        }
        updateTimerRunning()
    }

    fun onAppPause() {
        soundManager.onAppPause()
        persistCurrentStateAsync()
        timerJob?.cancel()
    }

    fun onAppResume() {
        soundManager.onAppResume()
        updateTimerRunning()
    }

    private fun updateTimerRunning() {
        timerJob?.cancel()
        val s = _gameState.value
        if (!gameScreenVisible || s.puzzle == null || s.isPaused || s.isWon || s.isGameOver || s.isGenerating) {
            return
        }
        timerJob = viewModelScope.launch {
            while (isActive) {
                delay(1000L)
                var shouldSave = false
                _gameState.update { curr ->
                    if (curr.puzzle != null && !curr.isPaused && !curr.isWon && !curr.isGameOver) {
                        val nextSec = curr.elapsedSeconds + 1L
                        shouldSave = nextSec % 5L == 0L
                        curr.copy(elapsedSeconds = nextSec)
                    } else {
                        curr
                    }
                }
                if (shouldSave) {
                    persistSnapshot(_gameState.value)
                }
            }
        }
    }

    fun selectCell(index: Int) {
        _gameState.update { curr ->
            if (curr.isPaused || curr.isWon || curr.isGameOver) return@update curr
            curr.copy(selectedCell = index)
        }
        soundManager.playTap()
    }

    fun toggleNotesMode() {
        _gameState.update { curr -> curr.copy(isNotesMode = !curr.isNotesMode) }
        soundManager.playTap()
        hapticManager.vibrateTap()
    }

    fun enterDigit(digit: Int) {
        val state = _gameState.value
        val puzzle = state.puzzle ?: return
        val cell = state.selectedCell
        if (cell !in 0 until puzzle.totalCells) return
        if (state.isPaused || state.isWon || state.isGameOver) return
        if (puzzle.givens[cell] != 0) return

        if (state.isNotesMode) {
            if (state.currentValues[cell] != 0) return
            val oldNotes = state.notes[cell]
            val bit = 1 shl digit
            val newNotes = oldNotes xor bit
            val updatedNotes = state.notes.copyOf().apply { this[cell] = newNotes }
            val move = MoveRecord(
                cellIndex = cell,
                oldValue = 0,
                newValue = 0,
                oldNotes = oldNotes,
                newNotes = newNotes
            )
            val updatedState = state.copy(
                notes = updatedNotes,
                undoStack = state.undoStack + move,
                redoStack = emptyList(),
                activeHint = null
            )
            _gameState.value = updatedState
            soundManager.playNote()
            hapticManager.vibrateTap()
            persistCurrentStateAsync()
            return
        }

        // Normal digit entry
        val oldValue = state.currentValues[cell]
        val newValue = if (oldValue == digit) 0 else digit
        val oldNotes = state.notes[cell]
        val updatedValues = state.currentValues.copyOf().apply { this[cell] = newValue }
        val updatedNotes = state.notes.copyOf()
        val clearedPeerNotes = mutableMapOf<Int, Int>()

        if (newValue != 0) {
            updatedNotes[cell] = 0
            // Auto-clear this digit from pencil notes in peers and same Killer cage
            val bit = 1 shl newValue
            val peers = SudokuHintEngine.peerCells(cell, puzzle.size, puzzle.boxRows, puzzle.boxCols).toMutableSet()
            puzzle.cages.firstOrNull { cell in it.cells }?.cells?.let { peers.addAll(it) }
            peers.remove(cell)
            for (peer in peers) {
                val peerMask = updatedNotes[peer]
                if ((peerMask and bit) != 0) {
                    clearedPeerNotes[peer] = peerMask
                    updatedNotes[peer] = peerMask and bit.inv()
                }
            }
        }

        val isMistake = newValue != 0 && newValue != puzzle.solution[cell]
        val newMistakes = if (isMistake) state.mistakes + 1 else state.mistakes
        val mistakeLimitActive = settings.value.mistakeLimitEnabled
        val reachedLimit = mistakeLimitActive && newMistakes >= state.maxMistakes

        val move = MoveRecord(
            cellIndex = cell,
            oldValue = oldValue,
            newValue = newValue,
            oldNotes = oldNotes,
            newNotes = updatedNotes[cell],
            clearedPeerNotes = clearedPeerNotes
        )

        val isSolved = !reachedLimit && updatedValues.indices.all { updatedValues[it] == puzzle.solution[it] }

        val nextState = state.copy(
            currentValues = updatedValues,
            notes = updatedNotes,
            undoStack = state.undoStack + move,
            redoStack = emptyList(),
            mistakes = newMistakes,
            mistakeLimitActive = mistakeLimitActive,
            activeHint = null,
            isWon = isSolved,
            isGameOver = reachedLimit
        )
        _gameState.value = nextState

        if (isMistake) {
            soundManager.playError()
            hapticManager.vibrateError()
        } else if (isSolved) {
            soundManager.playWin()
            hapticManager.vibrateWin()
        } else {
            soundManager.playTap()
            hapticManager.vibrateTap()
        }

        if (isSolved) {
            timerJob?.cancel()
            onGameEnded(nextState, won = true)
        } else if (reachedLimit) {
            timerJob?.cancel()
            persistCurrentStateAsync()
        } else {
            persistCurrentStateAsync()
        }
    }

    fun eraseSelected() {
        val state = _gameState.value
        val puzzle = state.puzzle ?: return
        val cell = state.selectedCell
        if (cell !in 0 until puzzle.totalCells) return
        if (state.isPaused || state.isWon || state.isGameOver) return
        if (puzzle.givens[cell] != 0) return

        val oldVal = state.currentValues[cell]
        val oldNotes = state.notes[cell]
        if (oldVal == 0 && oldNotes == 0) return

        val updatedValues = state.currentValues.copyOf().apply { this[cell] = 0 }
        val updatedNotes = state.notes.copyOf().apply { this[cell] = 0 }
        val move = MoveRecord(
            cellIndex = cell,
            oldValue = oldVal,
            newValue = 0,
            oldNotes = oldNotes,
            newNotes = 0
        )

        _gameState.value = state.copy(
            currentValues = updatedValues,
            notes = updatedNotes,
            undoStack = state.undoStack + move,
            redoStack = emptyList(),
            activeHint = null
        )
        soundManager.playErase()
        hapticManager.vibrateTap()
        persistCurrentStateAsync()
    }

    fun autoFillNotes() {
        val state = _gameState.value
        val puzzle = state.puzzle ?: return
        if (state.isPaused || state.isWon || state.isGameOver) return

        val computed = SudokuHintEngine.computeCandidates(
            board = state.currentValues,
            size = puzzle.size,
            boxRows = puzzle.boxRows,
            boxCols = puzzle.boxCols,
            cages = puzzle.cages
        )
        val updatedNotes = state.notes.copyOf()
        val peerDiffs = mutableMapOf<Int, Int>()

        for (i in 0 until puzzle.totalCells) {
            if (state.currentValues[i] == 0) {
                val cand = computed[i]
                if (updatedNotes[i] != cand) {
                    peerDiffs[i] = updatedNotes[i]
                    updatedNotes[i] = cand
                }
            }
        }
        if (peerDiffs.isEmpty()) return

        // Use cellIndex = -1 sentinel for batch note fill so Undo restores every cell cleanly
        val move = MoveRecord(
            cellIndex = -1,
            oldValue = 0,
            newValue = 0,
            oldNotes = 0,
            newNotes = 0,
            clearedPeerNotes = peerDiffs
        )
        _gameState.value = state.copy(
            notes = updatedNotes,
            undoStack = state.undoStack + move,
            redoStack = emptyList()
        )
        soundManager.playNote()
        hapticManager.vibrateTap()
        persistCurrentStateAsync()
    }

    fun undo() {
        val state = _gameState.value
        if (state.undoStack.isEmpty() || state.isPaused || state.isWon || state.isGameOver) return

        val last = state.undoStack.last()
        val updatedValues = state.currentValues.copyOf()
        val updatedNotes = state.notes.copyOf()

        if (last.cellIndex == -1) {
            // Restore batch auto-fill notes
            val redoDiffs = mutableMapOf<Int, Int>()
            last.clearedPeerNotes.forEach { (idx, prevMask) ->
                redoDiffs[idx] = updatedNotes[idx]
                updatedNotes[idx] = prevMask
            }
            val redoEntry = last.copy(clearedPeerNotes = redoDiffs)
            _gameState.value = state.copy(
                notes = updatedNotes,
                undoStack = state.undoStack.dropLast(1),
                redoStack = state.redoStack + redoEntry,
                activeHint = null
            )
        } else {
            updatedValues[last.cellIndex] = last.oldValue
            updatedNotes[last.cellIndex] = last.oldNotes
            last.clearedPeerNotes.forEach { (peerIdx, prevMask) ->
                updatedNotes[peerIdx] = prevMask
            }
            _gameState.value = state.copy(
                currentValues = updatedValues,
                notes = updatedNotes,
                selectedCell = last.cellIndex,
                undoStack = state.undoStack.dropLast(1),
                redoStack = state.redoStack + last,
                activeHint = null
            )
        }
        soundManager.playErase()
        hapticManager.vibrateTap()
        persistCurrentStateAsync()
    }

    fun redo() {
        val state = _gameState.value
        val puzzle = state.puzzle ?: return
        if (state.redoStack.isEmpty() || state.isPaused || state.isWon || state.isGameOver) return

        val move = state.redoStack.last()
        val updatedValues = state.currentValues.copyOf()
        val updatedNotes = state.notes.copyOf()

        if (move.cellIndex == -1) {
            val undoDiffs = mutableMapOf<Int, Int>()
            move.clearedPeerNotes.forEach { (idx, nextMask) ->
                undoDiffs[idx] = updatedNotes[idx]
                updatedNotes[idx] = nextMask
            }
            val undoEntry = move.copy(clearedPeerNotes = undoDiffs)
            _gameState.value = state.copy(
                notes = updatedNotes,
                undoStack = state.undoStack + undoEntry,
                redoStack = state.redoStack.dropLast(1),
                activeHint = null
            )
        } else {
            updatedValues[move.cellIndex] = move.newValue
            updatedNotes[move.cellIndex] = move.newNotes
            if (move.newValue != 0) {
                val bit = 1 shl move.newValue
                move.clearedPeerNotes.keys.forEach { peerIdx ->
                    updatedNotes[peerIdx] = updatedNotes[peerIdx] and bit.inv()
                }
            }
            val isSolved = updatedValues.indices.all { updatedValues[it] == puzzle.solution[it] }
            val nextState = state.copy(
                currentValues = updatedValues,
                notes = updatedNotes,
                selectedCell = move.cellIndex,
                undoStack = state.undoStack + move,
                redoStack = state.redoStack.dropLast(1),
                activeHint = null,
                isWon = isSolved
            )
            _gameState.value = nextState
            if (isSolved) {
                timerJob?.cancel()
                onGameEnded(nextState, won = true)
            }
        }
        soundManager.playTap()
        hapticManager.vibrateTap()
        persistCurrentStateAsync()
    }

    fun requestHint() {
        val state = _gameState.value
        val puzzle = state.puzzle ?: return
        if (state.isPaused || state.isWon || state.isGameOver) return
        if (state.hintsRemaining <= 0) return

        val hint = SudokuHintEngine.findNextHint(puzzle, state.currentValues) ?: return
        _gameState.value = state.copy(
            selectedCell = hint.cellIndex,
            activeHint = hint,
            hintsUsed = state.hintsUsed + 1
        )
        soundManager.playHint()
        hapticManager.vibrateTap()
        persistCurrentStateAsync()
    }

    fun applyActiveHint() {
        val state = _gameState.value
        val hint = state.activeHint ?: return
        val puzzle = state.puzzle ?: return
        if (puzzle.givens[hint.cellIndex] != 0) return

        val oldVal = state.currentValues[hint.cellIndex]
        val oldNotes = state.notes[hint.cellIndex]
        val updatedValues = state.currentValues.copyOf().apply { this[hint.cellIndex] = hint.value }
        val updatedNotes = state.notes.copyOf().apply { this[hint.cellIndex] = 0 }
        val clearedPeerNotes = mutableMapOf<Int, Int>()

        val bit = 1 shl hint.value
        val peers = SudokuHintEngine.peerCells(hint.cellIndex, puzzle.size, puzzle.boxRows, puzzle.boxCols).toMutableSet()
        puzzle.cages.firstOrNull { hint.cellIndex in it.cells }?.cells?.let { peers.addAll(it) }
        peers.remove(hint.cellIndex)
        for (peer in peers) {
            val m = updatedNotes[peer]
            if ((m and bit) != 0) {
                clearedPeerNotes[peer] = m
                updatedNotes[peer] = m and bit.inv()
            }
        }

        val move = MoveRecord(
            cellIndex = hint.cellIndex,
            oldValue = oldVal,
            newValue = hint.value,
            oldNotes = oldNotes,
            newNotes = 0,
            clearedPeerNotes = clearedPeerNotes
        )

        val isSolved = updatedValues.indices.all { updatedValues[it] == puzzle.solution[it] }
        val nextState = state.copy(
            currentValues = updatedValues,
            notes = updatedNotes,
            selectedCell = hint.cellIndex,
            undoStack = state.undoStack + move,
            redoStack = emptyList(),
            activeHint = null,
            isWon = isSolved
        )
        _gameState.value = nextState

        if (isSolved) {
            soundManager.playWin()
            hapticManager.vibrateWin()
            timerJob?.cancel()
            onGameEnded(nextState, won = true)
        } else {
            soundManager.playTap()
            hapticManager.vibrateTap()
            persistCurrentStateAsync()
        }
    }

    fun dismissHint() {
        _gameState.update { it.copy(activeHint = null) }
    }

    fun togglePause() {
        _gameState.update { curr ->
            if (curr.isWon || curr.isGameOver) return@update curr
            curr.copy(isPaused = !curr.isPaused)
        }
        persistCurrentStateAsync()
        updateTimerRunning()
    }

    fun keepPlayingAfterLimit() {
        _gameState.update { curr ->
            curr.copy(
                isGameOver = false,
                mistakeLimitActive = false
            )
        }
        updateTimerRunning()
        persistCurrentStateAsync()
    }

    fun abandonGameAsLoss() {
        val state = _gameState.value
        if (state.puzzle != null) {
            onGameEnded(state, won = false)
        }
    }

    private fun onGameEnded(state: GameUiState, won: Boolean) {
        val puzzle = state.puzzle ?: return
        viewModelScope.launch {
            val result = repository.recordGameFinished(
                mode = puzzle.mode,
                difficulty = puzzle.difficulty,
                durationSeconds = state.elapsedSeconds,
                mistakes = state.mistakes,
                hintsUsed = state.hintsUsed,
                won = won,
                isDaily = puzzle.isDaily,
                dailyDateKey = puzzle.dailyDateKey
            )
            if (won) {
                _gameState.update { it.copy(completionResult = result) }
            }
        }
    }

    private fun persistCurrentStateAsync() {
        val state = _gameState.value
        if (state.puzzle == null || state.isWon || state.isGameOver) return
        viewModelScope.launch {
            persistSnapshot(state)
        }
    }

    private suspend fun persistSnapshot(state: GameUiState) {
        val puzzle = state.puzzle ?: return
        if (state.isWon || state.isGameOver) return
        repository.saveActiveGame(
            ActiveGameSnapshot(
                puzzle = puzzle,
                currentValues = state.currentValues,
                notes = state.notes,
                undoStack = state.undoStack,
                redoStack = state.redoStack,
                elapsedSeconds = state.elapsedSeconds,
                mistakes = state.mistakes,
                maxMistakes = state.maxMistakes,
                hintsUsed = state.hintsUsed,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    // Settings updates
    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch { preferences.setLanguage(language) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun setColorTheme(theme: ColorTheme) {
        viewModelScope.launch { preferences.setColorTheme(theme) }
    }

    fun setNumberStyle(style: NumberStyle) {
        viewModelScope.launch { preferences.setNumberStyle(style) }
    }

    fun setHighlightErrors(enabled: Boolean) {
        viewModelScope.launch { preferences.setHighlightErrors(enabled) }
    }

    fun setMistakeLimitEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setMistakeLimitEnabled(enabled)
            _gameState.update { it.copy(mistakeLimitActive = enabled) }
        }
    }

    fun setShowTimer(enabled: Boolean) {
        viewModelScope.launch { preferences.setShowTimer(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setSoundEnabled(enabled) }
    }

    fun setMusicEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setMusicEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setHapticsEnabled(enabled) }
    }

    fun resetAllStats() {
        viewModelScope.launch { repository.resetAllStats() }
    }

    override fun onCleared() {
        super.onCleared()
        soundManager.release()
    }
}
