package com.quizbattle.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.quizbattle.app.data.local.dao.GameHistoryDao
import com.quizbattle.app.data.local.dao.QuizDao
import com.quizbattle.app.data.local.entity.GameHistoryEntity
import com.quizbattle.app.data.local.entity.QuestionEntity
import com.quizbattle.app.data.local.entity.QuizEntity

@Database(
    entities = [
        QuizEntity::class,
        QuestionEntity::class,
        GameHistoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class QuizBattleDatabase : RoomDatabase() {
    abstract fun quizDao(): QuizDao
    abstract fun gameHistoryDao(): GameHistoryDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS game_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        sessionId TEXT NOT NULL,
                        quizTitle TEXT NOT NULL,
                        playedAtMillis INTEGER NOT NULL,
                        playerName TEXT NOT NULL,
                        correctCount INTEGER NOT NULL,
                        totalQuestions INTEGER NOT NULL,
                        scorePercent INTEGER NOT NULL,
                        modeLabel TEXT NOT NULL,
                        rank INTEGER,
                        scorePoints INTEGER NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS index_game_history_sessionId_playerName ON game_history(sessionId, playerName)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS index_game_history_playedAtMillis ON game_history(playedAtMillis)"
                )
            }
        }
    }
}
