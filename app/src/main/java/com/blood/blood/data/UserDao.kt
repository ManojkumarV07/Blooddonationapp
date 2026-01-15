package com.blood.blood.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    fun getAllUsers(): Flow<List<User>>
    
    @Query("SELECT * FROM users")
    suspend fun getAllUsersSync(): List<User>
    
    @Insert
    suspend fun insertUser(user: User)
    
    @Delete
    suspend fun deleteUser(user: User)
    
    @Update
    suspend fun updateUser(user: User)
    
    @Query("SELECT * FROM users WHERE email = :email AND password = :password")
    fun getUser(email: String, password: String): User?
    
    @Query("SELECT * FROM users WHERE email = :email")
    fun getUserByEmail(email: String): User?
    
    @Query("SELECT COUNT(*) FROM users")
    fun getUserCount(): Int
    
    @Query("SELECT * FROM users WHERE isAdmin = 1")
    fun getAdminUsers(): List<User>

    @Query("SELECT * FROM users WHERE isAdmin = 0 AND bloodType IS NOT NULL AND bloodType != ''")
    fun getAllDonors(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE bloodType = :bloodType AND isAdmin = 0")
    fun getDonorsByBloodType(bloodType: String): Flow<List<User>>

    @Query("UPDATE users SET lastModified = :timestamp WHERE id = :userId")
    suspend fun updateLastModified(userId: Long, timestamp: Long = System.currentTimeMillis())
    
    @Query("SELECT * FROM users WHERE lastModified > :timestamp")
    suspend fun getUsersModifiedAfter(timestamp: Long): List<User>
} 