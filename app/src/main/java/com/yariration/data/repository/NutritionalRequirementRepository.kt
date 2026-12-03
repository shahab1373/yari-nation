package com.yariration.data.repository

import com.yariration.data.local.dao.NutritionalRequirementDao
import com.yariration.data.local.entities.NutritionalRequirement
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NutritionalRequirementRepository @Inject constructor(
    private val requirementDao: NutritionalRequirementDao
) {
    
    fun getAllRequirements(): Flow<List<NutritionalRequirement>> =
        requirementDao.getAllRequirements()
    
    suspend fun getRequirementById(id: Long): NutritionalRequirement? =
        requirementDao.getRequirementById(id)
    
    suspend fun getRequirement(
        animalType: String,
        breed: String,
        productionStage: String,
        weight: Double
    ): NutritionalRequirement? =
        requirementDao.getRequirement(animalType, breed, productionStage, weight)
    
    fun getRequirementsByAnimalType(type: String): Flow<List<NutritionalRequirement>> =
        requirementDao.getRequirementsByAnimalType(type)
    
    suspend fun insertRequirement(requirement: NutritionalRequirement): Long =
        requirementDao.insertRequirement(requirement)
    
    suspend fun updateRequirement(requirement: NutritionalRequirement) =
        requirementDao.updateRequirement(requirement)
    
    suspend fun deleteRequirement(requirement: NutritionalRequirement) =
        requirementDao.deleteRequirement(requirement)
}
