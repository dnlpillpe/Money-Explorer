package com.kidslab.moneyexplorer.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.kidslab.moneyexplorer.data.local.entity.ShopItem
import kotlinx.coroutines.flow.Flow

@Dao
interface ShopItemDao {

    @Query("SELECT * FROM shop_items ORDER BY price ASC, id ASC")
    fun observeItems(): Flow<List<ShopItem>>

    @Query("SELECT * FROM shop_items ORDER BY price ASC, id ASC")
    suspend fun getItems(): List<ShopItem>

    @Query("SELECT * FROM shop_items WHERE id = :id")
    suspend fun getItem(id: Long): ShopItem?

    @Query("SELECT COUNT(*) FROM shop_items")
    suspend fun countItems(): Int

    @Insert
    suspend fun insert(item: ShopItem): Long
}
