package com.quizbattle.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.components.PrimaryButton
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.DisabledGray
import com.quizbattle.app.ui.theme.DisabledText
import com.quizbattle.app.ui.theme.Mint
import com.quizbattle.app.ui.theme.QuizBattleTheme

// Used when no quiz id is given (or the given id no longer exists).
private const val NO_QUIZ_ID = -1L

// The three question-count choices. "All" is stored as 0 so every choice is an Int.
private const val OPTION_FIVE = 5
private const val OPTION_TEN = 10
private const val OPTION_ALL = 0
private val countOptions = listOf(OPTION_FIVE, OPTION_TEN, OPTION_ALL)

/**
 * Single Player Setup screen (blueprint slide 9).
 * The player picks a saved quiz and how many questions to play, then taps Start Quiz.
 *
 * This screen is UI only: it does not load quizzes, start a game or navigate.
 * Everything comes in through parameters and goes out through callbacks.
 *
 * @param quizzes       the saved quizzes the player can choose from (may be empty)
 * @param initialQuizId the quiz to select first, or null for the first quiz in the list.
 *                      An id that is not in [quizzes] is treated like null.
 * @param onBackClick   called when the back button is tapped
 * @param onStartQuiz   called with the chosen quiz id and the number of questions to play.
 *                      For "All" the count is the quiz's real question count.
 */
