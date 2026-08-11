package com.kidslab.moneyexplorer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Monedero ficticio. Solo contiene "Monedas Explorer", nunca dinero real.
 * availableCoins y savedCoins no pueden ser negativos (regla aplicada en el repositorio).
 */
@Entity(tableName = "wallet")
data class Wallet(
    @PrimaryKey val id: Int = 1,
    val availableCoins: Int = 0,
    val savedCoins: Int = 0,
    val totalEarned: Int = 0,
    val totalSpent: Int = 0,
    val totalSaved: Int = 0,
    val lastAllowanceAt: Long = 0L
)
