package com.kidslab.moneyexplorer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Reparto semanal decidido por el nino: ahorrar / gastar / compartir. */
@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val saveAmount: Int,
    val spendAmount: Int,
    val shareAmount: Int,
    val availableAtMoment: Int,
    val perfect: Boolean = false,
    val createdAt: Long = 0L
)
