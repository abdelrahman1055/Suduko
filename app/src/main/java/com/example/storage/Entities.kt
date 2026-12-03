package com.example.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_games")
data class SavedGameEntity(
    @PrimaryKey val id: Int = 1,
    val modeName: String,
    val difficultyName: String,
    val isDaily: Boolean,
    val dailyDateKey: String?,
    val givensCsv: String,
    val solutionCsv: String,
    val currentValuesCsv: String,
    val notesCsv: String,
    val cagesJson: String,
    val undoStackJson: String,
    val redoStackJson: String,
    val elapsedSeconds: Long,
    val mistakes: Int,
    val maxMistakes: Int,
    val hintsUsed: Int,
    val maxHints: Int,
    val updatedAt: Long
)

@Entity(tableName = "game_history")
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val modeName: String,
    val difficultyName: String,
    val durationSeconds: Long,
    val mistakes: Int,
    val hintsUsed: Int,
    val won: Boolean,
    val isDaily: Boolean,
    val dateKey: String,
    val starsEarned: Int,
    val timestamp: Long
)

@Entity(tableName = "daily_challenges")
data class DailyChallengeEntity(
    @PrimaryKey val dateKey: String,
    val modeName: String,
    val difficultyName: String,
    val completed: Boolean,
    val durationSeconds: Long,
    val starsEarned: Int,
    val completedAt: Long
)

@Entity(tableName = "achievements")
data class AchievementEntity(
    @PrimaryKey val id: String,
    val unlockedAt: Long
)
