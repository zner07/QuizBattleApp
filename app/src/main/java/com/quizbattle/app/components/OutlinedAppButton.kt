package com.quizbattle.app.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.height
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.DisabledGray
import com.quizbattle.app.ui.theme.DisabledText

/**
 * A button with an outline and no fill. Default color is Deep Teal.
 * For the red Delete button, pass color = ErrorRed.
 */
@Composable
fun OutlinedAppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = DeepTeal,
    height: Dp = 48.dp
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(height),
        enabled = enabled,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(2.dp, if (enabled) color else DisabledGray),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = color,
            disabledContentColor = DisabledText
        )
    ) {
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}