package com.kidslab.moneyexplorer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tarjeta del minijuego "Necesidad o deseo". */
@Entity(tableName = "quiz_questions")
data class QuizQuestion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val label: String,
    val emoji: String,
    val isNeed: Boolean,
    val explanation: String
)
