package com.example.data.local

import androidx.room.*
import com.example.data.model.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE id = :userId")
    fun getUserByIdFlow(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUserById(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE role = 'CITIZEN' ORDER BY xp DESC")
    fun getAllCitizensFlow(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE role = 'CITIZEN' AND verificationStatus = 'pending_verification'")
    fun getPendingCitizensFlow(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUser(user: UserEntity)

    @Query("UPDATE users SET verificationStatus = :status WHERE id = :userId")
    suspend fun updateVerificationStatus(userId: String, status: String)

    @Query("UPDATE users SET xp = xp + :additionalXp WHERE id = :userId")
    suspend fun addXp(userId: String, additionalXp: Int)

    @Query("UPDATE users SET rating = :rating WHERE id = :userId")
    suspend fun updateRating(userId: String, rating: Float)
}
