package com.example.data.local

import androidx.room.*
import com.example.data.model.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE userId = :userId ORDER BY expiryTimeMillis DESC")
    fun getTasksForUserFlow(userId: String): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE userId = :userId AND date = :date LIMIT 1")
    suspend fun getTaskForUserAndDate(userId: String, date: String): TaskEntity?

    @Query("SELECT heading FROM tasks WHERE userId = :userId")
    suspend fun getPreviousHeadingsForUser(userId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateTask(task: TaskEntity)

    @Query("UPDATE tasks SET isSubmitted = 1 WHERE id = :taskId")
    suspend fun markSubmitted(taskId: String)
}
