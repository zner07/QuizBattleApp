package com.quizbattle.app.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.DisabledText
import com.quizbattle.app.ui.theme.ErrorRed

/**
 * A text box with a grey hint (placeholder).
 * If errorMessage is not null, the box turns red and the message appears below it.
 */
@Composable
fun QuizTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        singleLine = singleLine,
        isError = errorMessage != null,
        shape = MaterialTheme.shapes.medium,
        placeholder = {
            Text(text = placeholder, style = MaterialTheme.typography.bodyMedium)
        },
        supportingText = if (errorMessage != null) {
            {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = ErrorRed
                )
            }
        } else {
            null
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