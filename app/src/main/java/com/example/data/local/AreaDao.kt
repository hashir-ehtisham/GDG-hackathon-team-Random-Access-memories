package com.example.data.local

import androidx.room.*
import com.example.data.model.AreaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AreaDao {
    @Query("SELECT * FROM areas")
    fun getAllAreasFlow(): Flow<List<AreaEntity>>

    @Query("SELECT * FROM areas")
    suspend fun getAllAreas(): List<AreaEntity>

    @Query("SELECT * FROM areas WHERE id = :id")
    suspend fun getAreaById(id: String): AreaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateArea(area: AreaEntity)
}
