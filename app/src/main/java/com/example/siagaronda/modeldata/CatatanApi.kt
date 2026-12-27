package com.example.siagaronda.modeldata

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** Endpoint Catatan Kejadian SRS B.5 (semua catatan terbaca semua peran). */
interface CatatanApi {

    @GET("catatan")
    suspend fun listCatatan(
        @Query("limit") limit: Int? = null,
        @Query("offset") offset: Int? = null
    ): Response<ApiResponse<List<CatatanDto>>>
}
