package com.example.storage

import com.example.engine.Difficulty
import com.example.engine.GameMode
import com.example.engine.SudokuGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

enum class AchievementId {
    FIRST_WIN,
    NO_MISTAKES,
    NO_HINTS,
    SPEED_DEMON,
    TEN_WINS,
    STREAK_3,
    STREAK_7,
    KILLER_MASTER,
    DEVILISH_CONQUEROR,
    DAILY_HERO
}

data class GameCompletionResult(
    val starsEarned: Int,
    val newlyUnlockedAchievements: List<AchievementId>,
    val isNewBestTime: Boolean
)

class SudokuRepository(
    private val dao: SudokuDao,
    val preferences: SettingsPreferences
) {
    val savedGameFlow: Flow<ActiveGameSnapshot?> = dao.observeSavedGame().map { entity ->
        entity?.let { SudokuSerializer.fromEntity(it) }
    }

    val historyFlow: Flow<List<GameHistoryEntity>> = dao.observeAllHistory()
    val dailyChallengesFlow: Flow<List<DailyChallengeEntity>> = dao.observeDailyChallenges()
    val achievementsFlow: Flow<List<AchievementEntity>> = dao.observeAchievements()

    fun observeTodayDailyStatus(): Flow<DailyChallengeEntity?> {
        return dao.observeDailyByDate(SudokuGenerator.todayDateKey())
    }

    suspend fun saveActiveGame(snapshot: ActiveGameSnapshot) {
        dao.upsertSavedGame(SudokuSerializer.toEntity(snapshot))
    }

    suspend fun clearSavedGame() {
        dao.clearSavedGame()
    }

    suspend fun hasActiveSavedGame(): Boolean = dao.getSavedGameOnce() != null

    suspend fun recordGameFinished(
        mode: GameMode,
        difficulty: Difficulty,
        durationSeconds: Long,
        mistakes: Int,
        hintsUsed: Int,
        won: Boolean,
        isDaily: Boolean,
        dailyDateKey: String?
    ): GameCompletionResult {
        dao.clearSavedGame()
        val today = dailyDateKey ?: SudokuGenerator.todayDateKey()
        val yesterday = yesterdayDateKey()

        val previousHistory = dao.observeAllHistory().first()
        val previousBest = previousHistory
            .filter { it.won && it.modeName == mode.name && it.difficultyName == difficulty.name }
            .minOfOrNull { it.durationSeconds }
        val isNewBest = won && (previousBest == null || durationSeconds < previousBest)

        var starsEarned = 0
        if (won) {
            starsEarned = difficulty.starsReward
            if (mistakes == 0) starsEarned += 1
            if (isDaily) starsEarned += 2
        }

        dao.insertHistory(
            GameHistoryEntity(
                modeName = mode.name,
                difficultyName = difficulty.name,
                durationSeconds = durationSeconds,
                mistakes = mistakes,
                hintsUsed = hintsUsed,
                won = won,
                isDaily = isDaily,
                dateKey = today,
                starsEarned = starsEarned,
                timestamp = System.currentTimeMillis()
            )
        )

        if (won) {
            if (isDaily) {
                dao.upsertDailyChallenge(
                    DailyChallengeEntity(
                        dateKey = today,
                        modeName = mode.name,
                        difficultyName = difficulty.name,
                        completed = true,
                        durationSeconds = durationSeconds,
                        starsEarned = starsEarned,
                        completedAt = System.currentTimeMillis()
                    )
                )
            }
            preferences.recordStreakAndStars(today, yesterday, starsEarned)
        }

        val currentSettings = preferences.settingsFlow.first()
        val existingAchievements = dao.getAchievementIdsOnce().toSet()
        val totalWinsAfter = previousHistory.count { it.won } + if (won) 1 else 0
        val newlyUnlocked = mutableListOf<AchievementId>()

        if (won) {
            fun check(id: AchievementId, condition: Boolean) {
                if (condition && id.name !in existingAchievements) {
                    newlyUnlocked.add(id)
                }
            }
            check(AchievementId.FIRST_WIN, totalWinsAfter >= 1)
            check(AchievementId.NO_MISTAKES, mistakes == 0)
            check(AchievementId.NO_HINTS, hintsUsed == 0)
            check(AchievementId.SPEED_DEMON, (mode == GameMode.MINI_6X6 && durationSeconds <= 90) || (mode != GameMode.MINI_6X6 && durationSeconds <= 240))
            check(AchievementId.TEN_WINS, totalWinsAfter >= 10)
            check(AchievementId.STREAK_3, currentSettings.currentStreak >= 3)
            check(AchievementId.STREAK_7, currentSettings.currentStreak >= 7)
            check(AchievementId.KILLER_MASTER, mode == GameMode.KILLER_9X9)
            check(AchievementId.DEVILISH_CONQUEROR, difficulty == Difficulty.DEVILISH)
            check(AchievementId.DAILY_HERO, isDaily)

            if (newlyUnlocked.isNotEmpty()) {
                val now = System.currentTimeMillis()
                dao.insertAchievements(newlyUnlocked.map { AchievementEntity(it.name, now) })
            }
        }

        return GameCompletionResult(
            starsEarned = starsEarned,
            newlyUnlockedAchievements = newlyUnlocked,
            isNewBestTime = isNewBest
        )
    }

    suspend fun resetAllStats() {
        dao.clearHistory()
        dao.clearDailyChallenges()
        dao.clearAchievements()
        preferences.resetProgressStats()
    }

    private fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }
}
