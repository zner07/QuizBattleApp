package com.quizbattle.app.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.quizbattle.app.models.ANSWER_COUNT
import com.quizbattle.app.models.NO_ANSWER_SELECTED
import com.quizbattle.app.models.Question
import com.quizbattle.app.models.QuestionErrors
import com.quizbattle.app.models.validateQuestion
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.DisabledText
import com.quizbattle.app.ui.theme.ErrorRed
import com.quizbattle.app.ui.theme.QuizBattleTheme

// The hint shown inside each of the four answer boxes.
private val answerPlaceholders = listOf("Answer A", "Answer B", "Answer C", "Answer D")

/**
 * One question card: question text, four answers with radio buttons,
 * and the validation messages (blueprint slides 3, 3b, 5 and 5b).
 *
 * The card does not store anything. It shows [question] and reports every
 * change through [onQuestionChange] as a new, updated copy of the question.
 */
@Composable
fun QuestionCard(
    questionNumber: Int,
    question: Question,
    onQuestionChange: (Question) -> Unit,
    modifier: Modifier = Modifier,
    errors: QuestionErrors = QuestionErrors()
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, DeepTeal.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Question $questionNumber",
                style = MaterialTheme.typography.titleMedium,
                color = CharcoalGreen
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ----- Question text -----
            QuizTextField(
                value = question.text,
                onValueChange = { newText -> onQuestionChange(question.copy(text = newText)) },
                placeholder = "Type your question",
                modifier = Modifier.fillMaxWidth(),
                errorMessage = errors.questionTextError,
                singleLine = false
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Select the correct answer",
                style = MaterialTheme.typography.bodySmall,
                color = CharcoalGreen.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            // ----- Four answers: a radio button and a text box for each -----
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                for (index in 0 until ANSWER_COUNT) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(
                            selected = question.correctAnswerIndex == index,
                            onClick = {
                                onQuestionChange(question.copy(correctAnswerIndex = index))
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = DeepTeal,
                                unselectedColor = DeepTeal
                            )
                        )

                        Spacer(modifier = Modifier.width(4.dp))

                        AnswerTextField(
                            value = question.answers.getOrElse(index) { "" },
                            onValueChange = { newText ->
                                // Build a new list of exactly four answers,
                                // replacing only the one that changed.
                                val newAnswers = List(ANSWER_COUNT) { i ->
                                    if (i == index) newText else question.answers.getOrElse(i) { "" }
                                }
                                onQuestionChange(question.copy(answers = newAnswers))
                            },
                            placeholder = answerPlaceholders[index],
                            isError = index in errors.emptyAnswerIndexes,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ----- Messages under the four answers (each shown only if there is an error) -----
            errors.answersError?.let { message ->
                Spacer(modifier = Modifier.height(6.dp))
                ErrorText(message)
            }
            errors.correctAnswerError?.let { message ->
                Spacer(modifier = Modifier.height(4.dp))
                ErrorText(message)
            }
        }
    }
}

/**
 * An answer box. It turns red when isError is true, but shows no message of its own
 * (the card shows one shared message under all four answers instead).
 */
@Composable
private fun AnswerTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isError: Boolean,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = false,
        maxLines = 2,
        isError = isError,
        shape = MaterialTheme.shapes.medium,
        placeholder = {
            Text(text = placeholder, style = MaterialTheme.typography.bodyMedium)
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = CharcoalGreen,
            unfocusedTextColor = CharcoalGreen,
            errorTextColor = CharcoalGreen,
            focusedContainerColor = CardWhite,
            unfocusedContainerColor = CardWhite,
            errorContainerColor = CardWhite,
            focusedBorderColor = DeepTeal,
            unfocusedBorderColor = DeepTeal.copy(alpha = 0.6f),
            errorBorderColor = ErrorRed,
            cursorColor = DeepTeal,
            errorCursorColor = ErrorRed,
            focusedPlaceholderColor = DisabledText,
            unfocusedPlaceholderColor = DisabledText,
            errorPlaceholderColor = DisabledText
        )
    )
}

/** A small, bold, red message. */
@Composable
private fun ErrorText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = FontWeight.Bold,
        color = ErrorRed
    )
}

// ---------- Previews ----------

// Clean card: no errors shown yet, like a freshly opened Create Quiz screen.
@Preview(showBackground = true, widthDp = 360)
@Composable
private fun QuestionCardCleanPreview() {
    QuizBattleTheme {
        var question by remember {
            mutableStateOf(Question.blank(id = 1).copy(correctAnswerIndex = 1))
        }
        QuestionCard(
            questionNumber = 1,
            question = question,
            onQuestionChange = { question = it },
            modifier = Modifier.padding(16.dp)
        )
    }
}

// Error card: matches blueprint slide 3b (Answer C empty, no correct answer, no question text).
@Preview(showBackground = true, widthDp = 360)
@Composable
private fun QuestionCardErrorPreview() {
    QuizBattleTheme {
        var question by remember {
            mutableStateOf(
                Question(
                    id = 1,
                    text = "",
                    answers = listOf("Paris", "Rome", "", "Madrid"),
                    correctAnswerIndex = NO_ANSWER_SELECTED
                )
            )
        }
        QuestionCard(
            questionNumber = 1,
            question = question,
            onQuestionChange = { question = it },
            errors = validateQuestion(question),
            modifier = Modifier.padding(16.dp)
        )
    }
}