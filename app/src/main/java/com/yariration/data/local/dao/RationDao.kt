package com.yariration.data.local.dao

import androidx.room.*
import com.yariration.data.local.entities.Ration
import kotlinx.coroutines.flow.Flow

@Dao
interface RationDao {
    
    @Query("SELECT * FROM rations ORDER BY createdAt DESC")
    fun getAllRations(): Flow<List<Ration>>
    
    @Query("SELECT * FROM rations WHERE id = :id")
    suspend fun getRationById(id: Long): Ration?
    
    @Query("SELECT * FROM rations WHERE animalInfoId = :animalInfoId ORDER BY createdAt DESC")
    fun getRationsByAnimalInfo(animalInfoId: Long): Flow<List<Ration>>
    
    @Query("SELECT * FROM rations WHERE rationType = :type ORDER BY createdAt DESC")
    fun getRationsByType(type: String): Flow<List<Ration>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRation(ration: Ration): Long
    
    @Update
    suspend fun updateRation(ration: Ration)
    
    @Delete
    suspend fun deleteRation(ration: Ration)
    
    @Query("DELETE FROM rations WHERE id = :id")
    suspend fun deleteRationById(id: Long)
    
    @Query("SELECT * FROM rations ORDER BY createdAt DESC LIMIT :limit")
    fun getRecentRations(limit: Int = 10): Flow<List<Ration>>
}
