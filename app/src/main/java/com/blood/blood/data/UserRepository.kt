package com.blood.blood.data

import android.content.Context
import androidx.lifecycle.LiveData
import kotlinx.coroutines.flow.Flow

class UserRepository(
    private val userDao: UserDao,
    private val context: Context
) {
    private val syncManager = UserSyncManager(context, userDao)

    val allUsers: Flow<List<User>> = userDao.getAllUsers()

    suspend fun insertUser(user: User) {
        userDao.insertUser(user)
    }

    suspend fun deleteUser(user: User) {
        userDao.deleteUser(user)
    }

    suspend fun updateUser(user: User) {
        userDao.updateUser(user)
    }

    fun getUser(email: String, password: String): User? {
        return userDao.getUser(email, password)
    }

    fun getUserByEmail(email: String): User? {
        return userDao.getUserByEmail(email)
    }

    fun getUserCount(): Int {
        return userDao.getUserCount()
    }

    fun getAdminUsers(): List<User> {
        return userDao.getAdminUsers()
    }

    suspend fun syncUsers(users: List<User>) {
        syncManager.syncUsers(users)
    }

    suspend fun getModifiedUsers(): List<User> {
        return syncManager.getModifiedUsers()
    }

    fun getLastSyncTimestamp(): Long {
        return syncManager.getLastSyncTimestamp()
    }

    // ... existing methods ...
} 