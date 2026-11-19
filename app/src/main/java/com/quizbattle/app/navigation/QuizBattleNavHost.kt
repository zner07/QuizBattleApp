package com.quizbattle.app.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.quizbattle.app.models.Question
import com.quizbattle.app.models.Quiz
import com.quizbattle.app.screens.CreateQuizScreen
import com.quizbattle.app.screens.EditQuizScreen
import com.quizbattle.app.screens.HomeScreen
import com.quizbattle.app.screens.MyQuizzesScreen
import com.quizbattle.app.screens.QuizSummary
import com.quizbattle.app.screens.SplashScreen

/**
 * The app's navigation map. It decides which screen is shown for each route
 * and what happens when a screen asks to go somewhere else.
 */
@Composable
fun QuizBattleNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val context = LocalContext.current

    // TEMPORARY: full quizzes kept in memory only. They are NOT saved anywhere.
    // They reset when the app is closed and restarted. We replace this list
    // with the Room database in a later step.
    val quizzes = remember {
        mutableStateListOf(
            sampleQuiz(id = 1, title = "Science Basics", questionCount = 10),
            sampleQuiz(id = 2, title = "Math Review", questionCount = 5)
        )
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
                    // TEMPORARY id: the highest existing id plus 1.
                    // Room will generate real ids later.
                    val newId = (quizzes.maxOfOrNull { it.id } ?: 0L) + 1
                    quizzes.add(newQuiz.copy(id = newId))

                    // Open My Quizzes and remove Create Quiz from the back stack,
                    // so Back from My Quizzes goes to Home, not to the old form.
                    navController.navigate(Routes.MY_QUIZZES) {
                        popUpTo(Routes.CREATE_QUIZ) {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable(Routes.MY_QUIZZES) {
            MyQuizzesScreen(
                // The screen only needs a title and a question count for each card,
                // so we convert each full Quiz into a small QuizSummary.
                quizzes = quizzes.map { quiz ->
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
                    quizzes.removeAll { it.id == quizId }
                }
            )
        }

        composable(
            route = Routes.EDIT_QUIZ,
            arguments = listOf(
                // The {quizId} part of the route is a number (Long), not text.
                navArgument(Routes.ARG_QUIZ_ID) { type = NavType.LongType }
            )
        ) { backStackEntry ->
            // Read the quiz id from the route, then find that quiz in our list.
            val quizId = backStackEntry.arguments?.getLong(Routes.ARG_QUIZ_ID)
            val quiz = quizzes.firstOrNull { it.id == quizId }

            if (quiz == null) {
                // The quiz was not found. Go back to My Quizzes instead of crashing.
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
                        // Replace the old quiz with the edited one, in the same position.
                        // The id never changes, so nothing new is added to the list.
                        val index = quizzes.indexOfFirst { it.id == editedQuiz.id }
                        if (index != -1) {
                            quizzes[index] = editedQuiz
                        }

                        // Back to My Quizzes.
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

/**
 * TEMPORARY: builds a sample quiz with the given number of valid placeholder questions
 * ("Sample question 1", "Sample question 2", ...). Each has four answers and answer A
 * as the correct one. It exists only so the screens have something to show,
 * and it is removed when the Room database is added.
 */
private fun sampleQuiz(id: Long, title: String, questionCount: Int): Quiz {
    return Quiz(
        id = id,
        title = title,
        questions = List(questionCount) { index ->
            Question(
                id = (index + 1).toLong(),
                text = "Sample question ${index + 1}",
                answers = listOf("Answer A", "Answer B", "Answer C", "Answer D"),
                correctAnswerIndex = 0
            )
        }
    )
}