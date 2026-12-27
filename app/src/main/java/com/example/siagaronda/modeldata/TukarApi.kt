package com.example.siagaronda.modeldata

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** Endpoint Tukar Giliran SRS B.5. Keputusan ada di calon pengganti. */
interface TukarApi {

    @GET("tukar-giliran")
    suspend fun listTukar(
        @Query("peran") peran: String? = null,
        @Query("status") status: String? = null,
        @Query("jadwalId") jadwalId: Long? = null,
        @Query("periode") periode: String? = null
    ): Response<ApiResponse<List<TukarDto>>>
}
