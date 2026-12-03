package com.yariration.data.local.dao

import androidx.room.*
import com.yariration.data.local.entities.RationIngredient
import kotlinx.coroutines.flow.Flow

@Dao
interface RationIngredientDao {
    
    @Query("SELECT * FROM ration_ingredients WHERE rationId = :rationId ORDER BY displayOrder")
    fun getIngredientsByRationId(rationId: Long): Flow<List<RationIngredient>>
    
    @Query("SELECT * FROM ration_ingredients WHERE rationId = :rationId ORDER BY displayOrder")
    suspend fun getIngredientsByRationIdSync(rationId: Long): List<RationIngredient>
    
    @Query("SELECT * FROM ration_ingredients WHERE id = :id")
    suspend fun getRationIngredientById(id: Long): RationIngredient?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRationIngredient(rationIngredient: RationIngredient): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRationIngredients(rationIngredients: List<RationIngredient>)
    
    @Update
    suspend fun updateRationIngredient(rationIngredient: RationIngredient)
    
    @Delete
    suspend fun deleteRationIngredient(rationIngredient: RationIngredient)
    
    @Query("DELETE FROM ration_ingredients WHERE rationId = :rationId")
    suspend fun deleteIngredientsByRationId(rationId: Long)
    
    @Query("DELETE FROM ration_ingredients WHERE id = :id")
    suspend fun deleteRationIngredientById(id: Long)
}
