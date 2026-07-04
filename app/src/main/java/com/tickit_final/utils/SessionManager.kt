package com.tickit_final.utils

import android.content.Context

class SessionManager(context: Context) {

    companion object {

        private const val PREF_NAME = "tickit_session"

        private const val KEY_LOGIN = "is_login"

        private const val KEY_USER_ID = "user_id"

        private const val KEY_NAME = "name"

        private const val KEY_EMAIL = "email"

    }

    private val pref = context.getSharedPreferences(
        PREF_NAME,
        Context.MODE_PRIVATE
    )

    /**
     * Save Login
     */

    fun saveLogin(

        userId: Long,

        name: String,

        email: String

    ) {

        pref.edit()

            .putBoolean(KEY_LOGIN, true)

            .putLong(KEY_USER_ID, userId)

            .putString(KEY_NAME, name)

            .putString(KEY_EMAIL, email)

            .apply()

    }

    /**
     * Logout
     */

    fun logout() {

        pref.edit().clear().apply()

    }

    /**
     * Getter
     */

    fun isLoggedIn(): Boolean {

        return pref.getBoolean(KEY_LOGIN, false)

    }

    fun getUserId(): Long {

        return pref.getLong(KEY_USER_ID, -1)

    }

    fun getUserName(): String {

        return pref.getString(KEY_NAME, "") ?: ""

    }

    fun getEmail(): String {

        return pref.getString(KEY_EMAIL, "") ?: ""

    }

}