package com.kidslab.moneyexplorer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kidslab.moneyexplorer.data.local.entity.Badge
import com.kidslab.moneyexplorer.data.local.entity.UserBadge
import kotlinx.coroutines.flow.Flow

@Dao
interface BadgeDao {

    @Query("SELECT * FROM badges ORDER BY id ASC")
    fun observeBadges(): Flow<List<Badge>>

    @Query("SELECT * FROM badges ORDER BY id ASC")
    suspend fun getBadges(): List<Badge>

    @Query("SELECT * FROM user_badges ORDER BY earnedAt DESC")
    fun observeUserBadges(): Flow<List<UserBadge>>

    @Query("SELECT badgeCode FROM user_badges")
    suspend fun getEarnedCodes(): List<String>

    @Query("SELECT COUNT(*) FROM user_badges WHERE badgeCode = :code")
    suspend fun countByCode(code: String): Int

    /** IGNORE evita duplicados gracias al indice unico sobre badgeCode. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertUserBadge(userBadge: UserBadge): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBadge(badge: Badge): Long
}
