package com.quizbattle.app.navigation

import androidx.compose.runtime.DisposableEffect
import com.quizbattle.app.network.TcpMultiplayerHost
import com.quizbattle.app.network.TcpMultiplayerClient
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.models.Quiz
import com.quizbattle.app.data.local.entity.GameHistoryEntity
import com.quizbattle.app.screens.CreateQuizScreen
import com.quizbattle.app.screens.EditQuizScreen
import com.quizbattle.app.screens.GameHistoryScreen
import com.quizbattle.app.screens.GameHistoryItem
import com.quizbattle.app.screens.HomeScreen
import com.quizbattle.app.screens.MultiplayerMenuScreen
import com.quizbattle.app.screens.MyQuizzesScreen
import com.quizbattle.app.screens.QuizSummary
import com.quizbattle.app.screens.SinglePlayerGameScreen
import com.quizbattle.app.screens.SinglePlayerResultsScreen
import com.quizbattle.app.screens.SinglePlayerSetupScreen
import com.quizbattle.app.screens.SplashScreen
import com.quizbattle.app.screens.HostLobbyScreen
import com.quizbattle.app.screens.HostQuizScreen
import com.quizbattle.app.screens.JoinGameScreen
import com.quizbattle.app.screens.JoinGameState
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.ErrorRed
import com.quizbattle.app.viewmodel.QuizViewModel
import com.quizbattle.app.viewmodel.SinglePlayerViewModel
import com.quizbattle.app.models.GameSession
import com.quizbattle.app.models.startGameSession
import com.quizbattle.app.screens.MultiplayerDemoSetupScreen
import com.quizbattle.app.screens.MultiplayerGameScreen
import com.quizbattle.app.screens.MultiplayerResultsScreen
import com.quizbattle.app.screens.MultiplayerResultItem

/**
 * The app's navigation map. It decides which screen is shown for each route
 * and what happens when a screen asks to go somewhere else.
 */
private const val WIFI_MULTIPLAYER_GAME = "wifi_multiplayer_game"
private const val WIFI_MULTIPLAYER_RESULTS = "wifi_multiplayer_results"
@Composable
fun QuizBattleNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val context = LocalContext.current

    // ONE ViewModel shared by every screen.
    val quizViewModel: QuizViewModel = viewModel()

    // ONE ViewModel for the single-player game.
    val singlePlayerViewModel: SinglePlayerViewModel = viewModel()

    // Separate state for the multiplayer preview demo.
    var multiplayerDemoSession by remember {
        mutableStateOf<GameSession?>(null)
    }

    // null = still loading, empty list = loaded but no quizzes.
    val quizzes by quizViewModel.quizzes.collectAsState()
    val gameHistory by quizViewModel.gameHistory.collectAsState()
    val errorMessage by quizViewModel.errorMessage.collectAsState()

    var loadFailed by rememberSaveable { mutableStateOf(false) }

    var hostedQuizTitle by rememberSaveable {
        mutableStateOf("")
    }

    var hostedQuestionCount by rememberSaveable {
        mutableStateOf(0)
    }

    var joinNickname by rememberSaveable {
        mutableStateOf("")
    }

    var joinHostIp by rememberSaveable {
        mutableStateOf("")
    }

    // Shared multiplayer connection state.
    // Shared multiplayer connection state.
    var hostedQuiz by remember {
        mutableStateOf<Quiz?>(null)
    }

    var hostIp by remember {
        mutableStateOf("Starting...")
    }

    var connectedPlayers by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    // Actual Wi-Fi multiplayer game state.
    var wifiGameSession by remember {
        mutableStateOf<GameSession?>(null)
    }
    var wifiQuestionIndex by remember { mutableStateOf(0) }
    var wifiRemainingSeconds by remember { mutableStateOf(30) }
    var wifiSelectedAnswerIndex by remember { mutableStateOf(-1) }
    var wifiCorrectAnswerIndex by remember { mutableStateOf<Int?>(null) }
    var wifiAnswerLocked by remember { mutableStateOf(false) }
    var wifiScores by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var wifiCorrectCounts by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var wifiSubmittedAnswers by remember { mutableStateOf<Map<String, Int>>(emptyMap()) }
    var wifiResults by remember { mutableStateOf<List<MultiplayerResultItem>>(emptyList()) }
    var wifiSessionId by remember { mutableStateOf("") }
    var wifiQuizTitle by remember { mutableStateOf("") }

    // Question data received by joining clients.
    var wifiQuestionText by remember { mutableStateOf("") }
    var wifiAnswers by remember { mutableStateOf<List<String>>(emptyList()) }
    var wifiTotalQuestions by remember { mutableStateOf(0) }
    var wifiIsHost by remember { mutableStateOf(false) }

    val hostHolder = remember {
        mutableStateOf<TcpMultiplayerHost?>(null)
    }

    val clientHolder = remember {
        mutableStateOf<TcpMultiplayerClient?>(null)
    }

