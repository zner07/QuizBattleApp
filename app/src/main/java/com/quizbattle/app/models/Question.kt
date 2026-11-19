package com.quizbattle.app.models

/** A question has exactly four answers: A, B, C and D. */
const val ANSWER_COUNT = 4

/** Used as correctAnswerIndex when the user has not picked a correct answer yet. */
const val NO_ANSWER_SELECTED = -1

/**
 * One quiz question.
 *
 * answers        - always four texts: position 0 = A, 1 = B, 2 = C, 3 = D
 * correctAnswerIndex - position of the correct answer (0 to 3),
 *                  or NO_ANSWER_SELECTED (-1) if none is chosen yet
 */
data class Question(
    val id: Long = 0,
    val text: String = "",
    val answers: List<String> = List(ANSWER_COUNT) { "" },
    val correctAnswerIndex: Int = NO_ANSWER_SELECTED
) {
    companion object {
        /** An empty question with the given id, used by "+ Add Question". */
        fun blank(id: Long): Question = Question(id = id)
    }
}