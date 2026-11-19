package com.quizbattle.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

// Connects our palette to Material 3's color roles.
private val QuizBattleColorScheme = lightColorScheme(
    primary = DeepTeal,
    onPrimary = WarmIvory,
    secondary = Coral,
    onSecondary = CharcoalGreen,
    tertiary = Mint,
    onTertiary = CharcoalGreen,
    background = WarmIvory,
    onBackground = CharcoalGreen,
    surface = CardWhite,
    onSurface = CharcoalGreen,
    outline = DeepTeal,
    error = ErrorRed,
    onError = CardWhite,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorRed
)

// Rounded corners used by buttons, cards and text fields.
private val QuizBattleShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun QuizBattleTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = QuizBattleColorScheme,
        typography = AppTypography,
        shapes = QuizBattleShapes,
        content = content
    )
}