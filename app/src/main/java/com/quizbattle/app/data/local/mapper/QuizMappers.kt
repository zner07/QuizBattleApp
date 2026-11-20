package com.quizbattle.app.data.local.mapper

import com.quizbattle.app.data.local.entity.QuestionEntity
import com.quizbattle.app.data.local.relation.QuizWithQuestions
import com.quizbattle.app.models.Question
import com.quizbattle.app.models.Quiz

/**
 * Converts database classes into the UI models used by the screens.
 *
 * Target models (com.quizbattle.app.models):
 *   Question(id: Long, text: String, answers: List<String>, correctAnswerIndex: Int)
 *   Quiz(id: Long, title: String, questions: List<Question>)
 */

/** Turns one question row into a Question. The four answer columns become a list of four. */
fun QuestionEntity.toQuestion(): Question {
    return Question(
        id = id,
        text = text,
        answers = listOf(answer1, answer2, answer3, answer4),
        correctAnswerIndex = correctAnswerIndex
    )
}

/** Turns a quiz row plus its question rows into a Quiz, with the questions in order. */
fun QuizWithQuestions.toQuiz(): Quiz {
    return Quiz(
        id = quiz.id,
        title = quiz.title,
        questions = questions
            .sortedBy { it.position }
            .map { it.toQuestion() }
    )
}