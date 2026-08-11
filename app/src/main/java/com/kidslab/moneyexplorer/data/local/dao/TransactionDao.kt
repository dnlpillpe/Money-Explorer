package com.kidslab.moneyexplorer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.kidslab.moneyexplorer.data.local.entity.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC, id DESC")
    fun observeAll(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE createdAt >= :since ORDER BY createdAt DESC, id DESC")
    fun observeSince(since: Long): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC, id DESC")
    suspend fun getAll(): List<Transaction>

    @Query("SELECT COUNT(*) FROM transactions WHERE type = :type")
    suspend fun countByType(type: String): Int

    @Query("SELECT IFNULL(SUM(amount), 0) FROM transactions WHERE type = :type")
    suspend fun sumByType(type: String): Int

    @Insert
    suspend fun insert(transaction: Transaction): Long
}
