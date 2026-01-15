package com.blood.blood.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserSyncManager(private val context: Context, private val userDao: UserDao) {
    private val prefs: SharedPreferences = context.getSharedPreferences("sync_prefs", Context.MODE_PRIVATE)
    private val LAST_SYNC_KEY = "last_sync_timestamp"

    suspend fun syncUsers(users: List<User>) = withContext(Dispatchers.IO) {
        val lastSync = prefs.getLong(LAST_SYNC_KEY, 0)
        val localUsers = userDao.getAllUsersSync()
        
        // Update or insert new users
        users.forEach { remoteUser ->
            val localUser = localUsers.find { it.email == remoteUser.email }
            if (localUser == null || remoteUser.lastModified > localUser.lastModified) {
                userDao.insertUser(remoteUser)
            }
        }
        
        // Save last sync timestamp
        prefs.edit().putLong(LAST_SYNC_KEY, System.currentTimeMillis()).apply()
    }

    suspend fun getModifiedUsers(): List<User> = withContext(Dispatchers.IO) {
        val lastSync = prefs.getLong(LAST_SYNC_KEY, 0)
        return@withContext userDao.getUsersModifiedAfter(lastSync)
    }

    fun getLastSyncTimestamp(): Long {
        return prefs.getLong(LAST_SYNC_KEY, 0)
    }
} 