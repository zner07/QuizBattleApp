package com.quizbattle.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.quizbattle.app.components.OutlinedAppButton
import com.quizbattle.app.components.PrimaryButton
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.Mint
import com.quizbattle.app.ui.theme.QuizBattleTheme

/**
 * Home screen (blueprint slide 2): the dashboard with the main actions.
 * Each button has its own callback. HomeScreen does not know where the buttons
 * lead; the navigation code (Part E and later steps) will decide that.
 */
@Composable
fun HomeScreen(
    onCreateQuizClick: () -> Unit,
    onSinglePlayerClick: () -> Unit,
    onMultiplayerClick: () -> Unit,
    onMyQuizzesClick: () -> Unit,
    onGameHistoryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        // ----- Welcome text -----
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Coral)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "Welcome to QuizBattle!",
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalGreen.copy(alpha = 0.75f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Ready to battle?",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(20.dp))

        // ----- Main actions -----
        // Create Quiz is the most prominent: Coral and taller than the others.
        PrimaryButton(
            text = "+ Create Quiz",
            onClick = onCreateQuizClick,
            modifier = Modifier.fillMaxWidth(),
            containerColor = Coral,
            contentColor = CharcoalGreen,
            height = 72.dp
        )

        Spacer(modifier = Modifier.height(12.dp))

        PrimaryButton(
            text = "Single Player",
            onClick = onSinglePlayerClick,
            modifier = Modifier.fillMaxWidth(),
            height = 60.dp
        )

        Spacer(modifier = Modifier.height(12.dp))

        PrimaryButton(
            text = "Multiplayer (Wi-Fi Hotspot)",
            onClick = onMultiplayerClick,
            modifier = Modifier.fillMaxWidth(),
            height = 60.dp
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Two outlined buttons side by side, sharing the width equally.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedAppButton(
                text = "My Quizzes",
                onClick = onMyQuizzesClick,
                modifier = Modifier.weight(1f)
            )
            OutlinedAppButton(
                text = "Game History",
                onClick = onGameHistoryClick,
                modifier = Modifier.weight(1f)
            )
        }

        // This flexible space pushes the banner to the bottom of the screen.
        Spacer(modifier = Modifier.weight(1f))

        // ----- Offline banner -----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(Mint)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Works offline. No internet needed.",
                style = MaterialTheme.typography.bodySmall,
                color = CharcoalGreen,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun HomeScreenPreview() {
    QuizBattleTheme {
        HomeScreen(
            onCreateQuizClick = { },
            onSinglePlayerClick = { },
            onMultiplayerClick = { },
            onMyQuizzesClick = { },
            onGameHistoryClick = { }
        )
    }
}