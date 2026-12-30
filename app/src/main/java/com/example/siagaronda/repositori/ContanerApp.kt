package com.example.siagaronda.repositori

import android.content.Context
import com.example.siagaronda.BuildConfig
import com.example.siagaronda.modeldata.AuthApi
import com.example.siagaronda.modeldata.CatatanApi
import com.example.siagaronda.modeldata.JadwalApi
import com.example.siagaronda.modeldata.KehadiranApi
import com.example.siagaronda.modeldata.RekapApi
import com.example.siagaronda.modeldata.TukarApi
import com.example.siagaronda.modeldata.WargaApi
import com.example.siagaronda.repositori.AuthRepository
import com.example.siagaronda.repositori.CatatanRepository
import com.example.siagaronda.repositori.DashboardRepository
import com.example.siagaronda.repositori.JadwalRepository
import com.example.siagaronda.repositori.KehadiranRepository
import com.example.siagaronda.repositori.RekapRepository
import com.example.siagaronda.repositori.TukarRepository
import com.example.siagaronda.repositori.WargaRepository
import com.example.siagaronda.repositori.BearerInterceptor
import com.example.siagaronda.repositori.TokenAuthenticator
import com.example.siagaronda.repositori.TokenStore
import kotlinx.serialization.json.Json
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

/** Wiring manual dependensi aplikasi (tanpa framework DI). */
class AppContainer(context: Context) {

    val tokenStore: TokenStore = TokenStore(context.applicationContext)

    private val json = Json { ignoreUnknownKeys = true }

    private val plainClient: OkHttpClient by lazy { okHttpClient() }

    val authApi: AuthApi by lazy { retrofit(plainClient).create(AuthApi::class.java) }

    val authRepository: AuthRepository by lazy { AuthRepository(authApi, tokenStore) }

    val wargaApi: WargaApi by lazy { apiService(WargaApi::class.java) }

    val wargaRepository: WargaRepository by lazy { WargaRepository(wargaApi) }

    val jadwalApi: JadwalApi by lazy { apiService(JadwalApi::class.java) }

    val jadwalRepository: JadwalRepository by lazy { JadwalRepository(jadwalApi) }

    val kehadiranApi: KehadiranApi by lazy { apiService(KehadiranApi::class.java) }

    val kehadiranRepository: KehadiranRepository by lazy { KehadiranRepository(kehadiranApi) }

    val rekapApi: RekapApi by lazy { apiService(RekapApi::class.java) }

    val rekapRepository: RekapRepository by lazy { RekapRepository(rekapApi, context) }

    val tukarApi: TukarApi by lazy { apiService(TukarApi::class.java) }

    val tukarRepository: TukarRepository by lazy { TukarRepository(tukarApi) }

    val catatanApi: CatatanApi by lazy { apiService(CatatanApi::class.java) }

    val catatanRepository: CatatanRepository by lazy { CatatanRepository(catatanApi, context) }

    val dashboardRepository: DashboardRepository by lazy {
        DashboardRepository(jadwalApi, kehadiranApi, tukarApi, catatanApi, wargaApi)
    }

    private val apiClient: OkHttpClient by lazy {
        okHttpClient(
            interceptor = BearerInterceptor(tokenStore),
            authenticator = TokenAuthenticator(tokenStore) { authApi }
        )
    }

    fun <T> apiService(service: Class<T>): T = retrofit(apiClient).create(service)

    private fun okHttpClient(
        interceptor: Interceptor? = null,
        authenticator: Authenticator? = null
    ): OkHttpClient {
        val builder = OkHttpClient.Builder()
        if (BuildConfig.DEBUG) {
            builder.addInterceptor(
                HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }
            )
        }
        interceptor?.let { builder.addInterceptor(it) }
        authenticator?.let { builder.authenticator(it) }
        return builder.build()
    }

    private fun retrofit(client: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(client)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }
}
