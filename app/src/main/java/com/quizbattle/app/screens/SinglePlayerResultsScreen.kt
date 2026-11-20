package com.quizbattle.app.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.components.OutlinedAppButton
import com.quizbattle.app.components.PrimaryButton
import com.quizbattle.app.models.GameSession
import com.quizbattle.app.models.Question
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.Mint
import com.quizbattle.app.ui.theme.QuizBattleTheme
import com.quizbattle.app.ui.theme.WarmIvory

/**
 * Single Player results screen (blueprint slide 19, adapted for one player).
 * It shows the quiz title, the final score, the percentage and two actions.
 *
 * The screen only DISPLAYS values the finished [session] already holds. It calculates
 * nothing, starts no game, navigates nowhere and never touches the saved quiz.
 *
 * @param session           the finished game
 * @param onPlayAgainClick  called when "Play Again" is tapped (restart the same quiz)
 * @param onBackToHomeClick called when "Back to Home" is tapped. The top-bar back button
 *                          and the system Back do the same, so every way out is consistent.
 */
@Composable
fun SinglePlayerResultsScreen(
    session: GameSession,
    onPlayAgainClick: () -> Unit,
    onBackToHomeClick: () -> Unit
) {
    // System Back (button or gesture) behaves like the Back to Home button.
    BackHandler { onBackToHomeClick() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AppTopBar(title = "Final Results", onBackClick = onBackToHomeClick)

        // The scrolling part: a large font size or small screen never hides the buttons.
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            ScoreCard(
                quizTitle = session.quizTitle,
                correctCount = session.correctCount,
                totalQuestions = session.totalQuestions,
                scorePercent = session.scorePercent
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PrimaryButton(
                text = "Play Again",
                onClick = onPlayAgainClick,
                containerColor = Coral,
                contentColor = CharcoalGreen,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedAppButton(
                text = "Back to Home",
                onClick = onBackToHomeClick,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * The Deep Teal summary card: quiz title, score such as "8 / 10", percentage such as
 * "80%", and a plain sentence. Screen readers hear one clear sentence instead of the
 * separate pieces ("8 slash 10").
 */
@Composable
private fun ScoreCard(
    quizTitle: String,
    correctCount: Int,
    totalQuestions: Int,
    scorePercent: Int
) {
    val spokenSummary = "$quizTitle. You scored $correctCount out of $totalQuestions, " +
            "$scorePercent percent."

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = DeepTeal)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clearAndSetSemantics { contentDescription = spokenSummary }
                .padding(horizontal = 20.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = quizTitle,
                style = MaterialTheme.typography.titleMedium,
                color = Mint,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "$correctCount / $totalQuestions",
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                color = WarmIvory
            )

            Text(
                text = "$scorePercent%",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Coral
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = answeredSummary(correctCount, totalQuestions),
                style = MaterialTheme.typography.bodyMedium,
                color = Mint,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** "You answered 8 of 10 questions correctly." (and "1 question" for a one-question game) */
private fun answeredSummary(correctCount: Int, totalQuestions: Int): String {
    val noun = if (totalQuestions == 1) "question" else "questions"
    return "You answered $correctCount of $totalQuestions $noun correctly."
}

// ---------- Previews: sample data lives ONLY here, never in the running app ----------

private fun previewFinishedSession(
    title: String,
    totalQuestions: Int,
    correctCount: Int
): GameSession {
    val question = Question(
        id = 1,
        text = "Sample question",
        answers = listOf("Answer A", "Answer B", "Answer C", "Answer D"),
        correctAnswerIndex = 0
    )
    return GameSession(
        quizId = 1,
        quizTitle = title,
        questions = List(totalQuestions) { index -> question.copy(id = (index + 1).toLong()) },
        currentIndex = totalQuestions - 1, // on the last question...
        selectedAnswerIndex = 0,           // ...which has been answered
        correctCount = correctCount
    )
}

// High score: 9 of 10 is 90%.
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ResultsHighScorePreview() {
    QuizBattleTheme {
        SinglePlayerResultsScreen(
            session = previewFinishedSession("Science Basics", totalQuestions = 10, correctCount = 9),
            onPlayAgainClick = { },
            onBackToHomeClick = { }
        )
    }
}

// Lower score with a long title: 2 of 5 is 40%, and the title wraps.
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ResultsLowerScorePreview() {
    QuizBattleTheme {
        SinglePlayerResultsScreen(
            session = previewFinishedSession(
                title = "World History: Ancient Civilizations and Empires",
                totalQuestions = 5,
                correctCount = 2
            ),
            onPlayAgainClick = { },
            onBackToHomeClick = { }
        )
    }
}

// A one-question game: the sentence says "1 question", not "1 questions".
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun ResultsSingleQuestionPreview() {
    QuizBattleTheme {
        SinglePlayerResultsScreen(
            session = previewFinishedSession("Capitals", totalQuestions = 1, correctCount = 1),
            onPlayAgainClick = { },
            onBackToHomeClick = { }
        )
    }
}