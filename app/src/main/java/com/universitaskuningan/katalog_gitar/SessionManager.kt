package com.universitaskuningan.katalog_gitar

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREFS_NAME = "katalog_gitar_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_NAME = "name"
        private const val KEY_ROLE = "role"
        private const val KEY_AVATAR = "avatar"
    }

    /**
     * Simpan session setelah login berhasil
     */
    fun saveSession(userId: Int, username: String, name: String, role: String, avatar: String?) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putInt(KEY_USER_ID, userId)
            putString(KEY_USERNAME, username)
            putString(KEY_NAME, name)
            putString(KEY_ROLE, role)
            putString(KEY_AVATAR, avatar)
            apply()
        }
    }

    /**
     * Cek apakah user sudah login
     */
    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }

    /**
     * Ambil data user yang sedang login
     */
    fun getUserId(): Int {
        return prefs.getInt(KEY_USER_ID, -1)
    }

    fun getUsername(): String? {
        return prefs.getString(KEY_USERNAME, null)
    }

    fun getName(): String? {
        return prefs.getString(KEY_NAME, null)
    }

    fun getRole(): String? {
        return prefs.getString(KEY_ROLE, null)
    }

    fun getAvatar(): String? {
        return prefs.getString(KEY_AVATAR, null)
    }

    /**
     * Hapus session (logout)
     */
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}

