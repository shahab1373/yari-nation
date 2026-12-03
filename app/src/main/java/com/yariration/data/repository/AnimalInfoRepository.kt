package com.yariration.data.repository

import com.yariration.data.local.dao.AnimalInfoDao
import com.yariration.data.local.entities.AnimalInfo
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AnimalInfoRepository @Inject constructor(
    private val animalInfoDao: AnimalInfoDao
) {
    
    fun getAllAnimalInfo(): Flow<List<AnimalInfo>> =
        animalInfoDao.getAllAnimalInfo()
    
    suspend fun getAnimalInfoById(id: Long): AnimalInfo? =
        animalInfoDao.getAnimalInfoById(id)
    
    fun getAnimalInfoByType(type: String): Flow<List<AnimalInfo>> =
        animalInfoDao.getAnimalInfoByType(type)
    
    suspend fun insertAnimalInfo(animalInfo: AnimalInfo): Long =
        animalInfoDao.insertAnimalInfo(animalInfo)
    
    suspend fun updateAnimalInfo(animalInfo: AnimalInfo) =
        animalInfoDao.updateAnimalInfo(animalInfo)
    
    suspend fun deleteAnimalInfo(animalInfo: AnimalInfo) =
        animalInfoDao.deleteAnimalInfo(animalInfo)
    
    suspend fun deleteAnimalInfoById(id: Long) =
        animalInfoDao.deleteAnimalInfoById(id)
}
