package com.quizbattle.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.components.OutlinedAppButton
import com.quizbattle.app.components.PrimaryButton
import com.quizbattle.app.components.QuestionCard
import com.quizbattle.app.components.QuizTextField
import com.quizbattle.app.models.NO_ANSWER_SELECTED
import com.quizbattle.app.models.Question
import com.quizbattle.app.models.QuestionErrors
import com.quizbattle.app.models.Quiz
import com.quizbattle.app.models.QuizErrors
import com.quizbattle.app.models.ValidationMessages
import com.quizbattle.app.models.validateQuiz
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.ErrorContainer
import com.quizbattle.app.ui.theme.ErrorRed
import com.quizbattle.app.ui.theme.QuizBattleTheme

/**
 * Create Quiz screen (blueprint slides 3 and 3b).
 *
 * This function owns the form's state and logic. It does not save anything and
 * does not navigate: it reports what happened through the two callbacks.
 *
 * @param onBackClick called when the back button is tapped
 * @param onSaveQuiz  called with the finished quiz when Save Quiz is tapped on a valid form
 */
@Composable
fun CreateQuizScreen(
    onBackClick: () -> Unit,
    onSaveQuiz: (Quiz) -> Unit
) {
    var title by remember { mutableStateOf("") }
    // The screen opens with one blank question.
    var questions by remember { mutableStateOf(listOf(Question.blank(id = 1))) }
    // Option A: errors stay hidden until the user interacts with the form.
    var showErrors by remember { mutableStateOf(false) }

    // Recalculated on every redraw, so it is always up to date.
    val errors = validateQuiz(Quiz(title = title, questions = questions))

    CreateQuizContent(
        title = title,
        questions = questions,
        errors = errors,
        showErrors = showErrors,
        onBackClick = onBackClick,
        onTitleChange = { newTitle ->
            title = newTitle
            showErrors = true
        },
        onQuestionChange = { updated ->
            // Replace only the question that changed (matched by id).
            questions = questions.map { if (it.id == updated.id) updated else it }
            showErrors = true
        },
        onAddQuestionClick = {
            // Always adds a blank question, even if the form is incomplete.
            val nextId = (questions.maxOfOrNull { it.id } ?: 0L) + 1
            questions = questions + Question.blank(id = nextId)
            showErrors = false // the new blank question starts clean
        },
        onSaveClick = {
            if (!errors.hasErrors) {
                onSaveQuiz(cleanedQuiz(title, questions))
            }
        }
    )
}

/**
 * Draws the form. It holds no state: everything comes in as parameters,
 * which also lets the previews below show any situation we want.
 */
@Composable
private fun CreateQuizContent(
    title: String,
    questions: List<Question>,
    errors: QuizErrors,
    showErrors: Boolean,
    onBackClick: () -> Unit,
    onTitleChange: (String) -> Unit,
    onQuestionChange: (Question) -> Unit,
    onAddQuestionClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding() // lifts the screen above the keyboard
    ) {
        AppTopBar(title = "Create Quiz", onBackClick = onBackClick)

        // The scrolling part of the form. weight(1f) makes it take all the
        // space between the top bar and the Save button.
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            QuizTextField(
                value = title,
                onValueChange = onTitleChange,
                placeholder = "Quiz title",
                modifier = Modifier.fillMaxWidth(),
                errorMessage = if (showErrors) errors.titleError else null
            )

            questions.forEachIndexed { index, question ->
                // key() tells Compose which card is which, so each card keeps
                // its own state when more cards are added.
                key(question.id) {
                    QuestionCard(
                        questionNumber = index + 1,
                        question = question,
                        onQuestionChange = onQuestionChange,
                        errors = if (showErrors) {
                            errors.questionErrors.getOrElse(index) { QuestionErrors() }
                        } else {
                            QuestionErrors() // no errors shown
                        }
                    )
                }
            }

            OutlinedAppButton(
                text = "+ Add Question",
                onClick = onAddQuestionClick,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = questionsAddedText(questions.size),
                style = MaterialTheme.typography.bodySmall,
                color = CharcoalGreen.copy(alpha = 0.7f)
            )

            if (showErrors && errors.hasErrors) {
                ErrorBanner(message = ValidationMessages.FIX_BEFORE_SAVING)
            }
        }

        // Save Quiz stays pinned at the bottom and is disabled while the form is invalid.
        PrimaryButton(
            text = "Save Quiz",
            onClick = onSaveClick,
            enabled = !errors.hasErrors,
            containerColor = Coral,
            contentColor = CharcoalGreen,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
}

/** The light red box with a red circle and "✕" (blueprint slide 3b). */
@Composable
private fun ErrorBanner(message: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(ErrorContainer)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(ErrorRed),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "✕",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = CardWhite
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = ErrorRed
        )
    }
}

/** Builds the final quiz to hand over: id 0 (not saved yet) and extra spaces removed. */
private fun cleanedQuiz(title: String, questions: List<Question>): Quiz {
    return Quiz(
        id = 0,
        title = title.trim(),
        questions = questions.map { question ->
            question.copy(
                text = question.text.trim(),
                answers = question.answers.map { it.trim() }
            )
        }
    )
}

/** "1 question added" or "2 questions added". */
private fun questionsAddedText(count: Int): String {
    return if (count == 1) "1 question added" else "$count questions added"
}

// ---------- Previews ----------

// The real screen with its real logic. Use the Interactive mode to try it.
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CreateQuizScreenPreview() {
    QuizBattleTheme {
        CreateQuizScreen(
            onBackClick = { },
            onSaveQuiz = { }
        )
    }
}

// A fixed picture of blueprint slide 3b: errors visible and Save disabled.
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun CreateQuizErrorPreview() {
    val questions = listOf(
        Question(
            id = 1,
            text = "",
            answers = listOf("Paris", "Rome", "", "Madrid"),
            correctAnswerIndex = NO_ANSWER_SELECTED
        )
    )
    QuizBattleTheme {
        CreateQuizContent(
            title = "",
            questions = questions,
            errors = validateQuiz(Quiz(title = "", questions = questions)),
            showErrors = true,
            onBackClick = { },
            onTitleChange = { },
            onQuestionChange = { },
            onAddQuestionClick = { },
            onSaveClick = { }
        )
    }
}