@Composable
fun SinglePlayerSetupScreen(
    quizzes: List<QuizSummary>,
    initialQuizId: Long?,
    onBackClick: () -> Unit,
    onStartQuiz: (quizId: Long, questionCount: Int) -> Unit
) {
    // rememberSaveable also keeps these values if Android recreates the Activity.
    var selectedQuizId by rememberSaveable { mutableStateOf(initialQuizId ?: NO_QUIZ_ID) }
    var preferredOption by rememberSaveable { mutableStateOf(OPTION_FIVE) }

    // The quiz actually shown: the chosen one, or the first quiz if the id does not match.
    val selectedQuiz = quizzes.firstOrNull { it.id == selectedQuizId } ?: quizzes.firstOrNull()

    // The player's preferred count, unless this quiz is too small for it.
    val activeOption = selectedQuiz
        ?.let { chosenOptionFor(preferredOption, it.questionCount) }
        ?: preferredOption

    // Start is only possible with a quiz that has at least one question.
    val canStart = selectedQuiz != null && selectedQuiz.questionCount >= 1

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AppTopBar(title = "Single Player", onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (selectedQuiz == null) {
                NoQuizzesCard()
            } else {
                SetupCard(title = "Choose a quiz") {
                    QuizSelector(
                        quizzes = quizzes,
                        selectedQuiz = selectedQuiz,
                        onQuizSelected = { quizId -> selectedQuizId = quizId }
                    )
                }

                SetupCard(title = "Number of questions") {
                    CountOptions(
                        quizQuestionCount = selectedQuiz.questionCount,
                        activeOption = activeOption,
                        onOptionSelected = { option -> preferredOption = option }
                    )
                }
            }
        }

        PrimaryButton(
            text = "Start Quiz",
            onClick = {
                if (selectedQuiz != null && selectedQuiz.questionCount >= 1) {
                    onStartQuiz(
                        selectedQuiz.id,
                        questionCountFor(activeOption, selectedQuiz.questionCount)
                    )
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

/** A white card with a bold heading, like the two cards in the blueprint. */
@Composable
private fun SetupCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        border = BorderStroke(1.dp, DeepTeal.copy(alpha = 0.12f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = CharcoalGreen
            )

            Spacer(modifier = Modifier.height(8.dp))

            content()
        }
    }
}

/**
 * The "Choose a quiz" field: shows the selected quiz as "Title (count)" and opens a
 * menu with all quizzes when tapped.
 */
@Composable
private fun QuizSelector(
    quizzes: List<QuizSummary>,
    selectedQuiz: QuizSummary,
    onQuizSelected: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = MaterialTheme.shapes.medium

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(shape)
                .background(CardWhite)
                .border(1.5.dp, DeepTeal, shape)
                .clickable(role = Role.DropdownList) { expanded = true }
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = quizLabel(selectedQuiz),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = CharcoalGreen,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "▾",
                style = MaterialTheme.typography.bodyMedium,
                color = DeepTeal,
                // Decoration only: the screen reader already announces a drop-down list.
                modifier = Modifier.clearAndSetSemantics { }
            )
        }

        // The menu belongs to the same Box, so it opens right under the field.
        // The white background replaces the menu's default tinted surface color.
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(CardWhite)
        ) {
            quizzes.forEach { quiz ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = quizLabel(quiz),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (quiz.id == selectedQuiz.id) FontWeight.Bold else FontWeight.Normal,
                            color = CharcoalGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    onClick = {
                        onQuizSelected(quiz.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

/** The 5 / 10 / All choices. Choices larger than the quiz are disabled. */
@Composable
private fun CountOptions(
    quizQuestionCount: Int,
    activeOption: Int,
    onOptionSelected: (Int) -> Unit
) {
    Row(
        // selectableGroup tells screen readers these chips work like radio buttons.
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        countOptions.forEach { option ->
            val available = isOptionAvailable(option, quizQuestionCount)

            CountChip(
                text = optionLabel(option, quizQuestionCount),
                selected = available && option == activeOption,
                enabled = available,
                onClick = { onOptionSelected(option) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/** One choice chip: Mint with a teal border when selected, faded when disabled. */
@Composable
private fun CountChip(
    text: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = MaterialTheme.shapes.medium

    val containerColor = if (selected) Mint else CardWhite
    val borderColor = when {
        !enabled -> DisabledGray
        selected -> DeepTeal
        else -> DeepTeal.copy(alpha = 0.25f)
    }
    val borderWidth = if (selected) 2.dp else 1.5.dp
    val textColor = if (enabled) DeepTeal else DisabledText

    Box(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(containerColor)
            .border(borderWidth, borderColor, shape)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Shown instead of the two cards when there are no saved quizzes. */
@Composable
private fun NoQuizzesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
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

// ---------- Small helper functions (pure logic about the choices) ----------

/** "Science Basics (10)" */
private fun quizLabel(quiz: QuizSummary): String {
    return "${quiz.title} (${quiz.questionCount})"
}

/** A choice is available only if the quiz has at least that many questions. */
private fun isOptionAvailable(option: Int, quizQuestionCount: Int): Boolean {
    return if (option == OPTION_ALL) quizQuestionCount >= 1 else quizQuestionCount >= option
}

/**
 * The choice to show as selected: the player's preference if this quiz allows it,
 * otherwise 5, otherwise All (for quizzes with fewer than 5 questions).
 */
private fun chosenOptionFor(preferred: Int, quizQuestionCount: Int): Int {
    if (isOptionAvailable(preferred, quizQuestionCount)) return preferred
    return if (isOptionAvailable(OPTION_FIVE, quizQuestionCount)) OPTION_FIVE else OPTION_ALL
}

/** The text on a chip: "5", "10" or "All (8)" with the quiz's real count. */
private fun optionLabel(option: Int, quizQuestionCount: Int): String {
    return if (option == OPTION_ALL) "All ($quizQuestionCount)" else option.toString()
}

/** The number of questions to play: for "All" it is the quiz's own question count. */
private fun questionCountFor(option: Int, quizQuestionCount: Int): Int {
    return if (option == OPTION_ALL) quizQuestionCount else option
}

// ---------- Previews: sample data lives ONLY here, never in the running app ----------

private val previewQuizzes = listOf(
    QuizSummary(id = 1, title = "Science Basics", questionCount = 10),
    QuizSummary(id = 2, title = "Math Review", questionCount = 5),
    QuizSummary(id = 3, title = "History Trivia", questionCount = 8)
)

// History Trivia (8 questions) is preselected: 5 and All (8) are enabled, 10 is disabled.
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SinglePlayerSetupPreview() {
    QuizBattleTheme {
        SinglePlayerSetupScreen(
            quizzes = previewQuizzes,
            initialQuizId = 3,
            onBackClick = { },
            onStartQuiz = { _, _ -> }
        )
    }
}

// A quiz with only 3 questions: 5 and 10 are disabled and All (3) is selected.
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SinglePlayerSetupSmallQuizPreview() {
    QuizBattleTheme {
        SinglePlayerSetupScreen(
            quizzes = listOf(QuizSummary(id = 9, title = "Capitals", questionCount = 3)),
            initialQuizId = null,
            onBackClick = { },
            onStartQuiz = { _, _ -> }
        )
    }
}

// No saved quizzes: empty state and a disabled Start Quiz button.
@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun SinglePlayerSetupEmptyPreview() {
    QuizBattleTheme {
        SinglePlayerSetupScreen(
            quizzes = emptyList(),
            initialQuizId = null,
            onBackClick = { },
            onStartQuiz = { _, _ -> }
        )
    }
}