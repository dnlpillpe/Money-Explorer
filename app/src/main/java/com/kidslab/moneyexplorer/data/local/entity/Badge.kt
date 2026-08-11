package com.kidslab.moneyexplorer.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Catalogo de insignias disponibles. Se carga como dato semilla. */
@Entity(tableName = "badges", indices = [Index(value = ["code"], unique = true)])
data class Badge(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val code: String,
    val name: String,
    val description: String,
    val emoji: String
)
