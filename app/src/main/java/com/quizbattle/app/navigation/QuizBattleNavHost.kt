package com.quizbattle.app.navigation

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
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.models.Quiz
import com.quizbattle.app.screens.CreateQuizScreen
import com.quizbattle.app.screens.EditQuizScreen
import com.quizbattle.app.screens.HomeScreen
import com.quizbattle.app.screens.MyQuizzesScreen
import com.quizbattle.app.screens.QuizSummary
import com.quizbattle.app.screens.SinglePlayerGameScreen
import com.quizbattle.app.screens.SinglePlayerResultsScreen
import com.quizbattle.app.screens.SinglePlayerSetupScreen
import com.quizbattle.app.screens.SplashScreen
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.ErrorRed
import com.quizbattle.app.viewmodel.QuizViewModel
import com.quizbattle.app.viewmodel.SinglePlayerViewModel

/**
 * The app's navigation map. It decides which screen is shown for each route
 * and what happens when a screen asks to go somewhere else.
 */
@Composable
fun QuizBattleNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val context = LocalContext.current

    // ONE ViewModel shared by every screen. It is created here, at the top, so all
    // destinations talk to the same data. It reads and writes the Room database.
    val quizViewModel: QuizViewModel = viewModel()

    // ONE ViewModel for the single-player game, shared by Setup, Game and Results.
    // It holds the active game and has no access to the database.
    val singlePlayerViewModel: SinglePlayerViewModel = viewModel()

    // null = still loading from the database, empty list = loaded but no quizzes yet.
    val quizzes by quizViewModel.quizzes.collectAsState()
    val errorMessage by quizViewModel.errorMessage.collectAsState()

    // Remembers that the INITIAL load failed. The ViewModel's error message is cleared
    // once shown, so without this the screens could not tell "failed" from "loading".
    // rememberSaveable keeps it when Android recreates the Activity.
    var loadFailed by rememberSaveable { mutableStateOf(false) }

    // A short message at the bottom of the screen (used by the single-player flow).
    val showShortToast: (String) -> Unit = { message ->
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    // Shows each database error once as a Toast, then clears it.
    // The value is read and cleared with no pause in between, so a newer error
    // can never be cleared before it has been shown.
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

        composable(Routes.HOME) {
            HomeScreen(
                onCreateQuizClick = {
                    navController.navigate(Routes.CREATE_QUIZ)
                },
                onSinglePlayerClick = {
                    // Opens Setup with no quiz preselected. The check ignores a double tap.
                    if (navController.isOn(Routes.HOME)) {
                        navController.navigate(Routes.singlePlayerSetup())
                    }
                },
                onMultiplayerClick = { },
                onMyQuizzesClick = {
                    navController.navigate(Routes.MY_QUIZZES)
                },
                onGameHistoryClick = { }
            )
        }

        composable(Routes.CREATE_QUIZ) {
            CreateQuizScreen(
                onBackClick = {
                    // Discards the form and goes back to Home.
                    navController.popBackStack()
                },
                onSaveQuiz = { newQuiz ->
                    quizViewModel.createQuiz(newQuiz) {
                        // Runs ONLY after the quiz was saved successfully.
                        // The check makes sure we are still on this screen, so a
                        // double tap or an early Back press cannot navigate twice.
                        if (navController.currentDestination?.route == Routes.CREATE_QUIZ) {
                            // Open My Quizzes and remove Create Quiz from the back stack,
                            // so Back from My Quizzes goes to Home, not to the old form.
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

        composable(Routes.MY_QUIZZES) {
            // A copy is needed because "quizzes" is a delegated property,
            // and Kotlin cannot smart-cast those after a null check.
            val loadedQuizzes = quizzes

            if (loadedQuizzes == null) {
                // Not loaded yet (or loading failed): never show a false empty list.
                StatusScreen(
                    title = "My Quizzes",
                    showError = loadFailed,
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                MyQuizzesScreen(
                    // The screen only needs a title and a question count for each card,
                    // so each full Quiz is converted into a small QuizSummary.
                    quizzes = loadedQuizzes.toQuizSummaries(),
                    onBackClick = {
                        // Goes back to the previous screen, which is Home.
                        navController.popBackStack()
                    },
                    onPlayClick = { quizId ->
                        // Opens Setup with this quiz preselected, e.g. "single_player_setup?quizId=3".
                        if (navController.isOn(Routes.MY_QUIZZES)) {
                            navController.navigate(Routes.singlePlayerSetup(quizId))
                        }
                    },
                    onEditClick = { quizId ->
                        // Opens the Edit Quiz screen for the tapped quiz, e.g. "edit_quiz/3".
                        navController.navigate(Routes.editQuiz(quizId))
                    },
                    onDeleteConfirmed = { quizId ->
                        // Called only after the user taps Delete inside the confirmation dialog.
                        quizViewModel.deleteQuiz(quizId)
                    }
                )
            }
        }

        composable(
            route = Routes.EDIT_QUIZ,
            arguments = listOf(
                // The {quizId} part of the route is a number (Long), not text.
                navArgument(Routes.ARG_QUIZ_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val quizId = backStackEntry.arguments?.getLong(Routes.ARG_QUIZ_ID)
            val loadedQuizzes = quizzes

            if (loadedQuizzes == null) {
                // Still loading (or loading failed). This is NOT a missing quiz,
                // so we must not navigate back here.
                StatusScreen(
                    title = "Edit Quiz",
                    showError = loadFailed,
                    onBackClick = { navController.popBackStack() }
                )
            } else {
                val quiz = loadedQuizzes.firstOrNull { it.id == quizId }

                if (quiz == null) {
                    // Loading is finished and this quiz really does not exist.
                    // Go back to My Quizzes instead of crashing.
                    // LaunchedEffect(Unit) runs only ONCE when this branch appears,
                    // so we do not keep navigating back on every redraw.
                    LaunchedEffect(Unit) {
                        navController.popBackStack()
                    }
                } else {
                    EditQuizScreen(
                        quiz = quiz,
                        onBackClick = {
                            // Edits live only inside the screen, so going back discards them.
                            navController.popBackStack()
                        },
                        onSaveChanges = { editedQuiz ->
                            quizViewModel.updateQuiz(editedQuiz) {
                                // Runs ONLY after the changes were saved successfully.
                                // The check stops a double tap from popping a second screen.
                                if (navController.currentDestination?.route == Routes.EDIT_QUIZ) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    )
                }
            }
        }

        // ---------- Single Player: Setup -> Game -> Results ----------

        composable(
            route = Routes.SINGLE_PLAYER_SETUP,
            arguments = listOf(
                // The quiz id is OPTIONAL. When it is missing, the default means "no quiz chosen".
                navArgument(Routes.ARG_QUIZ_ID) {
                    type = NavType.LongType
                    defaultValue = Routes.NO_QUIZ_SELECTED
                }
            )
        ) { backStackEntry ->
            val requestedQuizId = backStackEntry.arguments
                ?.getLong(Routes.ARG_QUIZ_ID, Routes.NO_QUIZ_SELECTED)
                ?: Routes.NO_QUIZ_SELECTED

            // The Setup screen expects null for "no quiz chosen".
            val initialQuizId = if (requestedQuizId == Routes.NO_QUIZ_SELECTED) null else requestedQuizId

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
                        // Ignore the tap unless Setup is still the current screen.
                        // This stops a double tap from starting a second game.
                        if (navController.isOn(Routes.SINGLE_PLAYER_SETUP)) {
                            // Look the quiz up in the CURRENT list at the moment of the tap.
                            val quiz = quizViewModel.quizzes.value?.firstOrNull { it.id == quizId }

                            if (quiz == null) {
                                showShortToast("That quiz is no longer available.")
                            } else if (!singlePlayerViewModel.startGame(quiz, questionCount)) {
                                showShortToast("This quiz can't be played.")
                            } else {
                                // Setup stays on the back stack so "Leave quiz" can return to it.
                                navController.navigate(Routes.SINGLE_PLAYER_GAME)
                            }
                        }
                    }
                )
            }
        }

        composable(Routes.SINGLE_PLAYER_GAME) {
            val gameSession by singlePlayerViewModel.session.collectAsState()
            val activeSession = gameSession

            if (activeSession == null) {
                // There is no active game (for example Android restarted the app).
                // Go back, but ONLY if this screen is still the current one. If we are
                // already leaving it (Leave quiz), this does nothing, so it can never
                // pop Setup or Home by mistake.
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
                        // Only when the last question has really been answered.
                        // The session is NOT cleared here: Results needs it.
                        if (navController.isOn(Routes.SINGLE_PLAYER_GAME) &&
                            singlePlayerViewModel.session.value?.isFinished == true
                        ) {
                            // Results replaces the game, so Back cannot re-enter a finished game.
                            navController.navigate(Routes.SINGLE_PLAYER_RESULTS) {
                                popUpTo(Routes.SINGLE_PLAYER_GAME) {
                                    inclusive = true
                                }
                            }
                        }
                    },
                    onLeaveConfirmed = {
                        if (navController.isOn(Routes.SINGLE_PLAYER_GAME)) {
                            // Leave the game screen FIRST (this returns to Setup),
                            // and only clear the game after that worked.
                            if (navController.popBackStack()) {
                                singlePlayerViewModel.clearGame()
                            }
                        }
                    }
                )
            }
        }

        composable(Routes.SINGLE_PLAYER_RESULTS) {
            // A snapshot of the finished game, taken ONCE when this screen opens.
            // The results of a finished game never change, and the snapshot keeps showing
            // them even after "Play Again" replaces the active game or "Back to Home"
            // clears it. It is null if there is no finished game (for example Android
            // restarted the app).
            val finishedSession = remember {
                singlePlayerViewModel.session.value?.takeIf { it.isFinished }
            }

            if (finishedSession == null) {
                // Same safe fallback as the game screen: only pop if this is still current.
                LaunchedEffect(Unit) {
                    if (navController.isOn(Routes.SINGLE_PLAYER_RESULTS)) {
                        navController.popBackStack()
                    }
                }
            } else {
                SinglePlayerResultsScreen(
                    session = finishedSession,
                    onPlayAgainClick = {
                        if (navController.isOn(Routes.SINGLE_PLAYER_RESULTS)) {
                            // Use the LATEST saved quiz (it may have been edited or deleted),
                            // with the same number of questions as before. If the quiz is now
                            // smaller, the game simply uses all of its questions.
                            val latestQuiz = quizViewModel.quizzes.value
                                ?.firstOrNull { it.id == finishedSession.quizId }

                            if (latestQuiz == null) {
                                showShortToast("That quiz is no longer available.")
                            } else if (!singlePlayerViewModel.startGame(latestQuiz, finishedSession.totalQuestions)) {
                                showShortToast("This quiz can't be played.")
                            } else {
                                // The new game replaces Results on the back stack.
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
                            // Go straight back to Home (skipping Setup and My Quizzes),
                            // and only clear the finished game after that worked.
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
 * True if [route] is the screen currently shown. Handlers use this to ignore taps that
 * arrive after navigation has already started (for example a fast double tap).
 */
private fun NavController.isOn(route: String): Boolean {
    return currentDestination?.route == route
}

/** Turns full quizzes into the small summaries (id, title, question count) some screens need. */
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
 * Shown instead of a screen while the quizzes are loading from the database,
 * or when loading failed. Keeps the back button so the user is never stuck.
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
        AppTopBar(title = title, onBackClick = onBackClick)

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
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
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