// Clean up connections only when the entire NavHost is disposed.
    DisposableEffect(Unit) {
        onDispose {
            hostHolder.value?.stop()
            hostHolder.value = null

            clientHolder.value?.disconnect()
            clientHolder.value = null
        }
    }

    // A short message at the bottom of the screen.
    val showShortToast: (String) -> Unit = { message ->
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    // Shows each database error once as a Toast.
    LaunchedEffect(errorMessage) {
        val message = quizViewModel.errorMessage.value ?: return@LaunchedEffect

        if (quizViewModel.quizzes.value == null) {
            loadFailed = true
        }

        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        quizViewModel.clearError()
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {
        // ---------- Splash ----------

        composable(Routes.SPLASH) {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.SPLASH) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        // ---------- Home ----------

        composable(Routes.HOME) {
            HomeScreen(
                onCreateQuizClick = {
                    navController.navigate(Routes.CREATE_QUIZ)
                },
                onSinglePlayerClick = {
                    if (navController.isOn(Routes.HOME)) {
                        navController.navigate(Routes.singlePlayerSetup())
                    }
                },
                onMultiplayerClick = {
                    navController.navigate(Routes.MULTIPLAYER_MENU)
                },
                onMyQuizzesClick = {
                    navController.navigate(Routes.MY_QUIZZES)
                },
                onGameHistoryClick = {
                    navController.navigate(Routes.GAME_HISTORY)
                }
            )
        }

        // ---------- Multiplayer Menu ----------

        composable(Routes.MULTIPLAYER_MENU) {
            MultiplayerMenuScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onHostGameClick = {
                    navController.navigate(Routes.HOST_QUIZ)
                },
                onJoinGameClick = {
                    navController.navigate(Routes.JOIN_GAME)
                },
                onPreviewDemoClick = {
                    navController.navigate(Routes.MULTIPLAYER_DEMO)
                }
            )
        }


// ---------- Multiplayer Demo: Setup ----------

        composable(Routes.MULTIPLAYER_DEMO) {
            val loadedQuizzes = quizzes

            if (loadedQuizzes == null) {
                StatusScreen(
                    title = "Demo Setup",
                    showError = loadFailed,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            } else {
                MultiplayerDemoSetupScreen(
                    quizzes = loadedQuizzes.toQuizSummaries(),
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onStartDemo = { quizId, questionCount ->
                        val selectedQuiz = loadedQuizzes.firstOrNull {
                            it.id == quizId
                        }

                        val session = selectedQuiz?.let {
                            startGameSession(it, questionCount)
                        }

                        if (session == null) {
                            showShortToast("This quiz can't be played.")
                        } else {
                            multiplayerDemoSession = session
                            navController.navigate(Routes.MULTIPLAYER_GAME)
                        }
                    }
                )
            }
        }

// ---------- Multiplayer Demo: Gameplay ----------

        composable(Routes.MULTIPLAYER_GAME) {
            val session = multiplayerDemoSession

            if (session == null) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else {
                MultiplayerGameScreen(
                    questionNumber = session.currentQuestionNumber,
                    totalQuestions = session.totalQuestions,
                    remainingSeconds = 30,
                    questionText = session.currentQuestion.text,
                    answers = session.currentQuestion.answers,
                    selectedAnswerIndex = session.selectedAnswerIndex,
                    correctAnswerIndex = if (session.isAnswered) {
                        session.currentQuestion.correctAnswerIndex
                    } else {
                        null
                    },
                    isAnswerLocked = session.isAnswered,
                    onAnswerSelected = { answerIndex ->
                        if (!session.isAnswered) {
                            multiplayerDemoSession = session.selectAnswer(answerIndex)
                        }
                    },
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onNextClick = {
                        multiplayerDemoSession =
                            multiplayerDemoSession?.nextQuestion()
                    },
                    onSeeResultsClick = {
                        if (multiplayerDemoSession?.isFinished == true) {
                            navController.navigate(Routes.MULTIPLAYER_RESULTS)
                        }
                    }
                )
            }
        }

// ---------- Multiplayer Demo: Results ----------

        composable(Routes.MULTIPLAYER_RESULTS) {
            val session = multiplayerDemoSession

            if (session == null || !session.isFinished) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else {
                val demoPlayers = listOf(
                    Triple("You (Demo)", session.correctCount, true),
                    Triple(
                        "Sample Player 1",
                        (session.totalQuestions * 0.8).toInt(),
                        false
                    ),
                    Triple(
                        "Sample Player 2",
                        (session.totalQuestions * 0.6).toInt(),
                        false
                    ),
                    Triple(
                        "Sample Player 3",
                        (session.totalQuestions * 0.4).toInt(),
                        false
                    )
                )

                val leaderboard = demoPlayers
                    .sortedByDescending { it.second }
                    .mapIndexed { index, player ->
                        MultiplayerResultItem(
                            playerName = player.first,
                            score = player.second * 100,
                            correctAnswers = player.second,
                            rank = index + 1
                        )
                    }

                MultiplayerResultsScreen(
                    quizTitle = session.quizTitle,
                    results = leaderboard,
                    onBackToHomeClick = {
                        if (navController.popBackStack(
                                Routes.HOME,
                                inclusive = false
                            )
                        ) {
                            multiplayerDemoSession = null
                        }
                    }
                )
            }
        }


        // ---------- Wi-Fi Multiplayer: Results ----------

        composable(WIFI_MULTIPLAYER_RESULTS) {
            MultiplayerResultsScreen(
                quizTitle = wifiQuizTitle,
                results = wifiResults,
                onBackToHomeClick = {
                    navController.popBackStack(
                        Routes.HOME,
                        inclusive = false
                    )
                }
            )
        }

        // ---------- Host Quiz: Select Quiz ----------

        composable(Routes.HOST_QUIZ) {
            val loadedQuizzes = quizzes

            if (loadedQuizzes == null) {
                StatusScreen(
                    title = "Select Quiz",
                    showError = loadFailed,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            } else {
                HostQuizScreen(
                    quizzes = loadedQuizzes.toQuizSummaries(),
                    initialQuizId = null,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onCreateRoom = { quizId, questionCount ->
                        val selectedQuiz = loadedQuizzes.firstOrNull {
                            it.id == quizId
                        }

                        if (selectedQuiz == null) {
                            showShortToast("That quiz is no longer available.")
                        } else {
                            hostedQuizTitle = selectedQuiz.title
                            hostedQuestionCount = questionCount
                            hostedQuiz = selectedQuiz

                            navController.navigate(Routes.HOST_LOBBY)
                        }
                    }
                )
            }
        }


        // ---------- Host Lobby ----------
        composable(Routes.HOST_LOBBY) {

            LaunchedEffect(Unit) {
                if (hostHolder.value == null) {
                    val host = TcpMultiplayerHost(
                        onHostReady = { ip, _ ->
                            hostIp = ip
                        },
                        onPlayersChanged = { players ->
                            connectedPlayers = players
                        },
                        onError = { message ->
    hostIp = "Unavailable"
    showShortToast("Host error: $message")
},
                        onClientMessage = { playerName, message ->
                            if (message.optString("type") == "answer") {
                                val questionIndex = message.optInt("questionIndex", -1)
                                val answerIndex = message.optInt("answerIndex", -1)

                                if (
                                    questionIndex == wifiQuestionIndex &&
                                    answerIndex in 0..3 &&
                                    !wifiAnswerLocked &&
                                    playerName !in wifiSubmittedAnswers
                                ) {
                                    val updatedAnswers =
                                        wifiSubmittedAnswers + (playerName to answerIndex)

                                    wifiSubmittedAnswers = updatedAnswers

                                    val participants = (connectedPlayers + "Host").distinct()

                                    if (participants.all { it in updatedAnswers }) {
                                        val correctIndex =
                                            wifiGameSession?.currentQuestion?.correctAnswerIndex ?: -1

                                        val updatedCounts = participants.associateWith { player ->
                                            val previous = wifiCorrectCounts[player] ?: 0

                                            if (updatedAnswers[player] == correctIndex) {
                                                previous + 1
                                            } else {
                                                previous
                                            }
                                        }

                                        wifiCorrectCounts = updatedCounts
                                        wifiScores = updatedCounts.mapValues { it.value * 100 }
                                        wifiCorrectAnswerIndex = correctIndex
                                        wifiAnswerLocked = true
                                        wifiRemainingSeconds = 0

                                        hostHolder.value?.broadcastToAll(
                                            org.json.JSONObject()
                                                .put("type", "question_result")
                                                .put("correctAnswerIndex", correctIndex)
                                        )
                                    }
                                }
                            }
                        }
                    )

                    hostHolder.value = host
                    host.start()
                }
            }

            HostLobbyScreen(
                quizTitle = hostedQuizTitle,
                ipAddress = hostIp,
                port = TcpMultiplayerHost.PORT,
                hostName = "Host",
                connectedPlayers = connectedPlayers,
                questionCount = hostedQuestionCount,
                onBackClick = {
                    hostHolder.value?.stop()
                    hostHolder.value = null
                    connectedPlayers = emptyList()
                    hostIp = "Starting..."
                    navController.popBackStack()
                },
                onStartGame = {
                    val quiz = hostedQuiz

                    if (quiz == null) {
                        showShortToast("No quiz selected.")
                    } else if (connectedPlayers.isEmpty()) {
                        showShortToast("Wait for at least one player to connect.")
                    } else {
                        val session = startGameSession(quiz, hostedQuestionCount)

                        if (session == null) {
                            showShortToast("This quiz can't be played.")
                        } else {
                            wifiGameSession = session
                            wifiSessionId = UUID.randomUUID().toString()
                            wifiIsHost = true
                            wifiQuizTitle = session.quizTitle
                            wifiTotalQuestions = session.totalQuestions
                            wifiQuestionIndex = 0
                            wifiRemainingSeconds = 30
                            wifiSelectedAnswerIndex = -1
                            wifiCorrectAnswerIndex = null
                            wifiAnswerLocked = false
                            wifiSubmittedAnswers = emptyMap()
                            val participants = (connectedPlayers + "Host").distinct()
                            wifiCorrectCounts = participants.associateWith { 0 }
                            wifiScores = participants.associateWith { 0 }

                            val question = session.currentQuestion
                            val answersJson = org.json.JSONArray().apply {
                                question.answers.forEach { put(it) }
                            }

                            val startMessage = org.json.JSONObject()
                                .put("type", "start_game")
                                .put("sessionId", wifiSessionId)
                                .put("quizTitle", session.quizTitle)
                                .put("totalQuestions", session.totalQuestions)
                                .put("questionNumber", 1)
                                .put("questionIndex", 0)
                                .put("questionText", question.text)
                                .put("answers", answersJson)
                                .put("remainingSeconds", 30)

                            hostHolder.value?.broadcastToAll(startMessage)

                            navController.navigate(WIFI_MULTIPLAYER_GAME) {
                                launchSingleTop = true
                            }
                        }
                    }
                }
            )
        }

        // ---------- Join Game ----------

        composable(Routes.JOIN_GAME) {
            var joinState by remember {
                mutableStateOf(JoinGameState.Idle)
            }

            var joinError by remember {
                mutableStateOf(
                    "Could not connect. Check the IP address and hotspot."
                )
            }

            fun connectToHost() {
                if (joinNickname.isBlank()) {
                    joinError = "Please enter a nickname."
                    joinState = JoinGameState.Error
                    return
                }

                if (joinHostIp.isBlank()) {
                    joinError = "Please enter the host IP address."
                    joinState = JoinGameState.Error
                    return
                }

                clientHolder.value?.disconnect()

                joinState = JoinGameState.Connecting

                val client = TcpMultiplayerClient(
                    onConnected = { acceptedNickname ->
                        joinNickname = acceptedNickname
                        joinState = JoinGameState.Connected
                        showShortToast("Connected to host!")
                    },
                    onMessage = { message ->
                        when (message.optString("type")) {
                            "start_game" -> {
                                val answersArray =
                                    message.optJSONArray("answers")
                                        ?: org.json.JSONArray()

                                wifiIsHost = false
                                wifiSessionId = message.optString("sessionId", "")
                                wifiQuizTitle = message.optString("quizTitle", "Multiplayer Quiz")
                                wifiTotalQuestions = message.optInt("totalQuestions", 0)
                                wifiQuestionIndex = message.optInt("questionIndex", 0)
                                wifiQuestionText = message.optString("questionText", "")
                                wifiAnswers = List(answersArray.length()) {
                                    answersArray.optString(it)
                                }
                                wifiRemainingSeconds = message.optInt("remainingSeconds", 30)
                                wifiSelectedAnswerIndex = -1
                                wifiCorrectAnswerIndex = null
                                wifiAnswerLocked = false

                                navController.navigate(WIFI_MULTIPLAYER_GAME) {
                                    launchSingleTop = true
                                }
                            }

                            "timer_tick" -> {
                                wifiRemainingSeconds =
                                    message.optInt("remainingSeconds", wifiRemainingSeconds)
                            }

                            "question_result" -> {
                                wifiCorrectAnswerIndex =
                                    message.optInt("correctAnswerIndex", -1)
                                wifiAnswerLocked = true
                            }

                            "next_question" -> {
                                val answersArray =
                                    message.optJSONArray("answers")
                                        ?: org.json.JSONArray()

                                wifiQuestionIndex = message.optInt(
                                    "questionIndex",
                                    wifiQuestionIndex + 1
                                )
                                wifiQuestionText = message.optString("questionText", "")
                                wifiAnswers = List(answersArray.length()) {
                                    answersArray.optString(it)
                                }
                                wifiRemainingSeconds = message.optInt("remainingSeconds", 30)
                                wifiSelectedAnswerIndex = -1
                                wifiCorrectAnswerIndex = null
                                wifiAnswerLocked = false
                            }

                            "game_finished" -> {
                                val resultsArray =
                                    message.optJSONArray("results")
                                        ?: org.json.JSONArray()

                                wifiResults = List(resultsArray.length()) { index ->
                                    val item = resultsArray.getJSONObject(index)

                                    MultiplayerResultItem(
                                        playerName = item.optString("playerName", "Player"),
                                        score = item.optInt("score", 0),
                                        correctAnswers = item.optInt("correctAnswers", 0),
                                        rank = item.optInt("rank", index + 1)
                                    )
                                }

                                                                wifiSessionId = message.optString("sessionId", wifiSessionId)

                                val ownResult = wifiResults.firstOrNull {
                                    it.playerName.equals(joinNickname, ignoreCase = true)
                                }

                                if (ownResult != null && wifiSessionId.isNotBlank()) {
                                    val total = wifiTotalQuestions
                                    quizViewModel.saveGameHistory(
                                        GameHistoryEntity(
                                            sessionId = wifiSessionId,
                                            quizTitle = wifiQuizTitle,
                                            playedAtMillis = System.currentTimeMillis(),
                                            playerName = ownResult.playerName,
                                            correctCount = ownResult.correctAnswers,
                                            totalQuestions = total,
                                            scorePercent = if (total > 0) {
                                                (ownResult.correctAnswers * 100) / total
                                            } else {
                                                0
                                            },
                                            modeLabel = "Wi-Fi Multiplayer",
                                            rank = ownResult.rank,
                                            scorePoints = ownResult.score
                                        )
                                    )
                                }
navController.navigate(WIFI_MULTIPLAYER_RESULTS) {
                                    launchSingleTop = true
                                }
                            }

                            "lobby_update" -> {
                                // Lobby updates are handled by the host.
                            }
                        }
                    },
                    onDisconnected = { message ->
                        joinError = message
                        joinState = JoinGameState.Error
                    }
                )

                clientHolder.value = client

                client.connect(
                    hostIp = joinHostIp.trim(),
                    nickname = joinNickname.trim()
                )
            }

            JoinGameScreen(
                state = joinState,
                nickname = joinNickname,
                hostIp = joinHostIp,
                errorMessage = joinError,
                onNicknameChange = {
                    joinNickname = it
                },
                onHostIpChange = {
                    joinHostIp = it
                },
                onJoinClick = {
                    connectToHost()
                },
                onTryAgainClick = {
                    connectToHost()
                },
                onBackClick = {
                    clientHolder.value?.disconnect()
                    clientHolder.value = null
                    navController.popBackStack()
                }
            )
        }


        // ---------- Game History ----------

                // Wi-Fi Multiplayer Gameplay
        composable(WIFI_MULTIPLAYER_GAME) {
            val session = wifiGameSession

            if (wifiIsHost && session == null) {
                LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            } else {
                // WIFI_HOST_TIMER_AND_REVEAL
                LaunchedEffect(wifiQuestionIndex, wifiIsHost, session) {
                    if (wifiIsHost && session != null) {
                        while (wifiRemainingSeconds > 0 && !wifiAnswerLocked) {
                            kotlinx.coroutines.delay(1000)

                            if (!wifiAnswerLocked && wifiRemainingSeconds > 0) {
                                wifiRemainingSeconds -= 1

                                hostHolder.value?.broadcastToAll(
                                    org.json.JSONObject()
                                        .put("type", "timer_tick")
                                        .put("remainingSeconds", wifiRemainingSeconds)
                                )
                            }
                        }

                        if (!wifiAnswerLocked && wifiRemainingSeconds <= 0) {
                            val correctIndex =
                                session.currentQuestion.correctAnswerIndex

                            val participants = (connectedPlayers + "Host").distinct()
                            val updatedCounts = participants.associateWith { player ->
                                val previous = wifiCorrectCounts[player] ?: 0

                                if (wifiSubmittedAnswers[player] == correctIndex) {
                                    previous + 1
                                } else {
                                    previous
                                }
                            }

                            wifiCorrectCounts = updatedCounts
                            wifiScores = updatedCounts.mapValues { it.value * 100 }
                            wifiCorrectAnswerIndex = correctIndex
                            wifiAnswerLocked = true

                            hostHolder.value?.broadcastToAll(
                                org.json.JSONObject()
                                    .put("type", "question_result")
                                    .put("correctAnswerIndex", correctIndex)
                            )
                        }
                    }
                }

                MultiplayerGameScreen(
                    questionNumber = wifiQuestionIndex + 1,
                    totalQuestions = wifiTotalQuestions,
                    remainingSeconds = wifiRemainingSeconds,
                    questionText = if (wifiIsHost) {
                        session?.currentQuestion?.text.orEmpty()
                    } else {
                        wifiQuestionText
                    },
                    answers = if (wifiIsHost) {
                        session?.currentQuestion?.answers.orEmpty()
                    } else {
                        wifiAnswers
                    },
                    selectedAnswerIndex = wifiSelectedAnswerIndex,
                    correctAnswerIndex = wifiCorrectAnswerIndex,
                    isAnswerLocked = wifiAnswerLocked,
                    isHost = wifiIsHost,
                    onAnswerSelected = { answerIndex ->
                        if (wifiIsHost) {
                            if (!wifiAnswerLocked && wifiSelectedAnswerIndex == -1 && answerIndex in 0..3) {
                                val updatedAnswers = wifiSubmittedAnswers + ("Host" to answerIndex)
                                wifiSubmittedAnswers = updatedAnswers
                                wifiSelectedAnswerIndex = answerIndex
                                val participants = (connectedPlayers + "Host").distinct()
                                if (participants.all { it in updatedAnswers }) {
                                    val correctIndex = session?.currentQuestion?.correctAnswerIndex ?: -1
                                    val updatedCounts = participants.associateWith { player ->
                                        val previous = wifiCorrectCounts[player] ?: 0
                                        if (updatedAnswers[player] == correctIndex) previous + 1 else previous
                                    }
                                    wifiCorrectCounts = updatedCounts
                                    wifiScores = updatedCounts.mapValues { it.value * 100 }
                                    wifiCorrectAnswerIndex = correctIndex
                                    wifiAnswerLocked = true
                                    wifiRemainingSeconds = 0
                                    hostHolder.value?.broadcastToAll(
                                        org.json.JSONObject()
                                            .put("type", "question_result")
                                            .put("correctAnswerIndex", correctIndex)
                                    )
                                }
                            }
                        } else if (!wifiAnswerLocked && answerIndex in 0..3) {
                            val answerMessage = org.json.JSONObject()
                                .put("type", "answer")
                                .put("questionIndex", wifiQuestionIndex)
                                .put("answerIndex", answerIndex)
                            clientHolder.value?.send(answerMessage)
                            wifiSelectedAnswerIndex = answerIndex
                            wifiAnswerLocked = true
                        }
                    },
                    onNextClick = if (wifiIsHost) ({
                        val currentSession = wifiGameSession

                        if (
                            wifiIsHost &&
                            wifiAnswerLocked &&
                            currentSession != null &&
                            wifiQuestionIndex < wifiTotalQuestions - 1
                        ) {
                            val nextIndex = wifiQuestionIndex + 1
                            val nextSession = currentSession.copy(currentIndex = nextIndex)

                            wifiGameSession = nextSession
                            wifiQuestionIndex = nextIndex
                            wifiRemainingSeconds = 30
                            wifiSelectedAnswerIndex = -1
                            wifiCorrectAnswerIndex = null
                            wifiAnswerLocked = false
                            wifiSubmittedAnswers = emptyMap()

                            val question = nextSession.currentQuestion
                            val answersJson = org.json.JSONArray().apply {
                                question.answers.forEach { put(it) }
                            }

                            hostHolder.value?.broadcastToAll(
                                org.json.JSONObject()
                                    .put("type", "next_question")
                                    .put("questionIndex", nextIndex)
                                    .put("questionText", question.text)
                                    .put("answers", answersJson)
                                    .put("remainingSeconds", 30)
                            )
                        }
                    }) else null,
                    onSeeResultsClick = if (wifiIsHost) ({
                        if (
                            wifiIsHost &&
                            wifiAnswerLocked &&
                            wifiQuestionIndex == wifiTotalQuestions - 1 &&
                            wifiSessionId.isNotBlank()
                        ) {
                            val leaderboard = wifiCorrectCounts.entries
                                .sortedWith(
                                    compareByDescending<Map.Entry<String, Int>> { it.value }
                                        .thenBy { it.key.lowercase() }
                                )
                                .mapIndexed { index, entry ->
                                    MultiplayerResultItem(
                                        playerName = entry.key,
                                        score = entry.value * 100,
                                        correctAnswers = entry.value,
                                        rank = wifiCorrectCounts.values.count { it > entry.value } + 1
                                    )
                                }

                            wifiResults = leaderboard
                            val playedAt = System.currentTimeMillis()

                            quizViewModel.saveGameHistory(
                                leaderboard.map { result ->
                                    GameHistoryEntity(
                                        sessionId = wifiSessionId,
                                        quizTitle = wifiQuizTitle,
                                        playedAtMillis = playedAt,
                                        playerName = result.playerName,
                                        correctCount = result.correctAnswers,
                                        totalQuestions = wifiTotalQuestions,
                                        scorePercent = if (wifiTotalQuestions > 0) {
                                            result.correctAnswers * 100 / wifiTotalQuestions
                                        } else {
                                            0
                                        },
                                        modeLabel = "Wi-Fi Multiplayer",
                                        rank = result.rank,
                                        scorePoints = result.score
                                    )
                                }
                            )

                            val resultsJson = org.json.JSONArray().apply {
                                leaderboard.forEach { result ->
                                    put(
                                        org.json.JSONObject()
                                            .put("playerName", result.playerName)
                                            .put("score", result.score)
                                            .put("correctAnswers", result.correctAnswers)
                                            .put("rank", result.rank)
                                    )
                                }
                            }

                            hostHolder.value?.broadcastToAll(
                                org.json.JSONObject()
                                    .put("type", "game_finished")
                                    .put("sessionId", wifiSessionId)
                                    .put("results", resultsJson)
                            )

                            navController.navigate(WIFI_MULTIPLAYER_RESULTS) {
                                launchSingleTop = true
                            }
                        }
                    }) else null,
                    onBackClick = {
                        if (wifiIsHost) {
                            hostHolder.value?.stop()
                            hostHolder.value = null
                        } else {
                            clientHolder.value?.disconnect()
                            clientHolder.value = null
                        }

                        connectedPlayers = emptyList()
                        wifiGameSession = null
                        wifiIsHost = false

                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) {
                            inclusive = false
                        }
                        launchSingleTop = true
                    }
                }
            )
        }
        }
composable(Routes.GAME_HISTORY) {
            val dateFormatter = remember {
                SimpleDateFormat("MMMM d, yyyy \u2022 h:mm a", Locale.getDefault())
            }

            val historyItems = gameHistory.map { record ->
                GameHistoryItem(
                    id = record.id,
                    quizTitle = record.quizTitle,
                    playedAt = dateFormatter.format(Date(record.playedAtMillis)),
                    correctCount = record.correctCount,
                    totalQuestions = record.totalQuestions,
                    scorePercent = record.scorePercent,
                    modeLabel = record.modeLabel,
                    playerName = record.playerName,
                    rank = record.rank,
                    scorePoints = record.scorePoints
                )
            }

            GameHistoryScreen(
                games = historyItems,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // ---------- Create Quiz ----------

        composable(Routes.CREATE_QUIZ) {
            CreateQuizScreen(
                onBackClick = {
                    navController.popBackStack()
                },
                onSaveQuiz = { newQuiz ->
                    quizViewModel.createQuiz(newQuiz) {
                        if (navController.currentDestination?.route == Routes.CREATE_QUIZ) {
                            navController.navigate(Routes.MY_QUIZZES) {
                                popUpTo(Routes.CREATE_QUIZ) {
                                    inclusive = true
                                }
                            }
                        }
                    }
                }
            )
        }

        // ---------- My Quizzes ----------

        composable(Routes.MY_QUIZZES) {
            val loadedQuizzes = quizzes

            if (loadedQuizzes == null) {
                StatusScreen(
                    title = "My Quizzes",
                    showError = loadFailed,
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                MyQuizzesScreen(
                    quizzes = loadedQuizzes.toQuizSummaries(),
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onPlayClick = { quizId ->
                        if (navController.isOn(Routes.MY_QUIZZES)) {
                            navController.navigate(Routes.singlePlayerSetup(quizId))
                        }
                    },
                    onEditClick = { quizId ->
                        navController.navigate(Routes.editQuiz(quizId))
                    },
                    onDeleteConfirmed = { quizId ->
                        quizViewModel.deleteQuiz(quizId)
                    }
                )
            }
        }

        // ---------- Edit Quiz ----------

        composable(
            route = Routes.EDIT_QUIZ,
            arguments = listOf(
                navArgument(Routes.ARG_QUIZ_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments?.getLong(Routes.ARG_QUIZ_ID)
            val loadedQuizzes = quizzes

            if (loadedQuizzes == null) {
                StatusScreen(
                    title = "Edit Quiz",
                    showError = loadFailed,
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                val quiz = loadedQuizzes.firstOrNull { it.id == quizId }

                if (quiz == null) {
                    LaunchedEffect(Unit) {
                        navController.popBackStack()
                    }
                } else {
                    EditQuizScreen(
                        quiz = quiz,
                        onBackClick = {
                            navController.popBackStack()
                        },
                        onSaveChanges = { editedQuiz ->
                            quizViewModel.updateQuiz(editedQuiz) {
                                if (navController.currentDestination?.route == Routes.EDIT_QUIZ) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    )
                }
            }
        }

        // ---------- Single Player: Setup ----------

        composable(
            route = Routes.SINGLE_PLAYER_SETUP,
            arguments = listOf(
                navArgument(Routes.ARG_QUIZ_ID) {
                    type = NavType.LongType
                    defaultValue = Routes.NO_QUIZ_SELECTED
                }
            )
        ) { backStackEntry ->
            val requestedQuizId = backStackEntry.arguments
                ?.getLong(Routes.ARG_QUIZ_ID, Routes.NO_QUIZ_SELECTED)
                ?: Routes.NO_QUIZ_SELECTED

            val initialQuizId =
                if (requestedQuizId == Routes.NO_QUIZ_SELECTED) null else requestedQuizId

            val loadedQuizzes = quizzes

            if (loadedQuizzes == null) {
                StatusScreen(
                    title = "Single Player",
                    showError = loadFailed,
                    onBackClick = {
                        if (navController.isOn(Routes.SINGLE_PLAYER_SETUP)) {
                            navController.popBackStack()
                        }
                    }
                )
            } else {
                SinglePlayerSetupScreen(
                    quizzes = loadedQuizzes.toQuizSummaries(),
                    initialQuizId = initialQuizId,
                    onBackClick = {
                        if (navController.isOn(Routes.SINGLE_PLAYER_SETUP)) {
                            navController.popBackStack()
                        }
                    },
                    onStartQuiz = { quizId, questionCount ->
                        if (navController.isOn(Routes.SINGLE_PLAYER_SETUP)) {
                            val quiz = quizViewModel.quizzes.value
                                ?.firstOrNull { it.id == quizId }

                            if (quiz == null) {
                                showShortToast("That quiz is no longer available.")
                            } else if (!singlePlayerViewModel.startGame(quiz, questionCount)) {
                                showShortToast("This quiz can't be played.")
                            } else {
                                navController.navigate(Routes.SINGLE_PLAYER_GAME)
                            }
                        }
                    }
                )
            }
        }

        // ---------- Single Player: Game ----------

        composable(Routes.SINGLE_PLAYER_GAME) {
            val gameSession by singlePlayerViewModel.session.collectAsState()
            val activeSession = gameSession

            if (activeSession == null) {
                LaunchedEffect(Unit) {
                    if (navController.isOn(Routes.SINGLE_PLAYER_GAME)) {
                        navController.popBackStack()
                    }
                }
            } else {
                SinglePlayerGameScreen(
                    session = activeSession,
                    onAnswerSelected = { answerIndex ->
                        singlePlayerViewModel.selectAnswer(answerIndex)
                    },
                    onNextClick = {
                        singlePlayerViewModel.nextQuestion()
                    },
                    onSeeResultsClick = {
                        if (
                            navController.isOn(Routes.SINGLE_PLAYER_GAME) &&
                            singlePlayerViewModel.session.value?.isFinished == true
                        ) {
                            navController.navigate(Routes.SINGLE_PLAYER_RESULTS) {
                                popUpTo(Routes.SINGLE_PLAYER_GAME) {
                                    inclusive = true
                                }
                            }
                        }
                    },
                    onLeaveConfirmed = {
                        if (navController.isOn(Routes.SINGLE_PLAYER_GAME)) {
                            if (navController.popBackStack()) {
                                singlePlayerViewModel.clearGame()
                            }
                        }
                    }
                )
            }
        }

        // ---------- Single Player: Results ----------

        composable(Routes.SINGLE_PLAYER_RESULTS) {
            val finishedSession = remember {
                singlePlayerViewModel.session.value?.takeIf { it.isFinished }
            }

            if (finishedSession == null) {
                LaunchedEffect(Unit) {
                    if (navController.isOn(Routes.SINGLE_PLAYER_RESULTS)) {
                        navController.popBackStack()
                    }
                }
            } else {
                LaunchedEffect(finishedSession.sessionId) {
                    quizViewModel.saveGameHistory(
                        GameHistoryEntity(
                            sessionId = finishedSession.sessionId,
                            quizTitle = finishedSession.quizTitle,
                            playedAtMillis = System.currentTimeMillis(),
                            playerName = "You",
                            correctCount = finishedSession.correctCount,
                            totalQuestions = finishedSession.totalQuestions,
                            scorePercent = finishedSession.scorePercent,
                            modeLabel = "Single Player",
                            rank = null,
                            scorePoints = finishedSession.correctCount * 100
                        )
                    )
                }

                SinglePlayerResultsScreen(
                    session = finishedSession,
                    onPlayAgainClick = {
                        if (navController.isOn(Routes.SINGLE_PLAYER_RESULTS)) {
                            val latestQuiz = quizViewModel.quizzes.value
                                ?.firstOrNull { it.id == finishedSession.quizId }

                            if (latestQuiz == null) {
                                showShortToast("That quiz is no longer available.")
                            } else if (
                                !singlePlayerViewModel.startGame(
                                    latestQuiz,
                                    finishedSession.totalQuestions
                                )
                            ) {
                                showShortToast("This quiz can't be played.")
                            } else {
                                navController.navigate(Routes.SINGLE_PLAYER_GAME) {
                                    popUpTo(Routes.SINGLE_PLAYER_RESULTS) {
                                        inclusive = true
                                    }
                                }
                            }
                        }
                    },
                    onBackToHomeClick = {
                        if (navController.isOn(Routes.SINGLE_PLAYER_RESULTS)) {
                            if (navController.popBackStack(Routes.HOME, inclusive = false)) {
                                singlePlayerViewModel.clearGame()
                            }
                        }
                    }
                )
            }
        }
    }
}

/**
 * True if [route] is the screen currently shown.
 */
private fun NavController.isOn(route: String): Boolean {
    return currentDestination?.route == route
}

/**
 * Turns full quizzes into the small summaries some screens need.
 */
private fun List<Quiz>.toQuizSummaries(): List<QuizSummary> {
    return map { quiz ->
        QuizSummary(
            id = quiz.id,
            title = quiz.title,
            questionCount = quiz.questions.size
        )
    }
}

/**
 * Shown while quizzes are loading or when loading failed.
 */
@Composable
private fun StatusScreen(
    title: String,
    showError: Boolean,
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
            title = title,
            onBackClick = onBackClick
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            if (showError) {
                Text(
                    text = "Could not load your quizzes. Please close and reopen the app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ErrorRed,
                    textAlign = TextAlign.Center
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(color = Coral)

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Loading your quizzes...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = CharcoalGreen
                    )
                }
            }
        }
    }
}


















