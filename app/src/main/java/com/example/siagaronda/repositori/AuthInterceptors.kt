package com.example.siagaronda.repositori

import com.example.siagaronda.modeldata.AuthApi
import com.example.siagaronda.modeldata.RefreshRequest
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/** Menempelkan access token tersimpan pada setiap request API. */
class BearerInterceptor(
    private val tokenStore: TokenStore
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenStore.currentAccessToken() }
        val request = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        return chain.proceed(request)
    }
}

/**
 * Menangani 401 dengan refresh token secara single-flight:
 * hanya satu refresh berjalan, request lain menunggu dan memakai
 * access token baru. Refresh gagal = sesi dibersihkan (aplikasi
 * lalu mengarahkan pengguna ke halaman login).
 */
class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val refreshApi: () -> AuthApi
) : Authenticator {

    private val lock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null

        val sentToken = response.request.header("Authorization")?.removePrefix("Bearer ")

        synchronized(lock) {
            val currentToken = runBlocking { tokenStore.currentAccessToken() }
            if (!currentToken.isNullOrBlank() && currentToken != sentToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = runBlocking { tokenStore.currentRefreshToken() }
                ?: return null

            val refreshResult = runBlocking {
                runCatching { refreshApi().refresh(RefreshRequest(refreshToken)) }
            }.getOrNull()

            val newData = refreshResult
                ?.takeIf { it.isSuccessful }
                ?.body()
                ?.data

            if (newData == null) {
                runBlocking { tokenStore.clear() }
                return null
            }

            runBlocking { tokenStore.saveLogin(newData) }

            return response.request.newBuilder()
                .header("Authorization", "Bearer ${newData.accessToken}")
                .build()
        }
    }

    private fun responseCount(response: Response): Int {
        var prior = response.priorResponse
        var count = 1
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
