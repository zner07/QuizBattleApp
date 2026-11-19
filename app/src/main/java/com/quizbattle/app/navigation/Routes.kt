package com.quizbattle.app.navigation

/**
 * The names of all screens in the app.
 * Using constants instead of typing the text everywhere avoids spelling mistakes.
 */
object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val MY_QUIZZES = "my_quizzes"
    const val CREATE_QUIZ = "create_quiz"

    // ----- Edit Quiz: a screen that needs to know WHICH quiz to edit -----

    /** The name of the argument that carries the quiz id. */
    const val ARG_QUIZ_ID = "quizId"

    private const val EDIT_QUIZ_BASE = "edit_quiz"

    /**
     * The route PATTERN, with a placeholder: "edit_quiz/{quizId}".
     * Used when registering the screen in the NavHost. Do not navigate to this directly.
     */
    const val EDIT_QUIZ = "$EDIT_QUIZ_BASE/{$ARG_QUIZ_ID}"

    /**
     * Builds the real destination for one quiz, for example editQuiz(3) gives "edit_quiz/3".
     * Used with navController.navigate(...).
     */
    fun editQuiz(quizId: Long): String = "$EDIT_QUIZ_BASE/$quizId"
}