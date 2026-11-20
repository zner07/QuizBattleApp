package com.quizbattle.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * One row of the "questions" table: a single question belonging to a quiz.
 *
 * quizId   - the quiz this question belongs to. Deleting that quiz also deletes
 *            all of its questions (CASCADE).
 * position - the question's order inside its quiz (0 = first).
 * answer1..answer4 - the four answers A, B, C and D.
 * correctAnswerIndex - which answer is correct: 0 = A, 1 = B, 2 = C, 3 = D.
 */
@Entity(
    tableName = "questions",
    foreignKeys = [
        ForeignKey(
            entity = QuizEntity::class,
            parentColumns = ["id"],
            childColumns = ["quizId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["quizId"])]
)
data class QuestionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val quizId: Long,
    val position: Int,
    val text: String,
    val answer1: String,
    val answer2: String,
    val answer3: String,
    val answer4: String,
    val correctAnswerIndex: Int
)