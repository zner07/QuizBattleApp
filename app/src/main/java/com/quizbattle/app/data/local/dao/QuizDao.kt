package com.quizbattle.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.quizbattle.app.data.local.entity.QuestionEntity
import com.quizbattle.app.data.local.entity.QuizEntity
import com.quizbattle.app.data.local.relation.QuizWithQuestions
import kotlinx.coroutines.flow.Flow

/**
 * The list of database operations for quizzes and their questions.
 *
 * It is an abstract class (not an interface) so that the @Transaction functions
 * below can contain code. Those functions are "open" so Room can wrap them.
 * A @Transaction runs all of its steps together: either every step succeeds
 * or none of them is applied.
 */
@Dao
abstract class QuizDao {

    // ---------- Reading ----------

    /**
     * All quizzes with their questions, oldest first. The Flow sends a fresh list
     * every time the data changes. The questions inside each item are NOT sorted;
     * the mapper sorts them by position.
     */
    @Transaction
    @Query("SELECT * FROM quizzes ORDER BY id ASC")
    abstract fun observeQuizzes(): Flow<List<QuizWithQuestions>>

    // ---------- Writing: the two operations the app uses ----------

    /**
     * Saves a new quiz and all of its questions together.
     * Every question gets the new quiz's id as its quizId (whatever quizId it had before).
     * Ids are reset to 0 so the database generates them. This avoids clashes with the
     * temporary question ids (1, 2, 3...) the screens use.
     *
     * @return the generated id of the new quiz
     */
    @Transaction
    open suspend fun insertQuizWithQuestions(
        quiz: QuizEntity,
        questions: List<QuestionEntity>
    ): Long {
        val newQuizId = insertQuiz(quiz.copy(id = 0L))
        insertQuestions(
            questions.map { it.copy(id = 0L, quizId = newQuizId) }
        )
        return newQuizId
    }

    /**
     * Replaces the content of an existing quiz: new title, old questions deleted,
     * replacement questions inserted. The quiz keeps its id (quiz.id).
     * The replacement questions get quiz.id as their quizId and new generated ids.
     */
    @Transaction
    open suspend fun replaceQuizContent(
        quiz: QuizEntity,
        questions: List<QuestionEntity>
    ) {
        updateQuizTitle(id = quiz.id, title = quiz.title)
        deleteQuestionsOfQuiz(quizId = quiz.id)
        insertQuestions(
            questions.map { it.copy(id = 0L, quizId = quiz.id) }
        )
    }

    /**
     * Deletes a quiz. Its questions are removed automatically by the
     * foreign key's CASCADE rule.
     */
    @Query("DELETE FROM quizzes WHERE id = :id")
    abstract suspend fun deleteQuiz(id: Long)

    // ---------- Building blocks used by the transactions above ----------

    @Insert
    abstract suspend fun insertQuiz(quiz: QuizEntity): Long

    @Insert
    abstract suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Query("UPDATE quizzes SET title = :title WHERE id = :id")
    abstract suspend fun updateQuizTitle(id: Long, title: String)

    @Query("DELETE FROM questions WHERE quizId = :quizId")
    abstract suspend fun deleteQuestionsOfQuiz(quizId: Long)
}