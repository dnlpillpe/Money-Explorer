package com.kidslab.moneyexplorer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.kidslab.moneyexplorer.data.local.entity.QuizAttempt
import com.kidslab.moneyexplorer.data.local.entity.QuizQuestion
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizDao {

    @Query("SELECT * FROM quiz_questions ORDER BY id ASC")
    fun observeQuestions(): Flow<List<QuizQuestion>>

    @Query("SELECT * FROM quiz_questions ORDER BY id ASC")
    suspend fun getQuestions(): List<QuizQuestion>

    @Query("SELECT * FROM quiz_questions WHERE id = :id")
    suspend fun getQuestion(id: Long): QuizQuestion?

    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun countQuestions(): Int

    @Insert
    suspend fun insertQuestion(question: QuizQuestion): Long

    @Insert
    suspend fun insertAttempt(attempt: QuizAttempt): Long

    @Query("SELECT COUNT(*) FROM quiz_attempts WHERE correct = 1")
    suspend fun countCorrectAttempts(): Int

    @Query("SELECT COUNT(*) FROM quiz_attempts")
    suspend fun countAttempts(): Int

    @Query("SELECT COUNT(*) FROM quiz_attempts WHERE correct = 1")
    fun observeCorrectCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM quiz_attempts")
    fun observeAttemptCount(): Flow<Int>
}
