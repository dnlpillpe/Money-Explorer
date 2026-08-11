package com.kidslab.moneyexplorer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.kidslab.moneyexplorer.data.local.entity.Budget
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Query("SELECT * FROM budgets ORDER BY id DESC")
    fun observeBudgets(): Flow<List<Budget>>

    @Query("SELECT * FROM budgets ORDER BY id DESC LIMIT 1")
    suspend fun getLast(): Budget?

    @Query("SELECT COUNT(*) FROM budgets")
    suspend fun countBudgets(): Int

    @Query("SELECT COUNT(*) FROM budgets WHERE perfect = 1")
    suspend fun countPerfectBudgets(): Int

    @Insert
    suspend fun insert(budget: Budget): Long
}
