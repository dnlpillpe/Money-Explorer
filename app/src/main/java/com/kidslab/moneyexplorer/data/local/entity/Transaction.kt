package com.kidslab.moneyexplorer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Movimiento del monedero ficticio. Se guarda siempre, nunca se borra. */
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: TransactionType,
    val amount: Int,
    val description: String,
    val emoji: String = "\uD83E\uDE99",
    val createdAt: Long = 0L
)
