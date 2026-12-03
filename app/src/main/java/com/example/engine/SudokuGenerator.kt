package com.example.engine

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.random.Random

object SudokuGenerator {

    fun todayDateKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return formatter.format(Calendar.getInstance().time)
    }

    fun dailyModeAndDifficulty(dateKey: String = todayDateKey()): Pair<GameMode, Difficulty> {
        val seed = dateKeySeed(dateKey)
        val rng = Random(seed)
        val modes = listOf(GameMode.CLASSIC_9X9, GameMode.CLASSIC_9X9, GameMode.KILLER_9X9)
        val difficulties = listOf(Difficulty.MEDIUM, Difficulty.HARD, Difficulty.EXPERT)
        return modes[rng.nextInt(modes.size)] to difficulties[rng.nextInt(difficulties.size)]
    }

    fun generateDailyPuzzle(dateKey: String = todayDateKey()): SudokuPuzzle {
        val (mode, difficulty) = dailyModeAndDifficulty(dateKey)
        val seed = dateKeySeed("DAILY:$dateKey:${mode.name}:${difficulty.name}")
        return generatePuzzle(
            mode = mode,
            difficulty = difficulty,
            seed = seed,
            isDaily = true,
            dailyDateKey = dateKey
        )
    }

    fun generatePuzzle(
        mode: GameMode,
        difficulty: Difficulty,
        seed: Long = System.nanoTime(),
        isDaily: Boolean = false,
        dailyDateKey: String? = null
    ): SudokuPuzzle {
        val rng = Random(seed)
        return when (mode) {
            GameMode.CLASSIC_9X9 -> generateStandardPuzzle(mode, difficulty, rng, isDaily, dailyDateKey)
            GameMode.MINI_6X6 -> generateStandardPuzzle(mode, difficulty, rng, isDaily, dailyDateKey)
            GameMode.KILLER_9X9 -> generateKillerPuzzle(difficulty, rng, isDaily, dailyDateKey)
        }
    }

    private fun generateStandardPuzzle(
        mode: GameMode,
        difficulty: Difficulty,
        rng: Random,
        isDaily: Boolean,
        dailyDateKey: String?
    ): SudokuPuzzle {
        val size = mode.gridSize
        val boxR = mode.boxRows
        val boxC = mode.boxCols
        val solution = generateFullSolution(size, boxR, boxC, rng)
        val targetGivens = targetGivensCount(mode, difficulty, rng)

        var bestGivens = solution.copyOf()
        val attempts = if (difficulty >= Difficulty.HARD) 3 else 1

        for (attempt in 0 until attempts) {
            val working = solution.copyOf()
            val indices = (0 until size * size).shuffled(rng)
            var currentGivens = size * size

            for (idx in indices) {
                if (currentGivens <= targetGivens) break
                val backup = working[idx]
                working[idx] = 0
                if (countSolutions(working, size, boxR, boxC, emptyList(), limit = 2) == 1) {
                    currentGivens--
                } else {
                    working[idx] = backup
                }
            }

            if (working.count { it != 0 } < bestGivens.count { it != 0 }) {
                bestGivens = working
            }
            if (bestGivens.count { it != 0 } <= targetGivens) break
        }

        return SudokuPuzzle(
            mode = mode,
            difficulty = difficulty,
            givens = bestGivens,
            solution = solution,
            cages = emptyList(),
            isDaily = isDaily,
            dailyDateKey = dailyDateKey
        )
    }

    private fun generateKillerPuzzle(
        difficulty: Difficulty,
        rng: Random,
        isDaily: Boolean,
        dailyDateKey: String?
    ): SudokuPuzzle {
        val size = 9
        val boxR = 3
        val boxC = 3
        val solution = generateFullSolution(size, boxR, boxC, rng)

        val (minCage, maxCage, initialGivens) = when (difficulty) {
            Difficulty.EASY -> Triple(2, 3, 18)
            Difficulty.MEDIUM -> Triple(2, 4, 10)
            Difficulty.HARD -> Triple(2, 4, 4)
            Difficulty.EXPERT -> Triple(2, 5, 0)
            Difficulty.DEVILISH -> Triple(3, 5, 0)
        }

        var chosenCages: List<KillerCage> = emptyList()
        var chosenGivens = IntArray(81)

        for (partitionAttempt in 0 until 8) {
            val cages = buildOrganicCages(solution, minCage, maxCage, rng)
            val givens = IntArray(81)
            if (initialGivens > 0) {
                val picks = (0 until 81).shuffled(rng).take(initialGivens)
                for (p in picks) givens[p] = solution[p]
            }

            if (countSolutions(givens, size, boxR, boxC, cages, limit = 2) == 1) {
                chosenCages = cages
                chosenGivens = givens
                break
            }

            if (partitionAttempt == 7) {
                // Ensure unique solution by revealing minimal anchor cells if needed
                val working = givens.copyOf()
                val remaining = (0 until 81).filter { working[it] == 0 }.shuffled(rng)
                for (cell in remaining) {
                    working[cell] = solution[cell]
                    if (countSolutions(working, size, boxR, boxC, cages, limit = 2) == 1) {
                        break
                    }
                }
                chosenCages = cages
                chosenGivens = working
            }
        }

        return SudokuPuzzle(
            mode = GameMode.KILLER_9X9,
            difficulty = difficulty,
            givens = chosenGivens,
            solution = solution,
            cages = chosenCages,
            isDaily = isDaily,
            dailyDateKey = dailyDateKey
        )
    }

    private fun buildOrganicCages(
        solution: IntArray,
        minSize: Int,
        maxSize: Int,
        rng: Random
    ): List<KillerCage> {
        val size = 9
        val assigned = BooleanArray(81)
        val cages = mutableListOf<KillerCage>()
        var cageId = 0

        val order = (0 until 81).shuffled(rng)
        for (start in order) {
            if (assigned[start]) continue
            val targetLen = rng.nextInt(minSize, maxSize + 1)
            val cageCells = mutableListOf(start)
            val usedDigits = mutableSetOf(solution[start])
            assigned[start] = true

            while (cageCells.size < targetLen) {
                val neighbors = mutableListOf<Int>()
                for (c in cageCells) {
                    val r = c / size
                    val col = c % size
                    val candidates = listOf(
                        if (r > 0) (r - 1) * size + col else -1,
                        if (r < size - 1) (r + 1) * size + col else -1,
                        if (col > 0) r * size + (col - 1) else -1,
                        if (col < size - 1) r * size + (col + 1) else -1
                    )
                    for (n in candidates) {
                        if (n >= 0 && !assigned[n] && solution[n] !in usedDigits && n !in neighbors) {
                            neighbors.add(n)
                        }
                    }
                }
                if (neighbors.isEmpty()) break
                val next = neighbors[rng.nextInt(neighbors.size)]
                assigned[next] = true
                cageCells.add(next)
                usedDigits.add(solution[next])
            }

            cages.add(
                KillerCage(
                    id = cageId++,
                    cells = cageCells.sorted(),
                    sum = cageCells.sumOf { solution[it] }
                )
            )
        }

        // Merge any single-cell cages into an adjacent valid cage if possible (to keep Killer feel)
        val cellToCageIdx = IntArray(81)
        cages.forEachIndexed { idx, cage ->
            cage.cells.forEach { cellToCageIdx[it] = idx }
        }

        val mergedCages = cages.toMutableList()
        for (i in mergedCages.indices) {
            val single = mergedCages[i]
            if (single.cells.size != 1) continue
            val cell = single.cells[0]
            val r = cell / size
            val col = cell % size
            val adj = listOf(
                if (r > 0) (r - 1) * size + col else -1,
                if (r < size - 1) (r + 1) * size + col else -1,
                if (col > 0) r * size + (col - 1) else -1,
                if (col < size - 1) r * size + (col + 1) else -1
            ).filter { it >= 0 }

            for (neighbor in adj) {
                val targetIdx = cellToCageIdx[neighbor]
                if (targetIdx == i) continue
                val targetCage = mergedCages[targetIdx]
                if (targetCage.cells.size < 5 && targetCage.cells.none { solution[it] == solution[cell] }) {
                    val combined = (targetCage.cells + cell).sorted()
                    mergedCages[targetIdx] = targetCage.copy(
                        cells = combined,
                        sum = combined.sumOf { solution[it] }
                    )
                    mergedCages[i] = single.copy(cells = emptyList(), sum = 0)
                    cellToCageIdx[cell] = targetIdx
                    break
                }
            }
        }

        return mergedCages
            .filter { it.cells.isNotEmpty() }
            .mapIndexed { idx, cage -> cage.copy(id = idx) }
    }

    fun generateFullSolution(size: Int, boxR: Int, boxC: Int, rng: Random): IntArray {
        val board = IntArray(size * size)
        val rowMask = IntArray(size)
        val colMask = IntArray(size)
        val boxMask = IntArray(size)
        val boxesPerRow = size / boxC

        fun boxIndex(r: Int, c: Int): Int = (r / boxR) * boxesPerRow + (c / boxC)

        val digits = (1..size).toList()

        fun solve(pos: Int): Boolean {
            if (pos == size * size) return true
            val r = pos / size
            val c = pos % size
            val b = boxIndex(r, c)
            val used = rowMask[r] or colMask[c] or boxMask[b]

            val shuffled = digits.shuffled(rng)
            for (d in shuffled) {
                val bit = 1 shl d
                if ((used and bit) == 0) {
                    board[pos] = d
                    rowMask[r] = rowMask[r] or bit
                    colMask[c] = colMask[c] or bit
                    boxMask[b] = boxMask[b] or bit
                    if (solve(pos + 1)) return true
                    board[pos] = 0
                    rowMask[r] = rowMask[r] and bit.inv()
                    colMask[c] = colMask[c] and bit.inv()
                    boxMask[b] = boxMask[b] and bit.inv()
                }
            }
            return false
        }

        solve(0)
        return board
    }

    fun countSolutions(
        puzzle: IntArray,
        size: Int,
        boxR: Int,
        boxC: Int,
        cages: List<KillerCage>,
        limit: Int = 2
    ): Int {
        val board = puzzle.copyOf()
        val rowMask = IntArray(size)
        val colMask = IntArray(size)
        val boxMask = IntArray(size)
        val boxesPerRow = size / boxC
        val fullMask = ((1 shl (size + 1)) - 2) // bits 1..size

        val cellCage = IntArray(size * size) { -1 }
        val cageMask = IntArray(cages.size)
        val cageSum = IntArray(cages.size)
        val cageEmptyCount = IntArray(cages.size)

        cages.forEachIndexed { idx, cage ->
            cageEmptyCount[idx] = cage.cells.size
            for (cell in cage.cells) {
                cellCage[cell] = idx
            }
        }

        fun boxIndex(r: Int, c: Int): Int = (r / boxR) * boxesPerRow + (c / boxC)

        for (i in board.indices) {
            val v = board[i]
            if (v != 0) {
                val r = i / size
                val c = i % size
                val b = boxIndex(r, c)
                val bit = 1 shl v
                if ((rowMask[r] and bit) != 0 || (colMask[c] and bit) != 0 || (boxMask[b] and bit) != 0) {
                    return 0
                }
                rowMask[r] = rowMask[r] or bit
                colMask[c] = colMask[c] or bit
                boxMask[b] = boxMask[b] or bit

                val cg = cellCage[i]
                if (cg >= 0) {
                    if ((cageMask[cg] and bit) != 0) return 0
                    cageMask[cg] = cageMask[cg] or bit
                    cageSum[cg] += v
                    cageEmptyCount[cg]--
                    if (cageSum[cg] > cages[cg].sum) return 0
                    if (cageEmptyCount[cg] == 0 && cageSum[cg] != cages[cg].sum) return 0
                }
            }
        }

        var count = 0

        fun backtrack(): Boolean {
            if (count >= limit) return true

            // MRV: pick unassigned cell with minimum candidate count
            var bestCell = -1
            var bestCandidates = 0
            var bestCount = Int.MAX_VALUE

            for (i in board.indices) {
                if (board[i] != 0) continue
                val r = i / size
                val c = i % size
                val b = boxIndex(r, c)
                var used = rowMask[r] or colMask[c] or boxMask[b]
                val cg = cellCage[i]
                if (cg >= 0) {
                    used = used or cageMask[cg]
                }
                var avail = fullMask and used.inv()

                if (cg >= 0 && avail != 0) {
                    val remCells = cageEmptyCount[cg]
                    val remSum = cages[cg].sum - cageSum[cg]
                    if (remCells == 1) {
                        if (remSum !in 1..size) return false
                        avail = avail and (1 shl remSum)
                    } else {
                        // Filter out digits that make remaining sum impossible
                        val minRest = (remCells - 1) * remCells / 2
                        val maxRest = (remCells - 1) * (2 * size - (remCells - 2)) / 2
                        var filtered = 0
                        var m = avail
                        while (m != 0) {
                            val lsb = m and -m
                            val d = Integer.numberOfTrailingZeros(lsb)
                            val restNeeded = remSum - d
                            if (restNeeded in minRest..maxRest) {
                                filtered = filtered or lsb
                            }
                            m = m and (m - 1)
                        }
                        avail = filtered
                    }
                }

                val candCount = Integer.bitCount(avail)
                if (candCount == 0) return false
                if (candCount < bestCount) {
                    bestCount = candCount
                    bestCell = i
                    bestCandidates = avail
                    if (candCount == 1) break
                }
            }

            if (bestCell == -1) {
                count++
                return count >= limit
            }

            val r = bestCell / size
            val c = bestCell % size
            val b = boxIndex(r, c)
            val cg = cellCage[bestCell]

            var m = bestCandidates
            while (m != 0) {
                val bit = m and -m
                val d = Integer.numberOfTrailingZeros(bit)

                board[bestCell] = d
                rowMask[r] = rowMask[r] or bit
                colMask[c] = colMask[c] or bit
                boxMask[b] = boxMask[b] or bit
                if (cg >= 0) {
                    cageMask[cg] = cageMask[cg] or bit
                    cageSum[cg] += d
                    cageEmptyCount[cg]--
                }

                val stop = backtrack()

                board[bestCell] = 0
                rowMask[r] = rowMask[r] and bit.inv()
                colMask[c] = colMask[c] and bit.inv()
                boxMask[b] = boxMask[b] and bit.inv()
                if (cg >= 0) {
                    cageMask[cg] = cageMask[cg] and bit.inv()
                    cageSum[cg] -= d
                    cageEmptyCount[cg]++
                }

                if (stop) return true
                m = m and (m - 1)
            }
            return false
        }

        backtrack()
        return count
    }

    private fun targetGivensCount(mode: GameMode, difficulty: Difficulty, rng: Random): Int {
        return when (mode) {
            GameMode.CLASSIC_9X9 -> when (difficulty) {
                Difficulty.EASY -> rng.nextInt(38, 43)
                Difficulty.MEDIUM -> rng.nextInt(32, 36)
                Difficulty.HARD -> rng.nextInt(27, 31)
                Difficulty.EXPERT -> rng.nextInt(23, 27)
                Difficulty.DEVILISH -> rng.nextInt(19, 23)
            }
            GameMode.MINI_6X6 -> when (difficulty) {
                Difficulty.EASY -> rng.nextInt(18, 21)
                Difficulty.MEDIUM -> rng.nextInt(14, 17)
                Difficulty.HARD -> rng.nextInt(11, 14)
                Difficulty.EXPERT -> rng.nextInt(9, 11)
                Difficulty.DEVILISH -> rng.nextInt(7, 9)
            }
            GameMode.KILLER_9X9 -> 0
        }
    }

    private fun dateKeySeed(key: String): Long {
        var h = 1125899906842597L
        for (ch in key) {
            h = 31L * h + ch.code.toLong()
        }
        return h
    }
}
