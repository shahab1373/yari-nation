package com.yariration.data.local.dao

import androidx.room.*
import com.yariration.data.local.entities.AnimalInfo
import kotlinx.coroutines.flow.Flow

@Dao
interface AnimalInfoDao {
    
    @Query("SELECT * FROM animal_info ORDER BY createdAt DESC")
    fun getAllAnimalInfo(): Flow<List<AnimalInfo>>
    
    @Query("SELECT * FROM animal_info WHERE id = :id")
    suspend fun getAnimalInfoById(id: Long): AnimalInfo?
    
    @Query("SELECT * FROM animal_info WHERE animalType = :type ORDER BY createdAt DESC")
    fun getAnimalInfoByType(type: String): Flow<List<AnimalInfo>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnimalInfo(animalInfo: AnimalInfo): Long
    
    @Update
    suspend fun updateAnimalInfo(animalInfo: AnimalInfo)
    
    @Delete
    suspend fun deleteAnimalInfo(animalInfo: AnimalInfo)
    
    @Query("DELETE FROM animal_info WHERE id = :id")
    suspend fun deleteAnimalInfoById(id: Long)
}
