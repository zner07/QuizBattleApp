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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.DisabledGray
import com.quizbattle.app.ui.theme.Mint
import com.quizbattle.app.ui.theme.QuizBattleTheme
import kotlin.String


@Composable
fun HostLobbyScreen(
    quizTitle: String,
    ipAddress: String,
    port: Int,
    hostName: String,
    connectedPlayers: List<String>,
    onBackClick: () -> Unit,
    onStartGame: () -> Unit
) {
    val isReady = connectedPlayers.isNotEmpty()
    val totalSlots = 4
    val emptySlotCount = totalSlots - (1 + connectedPlayers.size)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {

        AppTopBar(title = "Host Lobby", onBackClick = onBackClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ){
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.CenterStart
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Room status",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Box(
                            modifier = Modifier
                                  .clip(RoundedCornerShape(40))
                                .background(if(isReady) Mint else
                                    MaterialTheme.colorScheme.outlineVariant)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                ,
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isReady) "Ready" else "Waiting",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Column {
                        Text(
                            text = quizTitle,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        Row {
                            Text(
                                text = "Your IP: $ipAddress | Port $port",
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background( Mint )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isReady) "${connectedPlayers.size} players connected. Ready to start!" else
                        "Waiting for players to join. Share your IP with friends on hotspot.",
                    color = CharcoalGreen
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Column(modifier = Modifier
                .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Players (${1 + connectedPlayers.size}/$totalSlots)",
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 4.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Column {
                    PlayerSlotCard(
                        name = "$hostName - Host",
                    )

                    connectedPlayers.forEachIndexed { _, player ->
                        PlayerSlotCard(
                            name = "$player - Connected",
                        )
                    }

                    repeat(emptySlotCount) {
                        Spacer(modifier = Modifier.height(12.dp))

                        PlayerSlotCard(
                            name = "Open slot",
                            isDashed = true,
                        )
                    }
                }
            }

            Box(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {

            }

        }
        PrimaryButton(
            text = "Start Game",
            onClick = onStartGame,
            containerColor = Coral,
            contentColor = CharcoalGreen,
            height = 60.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        )

    }
}

@Composable
fun PlayerSlotCard(name: String, isDashed: Boolean = false) {
    val containerShape = RoundedCornerShape(16.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .padding(start = 4.dp, end = 16.dp, top = 2.dp, bottom = 2.dp)
            .clip(containerShape)
            .background(
                color = if (isDashed) DisabledGray else
                    CardWhite
            )

    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = name,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = if (name!="Open slot") TextAlign.Start else TextAlign.Center

            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun HostLobbyScreenPreview() {
    QuizBattleTheme {
        HostLobbyScreen(
            quizTitle= "Science Basics",
            ipAddress= "192.168.43.1",
            port= 8888,
            hostName= "Alex",
            connectedPlayers=  listOf("Mika", "Jon"),
            onBackClick= {},
            onStartGame= {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun HostLobbyScreenEmptyPreview() {
    QuizBattleTheme {
        HostLobbyScreen(
            quizTitle= "Science Basics",
            ipAddress= "192.168.43.1",
            port= 8888,
            hostName= "Alex",
            connectedPlayers=  listOf(),
            onBackClick= {},
            onStartGame= {}
        )
    }
}
