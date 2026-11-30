
package com.quizbattle.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.components.PrimaryButton
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.Mint

@Composable
fun MultiplayerDemoSetupScreen(
    quizzes: List<QuizSummary>,
    onBackClick: () -> Unit,
    onStartDemo: (quizId: Long, questionCount: Int) -> Unit
) {
    var selectedQuizId by rememberSaveable {
        mutableStateOf(quizzes.firstOrNull()?.id ?: -1L)
    }

    var preferredCount by rememberSaveable {
        mutableStateOf(5)
    }

    val selectedQuiz = quizzes.firstOrNull { it.id == selectedQuizId }
        ?: quizzes.firstOrNull()

    val activeCount = when {
        selectedQuiz == null -> preferredCount
        preferredCount == 5 && selectedQuiz.questionCount < 5 -> 0
        preferredCount == 10 && selectedQuiz.questionCount < 10 ->
            if (selectedQuiz.questionCount >= 5) 5 else 0
        else -> preferredCount
    }

    val canStart = selectedQuiz != null && selectedQuiz.questionCount > 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AppTopBar(
            title = "Demo Setup",
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "MULTIPLAYER PREVIEW",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Choose one of your saved quizzes to preview the multiplayer gameplay and results screens. No other devices are needed.",
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = CardWhite
                ),
                border = BorderStroke(
                    1.dp,
                    DeepTeal.copy(alpha = 0.15f)
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Choose a quiz",
                        color = CharcoalGreen,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    if (selectedQuiz == null) {
                        Text(
                            text = "No quizzes yet. Create a quiz first to try the demo.",
                            color = CharcoalGreen,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp)
                        )
                    } else {
                        var expanded by remember { mutableStateOf(false) }

                        Box {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expanded = true },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.5.dp, DeepTeal),
                                color = CardWhite
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${selectedQuiz.title} (${selectedQuiz.questionCount})",
                                        modifier = Modifier.weight(1f),
                                        color = CharcoalGreen,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text = "▼",
                                        color = DeepTeal
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false },
                                modifier = Modifier.background(CardWhite)
                            ) {
                                quizzes.forEach { quiz ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = "${quiz.title} (${quiz.questionCount})",
                                                color = CharcoalGreen
                                            )
                                        },
                                        onClick = {
                                            selectedQuizId = quiz.id
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (selectedQuiz != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = CardWhite
                    ),
                    border = BorderStroke(
                        1.dp,
                        DeepTeal.copy(alpha = 0.15f)
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Number of questions",
                            color = CharcoalGreen,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(5, 10, 0).forEach { option ->
                                val enabled = if (option == 0) {
                                    selectedQuiz.questionCount > 0
                                } else {
                                    selectedQuiz.questionCount >= option
                                }

                                val selected = activeCount == option

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clickable(enabled = enabled) {
                                            preferredCount = option
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) Mint else CardWhite,
                                    border = BorderStroke(
                                        if (selected) 2.dp else 1.dp,
                                        if (selected) DeepTeal
                                        else DeepTeal.copy(alpha = 0.3f)
                                    )
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (option == 0) {
                                                "All (${selectedQuiz.questionCount})"
                                            } else {
                                                option.toString()
                                            },
                                            color = if (enabled) DeepTeal
                                            else DeepTeal.copy(alpha = 0.35f),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        PrimaryButton(
            text = "Start Demo",
            onClick = {
                selectedQuiz?.let { quiz ->
                    if (canStart) {
                        val count = if (activeCount == 0) {
                            quiz.questionCount
                        } else {
                            activeCount
                        }

                        onStartDemo(quiz.id, count)
                    }
                }
            },
            enabled = canStart,
            containerColor = Coral,
            contentColor = CharcoalGreen,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}
