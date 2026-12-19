package com.example.siagaronda.repositori

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.siagaronda.modeldata.AuthData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore: DataStore<Preferences> by preferencesDataStore(name = "session")

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val expiresAtMillis: Long,
    val userId: Long,
    val nama: String,
    val username: String,
    val role: String
)

class TokenStore(private val context: Context) {

    private val accessTokenKey = stringPreferencesKey("access_token")
    private val refreshTokenKey = stringPreferencesKey("refresh_token")
    private val expiresAtKey = longPreferencesKey("access_expires_at")
    private val userIdKey = longPreferencesKey("user_id")
    private val namaKey = stringPreferencesKey("nama")
    private val usernameKey = stringPreferencesKey("username")
    private val roleKey = stringPreferencesKey("role")

    val sessionFlow: Flow<Session?> = context.sessionDataStore.data.map { prefs ->
        val accessToken = prefs[accessTokenKey]
        val refreshToken = prefs[refreshTokenKey]
        if (accessToken.isNullOrBlank() || refreshToken.isNullOrBlank()) {
            null
        } else {
            Session(
                accessToken = accessToken,
                refreshToken = refreshToken,
                expiresAtMillis = prefs[expiresAtKey] ?: 0L,
                userId = prefs[userIdKey] ?: 0L,
                nama = prefs[namaKey].orEmpty(),
                username = prefs[usernameKey].orEmpty(),
                role = prefs[roleKey].orEmpty()
            )
        }
    }

    suspend fun saveLogin(data: AuthData) {
        val expiresAt = System.currentTimeMillis() + data.expiresIn * 1000L
        context.sessionDataStore.edit { prefs ->
            prefs[accessTokenKey] = data.accessToken
            prefs[refreshTokenKey] = data.refreshToken
            prefs[expiresAtKey] = expiresAt
            prefs[userIdKey] = data.user.id
            prefs[namaKey] = data.user.nama
            prefs[usernameKey] = data.user.username
            prefs[roleKey] = data.user.role
        }
    }

    suspend fun currentAccessToken(): String? =
        context.sessionDataStore.data.first()[accessTokenKey]

    suspend fun currentRefreshToken(): String? =
        context.sessionDataStore.data.first()[refreshTokenKey]

    suspend fun clear() {
        context.sessionDataStore.edit { it.clear() }
    }
}
