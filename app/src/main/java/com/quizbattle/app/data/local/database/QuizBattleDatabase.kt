package com.quizbattle.app.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.quizbattle.app.data.local.dao.QuizDao
import com.quizbattle.app.data.local.entity.QuestionEntity
import com.quizbattle.app.data.local.entity.QuizEntity

/**
 * The app's Room database: two tables (quizzes and questions) and one DAO.
 * Room generates the implementation of this class at build time.
 */
@Database(
    entities = [
        QuizEntity::class,
        QuestionEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class QuizBattleDatabase : RoomDatabase() {
    abstract fun quizDao(): QuizDao
}