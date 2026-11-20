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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.quizbattle.app.components.AppTopBar
import com.quizbattle.app.screens.CreateQuizScreen
import com.quizbattle.app.screens.EditQuizScreen
import com.quizbattle.app.screens.HomeScreen
import com.quizbattle.app.screens.MyQuizzesScreen
import com.quizbattle.app.screens.QuizSummary
import com.quizbattle.app.screens.SplashScreen
import com.quizbattle.app.ui.theme.CharcoalGreen
import com.quizbattle.app.ui.theme.Coral
import com.quizbattle.app.ui.theme.ErrorRed
import com.quizbattle.app.viewmodel.QuizViewModel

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

    // null = still loading from the database, empty list = loaded but no quizzes yet.
    val quizzes by quizViewModel.quizzes.collectAsState()
    val errorMessage by quizViewModel.errorMessage.collectAsState()

    // Remembers that the INITIAL load failed. The ViewModel's error message is cleared
    // once shown, so without this the screens could not tell "failed" from "loading".
    // rememberSaveable keeps it when Android recreates the Activity.
    var loadFailed by rememberSaveable { mutableStateOf(false) }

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
                onSinglePlayerClick = { },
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
                    // so we convert each full Quiz into a small QuizSummary.
                    quizzes = loadedQuizzes.map { quiz ->
                        QuizSummary(
                            id = quiz.id,
                            title = quiz.title,
                            questionCount = quiz.questions.size
                        )
                    },
                    onBackClick = {
                        // Goes back to the previous screen, which is Home.
                        navController.popBackStack()
                    },
                    onPlayClick = {
                        // TEMPORARY: the Single Player screens do not exist yet.
                        Toast.makeText(context, "Play is coming in a later step", Toast.LENGTH_SHORT).show()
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