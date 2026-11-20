package com.quizbattle.app.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.ErrorContainer
import com.quizbattle.app.ui.theme.ErrorRed
import com.quizbattle.app.ui.theme.Mint
import com.quizbattle.app.ui.theme.QuizBattleTheme
import com.quizbattle.app.ui.theme.WarmIvory

/**
 * How an answer row should look. The screen decides which state each row is in;
 * this component only draws it.
 *
 * Default         - not picked, nothing revealed yet (or a wrong answer that was not picked)
 * SelectedCorrect - the player picked this answer and it is correct
 * SelectedWrong   - the player picked this answer and it is wrong
 * CorrectRevealed - the correct answer, shown after the player picked a different one
 */
enum class AnswerOptionState {
    Default,
    SelectedCorrect,
    SelectedWrong,
    CorrectRevealed
}

/**
 * One multiple-choice row such as "A. Oxygen" (blueprint slide 18).
 * The whole row is the tap target. When [enabled] is false, it cannot be tapped.
 *
 * @param label   the letter shown before the text, e.g. "A"
 * @param text    the answer text
 * @param onClick called when the row is tapped (only while enabled)
 * @param state   how the row looks
 * @param enabled false after an answer was submitted, so nothing more can be tapped
 */
@Composable
fun AnswerOption(
    label: String,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    state: AnswerOptionState = AnswerOptionState.Default,
    enabled: Boolean = true
) {
    val colors = answerOptionColors(state = state, enabled = enabled)
    val shape = MaterialTheme.shapes.medium

    // Extra words for screen readers, so the result is not communicated by color alone.
    val statusDescription = when (state) {
        AnswerOptionState.Default -> null
        AnswerOptionState.SelectedCorrect -> "Your answer, correct"
        AnswerOptionState.SelectedWrong -> "Your answer, incorrect"
        AnswerOptionState.CorrectRevealed -> "Correct answer"
    }

    // A visible marker for the same reason: color is never the only signal.
    val marker = when (state) {
        AnswerOptionState.SelectedCorrect, AnswerOptionState.CorrectRevealed -> "✓"
        AnswerOptionState.SelectedWrong -> "✕"
        AnswerOptionState.Default -> null
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp) // comfortably above the 48dp minimum touch size
            .clip(shape)
            .background(colors.container)
            .border(colors.borderWidth, colors.border, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                statusDescription?.let { stateDescription = it }
            }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$label. $text",
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            color = colors.content,
            modifier = Modifier.weight(1f)
        )

        marker?.let {
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = it,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = colors.content,
                // The marker is decoration; the screen reader already hears the state above.
                modifier = Modifier.clearAndSetSemantics { }
            )
        }
    }
}

/** The colors and border thickness for one state. */
private data class AnswerOptionColors(
    val container: Color,
    val border: Color,
    val content: Color,
    val borderWidth: Dp
)

private fun answerOptionColors(state: AnswerOptionState, enabled: Boolean): AnswerOptionColors {
    return when (state) {
        AnswerOptionState.Default ->
            if (enabled) {
                AnswerOptionColors(
                    container = CardWhite,
                    border = DeepTeal,
                    content = DeepTeal,
                    borderWidth = 1.5.dp
                )
            } else {
                // Locked and not part of the result: slightly faded so the revealed rows stand out.
                AnswerOptionColors(
                    container = CardWhite,
                    border = DeepTeal.copy(alpha = 0.35f),
                    content = DeepTeal.copy(alpha = 0.6f),
                    borderWidth = 1.5.dp
                )
            }

        // Both correct looks are the same on purpose; the marker and the screen-reader
        // text tell "your answer" and "the correct answer" apart.
        AnswerOptionState.SelectedCorrect,
        AnswerOptionState.CorrectRevealed ->
            AnswerOptionColors(
                container = Mint,
                border = DeepTeal,
                content = DeepTeal,
                borderWidth = 2.5.dp
            )

        AnswerOptionState.SelectedWrong ->
            AnswerOptionColors(
                container = ErrorContainer,
                border = ErrorRed,
                content = ErrorRed,
                borderWidth = 2.5.dp
            )
    }
}

// ---------- Previews ----------

// All states on the screen's Warm Ivory background. The last row is a locked, unpicked answer.
@Preview(showBackground = true, widthDp = 360)
@Composable
private fun AnswerOptionStatesPreview() {
    QuizBattleTheme {
        Column(
            modifier = Modifier
                .background(WarmIvory)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AnswerOption(label = "A", text = "Oxygen", onClick = { })
            AnswerOption(
                label = "B",
                text = "Carbon dioxide",
                onClick = { },
                state = AnswerOptionState.SelectedCorrect,
                enabled = false
            )
            AnswerOption(
                label = "C",
                text = "Nitrogen",
                onClick = { },
                state = AnswerOptionState.SelectedWrong,
                enabled = false
            )
            AnswerOption(
                label = "D",
                text = "Helium",
                onClick = { },
                state = AnswerOptionState.CorrectRevealed,
                enabled = false
            )
            AnswerOption(label = "A", text = "Oxygen", onClick = { }, enabled = false)
        }
    }
}

// A long answer should wrap onto more lines without squeezing the marker.
@Preview(showBackground = true, widthDp = 360)
@Composable
private fun AnswerOptionLongTextPreview() {
    QuizBattleTheme {
        Column(
            modifier = Modifier
                .background(WarmIvory)
                .padding(16.dp)
        ) {
            AnswerOption(
                label = "B",
                text = "A much longer answer that needs more than one line to fit on a small phone screen",
                onClick = { },
                state = AnswerOptionState.SelectedWrong,
                enabled = false
            )
        }
    }
}