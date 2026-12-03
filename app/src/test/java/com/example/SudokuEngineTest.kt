package com.example

import com.example.engine.Difficulty
import com.example.engine.GameMode
import com.example.engine.HintTechnique
import com.example.engine.SudokuGenerator
import com.example.engine.SudokuHintEngine
import com.example.engine.SudokuPuzzle
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SudokuEngineTest {

    @Test
    fun classicPuzzleHasUniqueSolution() {
        val puzzle = SudokuGenerator.generatePuzzle(GameMode.CLASSIC_9X9, Difficulty.HARD, seed = 12345L)
        assertEquals(81, puzzle.givens.size)
        assertEquals(81, puzzle.solution.size)
        val solutions = SudokuGenerator.countSolutions(
            puzzle.givens,
            puzzle.size,
            puzzle.boxRows,
            puzzle.boxCols,
            puzzle.cages,
            limit = 2
        )
        assertEquals(1, solutions)
    }

    @Test
    fun mini6x6PuzzleHasUniqueSolution() {
        val puzzle = SudokuGenerator.generatePuzzle(GameMode.MINI_6X6, Difficulty.MEDIUM, seed = 54321L)
        assertEquals(36, puzzle.givens.size)
        val solutions = SudokuGenerator.countSolutions(
            puzzle.givens,
            puzzle.size,
            puzzle.boxRows,
            puzzle.boxCols,
            puzzle.cages,
            limit = 2
        )
        assertEquals(1, solutions)
    }

    @Test
    fun killerPuzzleHasValidCagesAndUniqueSolution() {
        val puzzle = SudokuGenerator.generatePuzzle(GameMode.KILLER_9X9, Difficulty.EXPERT, seed = 99999L)
        assertTrue(puzzle.cages.isNotEmpty())
        val coveredCells = puzzle.cages.flatMap { it.cells }.sorted()
        assertEquals((0 until 81).toList(), coveredCells)
        for (cage in puzzle.cages) {
            assertEquals(cage.sum, cage.cells.sumOf { puzzle.solution[it] })
            assertEquals(cage.cells.size, cage.cells.map { puzzle.solution[it] }.distinct().size)
        }
        val solutions = SudokuGenerator.countSolutions(
            puzzle.givens,
            puzzle.size,
            puzzle.boxRows,
            puzzle.boxCols,
            puzzle.cages,
            limit = 2
        )
        assertEquals(1, solutions)
    }

    @Test
    fun dailyChallengeIsDeterministicForDate() {
        val p1 = SudokuGenerator.generateDailyPuzzle("2026-12-03")
        val p2 = SudokuGenerator.generateDailyPuzzle("2026-12-03")
        assertEquals(p1.mode, p2.mode)
        assertEquals(p1.difficulty, p2.difficulty)
        assertArrayEquals(p1.givens, p2.givens)
        assertArrayEquals(p1.solution, p2.solution)
        assertEquals(p1.cages, p2.cages)
    }

    @Test
    fun hintEngineDetectsNakedSingle() {
        val solution = IntArray(81) { i -> ((i / 9) * 3 + (i / 27) + (i % 9)) % 9 + 1 }
        val board = solution.copyOf()
        board[0] = 0 // only cell empty -> naked single
        val puzzle = SudokuPuzzle(
            mode = GameMode.CLASSIC_9X9,
            difficulty = Difficulty.EASY,
            givens = board,
            solution = solution
        )
        val hint = SudokuHintEngine.findNextHint(puzzle, board)
        assertNotNull(hint)
        assertEquals(0, hint!!.cellIndex)
        assertEquals(solution[0], hint.value)
        assertEquals(HintTechnique.NAKED_SINGLE, hint.technique)
    }
}
