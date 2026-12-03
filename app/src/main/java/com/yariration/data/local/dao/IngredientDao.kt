package com.yariration.data.local.dao

import androidx.room.*
import com.yariration.data.local.entities.Ingredient
import kotlinx.coroutines.flow.Flow

@Dao
interface IngredientDao {
    
    @Query("SELECT * FROM ingredients WHERE isActive = 1 ORDER BY category, name")
    fun getAllActiveIngredients(): Flow<List<Ingredient>>
    
    @Query("SELECT * FROM ingredients ORDER BY name")
    fun getAllIngredients(): Flow<List<Ingredient>>
    
    @Query("SELECT * FROM ingredients WHERE id = :id")
    suspend fun getIngredientById(id: Long): Ingredient?
    
    @Query("SELECT * FROM ingredients WHERE category = :category AND isActive = 1 ORDER BY name")
    fun getIngredientsByCategory(category: String): Flow<List<Ingredient>>
    
    @Query("SELECT DISTINCT category FROM ingredients WHERE isActive = 1 ORDER BY category")
    fun getAllCategories(): Flow<List<String>>
    
    @Query("SELECT * FROM ingredients WHERE name LIKE '%' || :query || '%' AND isActive = 1")
    fun searchIngredients(query: String): Flow<List<Ingredient>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredient(ingredient: Ingredient): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredients(ingredients: List<Ingredient>)
    
    @Update
    suspend fun updateIngredient(ingredient: Ingredient)
    
    @Delete
    suspend fun deleteIngredient(ingredient: Ingredient)
    
    @Query("UPDATE ingredients SET pricePerKg = :price, lastPriceUpdate = :updateTime WHERE id = :id")
    suspend fun updatePrice(id: Long, price: Double, updateTime: Long = System.currentTimeMillis())
    
    @Query("SELECT * FROM ingredients WHERE suitableForCattle = 1 AND isActive = 1")
    fun getIngredientsForCattle(): Flow<List<Ingredient>>
    
    @Query("SELECT * FROM ingredients WHERE suitableForSheep = 1 AND isActive = 1")
    fun getIngredientsForSheep(): Flow<List<Ingredient>>
    
    @Query("SELECT * FROM ingredients WHERE suitableForPoultry = 1 AND isActive = 1")
    fun getIngredientsForPoultry(): Flow<List<Ingredient>>
}
