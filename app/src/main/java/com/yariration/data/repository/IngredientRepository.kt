package com.yariration.data.repository

import com.yariration.data.local.dao.IngredientDao
import com.yariration.data.local.dao.PriceHistoryDao
import com.yariration.data.local.entities.Ingredient
import com.yariration.data.local.entities.PriceHistory
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class IngredientRepository @Inject constructor(
    private val ingredientDao: IngredientDao,
    private val priceHistoryDao: PriceHistoryDao
) {
    
    fun getAllActiveIngredients(): Flow<List<Ingredient>> =
        ingredientDao.getAllActiveIngredients()
    
    fun getAllIngredients(): Flow<List<Ingredient>> =
        ingredientDao.getAllIngredients()
    
    suspend fun getIngredientById(id: Long): Ingredient? =
        ingredientDao.getIngredientById(id)
    
    fun getIngredientsByCategory(category: String): Flow<List<Ingredient>> =
        ingredientDao.getIngredientsByCategory(category)
    
    fun getAllCategories(): Flow<List<String>> =
        ingredientDao.getAllCategories()
    
    fun searchIngredients(query: String): Flow<List<Ingredient>> =
        ingredientDao.searchIngredients(query)
    
    suspend fun insertIngredient(ingredient: Ingredient): Long =
        ingredientDao.insertIngredient(ingredient)
    
    suspend fun updateIngredient(ingredient: Ingredient) =
        ingredientDao.updateIngredient(ingredient)
    
    suspend fun deleteIngredient(ingredient: Ingredient) =
        ingredientDao.deleteIngredient(ingredient)
    
    suspend fun updatePrice(id: Long, price: Double) {
        // ثبت تاریخچه قیمت
        val priceHistory = PriceHistory(
            ingredientId = id,
            pricePerKg = price,
            date = System.currentTimeMillis()
        )
        priceHistoryDao.insertPriceHistory(priceHistory)
        
        // بروزرسانی قیمت در جدول مواد اولیه
        ingredientDao.updatePrice(id, price)
    }
    
    fun getPriceHistory(ingredientId: Long): Flow<List<PriceHistory>> =
        priceHistoryDao.getPriceHistoryByIngredient(ingredientId)
    
    fun getIngredientsForAnimalType(animalType: String): Flow<List<Ingredient>> {
        return when (animalType.lowercase()) {
            "cattle" -> ingredientDao.getIngredientsForCattle()
            "sheep", "goat" -> ingredientDao.getIngredientsForSheep()
            "chicken", "turkey" -> ingredientDao.getIngredientsForPoultry()
            else -> ingredientDao.getAllActiveIngredients()
        }
    }
}
