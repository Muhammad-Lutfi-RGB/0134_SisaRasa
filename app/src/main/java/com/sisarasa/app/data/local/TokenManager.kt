package com.sisarasa.app.data.local

import android.content.Context
import com.sisarasa.app.data.model.AuthData
import com.sisarasa.app.data.model.TokenPair
import com.sisarasa.app.data.model.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TokenManager(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _currentUser = MutableStateFlow(loadStoredUser())
    val currentUser: StateFlow<UserDto?> = _currentUser.asStateFlow()

    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    fun saveAuthSession(authData: AuthData) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, authData.accessToken)
            .putString(KEY_REFRESH_TOKEN, authData.refreshToken)
            .putInt(KEY_USER_ID, authData.user.id)
            .putString(KEY_USER_NAMA, authData.user.nama)
            .putString(KEY_USER_EMAIL, authData.user.email)
            .putString(KEY_USER_ROLE, authData.user.role)
            .putString(KEY_USER_BIO, authData.user.bio)
            .apply()
        _currentUser.value = authData.user
    }

    fun saveTokens(pair: TokenPair) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, pair.accessToken)
            .putString(KEY_REFRESH_TOKEN, pair.refreshToken)
            .apply()
    }

    fun updateUser(user: UserDto) {
        prefs.edit()
            .putInt(KEY_USER_ID, user.id)
            .putString(KEY_USER_NAMA, user.nama)
            .putString(KEY_USER_EMAIL, user.email)
            .putString(KEY_USER_ROLE, user.role)
            .putString(KEY_USER_BIO, user.bio)
            .apply()
        _currentUser.value = user
    }

    fun clearSession() {
        prefs.edit().clear().apply()
        _currentUser.value = null
    }

    private fun loadStoredUser(): UserDto? {
        val token = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        if (token.isBlank()) return null
        val id = prefs.getInt(KEY_USER_ID, -1)
        val nama = prefs.getString(KEY_USER_NAMA, null) ?: return null
        val role = prefs.getString(KEY_USER_ROLE, null) ?: return null
        if (id <= 0) return null
        return UserDto(
            id = id,
            nama = nama,
            email = prefs.getString(KEY_USER_EMAIL, null),
            role = role,
            bio = prefs.getString(KEY_USER_BIO, null)
        )
    }

    companion object {
        private const val PREFS_NAME = "sisarasa_auth_prefs"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAMA = "user_nama"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_USER_BIO = "user_bio"
    }
}