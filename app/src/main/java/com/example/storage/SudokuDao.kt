package com.example.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SudokuDao {
    @Query("SELECT * FROM saved_games WHERE id = 1 LIMIT 1")
    fun observeSavedGame(): Flow<SavedGameEntity?>

    @Query("SELECT * FROM saved_games WHERE id = 1 LIMIT 1")
    suspend fun getSavedGameOnce(): SavedGameEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSavedGame(game: SavedGameEntity)

    @Query("DELETE FROM saved_games")
    suspend fun clearSavedGame()

    @Query("SELECT * FROM game_history ORDER BY timestamp DESC")
    fun observeAllHistory(): Flow<List<GameHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: GameHistoryEntity)

    @Query("DELETE FROM game_history")
    suspend fun clearHistory()

    @Query("SELECT * FROM daily_challenges ORDER BY dateKey DESC")
    fun observeDailyChallenges(): Flow<List<DailyChallengeEntity>>

    @Query("SELECT * FROM daily_challenges WHERE dateKey = :dateKey LIMIT 1")
    fun observeDailyByDate(dateKey: String): Flow<DailyChallengeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyChallenge(entry: DailyChallengeEntity)

    @Query("DELETE FROM daily_challenges")
    suspend fun clearDailyChallenges()

    @Query("SELECT * FROM achievements ORDER BY unlockedAt DESC")
    fun observeAchievements(): Flow<List<AchievementEntity>>

    @Query("SELECT id FROM achievements")
    suspend fun getAchievementIdsOnce(): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAchievements(items: List<AchievementEntity>)

    @Query("DELETE FROM achievements")
    suspend fun clearAchievements()
}
