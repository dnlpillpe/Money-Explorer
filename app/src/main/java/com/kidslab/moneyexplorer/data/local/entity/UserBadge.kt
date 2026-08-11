package com.kidslab.moneyexplorer.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Insignia ya conseguida. El indice unico sobre badgeCode garantiza
 * que una insignia nunca se entregue dos veces.
 */
@Entity(tableName = "user_badges", indices = [Index(value = ["badgeCode"], unique = true)])
data class UserBadge(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val badgeCode: String,
    val earnedAt: Long = 0L
)
