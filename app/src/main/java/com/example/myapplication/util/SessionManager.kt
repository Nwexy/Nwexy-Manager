package com.example.myapplication.util

import android.content.Context
import android.content.SharedPreferences

/**
 * SessionManager - Oturum yönetimi
 * SharedPreferences ile kullanıcı oturum bilgilerini yönetir
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )

    companion object {
        private const val PREFS_NAME = "nwex_manager_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
    }

    /**
     * Oturum aç
     */
    fun login(userId: Long, username: String) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putLong(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            apply()
        }
    }

    /**
     * Oturum kapat
     */
    fun logout() {
        prefs.edit().clear().apply()
    }

    /**
     * Oturum durumunu kontrol et
     */
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    /**
     * Aktif kullanıcı ID'si
     */
    fun getUserId(): Long {
        return prefs.getLong(KEY_USER_ID, -1)
    }

    /**
     * Aktif kullanıcı adı
     */
    fun getUsername(): String {
        return prefs.getString(KEY_USERNAME, "") ?: ""
    }
}
