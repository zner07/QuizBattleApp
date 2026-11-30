
package com.quizbattle.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.components.PrimaryButton
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.Mint
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.QuizBattleTheme

@Composable
fun MultiplayerMenuScreen(
    onBackClick: () -> Unit,
    onHostGameClick: () -> Unit,
    onJoinGameClick: () -> Unit,
    onPreviewDemoClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        AppTopBar(title = "Multiplayer", onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(Mint)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "All devices must join the same Wi-Fi hotspot.\nInternet is not required",
                    style = MaterialTheme.typography.bodySmall,
                    color = CharcoalGreen,
                    textAlign = TextAlign.Center
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(CardWhite)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Host Game",
                        textAlign = TextAlign.Left,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "1. Turn on your phone hotspot.\n" +
                                "2. Tap \"Host Game\".\n" +
                                "3. Share your IP with up to 3 friends.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CharcoalGreen,
                        textAlign = TextAlign.Left
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PrimaryButton(
                        text = "Host Game",
                        onClick = onHostGameClick,
                        modifier = Modifier.fillMaxWidth(),
                        height = 60.dp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(CardWhite)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Join Game",
                        textAlign = TextAlign.Left,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Connect to a host using their IP address and your nickname.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CharcoalGreen,
                        textAlign = TextAlign.Left
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PrimaryButton(
                        text = "Join Game",
                        onClick = onJoinGameClick,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = Coral,
                        contentColor = CharcoalGreen,
                        height = 60.dp
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.medium)
                    .background(CardWhite)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Demo Preview",
                        fontWeight = FontWeight.Bold,
                        color = DeepTeal
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = "Try the multiplayer gameplay and results screens using sample demo data. No devices will connect.",
                        style = MaterialTheme.typography.bodySmall,
                        color = CharcoalGreen
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    PrimaryButton(
                        text = "Preview Demo",
                        onClick = onPreviewDemoClick,
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = Mint,
                        contentColor = CharcoalGreen,
                        height = 56.dp
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun MultiplayerMenuScreenPreview() {
    QuizBattleTheme {
        MultiplayerMenuScreen(
            onHostGameClick = {},
            onBackClick = {},
            onJoinGameClick = {},
            onPreviewDemoClick = {}
        )
    }
}
