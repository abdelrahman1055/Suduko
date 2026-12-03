package com.example.engine

object SudokuHintEngine {

    fun computeCandidates(
        board: IntArray,
        size: Int,
        boxRows: Int,
        boxCols: Int,
        cages: List<KillerCage> = emptyList()
    ): Array<Int> {
        val fullMask = (1 shl (size + 1)) - 2
        val candidates = Array(size * size) { 0 }
        val cellToCage = IntArray(size * size) { -1 }
        cages.forEachIndexed { idx, cage ->
            cage.cells.forEach { cellToCage[it] = idx }
        }

        for (i in board.indices) {
            if (board[i] != 0) continue
            val r = i / size
            val c = i % size
            var used = 0

            for (col in 0 until size) {
                val v = board[r * size + col]
                if (v != 0) used = used or (1 shl v)
            }
            for (row in 0 until size) {
                val v = board[row * size + c]
                if (v != 0) used = used or (1 shl v)
            }
            val startR = (r / boxRows) * boxRows
            val startC = (c / boxCols) * boxCols
            for (dr in 0 until boxRows) {
                for (dc in 0 until boxCols) {
                    val v = board[(startR + dr) * size + (startC + dc)]
                    if (v != 0) used = used or (1 shl v)
                }
            }

            val cgIdx = cellToCage[i]
            if (cgIdx >= 0) {
                val cage = cages[cgIdx]
                var filledSum = 0
                var emptyCount = 0
                for (cell in cage.cells) {
                    val v = board[cell]
                    if (v != 0) {
                        used = used or (1 shl v)
                        filledSum += v
                    } else {
                        emptyCount++
                    }
                }
                var avail = fullMask and used.inv()
                if (emptyCount == 1) {
                    val needed = cage.sum - filledSum
                    avail = if (needed in 1..size) avail and (1 shl needed) else 0
                }
                candidates[i] = avail
            } else {
                candidates[i] = fullMask and used.inv()
            }
        }
        return candidates
    }

