package com.example.siagaronda.modeldata

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** Endpoint Jadwal Ronda SRS B.5 (daftar terfilter per peran di server). */
interface JadwalApi {

    @GET("jadwal")
    suspend fun listJadwal(
        @Query("tanggal") tanggal: String? = null,
        @Query("shift") shift: String? = null,
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<JadwalDto>>>
}
