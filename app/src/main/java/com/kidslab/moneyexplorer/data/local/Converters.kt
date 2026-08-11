package com.kidslab.moneyexplorer.data.local

import androidx.room.TypeConverter
import com.kidslab.moneyexplorer.data.local.entity.TransactionType

/** Conversores de tipos para Room. */
class Converters {

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType =
        try {
            TransactionType.valueOf(value)
        } catch (e: IllegalArgumentException) {
            TransactionType.INCOME
        }
}