    fun findNextHint(
        puzzle: SudokuPuzzle,
        currentBoard: IntArray
    ): HintResult? {
        val size = puzzle.size
        val boxR = puzzle.boxRows
        val boxC = puzzle.boxCols

        // 1. If there is an erroneous cell entered by the player, point it out first
        for (i in currentBoard.indices) {
            val v = currentBoard[i]
            if (v != 0 && v != puzzle.solution[i]) {
                return HintResult(
                    cellIndex = i,
                    value = puzzle.solution[i],
                    technique = HintTechnique.FIX_ERROR,
                    relatedCells = listOf(i)
                )
            }
        }

        // 2. Killer cage with exactly 1 empty cell
        for (cage in puzzle.cages) {
            val emptyCells = cage.cells.filter { currentBoard[it] == 0 }
            if (emptyCells.size == 1) {
                val target = emptyCells[0]
                return HintResult(
                    cellIndex = target,
                    value = puzzle.solution[target],
                    technique = HintTechnique.KILLER_CAGE_SINGLE,
                    relatedCells = cage.cells,
                    cageSum = cage.sum
                )
            }
        }

        val candidates = computeCandidates(currentBoard, size, boxR, boxC, puzzle.cages)

        // 3. Naked Single: only one possible digit in this cell
        for (i in currentBoard.indices) {
            if (currentBoard[i] == 0 && Integer.bitCount(candidates[i]) == 1) {
                val digit = Integer.numberOfTrailingZeros(candidates[i])
                if (digit == puzzle.solution[i]) {
                    return HintResult(
                        cellIndex = i,
                        value = digit,
                        technique = HintTechnique.NAKED_SINGLE,
                        relatedCells = peerCells(i, size, boxR, boxC)
                    )
                }
            }
        }

        // 4. Hidden Single in Box
        val boxesPerRow = size / boxC
        val boxesPerCol = size / boxR
        for (br in 0 until boxesPerCol) {
            for (bc in 0 until boxesPerRow) {
                val boxCells = buildList {
                    for (dr in 0 until boxR) {
                        for (dc in 0 until boxC) {
                            add((br * boxR + dr) * size + (bc * boxC + dc))
                        }
                    }
                }
                for (d in 1..size) {
                    val bit = 1 shl d
                    val matching = boxCells.filter { currentBoard[it] == 0 && (candidates[it] and bit) != 0 }
                    if (matching.size == 1) {
                        val target = matching[0]
                        if (d == puzzle.solution[target]) {
                            return HintResult(
                                cellIndex = target,
                                value = d,
                                technique = HintTechnique.HIDDEN_SINGLE_BOX,
                                relatedCells = boxCells
                            )
                        }
                    }
                }
            }
        }

        // 5. Hidden Single in Row
        for (r in 0 until size) {
            val rowCells = (0 until size).map { r * size + it }
            for (d in 1..size) {
                val bit = 1 shl d
                val matching = rowCells.filter { currentBoard[it] == 0 && (candidates[it] and bit) != 0 }
                if (matching.size == 1) {
                    val target = matching[0]
                    if (d == puzzle.solution[target]) {
                        return HintResult(
                            cellIndex = target,
                            value = d,
                            technique = HintTechnique.HIDDEN_SINGLE_ROW,
                            relatedCells = rowCells
                        )
                    }
                }
            }
        }

        // 6. Hidden Single in Column
        for (c in 0 until size) {
            val colCells = (0 until size).map { it * size + c }
            for (d in 1..size) {
                val bit = 1 shl d
                val matching = colCells.filter { currentBoard[it] == 0 && (candidates[it] and bit) != 0 }
                if (matching.size == 1) {
                    val target = matching[0]
                    if (d == puzzle.solution[target]) {
                        return HintResult(
                            cellIndex = target,
                            value = d,
                            technique = HintTechnique.HIDDEN_SINGLE_COL,
                            relatedCells = colCells
                        )
                    }
                }
            }
        }

        // 6b. Pointing Pairs (Locked Candidates in Box -> Row/Col elimination unlocking a Single)
        val pointingPairHint = findPointingPairHint(puzzle, currentBoard, candidates)
        if (pointingPairHint != null) return pointingPairHint

        // 7. Fallback: pick the most constrained empty cell and reveal via logical deduction
        var bestCell = -1
        var bestCount = Int.MAX_VALUE
        for (i in currentBoard.indices) {
            if (currentBoard[i] == 0) {
                val cnt = Integer.bitCount(candidates[i]).let { if (it == 0) size else it }
                if (cnt < bestCount) {
                    bestCount = cnt
                    bestCell = i
                }
            }
        }

        return if (bestCell != -1) {
            HintResult(
                cellIndex = bestCell,
                value = puzzle.solution[bestCell],
                technique = HintTechnique.LOGICAL_DEDUCTION,
                relatedCells = listOf(bestCell)
            )
        } else null
    }

