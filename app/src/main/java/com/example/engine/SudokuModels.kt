package com.example.engine

enum class GameMode(
    val gridSize: Int,
    val boxRows: Int,
    val boxCols: Int
) {
    CLASSIC_9X9(gridSize = 9, boxRows = 3, boxCols = 3),
    MINI_6X6(gridSize = 6, boxRows = 2, boxCols = 3),
    KILLER_9X9(gridSize = 9, boxRows = 3, boxCols = 3)
}

enum class Difficulty(val starsReward: Int, val maxHints: Int) {
    EASY(starsReward = 1, maxHints = 5),
    MEDIUM(starsReward = 2, maxHints = 4),
    HARD(starsReward = 3, maxHints = 3),
    EXPERT(starsReward = 4, maxHints = 3),
    DEVILISH(starsReward = 5, maxHints = 2)
}

data class KillerCage(
    val id: Int,
    val cells: List<Int>,
    val sum: Int
) {
    val anchorCell: Int get() = cells.minOrNull() ?: 0
}

data class SudokuPuzzle(
    val mode: GameMode,
    val difficulty: Difficulty,
    val givens: IntArray,
    val solution: IntArray,
    val cages: List<KillerCage> = emptyList(),
    val isDaily: Boolean = false,
    val dailyDateKey: String? = null
) {
    val size: Int get() = mode.gridSize
    val boxRows: Int get() = mode.boxRows
    val boxCols: Int get() = mode.boxCols
    val totalCells: Int get() = size * size
    val maxHints: Int get() = difficulty.maxHints

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is SudokuPuzzle) return false
        return mode == other.mode &&
            difficulty == other.difficulty &&
            givens.contentEquals(other.givens) &&
            solution.contentEquals(other.solution) &&
            cages == other.cages &&
            isDaily == other.isDaily &&
            dailyDateKey == other.dailyDateKey
    }

    override fun hashCode(): Int {
        var result = mode.hashCode()
        result = 31 * result + difficulty.hashCode()
        result = 31 * result + givens.contentHashCode()
        result = 31 * result + solution.contentHashCode()
        result = 31 * result + cages.hashCode()
        result = 31 * result + isDaily.hashCode()
        result = 31 * result + (dailyDateKey?.hashCode() ?: 0)
        return result
    }
}

data class MoveRecord(
    val cellIndex: Int,
    val oldValue: Int,
    val newValue: Int,
    val oldNotes: Int,
    val newNotes: Int,
    val clearedPeerNotes: Map<Int, Int> = emptyMap()
)

enum class HintTechnique {
    FIX_ERROR,
    KILLER_CAGE_SINGLE,
    NAKED_SINGLE,
    HIDDEN_SINGLE_BOX,
    HIDDEN_SINGLE_ROW,
    HIDDEN_SINGLE_COL,
    POINTING_PAIR,
    LOGICAL_DEDUCTION
}

data class HintResult(
    val cellIndex: Int,
    val value: Int,
    val technique: HintTechnique,
    val relatedCells: List<Int> = emptyList(),
    val secondaryCells: List<Int> = emptyList(),
    val cageSum: Int = 0
)
