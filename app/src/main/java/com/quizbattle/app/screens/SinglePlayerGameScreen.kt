package com.quizbattle.app.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.quizbattle.app.components.AnswerOption
import com.quizbattle.app.components.AnswerOptionState
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.components.OutlinedAppButton
import com.quizbattle.app.components.PrimaryButton
import com.quizbattle.app.models.ANSWER_COUNT
import com.quizbattle.app.models.GameSession
import com.quizbattle.app.models.NO_ANSWER_SELECTED
import com.quizbattle.app.models.Question
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.ErrorContainer
import com.quizbattle.app.ui.theme.ErrorRed
import com.quizbattle.app.ui.theme.Mint
import com.quizbattle.app.ui.theme.QuizBattleTheme

/**
 * Single Player gameplay screen (blueprint slide 18, adapted for one player).
 * It shows one question of the active game with four answers A to D.
 *
 * The screen contains no game rules. It draws the [session] it is given and reports
 * taps through callbacks. It never changes the saved quiz.
 *
 * @param session           the active game (a snapshot of the chosen questions)
 * @param onAnswerSelected  called with the tapped answer index (0 = A ... 3 = D),
 *                          only while the current question is still unanswered
 * @param onNextClick       called when "Next Question" is tapped (not on the last question)
 * @param onSeeResultsClick called when "See Results" is tapped (on the last question)
 * @param onLeaveConfirmed  called when the player confirms leaving the game
 */
@Composable
fun SinglePlayerGameScreen(
    session: GameSession,
    onAnswerSelected: (Int) -> Unit,
    onNextClick: () -> Unit,
    onSeeResultsClick: () -> Unit,
    onLeaveConfirmed: () -> Unit
) {
    // Remembered across Activity recreation, so an open dialog does not vanish.
    var showLeaveDialog by rememberSaveable { mutableStateOf(false) }

    // Back (button or gesture) asks first instead of leaving at once.
    BackHandler { showLeaveDialog = true }

    val question = session.currentQuestion
    val selectedIndex = session.selectedAnswerIndex
    val correctIndex = question.correctAnswerIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AppTopBar(
            title = "Question ${session.currentQuestionNumber} / ${session.totalQuestions}",
            onBackClick = { showLeaveDialog = true }
        )

        // The scrolling part: long questions or answers never push the button off screen.
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            QuestionCard(text = question.text)

            for (index in 0 until ANSWER_COUNT) {
                AnswerOption(
                    label = answerLetter(index),
                    text = question.answers.getOrElse(index) { "" },
                    // Double safety: ignored here if already answered (GameSession ignores it too).
                    onClick = { if (!session.isAnswered) onAnswerSelected(index) },
                    state = optionStateFor(index, selectedIndex, correctIndex),
                    // After the first selection every row is locked.
                    enabled = !session.isAnswered
                )
            }
        }

        // Feedback and the Next / See Results button stay pinned at the bottom.
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (session.isAnswered) {
                FeedbackBanner(
                    isCorrect = session.isCurrentAnswerCorrect,
                    correctLetter = if (correctIndex in 0 until ANSWER_COUNT) {
                        answerLetter(correctIndex)
                    } else {
                        null
                    }
                )
            }

            PrimaryButton(
                text = if (session.isLastQuestion) "See Results" else "Next Question",
                onClick = {
                    if (session.isLastQuestion) onSeeResultsClick() else onNextClick()
                },
                enabled = session.isAnswered,
                containerColor = Coral,
                contentColor = CharcoalGreen,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    if (showLeaveDialog) {
        LeaveQuizDialog(
            onKeepPlaying = { showLeaveDialog = false },
            onLeave = {
                showLeaveDialog = false
                onLeaveConfirmed()
            }
        )
    }
}

/** The white question card with a Deep Teal border (blueprint slide 18). */
@Composable
private fun QuestionCard(text: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.5.dp, DeepTeal)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            color = CharcoalGreen,
            modifier = Modifier.padding(16.dp)
        )
    }
}

/**
 * "Correct!" on Mint, or "Not quite. The correct answer is B." on light red.
 * It is a polite live region, so TalkBack reads it out when it appears.
 */
@Composable
private fun FeedbackBanner(
    isCorrect: Boolean,
    correctLetter: String?
) {
    val message = when {
        isCorrect -> "Correct!"
        correctLetter != null -> "Not quite. The correct answer is $correctLetter."
        else -> "Not quite."
    }

    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = if (isCorrect) DeepTeal else ErrorRed,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(if (isCorrect) Mint else ErrorContainer)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .semantics { liveRegion = LiveRegionMode.Polite }
    )
}

