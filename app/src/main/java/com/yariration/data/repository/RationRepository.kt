package com.yariration.data.repository

import com.yariration.data.local.dao.RationDao
import com.yariration.data.local.dao.RationIngredientDao
import com.yariration.data.local.entities.Ration
import com.yariration.data.local.entities.RationIngredient
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class RationRepository @Inject constructor(
    private val rationDao: RationDao,
    private val rationIngredientDao: RationIngredientDao
) {
    
    fun getAllRations(): Flow<List<Ration>> =
        rationDao.getAllRations()
    
    suspend fun getRationById(id: Long): Ration? =
        rationDao.getRationById(id)
    
    fun getRationsByAnimalInfo(animalInfoId: Long): Flow<List<Ration>> =
        rationDao.getRationsByAnimalInfo(animalInfoId)
    
    fun getRationsByType(type: String): Flow<List<Ration>> =
        rationDao.getRationsByType(type)
    
    fun getRecentRations(limit: Int = 10): Flow<List<Ration>> =
        rationDao.getRecentRations(limit)
    
    suspend fun insertRation(ration: Ration): Long =
        rationDao.insertRation(ration)
    
    suspend fun updateRation(ration: Ration) =
        rationDao.updateRation(ration)
    
    suspend fun deleteRation(ration: Ration) {
        // حذف اجزای جیره قبل از حذف جیره
        rationIngredientDao.deleteIngredientsByRationId(ration.id)
        rationDao.deleteRation(ration)
    }
    
    suspend fun deleteRationById(id: Long) {
        rationIngredientDao.deleteIngredientsByRationId(id)
        rationDao.deleteRationById(id)
    }
    
    // عملیات مرتبط با اجزای جیره
    fun getRationIngredients(rationId: Long): Flow<List<RationIngredient>> =
        rationIngredientDao.getIngredientsByRationId(rationId)
    
    suspend fun getRationIngredientsSync(rationId: Long): List<RationIngredient> =
        rationIngredientDao.getIngredientsByRationIdSync(rationId)
    
    suspend fun insertRationIngredient(rationIngredient: RationIngredient): Long =
        rationIngredientDao.insertRationIngredient(rationIngredient)
    
    suspend fun insertRationIngredients(rationIngredients: List<RationIngredient>) =
        rationIngredientDao.insertRationIngredients(rationIngredients)
    
    suspend fun updateRationIngredient(rationIngredient: RationIngredient) =
        rationIngredientDao.updateRationIngredient(rationIngredient)
    
    suspend fun deleteRationIngredient(rationIngredient: RationIngredient) =
        rationIngredientDao.deleteRationIngredient(rationIngredient)
    
    /**
     * ذخیره کامل یک جیره با تمام اجزای آن
     */
    suspend fun saveRationWithIngredients(
        ration: Ration,
        ingredients: List<RationIngredient>
    ): Long {
        val rationId = rationDao.insertRation(ration)
        
        // تنظیم rationId برای تمام اجزا
        val updatedIngredients = ingredients.mapIndexed { index, ingredient ->
            ingredient.copy(
                rationId = rationId,
                displayOrder = index
            )
        }
        
        rationIngredientDao.insertRationIngredients(updatedIngredients)
        
        return rationId
    }
}
