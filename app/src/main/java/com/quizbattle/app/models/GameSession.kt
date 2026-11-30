package com.quizbattle.app.models

import kotlin.math.roundToInt
import kotlin.random.Random
import java.util.UUID

/**
 * One single-player game in progress.
 *
 * It is a SNAPSHOT: it holds its own copies of the chosen questions and has no link
 * to the saved quiz or to the database. Playing a game can only produce new
 * GameSession objects; it can never change the saved quiz or its questions.
 *
 * currentIndex        - position of the question being shown (0 = first)
 * selectedAnswerIndex - the answer picked for the current question (0 = A ... 3 = D),
 *                       or NO_ANSWER_SELECTED (-1) while the question is unanswered
 * correctCount        - how many questions were answered correctly so far
 */
data class GameSession(
    val quizId: Long,
    val quizTitle: String,
    val questions: List<Question>,
    val sessionId: String = UUID.randomUUID().toString(),
    val currentIndex: Int = 0,
    val selectedAnswerIndex: Int = NO_ANSWER_SELECTED,
    val correctCount: Int = 0
) {
    init {
        // Safety checks: a game always has questions and a valid current position.
        require(questions.isNotEmpty()) { "A game needs at least one question." }
        require(currentIndex in questions.indices) { "currentIndex is outside the question list." }
    }

    /** How many questions this game has, e.g. the 10 in "Question 3 / 10". */
    val totalQuestions: Int
        get() = questions.size

    /** The number shown to the player, starting at 1, e.g. the 3 in "Question 3 / 10". */
    val currentQuestionNumber: Int
        get() = currentIndex + 1

    val currentQuestion: Question
        get() = questions[currentIndex]

    /** True once the player has picked an answer for the current question. */
    val isAnswered: Boolean
        get() = selectedAnswerIndex != NO_ANSWER_SELECTED

    val isLastQuestion: Boolean
        get() = currentIndex == questions.lastIndex

    /** True only if the current question is answered AND the pick was the correct answer. */
    val isCurrentAnswerCorrect: Boolean
        get() = isAnswered && selectedAnswerIndex == currentQuestion.correctAnswerIndex

    /** The game is over once the last question has been answered. */
    val isFinished: Boolean
        get() = isLastQuestion && isAnswered

    /** Score as a whole percentage, e.g. 4 correct out of 5 gives 80. */
    val scorePercent: Int
        get() = (correctCount * 100.0 / totalQuestions).roundToInt()

    /**
     * Records the player's answer and returns the updated game.
     * Ignored (returns the same game) if the question is already answered
     * or the index is not 0 to 3, so double taps cannot change an answer or the score.
     */
    fun selectAnswer(answerIndex: Int): GameSession {
        if (isAnswered) return this
        if (answerIndex !in 0 until ANSWER_COUNT) return this

        val isCorrect = answerIndex == currentQuestion.correctAnswerIndex
        return copy(
            selectedAnswerIndex = answerIndex,
            correctCount = if (isCorrect) correctCount + 1 else correctCount
        )
    }

    /**
     * Moves to the next question and returns the updated game.
     * Ignored if the current question is not answered yet or it is the last question.
     */
    fun nextQuestion(): GameSession {
        if (!isAnswered || isLastQuestion) return this

        return copy(
            currentIndex = currentIndex + 1,
            selectedAnswerIndex = NO_ANSWER_SELECTED
        )
    }
}

/**
 * Starts a new game from a saved quiz.
 *
 * - Picks [questionCount] RANDOM questions, in random order. If the count is larger than
 *   the quiz (for example 10 for a quiz with 8 questions) the whole quiz is used.
 *   For the "All" option, pass the quiz's own question count.
 * - Returns null if the quiz has no questions, so the caller can handle that case.
 * - The questions are copied, so the game never shares anything changeable with the saved quiz.
 *
 * [random] can be replaced in tests to get a predictable order.
 */
fun startGameSession(
    quiz: Quiz,
    questionCount: Int,
    random: Random = Random.Default
): GameSession? {
    if (quiz.questions.isEmpty()) return null

    val count = questionCount.coerceIn(1, quiz.questions.size)

    val chosenQuestions = quiz.questions
        .shuffled(random)
        .take(count)
        .map { question -> question.copy(answers = question.answers.toList()) }

    return GameSession(
        quizId = quiz.id,
        quizTitle = quiz.title,
        questions = chosenQuestions
    )
}
