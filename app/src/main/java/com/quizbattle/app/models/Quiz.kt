package com.quizbattle.app.models

/**
 * A full quiz: a title and its list of questions.
 * id is 0 for a quiz that has not been saved yet.
 */
data class Quiz(
    val id: Long = 0,
    val title: String = "",
    val questions: List<Question> = emptyList()
)