package com.kidslab.moneyexplorer.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Respuesta dada por el nino a una tarjeta del minijuego. */
@Entity(tableName = "quiz_attempts", indices = [Index("questionId")])
data class QuizAttempt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val questionId: Long,
    val answeredNeed: Boolean,
    val correct: Boolean,
    val createdAt: Long = 0L
)
