
package com.quizbattle.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizbattle.app.components.AnswerOption
import com.quizbattle.app.components.AnswerOptionState
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.components.PrimaryButton

@Composable
fun MultiplayerGameScreen(
    questionNumber: Int,
    totalQuestions: Int,
    remainingSeconds: Int,
    questionText: String,
    answers: List<String>,
    selectedAnswerIndex: Int,
    correctAnswerIndex: Int?,
    isAnswerLocked: Boolean,
    onAnswerSelected: (Int) -> Unit,
    onBackClick: () -> Unit,
    onNextClick: (() -> Unit)? = null,
    onSeeResultsClick: (() -> Unit)? = null,
    isHost: Boolean = false
) {
    val timerText = String.format(
        "%02d:%02d",
        remainingSeconds.coerceAtLeast(0) / 60,
        remainingSeconds.coerceAtLeast(0) % 60
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AppTopBar(
            title = "Question $questionNumber / $totalQuestions",
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(50.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = "MULTIPLAYER",
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 7.dp
                    ),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(50.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Column(
                    modifier = Modifier.padding(
                        horizontal = 28.dp,
                        vertical = 14.dp
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "TIME REMAINING",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )

                    Text(
                        text = timerText,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "QUESTION $questionNumber",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = questionText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 28.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                answers.take(4).forEachIndexed { index, answer ->
                    val answerState = when {
                        correctAnswerIndex == null ->
                            AnswerOptionState.Default

                        index == correctAnswerIndex &&
                                index == selectedAnswerIndex ->
                            AnswerOptionState.SelectedCorrect

                        index == correctAnswerIndex ->
                            AnswerOptionState.CorrectRevealed

                        index == selectedAnswerIndex ->
                            AnswerOptionState.SelectedWrong

                        else ->
                            AnswerOptionState.Default
                    }

                    AnswerOption(
                        label = ('A' + index).toString(),
                        text = answer,
                        state = answerState,
                        enabled = !isAnswerLocked &&
                                selectedAnswerIndex == -1,
                        onClick = {
                            onAnswerSelected(index)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = when {
                        correctAnswerIndex != null ->
                            if (onNextClick != null) {
                                "Correct answer: ${answers.getOrNull(correctAnswerIndex).orEmpty()}"
                            } else if (selectedAnswerIndex == correctAnswerIndex) {
                                "Correct answer!"
                            } else {
                                "Incorrect answer. Check the highlighted correct answer."
                            }

                        isAnswerLocked ->
                            "Waiting for the host to reveal the answer..."

                        selectedAnswerIndex != -1 ->
                            if (isHost) {
                                "Answer submitted! Waiting for other players..."
                            } else {
                                "Answer submitted! Waiting for the host..."
                            }

                        else ->
                            "Choose your answer before time runs out."
                    },
                    modifier = Modifier.padding(14.dp),
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )
            }

            if (correctAnswerIndex != null) {
                Spacer(modifier = Modifier.height(16.dp))

                if (questionNumber < totalQuestions && onNextClick != null) {
                    PrimaryButton(
                        text = "Next Question",
                        onClick = onNextClick
                    )
                } else if (
                    questionNumber >= totalQuestions &&
                    (onSeeResultsClick != null || onNextClick != null)
                ) {
                    PrimaryButton(
                        text = "See Results",
                        onClick = onSeeResultsClick ?: onNextClick ?: {}
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun MultiplayerGameScreenPreview() {
    MaterialTheme {
        MultiplayerGameScreen(
            questionNumber = 3,
            totalQuestions = 10,
            remainingSeconds = 15,
            questionText = "Which programming language is primarily used for Android development?",
            answers = listOf("Kotlin", "Swift", "Ruby", "PHP"),
            selectedAnswerIndex = -1,
            correctAnswerIndex = null,
            isAnswerLocked = false,
            onAnswerSelected = {},
            onBackClick = {}
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun MultiplayerGameScreenAnsweredPreview() {
    MaterialTheme {
        MultiplayerGameScreen(
            questionNumber = 3,
            totalQuestions = 10,
            remainingSeconds = 8,
            questionText = "Which programming language is primarily used for Android development?",
            answers = listOf("Kotlin", "Swift", "Ruby", "PHP"),
            selectedAnswerIndex = 0,
            correctAnswerIndex = 0,
            isAnswerLocked = true,
            onAnswerSelected = {},
            onBackClick = {},
            onNextClick = {}
        )
    }
}




