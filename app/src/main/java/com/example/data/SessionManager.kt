package com.example.data

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "medi_consult_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_ROLE = "role"
    }

    fun loginUser(userId: Int, username: String, email: String, role: String) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putInt(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            putString(KEY_EMAIL, email)
            putString(KEY_ROLE, role)
            apply()
        }
    }

    fun logoutUser() {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, false)
            putInt(KEY_USER_ID, -1)
            putString(KEY_USERNAME, "")
            putString(KEY_EMAIL, "")
            putString(KEY_ROLE, "")
            apply()
        }
    }

    val isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    val userId: Int
        get() = prefs.getInt(KEY_USER_ID, -1)

    val username: String?
        get() = prefs.getString(KEY_USERNAME, "")

    val email: String?
        get() = prefs.getString(KEY_EMAIL, "")

    val role: String?
        get() = prefs.getString(KEY_ROLE, "")
}
