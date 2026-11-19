package com.quizbattle.app.components

import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.DisabledGray
import com.quizbattle.app.ui.theme.DisabledText
import com.quizbattle.app.ui.theme.WarmIvory

/**
 * A filled button. By default it is Deep Teal with ivory text.
 * For a Coral button, pass containerColor = Coral and contentColor = CharcoalGreen.
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = DeepTeal,
    contentColor: Color = WarmIvory,
    height: Dp = 52.dp
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(height),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = DisabledGray,
            disabledContentColor = DisabledText
        )
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}