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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.quizbattle.app.models.validateQuestion
import com.quizbattle.app.models.validateQuiz
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.ErrorContainer
import com.quizbattle.app.ui.theme.ErrorRed
import com.quizbattle.app.ui.theme.QuizBattleTheme

/**
 * Edit Quiz screen (blueprint slides 5 and 5b).
 *
 * The screen works on a private COPY of the quiz (title and questions).
 * The original [quiz] is never changed. If the user goes back, the copy is
 * simply thrown away. Only Save Changes hands the edited quiz to the caller.
 *
 * @param quiz           the saved quiz to edit
 * @param onBackClick    called when the back button is tapped (edits are discarded)
 * @param onSaveChanges  called with the edited quiz (same id as [quiz]) when
 *                       Save Changes is tapped on a valid form
 */
@Composable
fun EditQuizScreen(
    quiz: Quiz,
    onBackClick: () -> Unit,
    onSaveChanges: (Quiz) -> Unit
) {
    // The working copy. remember(quiz.id) starts fresh if a different quiz is opened.
    var title by remember(quiz.id) { mutableStateOf(quiz.title) }
    var questions by remember(quiz.id) { mutableStateOf(quiz.questions) }

    // Which questions are shown fully open. Question 1 and any question that is
    // already invalid start open; the others start collapsed ("Tap to expand").
    var expandedIds by remember(quiz.id) {
        mutableStateOf(initialExpandedIds(quiz.questions))
    }

    // Errors stay hidden until the user edits something.
    var showErrors by remember(quiz.id) { mutableStateOf(false) }

    // Recalculated on every redraw, so it is always up to date.
    val errors = validateQuiz(Quiz(id = quiz.id, title = title, questions = questions))

    EditQuizContent(
        title = title,
        questions = questions,
        expandedIds = expandedIds,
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
        onExpandQuestion = { questionId ->
            expandedIds = expandedIds + questionId
        },
        onAddQuestionClick = {
            // Always adds a blank question, even if the form is incomplete.
            val nextId = (questions.maxOfOrNull { it.id } ?: 0L) + 1
            questions = questions + Question.blank(id = nextId)
            expandedIds = expandedIds + nextId // new questions start open
            showErrors = false // the new blank question starts clean
        },
        onSaveClick = {
            if (!errors.hasErrors) {
                // The original id is kept, so the caller can replace the right quiz.
                onSaveChanges(cleanedQuiz(quiz.id, title, questions))
            }
        }
    )
}

/**
 * Draws the form. It holds no state: everything comes in as parameters,
 * which also lets the previews below show any situation we want.
 */
@Composable
private fun EditQuizContent(
    title: String,
    questions: List<Question>,
    expandedIds: Set<Long>,
    errors: QuizErrors,
    showErrors: Boolean,
    onBackClick: () -> Unit,
    onTitleChange: (String) -> Unit,
    onQuestionChange: (Question) -> Unit,
    onExpandQuestion: (Long) -> Unit,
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
        AppTopBar(title = "Edit Quiz", onBackClick = onBackClick)

        // The scrolling part of the form.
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
                key(question.id) {
                    if (question.id in expandedIds) {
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
                    } else {
                        CollapsedQuestionCard(
                            questionNumber = index + 1,
                            onClick = { onExpandQuestion(question.id) }
                        )
                    }
                }
            }

            OutlinedAppButton(
                text = "+ Add Question",
                onClick = onAddQuestionClick,
                modifier = Modifier.fillMaxWidth()
            )

            if (showErrors && errors.hasErrors) {
                ErrorBanner(message = ValidationMessages.FIX_BEFORE_SAVING)
            }
        }

        // Save Changes stays pinned at the bottom and is disabled while the form is invalid.
        PrimaryButton(
            text = "Save Changes",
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

/** A closed question: just "Question N" and "Tap to expand" (blueprint slide 5). */
@Composable
private fun CollapsedQuestionCard(
    questionNumber: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick),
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

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Tap to expand",
                style = MaterialTheme.typography.bodySmall,
                color = CharcoalGreen.copy(alpha = 0.7f)
            )
        }
    }
}

/** The light red box with a red circle and "✕" (blueprint slide 5b). */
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

/**
 * Decides which questions start open: the first one, plus any question that
 * already has a problem (so no error can ever be hidden inside a closed card).
 */
private fun initialExpandedIds(questions: List<Question>): Set<Long> {
    val ids = questions
        .filter { validateQuestion(it).hasErrors }
        .map { it.id }
        .toMutableSet()
    questions.firstOrNull()?.let { ids.add(it.id) }
    return ids
}

/** Builds the quiz to hand back: the ORIGINAL id is kept and extra spaces are removed. */
private fun cleanedQuiz(id: Long, title: String, questions: List<Question>): Quiz {
    return Quiz(
        id = id,
        title = title.trim(),
        questions = questions.map { question ->
            question.copy(
                text = question.text.trim(),
                answers = question.answers.map { it.trim() }
            )
        }
    )
}

// ---------- Previews: sample data lives ONLY here, never in the running app ----------

private fun previewQuiz(): Quiz {
    return Quiz(
        id = 7,
        title = "Science Basics",
        questions = listOf(
            Question(
                id = 1,
                text = "Which gas do plants absorb from the air?",
                answers = listOf("Oxygen", "Carbon dioxide", "Nitrogen", "Helium"),
                correctAnswerIndex = 1
            ),
            Question(
                id = 2,
                text = "What is the closest planet to the Sun?",
                answers = listOf("Mercury", "Venus", "Earth", "Mars"),
                correctAnswerIndex = 0
            ),
            Question(
                id = 3,
                text = "What is H2O commonly called?",
                answers = listOf("Salt", "Water", "Sugar", "Acid"),
                correctAnswerIndex = 1
            )
        )
    )
}

// The real screen with its real logic (blueprint slide 5). Use Interactive mode to try it.
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EditQuizScreenPreview() {
    QuizBattleTheme {
        EditQuizScreen(
            quiz = previewQuiz(),
            onBackClick = { },
            onSaveChanges = { }
        )
    }
}

// A fixed picture of blueprint slide 5b: errors visible and Save Changes disabled.
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun EditQuizErrorPreview() {
    val questions = listOf(
        Question(
            id = 1,
            text = "",
            answers = listOf("Mercury", "Venus", "Earth", ""),
            correctAnswerIndex = NO_ANSWER_SELECTED
        ),
        Question(
            id = 2,
            text = "What is H2O commonly called?",
            answers = listOf("Salt", "Water", "Sugar", "Acid"),
            correctAnswerIndex = 1
        )
    )
    QuizBattleTheme {
        EditQuizContent(
            title = "",
            questions = questions,
            expandedIds = setOf(1L),
            errors = validateQuiz(Quiz(id = 7, title = "", questions = questions)),
            showErrors = true,
            onBackClick = { },
            onTitleChange = { },
            onQuestionChange = { },
            onExpandQuestion = { },
            onAddQuestionClick = { },
            onSaveClick = { }
        )
    }
}