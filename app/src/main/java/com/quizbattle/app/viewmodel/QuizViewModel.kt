package com.quizbattle.app.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.quizbattle.app.data.local.database.QuizBattleDatabase
import com.quizbattle.app.data.local.entity.GameHistoryEntity
import com.quizbattle.app.data.repository.QuizRepository
import com.quizbattle.app.models.Quiz
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

private const val TAG = "QuizViewModel"

/**
 * Holds the quiz data for the screens and talks to the database through the repository.
 * It survives things like dark-mode switches, so the screens never reload data needlessly.
 */
class QuizViewModel(application: Application) : AndroidViewModel(application) {

    private val database = DatabaseProvider.get(application)
    private val repository = QuizRepository(database.quizDao())
    private val historyDao = database.gameHistoryDao()

    // null  = still loading from the database
    // empty = loaded, but there are no quizzes yet
    private val _quizzes = MutableStateFlow<List<Quiz>?>(null)
    val quizzes: StateFlow<List<Quiz>?> = _quizzes.asStateFlow()

    // A short message when something failed (null = no problem). The UI can show it
    // and then call clearError().
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _gameHistory = MutableStateFlow<List<GameHistoryEntity>>(emptyList())
    val gameHistory: StateFlow<List<GameHistoryEntity>> = _gameHistory.asStateFlow()

    init {
        viewModelScope.launch {
            historyDao.observeHistory()
                .catch { error ->
                    Log.e(TAG, "Could not load game history", error)
                    _errorMessage.value = "Could not load game history."
                }
                .collect { records ->
                    _gameHistory.value = records
                }
        }

        // Start watching the database. Every change sends a fresh list.
        viewModelScope.launch {
            repository.observeQuizzes()
                .catch { error ->
                    Log.e(TAG, "Could not load quizzes", error)
                    _errorMessage.value = "Could not load your quizzes."
                }
                .collect { list ->
                    _quizzes.value = list
                }
        }
    }

    /** Saves a new quiz. [onSuccess] runs only if the save worked. */
    fun createQuiz(quiz: Quiz, onSuccess: () -> Unit = {}) {
        runDatabaseOperation(
            errorText = "Could not save the quiz.",
            onSuccess = onSuccess
        ) {
            repository.createQuiz(quiz)
        }
    }

    /** Saves the edited quiz (same id). [onSuccess] runs only if the save worked. */
    fun updateQuiz(quiz: Quiz, onSuccess: () -> Unit = {}) {
        runDatabaseOperation(
            errorText = "Could not save your changes.",
            onSuccess = onSuccess
        ) {
            repository.updateQuiz(quiz)
        }
    }

    /** Deletes a quiz and its questions. [onSuccess] runs only if the delete worked. */
    fun deleteQuiz(id: Long, onSuccess: () -> Unit = {}) {
        runDatabaseOperation(
            errorText = "Could not delete the quiz.",
            onSuccess = onSuccess
        ) {
            repository.deleteQuiz(id)
        }
    }


    /** Saves one or more completed game history records. Duplicate session/player pairs are ignored. */
    fun saveGameHistory(records: List<GameHistoryEntity>) {
        if (records.isEmpty()) return

        viewModelScope.launch {
            try {
                historyDao.insertHistory(records)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Could not save game history", e)
                _errorMessage.value = "Could not save game history."
            }
        }
    }

    fun saveGameHistory(record: GameHistoryEntity) {
        saveGameHistory(listOf(record))
    }
    /** Call after the error message has been shown. */
    fun clearError() {
        _errorMessage.value = null
    }

    /**
     * Runs a database operation in the background-safe viewModelScope.
     * If it fails, the error is logged and a message is published instead of crashing.
     * [onSuccess] runs only after a successful operation.
     */
    private fun runDatabaseOperation(
        errorText: String,
        onSuccess: () -> Unit,
        block: suspend () -> Unit
    ) {
        viewModelScope.launch {
            val succeeded = try {
                block()
                true
            } catch (e: CancellationException) {
                throw e // never swallow a normal cancellation
            } catch (e: Exception) {
                Log.e(TAG, errorText, e)
                _errorMessage.value = errorText
                false
            }

            if (succeeded) {
                onSuccess()
            }
        }
    }
}

/**
 * Creates the database once and shares that single instance with the whole app.
 * Room recommends exactly one database object per database file.
 * Private to this file for now; it can move to its own file later.
 */
private object DatabaseProvider {
    @Volatile
    private var instance: QuizBattleDatabase? = null

    fun get(context: Context): QuizBattleDatabase {
        return instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                QuizBattleDatabase::class.java,
                "quizbattle.db"
            )
                .addMigrations(QuizBattleDatabase.MIGRATION_1_2)
                .build().also { instance = it }
        }
    }
}

