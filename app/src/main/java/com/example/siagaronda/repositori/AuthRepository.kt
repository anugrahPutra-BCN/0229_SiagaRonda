package com.example.siagaronda.repositori

import com.example.siagaronda.modeldata.AuthApi
import com.example.siagaronda.modeldata.AuthData
import com.example.siagaronda.modeldata.LoginRequest
import com.example.siagaronda.modeldata.LogoutRequest
import com.example.siagaronda.repositori.TokenStore
import retrofit2.HttpException
import retrofit2.Response

class AuthRepository(
    private val api: AuthApi,
    private val tokenStore: TokenStore
) {

    val sessionFlow = tokenStore.sessionFlow

    suspend fun login(username: String, password: String): AuthData {
        val response = api.login(LoginRequest(username = username.trim(), password = password))
        val data = response.body()?.data
        if (!response.isSuccessful || data == null) {
            throw HttpException(response)
        }
        tokenStore.saveLogin(data)
        return data
    }

    suspend fun logout() {
        val refreshToken = tokenStore.currentRefreshToken()
        try {
            if (!refreshToken.isNullOrBlank()) {
                api.logout(LogoutRequest(refreshToken = refreshToken))
            }
        } catch (error: Exception) {
            // Token lokal tetap dibersihkan meskipun panggilan server gagal.
        } finally {
            tokenStore.clear()
        }
    }

    private fun <T> Response<T>.bodyOrThrow(): T {
        return body() ?: throw HttpException(this)
    }
}
