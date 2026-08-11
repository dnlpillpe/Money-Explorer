package com.kidslab.moneyexplorer.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Producto ficticio de la tienda simulada. Ningun producto es real ni comprable con dinero real. */
@Entity(tableName = "shop_items")
data class ShopItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val emoji: String,
    val price: Int,
    val category: String,
    val reflection: String
)
