package com.kidslab.moneyexplorer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.kidslab.moneyexplorer.data.local.entity.GoalContribution
import com.kidslab.moneyexplorer.data.local.entity.SavingsGoal
import kotlinx.coroutines.flow.Flow

@Dao
interface SavingsGoalDao {

    @Query("SELECT * FROM savings_goals ORDER BY completed ASC, id ASC")
    fun observeGoals(): Flow<List<SavingsGoal>>

    @Query("SELECT * FROM savings_goals WHERE id = :id")
    suspend fun getGoal(id: Long): SavingsGoal?

    @Query("SELECT * FROM savings_goals ORDER BY id ASC")
    suspend fun getGoals(): List<SavingsGoal>

    @Query("SELECT COUNT(*) FROM savings_goals")
    suspend fun countGoals(): Int

    @Query("SELECT COUNT(*) FROM savings_goals WHERE completed = 1")
    suspend fun countCompletedGoals(): Int

    @Insert
    suspend fun insert(goal: SavingsGoal): Long

    @Update
    suspend fun update(goal: SavingsGoal)

    @Insert
    suspend fun insertContribution(contribution: GoalContribution): Long

    @Query("SELECT * FROM goal_contributions WHERE goalId = :goalId ORDER BY id DESC")
    suspend fun getContributions(goalId: Long): List<GoalContribution>

    @Query("SELECT IFNULL(SUM(amount), 0) FROM goal_contributions")
    suspend fun totalContributed(): Int
}
