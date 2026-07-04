package com.tickit_final.utils

import android.content.Context

class SessionManager(context: Context) {

    private val pref =
        context.getSharedPreferences("tickit_session", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_IS_LOGIN = "is_login"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_EMAIL = "user_email"
    }

    fun saveLogin(
        userId: Long,
        fullName: String,
        email: String
    ) {
        pref.edit()
            .putBoolean(KEY_IS_LOGIN, true)
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_USER_NAME, fullName)
            .putString(KEY_USER_EMAIL, email)
            .apply()
    }

    fun isLogin(): Boolean {
        return pref.getBoolean(KEY_IS_LOGIN, false)
    }

    fun getUserId(): Long {
        return pref.getLong(KEY_USER_ID, -1)
    }

    fun getUserName(): String {
        return pref.getString(KEY_USER_NAME, "") ?: ""
    }

    fun getUserEmail(): String {
        return pref.getString(KEY_USER_EMAIL, "") ?: ""
    }

    fun logout() {
        pref.edit().clear().apply()
    }
}