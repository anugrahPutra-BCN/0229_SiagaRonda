package com.example.siagaronda.modeldata

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** Endpoint Kehadiran SRS B.5 (warga: miliknya, Ketua RT: semua). */
interface KehadiranApi {

    @GET("kehadiran")
    suspend fun listKehadiran(
        @Query("jadwalId") jadwalId: Long? = null,
        @Query("periode") periode: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<KehadiranDto>>>
}
