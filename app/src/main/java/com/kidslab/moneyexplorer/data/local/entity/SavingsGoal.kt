package com.kidslab.moneyexplorer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Meta de ahorro. El nino puede tener como maximo tres metas activas. */
@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val emoji: String,
    val targetAmount: Int,
    val currentAmount: Int = 0,
    val completed: Boolean = false,
    val createdAt: Long = 0L
) {
    val progress: Float
        get() = if (targetAmount <= 0) 0f else (currentAmount.toFloat() / targetAmount).coerceIn(0f, 1f)
}
