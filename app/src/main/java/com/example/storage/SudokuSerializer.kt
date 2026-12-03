package com.example.storage

import com.example.engine.Difficulty
import com.example.engine.GameMode
import com.example.engine.KillerCage
import com.example.engine.MoveRecord
import com.example.engine.SudokuPuzzle
import org.json.JSONArray
import org.json.JSONObject

data class ActiveGameSnapshot(
    val puzzle: SudokuPuzzle,
    val currentValues: IntArray,
    val notes: IntArray,
    val undoStack: List<MoveRecord>,
    val redoStack: List<MoveRecord>,
    val elapsedSeconds: Long,
    val mistakes: Int,
    val maxMistakes: Int,
    val hintsUsed: Int,
    val updatedAt: Long
)

object SudokuSerializer {

    fun intArrayToCsv(arr: IntArray): String = arr.joinToString(",")

    fun csvToIntArray(csv: String, expectedSize: Int): IntArray {
        if (csv.isBlank()) return IntArray(expectedSize)
        val parts = csv.split(",")
        return IntArray(expectedSize) { idx ->
            parts.getOrNull(idx)?.toIntOrNull() ?: 0
        }
    }

    fun cagesToJson(cages: List<KillerCage>): String {
        val arr = JSONArray()
        for (cage in cages) {
            val obj = JSONObject()
            obj.put("id", cage.id)
            obj.put("sum", cage.sum)
            val cellsArr = JSONArray()
            cage.cells.forEach { cellsArr.put(it) }
            obj.put("cells", cellsArr)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun jsonToCages(json: String): List<KillerCage> {
        if (json.isBlank()) return emptyList()
        val arr = JSONArray(json)
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val cellsArr = obj.getJSONArray("cells")
                val cells = buildList {
                    for (j in 0 until cellsArr.length()) {
                        add(cellsArr.getInt(j))
                    }
                }
                add(
                    KillerCage(
                        id = obj.getInt("id"),
                        cells = cells,
                        sum = obj.getInt("sum")
                    )
                )
            }
        }
    }

    fun movesToJson(moves: List<MoveRecord>): String {
        val arr = JSONArray()
        for (m in moves) {
            val obj = JSONObject()
            obj.put("cell", m.cellIndex)
            obj.put("oldV", m.oldValue)
            obj.put("newV", m.newValue)
            obj.put("oldN", m.oldNotes)
            obj.put("newN", m.newNotes)
            val peersObj = JSONObject()
            m.clearedPeerNotes.forEach { (k, v) ->
                peersObj.put(k.toString(), v)
            }
            obj.put("peers", peersObj)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun jsonToMoves(json: String): List<MoveRecord> {
        if (json.isBlank()) return emptyList()
        val arr = JSONArray(json)
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val peersObj = obj.optJSONObject("peers")
                val peers = mutableMapOf<Int, Int>()
                if (peersObj != null) {
                    val keys = peersObj.keys()
                    while (keys.hasNext()) {
                        val key = keys.next()
                        key.toIntOrNull()?.let { idx ->
                            peers[idx] = peersObj.getInt(key)
                        }
                    }
                }
                add(
                    MoveRecord(
                        cellIndex = obj.getInt("cell"),
                        oldValue = obj.getInt("oldV"),
                        newValue = obj.getInt("newV"),
                        oldNotes = obj.getInt("oldN"),
                        newNotes = obj.getInt("newN"),
                        clearedPeerNotes = peers
                    )
                )
            }
        }
    }

    fun toEntity(snapshot: ActiveGameSnapshot): SavedGameEntity {
        val p = snapshot.puzzle
        return SavedGameEntity(
            id = 1,
            modeName = p.mode.name,
            difficultyName = p.difficulty.name,
            isDaily = p.isDaily,
            dailyDateKey = p.dailyDateKey,
            givensCsv = intArrayToCsv(p.givens),
            solutionCsv = intArrayToCsv(p.solution),
            currentValuesCsv = intArrayToCsv(snapshot.currentValues),
            notesCsv = intArrayToCsv(snapshot.notes),
            cagesJson = cagesToJson(p.cages),
            undoStackJson = movesToJson(snapshot.undoStack),
            redoStackJson = movesToJson(snapshot.redoStack),
            elapsedSeconds = snapshot.elapsedSeconds,
            mistakes = snapshot.mistakes,
            maxMistakes = snapshot.maxMistakes,
            hintsUsed = snapshot.hintsUsed,
            maxHints = p.maxHints,
            updatedAt = snapshot.updatedAt
        )
    }

    fun fromEntity(entity: SavedGameEntity): ActiveGameSnapshot {
        val mode = runCatching { GameMode.valueOf(entity.modeName) }.getOrDefault(GameMode.CLASSIC_9X9)
        val difficulty = runCatching { Difficulty.valueOf(entity.difficultyName) }.getOrDefault(Difficulty.EASY)
        val total = mode.gridSize * mode.gridSize
        val puzzle = SudokuPuzzle(
            mode = mode,
            difficulty = difficulty,
            givens = csvToIntArray(entity.givensCsv, total),
            solution = csvToIntArray(entity.solutionCsv, total),
            cages = jsonToCages(entity.cagesJson),
            isDaily = entity.isDaily,
            dailyDateKey = entity.dailyDateKey
        )
        return ActiveGameSnapshot(
            puzzle = puzzle,
            currentValues = csvToIntArray(entity.currentValuesCsv, total),
            notes = csvToIntArray(entity.notesCsv, total),
            undoStack = jsonToMoves(entity.undoStackJson),
            redoStack = jsonToMoves(entity.redoStackJson),
            elapsedSeconds = entity.elapsedSeconds,
            mistakes = entity.mistakes,
            maxMistakes = entity.maxMistakes,
            hintsUsed = entity.hintsUsed,
            updatedAt = entity.updatedAt
        )
    }
}
