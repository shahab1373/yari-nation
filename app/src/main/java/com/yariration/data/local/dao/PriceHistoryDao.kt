package com.yariration.data.local.dao

import androidx.room.*
import com.yariration.data.local.entities.PriceHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface PriceHistoryDao {
    
    @Query("SELECT * FROM price_history WHERE ingredientId = :ingredientId ORDER BY date DESC")
    fun getPriceHistoryByIngredient(ingredientId: Long): Flow<List<PriceHistory>>
    
    @Query("SELECT * FROM price_history WHERE ingredientId = :ingredientId ORDER BY date DESC LIMIT 1")
    suspend fun getLatestPrice(ingredientId: Long): PriceHistory?
    
    @Query("SELECT * FROM price_history WHERE id = :id")
    suspend fun getPriceHistoryById(id: Long): PriceHistory?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceHistory(priceHistory: PriceHistory): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPriceHistories(priceHistories: List<PriceHistory>)
    
    @Update
    suspend fun updatePriceHistory(priceHistory: PriceHistory)
    
    @Delete
    suspend fun deletePriceHistory(priceHistory: PriceHistory)
    
    @Query("DELETE FROM price_history WHERE ingredientId = :ingredientId")
    suspend fun deletePriceHistoryByIngredient(ingredientId: Long)
}