/** Confirmation shown when the player presses Back or the top-bar back button. */
@Composable
private fun LeaveQuizDialog(
    onKeepPlaying: () -> Unit,
    onLeave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onKeepPlaying, // tapping outside or pressing Back keeps playing
        containerColor = CardWhite,
        shape = MaterialTheme.shapes.large,
        title = {
            Text(
                text = "Leave this quiz?",
                style = MaterialTheme.typography.titleMedium,
                color = CharcoalGreen
            )
        },
        text = {
            Text(
                text = "Your progress in this game will be lost. Your saved quiz is not changed.",
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalGreen
            )
        },
        dismissButton = {
            OutlinedAppButton(
                text = "Keep Playing",
                onClick = onKeepPlaying,
                height = 44.dp
            )
        },
        confirmButton = {
            PrimaryButton(
                text = "Leave",
                onClick = onLeave,
                containerColor = ErrorRed,
                contentColor = CardWhite,
                height = 44.dp
            )
        }
    )
}

// ---------- Small helper functions (display logic only, no game rules) ----------

/** 0 -> "A", 1 -> "B", 2 -> "C", 3 -> "D" */
private fun answerLetter(index: Int): String {
    return ('A' + index).toString()
}

/**
 * How one answer row should look.
 * Before an answer: every row is Default.
 * After an answer: the picked row is SelectedCorrect or SelectedWrong, and the correct
 * row is revealed (CorrectRevealed) if the player picked a different one.
 */
private fun optionStateFor(
    optionIndex: Int,
    selectedIndex: Int,
    correctIndex: Int
): AnswerOptionState {
    if (selectedIndex == NO_ANSWER_SELECTED) return AnswerOptionState.Default

    return when {
        optionIndex == selectedIndex && optionIndex == correctIndex -> AnswerOptionState.SelectedCorrect
        optionIndex == selectedIndex -> AnswerOptionState.SelectedWrong
        optionIndex == correctIndex -> AnswerOptionState.CorrectRevealed
        else -> AnswerOptionState.Default
    }
}

// ---------- Previews: sample data lives ONLY here, never in the running app ----------

private fun previewSession(
    currentIndex: Int,
    selectedAnswerIndex: Int,
    totalQuestions: Int = 10
): GameSession {
    val question = Question(
        id = 1,
        text = "Which gas do plants absorb from the air?",
        answers = listOf("Oxygen", "Carbon dioxide", "Nitrogen", "Helium"),
        correctAnswerIndex = 1 // B
    )
    return GameSession(
        quizId = 1,
        quizTitle = "Science Basics",
        questions = List(totalQuestions) { index -> question.copy(id = (index + 1).toLong()) },
        currentIndex = currentIndex,
        selectedAnswerIndex = selectedAnswerIndex
    )
}

// Question 3 / 10, not answered yet: all rows tappable, Next Question disabled.
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GameUnansweredPreview() {
    QuizBattleTheme {
        SinglePlayerGameScreen(
            session = previewSession(currentIndex = 2, selectedAnswerIndex = NO_ANSWER_SELECTED),
            onAnswerSelected = { },
            onNextClick = { },
            onSeeResultsClick = { },
            onLeaveConfirmed = { }
        )
    }
}

// Correct pick (B): Mint row and "Correct!".
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GameCorrectPreview() {
    QuizBattleTheme {
        SinglePlayerGameScreen(
            session = previewSession(currentIndex = 2, selectedAnswerIndex = 1),
            onAnswerSelected = { },
            onNextClick = { },
            onSeeResultsClick = { },
            onLeaveConfirmed = { }
        )
    }
}

// Wrong pick (C) on the LAST question: red row, B revealed, and "See Results".
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GameWrongLastQuestionPreview() {
    QuizBattleTheme {
        SinglePlayerGameScreen(
            session = previewSession(currentIndex = 9, selectedAnswerIndex = 2),
            onAnswerSelected = { },
            onNextClick = { },
            onSeeResultsClick = { },
            onLeaveConfirmed = { }
        )
    }
}

// A playable 3-question game for Interactive mode. The real GameSession functions
// do the work, exactly as the ViewModel will.
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GameInteractivePreview() {
    QuizBattleTheme {
        var session by remember {
            mutableStateOf(
                previewSession(currentIndex = 0, selectedAnswerIndex = NO_ANSWER_SELECTED, totalQuestions = 3)
            )
        }
        SinglePlayerGameScreen(
            session = session,
            onAnswerSelected = { session = session.selectAnswer(it) },
            onNextClick = { session = session.nextQuestion() },
            onSeeResultsClick = { },
            onLeaveConfirmed = { }
        )
    }
}