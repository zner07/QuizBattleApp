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

    // ----- Single Player -----

    /**
     * The default value of the optional quiz id: it means "no quiz is preselected".
     * Real quiz ids are never negative, so this can never match a saved quiz.
     */
    const val NO_QUIZ_SELECTED = -1L

    private const val SINGLE_PLAYER_SETUP_BASE = "single_player_setup"

    /**
     * The route PATTERN of the setup screen, with an OPTIONAL argument:
     * "single_player_setup?quizId={quizId}".
     * Used when registering the screen in the NavHost. Do not navigate to this directly.
     */
    const val SINGLE_PLAYER_SETUP = "$SINGLE_PLAYER_SETUP_BASE?$ARG_QUIZ_ID={$ARG_QUIZ_ID}"

    /**
     * Builds the real destination for the setup screen.
     * singlePlayerSetup() gives "single_player_setup" (no quiz preselected),
     * singlePlayerSetup(3) gives "single_player_setup?quizId=3".
     * Used with navController.navigate(...).
     */
    fun singlePlayerSetup(quizId: Long? = null): String {
        return if (quizId == null) {
            SINGLE_PLAYER_SETUP_BASE
        } else {
            "$SINGLE_PLAYER_SETUP_BASE?$ARG_QUIZ_ID=$quizId"
        }
    }

    /** The game itself. It needs no argument: the active game lives in SinglePlayerViewModel. */
    const val SINGLE_PLAYER_GAME = "single_player_game"

    /** The results of the finished game. Also needs no argument. */
    const val SINGLE_PLAYER_RESULTS = "single_player_results"
}