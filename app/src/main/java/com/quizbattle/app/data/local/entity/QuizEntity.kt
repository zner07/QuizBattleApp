package com.quizbattle.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row of the "quizzes" table: a quiz's id and title.
 * The questions of a quiz are stored in a separate table (added in a later step).
 */
@Entity(tableName = "quizzes")
data class QuizEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String
)