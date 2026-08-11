package com.kidslab.moneyexplorer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Perfil unico del nino que usa la aplicacion. Siempre existe una sola fila (id = 1).
 * No se almacena ningun dato sensible: solo un nombre opcional y un avatar.
 */
@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val avatarEmoji: String = "\uD83E\uDD8A",
    val experience: Int = 0,
    val level: Int = 1,
    val onboardingDone: Boolean = false,
    val createdAt: Long = 0L
)
