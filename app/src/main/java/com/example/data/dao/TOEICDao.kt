package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.Question
import com.example.data.model.ExamAttempt
import kotlinx.coroutines.flow.Flow

@Dao
interface TOEICDao {
    @Query("SELECT * FROM questions")
    fun getAllQuestions(): Flow<List<Question>>

    @Query("SELECT * FROM questions WHERE difficulty = :difficulty")
    suspend fun getQuestionsByDifficulty(difficulty: String): List<Question>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: Question)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<Question>)

    @Query("SELECT * FROM exam_attempts ORDER BY date DESC")
    fun getAllExamAttempts(): Flow<List<ExamAttempt>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamAttempt(attempt: ExamAttempt)

    @Query("DELETE FROM exam_attempts")
    suspend fun clearHistory()
}
