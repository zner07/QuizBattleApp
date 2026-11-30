package com.quizbattle.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.QuizBattleTheme
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding

/**
 * Display data for one completed game.
 * This is a temporary UI model, not a Room database entity.
 */
data class GameHistoryItem(
    val id: Long,
    val quizTitle: String,
    val playedAt: String,
    val correctCount: Int,
    val totalQuestions: Int,
    val scorePercent: Int,
    val modeLabel: String = "Single Player",
    val playerName: String = "You",
    val rank: Int? = null,
    val scorePoints: Int = 0
)

/**
 * Game History screen.
 *
 * The caller supplies the history list.
 * This screen only displays the records and handles Back navigation.
 */
@Composable
fun GameHistoryScreen(
    games: List<GameHistoryItem>,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AppTopBar(
            title = "Game History",
            onBackClick = onBackClick
        )

        if (games.isEmpty()) {
            EmptyHistoryState()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = games,
                    key = { it.id }
                ) { game ->
                    GameHistoryCard(game = game)
                }
            }
        }
    }
}

/** Displays one completed game record. */
@Composable
private fun GameHistoryCard(
    game: GameHistoryItem
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = CardWhite
        ),
        border = BorderStroke(
            1.dp,
            DeepTeal.copy(alpha = 0.12f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = game.quizTitle,
                style = MaterialTheme.typography.titleMedium,
                color = CharcoalGreen,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = game.playedAt,
                style = MaterialTheme.typography.bodySmall,
                color = CharcoalGreen.copy(alpha = 0.65f)
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = if (game.modeLabel.contains("Multiplayer", ignoreCase = true))
                    "Player: ${game.playerName}" +
                        (game.rank?.let { " • Rank #$it" } ?: "")
                else
                    game.playerName,
                style = MaterialTheme.typography.bodySmall,
                color = CharcoalGreen.copy(alpha = 0.75f)
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = game.modeLabel,
                style = MaterialTheme.typography.bodySmall,
                color = DeepTeal
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Score",
                        style = MaterialTheme.typography.bodySmall,
                        color = CharcoalGreen.copy(alpha = 0.7f)
                    )

                    Text(
                        text = "${game.correctCount} / ${game.totalQuestions}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = DeepTeal
                    )
                }

                Text(
                    text = "${game.scorePercent}%",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = Coral
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Correct answers: ${game.correctCount} of ${game.totalQuestions}",
                style = MaterialTheme.typography.bodySmall,
                color = CharcoalGreen.copy(alpha = 0.75f)
            )
        }
    }
}

/** Shown when the player has no recorded games. */
@Composable
private fun EmptyHistoryState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium,
            colors = CardDefaults.cardColors(
                containerColor = CardWhite
            ),
            border = BorderStroke(
                1.dp,
                DeepTeal.copy(alpha = 0.4f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No game history yet.",
                    style = MaterialTheme.typography.titleMedium,
                    color = CharcoalGreen,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Complete a game to see your results here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CharcoalGreen.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ---------- Previews: sample data is used only in previews ----------

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GameHistoryScreenPreview() {
    QuizBattleTheme {
        GameHistoryScreen(
            games = listOf(
                GameHistoryItem(
                    id = 1,
                    quizTitle = "Science Basics",
                    playedAt = "November 29, 2026",
                    correctCount = 9,
                    totalQuestions = 10,
                    scorePercent = 90
                ),
                GameHistoryItem(
                    id = 2,
                    quizTitle = "Math Review",
                    playedAt = "November 28, 2026",
                    correctCount = 4,
                    totalQuestions = 5,
                    scorePercent = 80
                ),
                GameHistoryItem(
                    id = 3,
                    quizTitle = "World History",
                    playedAt = "November 27, 2026",
                    correctCount = 6,
                    totalQuestions = 10,
                    scorePercent = 60
                )
            ),
            onBackClick = { }
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun GameHistoryScreenEmptyPreview() {
    QuizBattleTheme {
        GameHistoryScreen(
            games = emptyList(),
            onBackClick = { }
        )
    }
}

