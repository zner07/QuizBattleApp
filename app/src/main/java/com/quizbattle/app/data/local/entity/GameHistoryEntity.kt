package com.quizbattle.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "game_history",
    indices = [
        Index(value = ["sessionId", "playerName"], unique = true),
        Index(value = ["playedAtMillis"])
    ]
)
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val sessionId: String,
    val quizTitle: String,
    val playedAtMillis: Long,
    val playerName: String,
    val correctCount: Int,
    val totalQuestions: Int,
    val scorePercent: Int,
    val modeLabel: String,
    val rank: Int?,
    val scorePoints: Int
)
