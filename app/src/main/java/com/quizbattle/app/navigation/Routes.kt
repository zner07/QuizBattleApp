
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
    const val GAME_HISTORY = "game_history"

    // Edit Quiz
    const val ARG_QUIZ_ID = "quizId"

    private const val EDIT_QUIZ_BASE = "edit_quiz"
    const val EDIT_QUIZ = "$EDIT_QUIZ_BASE/{$ARG_QUIZ_ID}"

    fun editQuiz(quizId: Long): String = "$EDIT_QUIZ_BASE/$quizId"

    // Single Player
    const val NO_QUIZ_SELECTED = -1L

    private const val SINGLE_PLAYER_SETUP_BASE = "single_player_setup"

    const val SINGLE_PLAYER_SETUP =
        "$SINGLE_PLAYER_SETUP_BASE?$ARG_QUIZ_ID={$ARG_QUIZ_ID}"

    fun singlePlayerSetup(quizId: Long? = null): String {
        return if (quizId == null) {
            SINGLE_PLAYER_SETUP_BASE
        } else {
            "$SINGLE_PLAYER_SETUP_BASE?$ARG_QUIZ_ID=$quizId"
        }
    }

    const val SINGLE_PLAYER_GAME = "single_player_game"
    const val SINGLE_PLAYER_RESULTS = "single_player_results"

    // Multiplayer
    const val MULTIPLAYER_MENU = "multiplayer_menu"
    const val HOST_QUIZ = "host_quiz"
    const val HOST_LOBBY = "host_lobby"
    const val JOIN_GAME = "join_game"
    const val MULTIPLAYER_GAME = "multiplayer_game"
    const val MULTIPLAYER_RESULTS = "multiplayer_results"
    const val MULTIPLAYER_DEMO = "multiplayer_demo"
}
