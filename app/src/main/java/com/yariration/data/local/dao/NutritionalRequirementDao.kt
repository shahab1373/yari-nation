package com.yariration.data.local.dao

import androidx.room.*
import com.yariration.data.local.entities.NutritionalRequirement
import kotlinx.coroutines.flow.Flow

@Dao
interface NutritionalRequirementDao {
    
    @Query("SELECT * FROM nutritional_requirements ORDER BY animalType, breed, productionStage")
    fun getAllRequirements(): Flow<List<NutritionalRequirement>>
    
    @Query("SELECT * FROM nutritional_requirements WHERE id = :id")
    suspend fun getRequirementById(id: Long): NutritionalRequirement?
    
    @Query("""
        SELECT * FROM nutritional_requirements 
        WHERE animalType = :animalType 
        AND breed = :breed 
        AND productionStage = :productionStage
        AND (minWeight = 0 OR :weight >= minWeight)
        AND (maxWeight = 0 OR :weight <= maxWeight)
        LIMIT 1
    """)
    suspend fun getRequirement(
        animalType: String,
        breed: String,
        productionStage: String,
        weight: Double
    ): NutritionalRequirement?
    
    @Query("SELECT * FROM nutritional_requirements WHERE animalType = :type")
    fun getRequirementsByAnimalType(type: String): Flow<List<NutritionalRequirement>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequirement(requirement: NutritionalRequirement): Long
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequirements(requirements: List<NutritionalRequirement>)
    
    @Update
    suspend fun updateRequirement(requirement: NutritionalRequirement)
    
    @Delete
    suspend fun deleteRequirement(requirement: NutritionalRequirement)
}
