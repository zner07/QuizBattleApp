
package com.quizbattle.app.models

/** A quiz must contain at least this many questions. */
const val MIN_QUESTION_COUNT = 1

/** The exact messages shown in the UI. */
object ValidationMessages {
    const val TITLE_REQUIRED = "Quiz title is required."
    const val QUESTION_TEXT_REQUIRED = "Question text is required."
    const val ANSWERS_REQUIRED = "All four answers are required."
    const val CORRECT_ANSWER_REQUIRED = "Select the correct answer."
    const val NO_QUESTIONS = "Add at least one question."
    const val FIX_BEFORE_SAVING = "Fix the highlighted fields before saving."
}

data class QuestionErrors(
    val questionTextError: String? = null,
    val answersError: String? = null,
    val emptyAnswerIndexes: Set<Int> = emptySet(),
    val correctAnswerError: String? = null
) {
    val hasErrors: Boolean
        get() = questionTextError != null ||
                answersError != null ||
                correctAnswerError != null
}

data class QuizErrors(
    val titleError: String? = null,
    val questionCountError: String? = null,
    val questionErrors: List<QuestionErrors> = emptyList()
) {
    val hasErrors: Boolean
        get() = titleError != null ||
                questionCountError != null ||
                questionErrors.any { it.hasErrors }
}

/** Checks one question and returns what is wrong with it. */
fun validateQuestion(question: Question): QuestionErrors {
    val questionTextError =
        if (question.text.isBlank()) ValidationMessages.QUESTION_TEXT_REQUIRED else null

    val emptyAnswerIndexes = (0 until ANSWER_COUNT)
        .filter { index -> question.answers.getOrNull(index).isNullOrBlank() }
        .toSet()

    val hasWrongAnswerCount = question.answers.size != ANSWER_COUNT

    val answersError =
        if (emptyAnswerIndexes.isNotEmpty() || hasWrongAnswerCount) {
            ValidationMessages.ANSWERS_REQUIRED
        } else {
            null
        }

    val correctAnswerError =
        if (question.correctAnswerIndex !in 0 until ANSWER_COUNT) {
            ValidationMessages.CORRECT_ANSWER_REQUIRED
        } else {
            null
        }

    return QuestionErrors(
        questionTextError = questionTextError,
        answersError = answersError,
        emptyAnswerIndexes = emptyAnswerIndexes,
        correctAnswerError = correctAnswerError
    )
}

/** Checks a whole quiz: its title, how many questions it has, and every question. */
fun validateQuiz(quiz: Quiz): QuizErrors {
    val titleError =
        if (quiz.title.isBlank()) ValidationMessages.TITLE_REQUIRED else null

    val questionCountError =
        if (quiz.questions.size < MIN_QUESTION_COUNT) ValidationMessages.NO_QUESTIONS else null

    return QuizErrors(
        titleError = titleError,
        questionCountError = questionCountError,
        questionErrors = quiz.questions.map { validateQuestion(it) }
    )
}
