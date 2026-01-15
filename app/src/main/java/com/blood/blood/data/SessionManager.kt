package com.blood.blood.data

import android.content.Context
import android.content.SharedPreferences
import com.blood.blood.data.User

class SessionManager(context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = sharedPreferences.edit()

    companion object {
        private const val PREFS_NAME = "BloodAppPrefs"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_PASSWORD = "user_password"
        private const val KEY_IS_ADMIN = "is_admin"
    }

    fun saveUserSession(user: User) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putString(KEY_USER_EMAIL, user.email)
        editor.putString(KEY_USER_PASSWORD, user.password)
        editor.putBoolean(KEY_IS_ADMIN, user.isAdmin)
        editor.apply()
    }

    fun clearUserSession() {
        editor.clear()
        editor.apply()
    }

    fun isLoggedIn(): Boolean = sharedPreferences.getBoolean(KEY_IS_LOGGED_IN, false)
    fun getUserEmail(): String? = sharedPreferences.getString(KEY_USER_EMAIL, null)
    fun getUserPassword(): String? = sharedPreferences.getString(KEY_USER_PASSWORD, null)
    fun isAdmin(): Boolean = sharedPreferences.getBoolean(KEY_IS_ADMIN, false)
} 