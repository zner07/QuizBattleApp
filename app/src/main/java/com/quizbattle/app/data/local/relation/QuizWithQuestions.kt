package com.quizbattle.app.data.local.relation

import androidx.room.Embedded
import androidx.room.Relation
import com.quizbattle.app.data.local.entity.QuestionEntity
import com.quizbattle.app.data.local.entity.QuizEntity

/**
 * A quiz together with all of its questions, loaded in one query.
 * Room does not guarantee the order of [questions], so sort them by
 * QuestionEntity.position when converting to the UI model.
 */
data class QuizWithQuestions(
    @Embedded
    val quiz: QuizEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "quizId"
    )
    val questions: List<QuestionEntity>
)