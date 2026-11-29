
package com.quizbattle.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.components.PrimaryButton
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.DisabledText
import com.quizbattle.app.ui.theme.Mint
import com.quizbattle.app.ui.theme.QuizBattleTheme

@Composable
fun HostQuizScreen(
    quizzes: List<QuizSummary>,
    initialQuizId: Long?,
    onBackClick: () -> Unit,
    onCreateRoom: (quizId: Long, questionCount: Int) -> Unit
) {
    var selectedQuizId by rememberSaveable {
        mutableStateOf(initialQuizId)
    }

    val selectedQuiz = quizzes.find {
        it.id == selectedQuizId
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AppTopBar(
            title = "Select Quiz",
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Choose one saved quiz to host. Only quizzes stored on this device are listed.",
                textAlign = TextAlign.Left
            )

            Column(
                modifier = Modifier.selectableGroup(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                quizzes.forEach { quiz ->

                    val isSelected = quiz.id == selectedQuizId

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = isSelected,
                                onClick = {
                                    selectedQuizId = quiz.id
                                },
                                role = Role.RadioButton
                            ),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                Mint
                            } else {
                                CardWhite
                            }
                        ),
                        border = if (isSelected) {
                            BorderStroke(2.dp, DeepTeal)
                        } else {
                            null
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CustomRadioButton(
                                selected = isSelected
                            )

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            Column {
                                Text(
                                    text = quiz.title,
                                    fontWeight = if (isSelected) {
                                        FontWeight.Bold
                                    } else {
                                        FontWeight.Normal
                                    },
                                    color = CharcoalGreen
                                )

                                Text(
                                    text = "${quiz.questionCount} questions",
                                    color = DisabledText,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }

            // Selected quiz summary
            selectedQuiz?.let { quiz ->
                Text(
                    text = "Selected: ${quiz.title} (${quiz.questionCount} questions)",
                    color = DeepTeal,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        PrimaryButton(
            text = "Create Room",
            onClick = {
                selectedQuiz?.let { quiz ->
                    onCreateRoom(
                        quiz.id,
                        quiz.questionCount
                    )
                }
            },
            containerColor = Coral,
            contentColor = CharcoalGreen,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

@Composable
fun CustomRadioButton(
    selected: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(22.dp)
            .clip(CircleShape)
            .border(
                width = 2.dp,
                color = if (selected) DeepTeal else DisabledText,
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        color = DeepTeal,
                        shape = CircleShape
                    )
            )
        }
    }
}

private val previewQuizzes = listOf(
    QuizSummary(id = 1, title = "Science Basics", questionCount = 10),
    QuizSummary(id = 2, title = "Math Review", questionCount = 5),
    QuizSummary(id = 3, title = "History Trivia", questionCount = 8)
)

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun HostQuizScreenPreview() {
    QuizBattleTheme {
        HostQuizScreen(
            quizzes = previewQuizzes,
            initialQuizId = 3,
            onBackClick = {},
            onCreateRoom = { _, _ -> }
        )
    }
}
