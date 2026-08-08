package com.example.data.local

import androidx.room.*
import com.example.data.model.SubmissionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubmissionDao {
    @Query("SELECT * FROM submissions ORDER BY timestamp DESC")
    fun getAllSubmissionsFlow(): Flow<List<SubmissionEntity>>

    @Query("SELECT * FROM submissions ORDER BY timestamp DESC")
    suspend fun getAllSubmissions(): List<SubmissionEntity>

    @Query("SELECT * FROM submissions WHERE userId = :userId ORDER BY timestamp DESC")
    fun getSubmissionsForUserFlow(userId: String): Flow<List<SubmissionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubmission(submission: SubmissionEntity)
}