    private fun findPointingPairHint(
        puzzle: SudokuPuzzle,
        currentBoard: IntArray,
        candidates: Array<Int>
    ): HintResult? {
        val size = puzzle.size
        val boxR = puzzle.boxRows
        val boxC = puzzle.boxCols
        val boxesPerRow = size / boxC
        val boxesPerCol = size / boxR

        for (br in 0 until boxesPerCol) {
            for (bc in 0 until boxesPerRow) {
                val boxCells = buildList {
                    for (dr in 0 until boxR) {
                        for (dc in 0 until boxC) {
                            add((br * boxR + dr) * size + (bc * boxC + dc))
                        }
                    }
                }
                for (d in 1..size) {
                    val bit = 1 shl d
                    val positions = boxCells.filter { currentBoard[it] == 0 && (candidates[it] and bit) != 0 }
                    if (positions.size !in 2..boxC.coerceAtLeast(boxR)) continue

                    // Check if all positions share the same row
                    val rows = positions.map { it / size }.distinct()
                    if (rows.size == 1) {
                        val row = rows[0]
                        val outsideElim = (0 until size)
                            .map { row * size + it }
                            .filter { it !in boxCells && currentBoard[it] == 0 && (candidates[it] and bit) != 0 }
                        if (outsideElim.isNotEmpty()) {
                            // Check if removing bit from outsideElim creates a Naked Single in that row
                            for (elimCell in outsideElim) {
                                val reduced = candidates[elimCell] and bit.inv()
                                if (Integer.bitCount(reduced) == 1) {
                                    val digit = Integer.numberOfTrailingZeros(reduced)
                                    if (digit == puzzle.solution[elimCell]) {
                                        return HintResult(
                                            cellIndex = elimCell,
                                            value = digit,
                                            technique = HintTechnique.POINTING_PAIR,
                                            relatedCells = positions,
                                            secondaryCells = listOf(elimCell),
                                            cageSum = d
                                        )
                                    }
                                }
                            }
                            // Even if not an immediate naked single, guide the most constrained affected cell
                            val target = outsideElim.minByOrNull { Integer.bitCount(candidates[it]) } ?: outsideElim.first()
                            return HintResult(
                                cellIndex = target,
                                value = puzzle.solution[target],
                                technique = HintTechnique.POINTING_PAIR,
                                relatedCells = positions,
                                secondaryCells = outsideElim,
                                cageSum = d
                            )
                        }
                    }

                    // Check if all positions share the same column
                    val cols = positions.map { it % size }.distinct()
                    if (cols.size == 1) {
                        val col = cols[0]
                        val outsideElim = (0 until size)
                            .map { it * size + col }
                            .filter { it !in boxCells && currentBoard[it] == 0 && (candidates[it] and bit) != 0 }
                        if (outsideElim.isNotEmpty()) {
                            for (elimCell in outsideElim) {
                                val reduced = candidates[elimCell] and bit.inv()
                                if (Integer.bitCount(reduced) == 1) {
                                    val digit = Integer.numberOfTrailingZeros(reduced)
                                    if (digit == puzzle.solution[elimCell]) {
                                        return HintResult(
                                            cellIndex = elimCell,
                                            value = digit,
                                            technique = HintTechnique.POINTING_PAIR,
                                            relatedCells = positions,
                                            secondaryCells = listOf(elimCell),
                                            cageSum = d
                                        )
                                    }
                                }
                            }
                            val target = outsideElim.minByOrNull { Integer.bitCount(candidates[it]) } ?: outsideElim.first()
                            return HintResult(
                                cellIndex = target,
                                value = puzzle.solution[target],
                                technique = HintTechnique.POINTING_PAIR,
                                relatedCells = positions,
                                secondaryCells = outsideElim,
                                cageSum = d
                            )
                        }
                    }
                }
            }
        }
        return null
    }

    fun peerCells(index: Int, size: Int, boxRows: Int, boxCols: Int): List<Int> {
        val r = index / size
        val c = index % size
        val peers = LinkedHashSet<Int>()
        for (col in 0 until size) peers.add(r * size + col)
        for (row in 0 until size) peers.add(row * size + c)
        val startR = (r / boxRows) * boxRows
        val startC = (c / boxCols) * boxCols
        for (dr in 0 until boxRows) {
            for (dc in 0 until boxCols) {
                peers.add((startR + dr) * size + (startC + dc))
            }
        }
        peers.remove(index)
        return peers.toList()
    }

    fun hasConflict(
        board: IntArray,
        index: Int,
        size: Int,
        boxRows: Int,
        boxCols: Int,
        cages: List<KillerCage>
    ): Boolean {
        val value = board[index]
        if (value == 0) return false
        for (peer in peerCells(index, size, boxRows, boxCols)) {
            if (board[peer] == value) return true
        }
        for (cage in cages) {
            if (index in cage.cells) {
                if (cage.cells.any { it != index && board[it] == value }) return true
                if (cage.cells.all { board[it] != 0 } && cage.cells.sumOf { board[it] } != cage.sum) {
                    return true
                }
                break
            }
        }
        return false
    }
}
