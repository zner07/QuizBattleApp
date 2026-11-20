package com.quizbattle.app.viewmodel

import androidx.lifecycle.ViewModel
import com.quizbattle.app.models.GameSession
import com.quizbattle.app.models.Quiz
import com.quizbattle.app.models.startGameSession
import com.quizbattle.app.models.validateQuiz
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Holds the single-player game that is currently being played.
 * It survives things like dark-mode switches, so a game is not lost halfway.
 *
 * It has NO access to the database. Quizzes are handed in from outside, and the game
 * works on its own copy of the questions, so playing can never change a saved quiz.
 */
class SinglePlayerViewModel : ViewModel() {

    // null = no game is active (before the first game, or after clearGame()).
    private val _session = MutableStateFlow<GameSession?>(null)
    val session: StateFlow<GameSession?> = _session.asStateFlow()

    /**
     * Starts a new game from [quiz] with [questionCount] random questions
     * (for "All", pass the quiz's own question count).
     *
     * @return true if the game started. false if it could not start, in which case the
     *         current game (if any) is left untouched. That happens when the count is
     *         below 1, or the quiz is invalid: no title, no questions, a blank question
     *         or answer, or no correct answer selected.
     */
    fun startGame(quiz: Quiz, questionCount: Int): Boolean {
        if (questionCount < 1) return false

        // Saved quizzes always passed this check when they were saved, so this is a
        // safety net against bad data, such as a question with no correct answer.
        if (validateQuiz(quiz).hasErrors) return false

        val newSession = startGameSession(quiz, questionCount) ?: return false
        _session.value = newSession
        return true
    }

    /**
     * Records the player's answer for the current question.
     * Ignored if there is no game, the question is already answered, or the index
     * is not 0 to 3. An answer can never be changed after it has been selected.
     */
    fun selectAnswer(answerIndex: Int) {
        _session.update { current -> current?.selectAnswer(answerIndex) }
    }

    /**
     * Moves to the next question.
     * Ignored if there is no game, the current question is not answered yet,
     * or it is already the last question.
     */
    fun nextQuestion() {
        _session.update { current -> current?.nextQuestion() }
    }

    /** Throws the active game away, for example when the player leaves it or goes Home. */
    fun clearGame() {
        _session.value = null
    }
}