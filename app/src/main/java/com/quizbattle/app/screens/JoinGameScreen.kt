
package com.quizbattle.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.ui.theme.CardWhite
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.DeepTeal
import com.quizbattle.app.ui.theme.DisabledGray
import com.quizbattle.app.ui.theme.DisabledText
import com.quizbattle.app.ui.theme.ErrorContainer
import com.quizbattle.app.ui.theme.ErrorRed
import com.quizbattle.app.ui.theme.Mint
import com.quizbattle.app.ui.theme.QuizBattleTheme

enum class JoinGameState {
    Idle,
    Connecting,
    Connected,
    Error
}

@Composable
fun JoinGameScreen(
    state: JoinGameState,
    nickname: String,
    hostIp: String,
    errorMessage: String = "Could not connect. Check the IP address and make sure you are connected to the host's Wi-Fi hotspot.",
    onNicknameChange: (String) -> Unit,
    onHostIpChange: (String) -> Unit,
    onJoinClick: () -> Unit,
    onTryAgainClick: () -> Unit,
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
            title = "Join Game",
            onBackClick = onBackClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Connect to the host's Wi-Fi hotspot first.",
                fontSize = 11.sp,
                color = CharcoalGreen
            )

            JoinGameInput(
                value = nickname,
                placeholder = "Nickname",
                readOnly = state != JoinGameState.Idle,
                onValueChange = onNicknameChange
            )

            JoinGameInput(
                value = hostIp,
                placeholder = "Host IP, e.g. 192.168.43.1",
                readOnly = state != JoinGameState.Idle,
                onValueChange = onHostIpChange
            )

            when (state) {
                JoinGameState.Idle -> {
                    JoinActionButton(
                        text = "Connect",
                        enabled = true,
                        onClick = onJoinClick
                    )

                    Text(
                        text = "No internet needed. Both devices must use the same hotspot.",
                        fontSize = 10.sp,
                        color = CharcoalGreen
                    )
                }

                JoinGameState.Connecting -> {
                    JoinActionButton(
                        text = "Connecting...",
                        enabled = false,
                        onClick = {}
                    )

                    JoinStatusBanner(
                        backgroundColor = Mint,
                        contentColor = CharcoalGreen
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            color = DeepTeal,
                            strokeWidth = 2.dp
                        )

                        Text(
                            text = "Connecting to $hostIp...",
                            fontSize = 10.sp,
                            color = CharcoalGreen
                        )
                    }
                }

                JoinGameState.Connected -> {
                    JoinStatusBanner(
                        backgroundColor = Mint,
                        contentColor = CharcoalGreen
                    ) {
                        Text(
                            text = "✓",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = DeepTeal
                        )

                        Text(
                            text = "Connected! Waiting for host to start...",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CharcoalGreen
                        )
                    }
                }

                JoinGameState.Error -> {
                    JoinStatusBanner(
                        backgroundColor = ErrorContainer,
                        contentColor = ErrorRed
                    ) {
                        Text(
                            text = "✕",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ErrorRed
                        )

                        Text(
                            text = errorMessage,
                            fontSize = 10.sp,
                            color = ErrorRed
                        )
                    }

                    JoinStatusBanner(
                        backgroundColor = ErrorContainer,
                        contentColor = ErrorRed
                    ) {
                        Text(
                            text = "✕",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ErrorRed
                        )

                        Text(
                            text = " In case of persistent connection error, check if VPN is enabled for host or player and disable it to connect.",
                            fontSize = 10.sp,
                            color = ErrorRed
                        )

                    }

                    JoinActionButton(
                        text = "Try Again",
                        enabled = true,
                        onClick = onTryAgainClick
                    )
                }
            }
        }
    }
}

@Composable
private fun JoinGameInput(
    value: String,
    placeholder: String,
    readOnly: Boolean,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth(),
        placeholder = {
            Text(
                text = placeholder,
                fontSize = 11.sp,
                color = CharcoalGreen
            )
        },
        singleLine = true,
        readOnly = readOnly,
        shape = RoundedCornerShape(9.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = CharcoalGreen,
            unfocusedTextColor = CharcoalGreen,
            focusedContainerColor = CardWhite,
            unfocusedContainerColor = CardWhite,
            focusedBorderColor = DeepTeal,
            unfocusedBorderColor = DeepTeal,
            cursorColor = DeepTeal
        ),
        textStyle = MaterialTheme.typography.bodySmall
    )
}

@Composable
private fun JoinActionButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(9.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Coral,
            contentColor = CharcoalGreen,
            disabledContainerColor = DisabledGray,
            disabledContentColor = DisabledText
        )
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun JoinStatusBanner(
    backgroundColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
    content: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(9.dp)
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        content()
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun JoinGameIdlePreview() {
    QuizBattleTheme {
        JoinGameScreen(
            state = JoinGameState.Idle,
            nickname = "",
            hostIp = "",
            onNicknameChange = {},
            onHostIpChange = {},
            onJoinClick = {},
            onTryAgainClick = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun JoinGameConnectingPreview() {
    QuizBattleTheme {
        JoinGameScreen(
            state = JoinGameState.Connecting,
            nickname = "Mika",
            hostIp = "192.168.43.1",
            onNicknameChange = {},
            onHostIpChange = {},
            onJoinClick = {},
            onTryAgainClick = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun JoinGameConnectedPreview() {
    QuizBattleTheme {
        JoinGameScreen(
            state = JoinGameState.Connected,
            nickname = "Mika",
            hostIp = "192.168.43.1",
            onNicknameChange = {},
            onHostIpChange = {},
            onJoinClick = {},
            onTryAgainClick = {},
            onBackClick = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 740)
@Composable
private fun JoinGameErrorPreview() {
    QuizBattleTheme {
        JoinGameScreen(
            state = JoinGameState.Error,
            nickname = "Mika",
            hostIp = "192.168.43.1",
            onNicknameChange = {},
            onHostIpChange = {},
            onJoinClick = {},
            onTryAgainClick = {},
            onBackClick = {}
        )
    }
}
