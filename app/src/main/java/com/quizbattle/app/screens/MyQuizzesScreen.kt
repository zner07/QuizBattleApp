package com.quizbattle.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.components.OutlinedAppButton
import com.quizbattle.app.components.PrimaryButton
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.ErrorRed
import com.quizbattle.app.ui.theme.QuizBattleTheme

/**
 * What one quiz card needs to show. It is a simple holder of three values.
 * This is NOT a database table. We connect it to Room in a later step.
 */
data class QuizSummary(
    val id: Long,
    val title: String,
    val questionCount: Int
)

/**
 * My Quizzes screen (blueprint slides 4 and 4b).
 *
 * The screen does not own the list of quizzes. The caller gives it the list
 * and receives a callback when the user taps a button.
 */
@Composable
fun MyQuizzesScreen(
    quizzes: List<QuizSummary>,
    onBackClick: () -> Unit,
    onPlayClick: (Long) -> Unit,
    onEditClick: (Long) -> Unit,
    onDeleteConfirmed: (Long) -> Unit
) {
    // Remembers which quiz the user wants to delete.
    // null means "no dialog is showing". A quiz means "show the dialog for this quiz".
    var quizToDelete by remember { mutableStateOf<QuizSummary?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AppTopBar(title = "My Quizzes", onBackClick = onBackClick)

        if (quizzes.isEmpty()) {
            EmptyState()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = quizzes, key = { it.id }) { quiz ->
                    QuizCard(
                        quiz = quiz,
                        onPlayClick = { onPlayClick(quiz.id) },
                        onEditClick = { onEditClick(quiz.id) },
                        onDeleteClick = { quizToDelete = quiz }
                    )
                }
            }
        }
    }

    // Show the confirmation dialog only while quizToDelete has a quiz in it.
    quizToDelete?.let { quiz ->
        DeleteQuizDialog(
            quiz = quiz,
            onConfirm = {
                onDeleteConfirmed(quiz.id)
                quizToDelete = null
            },
            onCancel = { quizToDelete = null }
        )
    }
}

/** One saved quiz: title, number of questions and the three action buttons. */
@Composable
private fun QuizCard(
    quiz: QuizSummary,
    onPlayClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, DeepTeal.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = quiz.title,
                style = MaterialTheme.typography.titleMedium,
                color = CharcoalGreen
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = questionCountText(quiz.questionCount),
                style = MaterialTheme.typography.bodySmall,
                color = CharcoalGreen.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrimaryButton(
                    text = "Play",
                    onClick = onPlayClick,
                    modifier = Modifier.weight(1f),
                    height = 44.dp
                )
                OutlinedAppButton(
                    text = "Edit",
                    onClick = onEditClick,
                    modifier = Modifier.weight(1f),
                    height = 44.dp
                )
                OutlinedAppButton(
                    text = "Delete",
                    onClick = onDeleteClick,
                    modifier = Modifier.weight(1f),
                    color = ErrorRed,
                    height = 44.dp
                )
            }
        }
    }
}

/** Shown when there are no saved quizzes. */
@Composable
private fun EmptyState() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, DeepTeal.copy(alpha = 0.4f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No quizzes yet. Tap Create Quiz to start.",
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalGreen,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** The "Delete this quiz?" confirmation dialog (blueprint slide 4b). */
@Composable
private fun DeleteQuizDialog(
    quiz: QuizSummary,
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel, // tapping outside the dialog or pressing Back cancels
        containerColor = CardWhite,
        shape = MaterialTheme.shapes.large,
        title = {
            Text(
                text = "Delete this quiz?",
                style = MaterialTheme.typography.titleMedium,
                color = CharcoalGreen
            )
        },
        text = {
            Text(
                text = "${quiz.title} and its ${questionCountText(quiz.questionCount)} " +
                        "will be removed from this device. This cannot be undone.",
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalGreen
            )
        },
        dismissButton = {
            OutlinedAppButton(
                text = "Cancel",
                onClick = onCancel,
                height = 44.dp
            )
        },
        confirmButton = {
            PrimaryButton(
                text = "Delete",
                onClick = onConfirm,
                containerColor = ErrorRed,
                contentColor = CardWhite,
                height = 44.dp
            )
        }
    )
}

/** Returns "1 question" or "5 questions", so the wording is always correct. */
private fun questionCountText(count: Int): String {
    return if (count == 1) "1 question" else "$count questions"
}

// ---------- Previews: sample data lives ONLY here, never in the running app ----------

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun MyQuizzesScreenPreview() {
    QuizBattleTheme {
        MyQuizzesScreen(
            quizzes = listOf(
                QuizSummary(id = 1, title = "Science Basics", questionCount = 10),
                QuizSummary(id = 2, title = "Math Review", questionCount = 5)
            ),
            onBackClick = { },
            onPlayClick = { },
            onEditClick = { },
            onDeleteConfirmed = { }
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun MyQuizzesScreenEmptyPreview() {
    QuizBattleTheme {
        MyQuizzesScreen(
            quizzes = emptyList(),
            onBackClick = { },
            onPlayClick = { },
            onEditClick = { },
            onDeleteConfirmed = { }
        )
    }
}