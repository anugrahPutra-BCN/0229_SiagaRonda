package com.example.siagaronda.modeldata

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint Tukar Giliran SRS B.5. Keputusan ada di calon pengganti. */
interface TukarApi {

    @GET("tukar-giliran")
    suspend fun listTukar(
        @Query("peran") peran: String? = null,
        @Query("status") status: String? = null,
        @Query("jadwalId") jadwalId: Long? = null,
        @Query("periode") periode: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<TukarDto>>>

    @POST("tukar-giliran")
    suspend fun createTukar(
        @Body request: TukarCreateRequest
    ): Response<ApiResponse<TukarDto>>

    @PUT("tukar-giliran/{id}")
    suspend fun updateTukar(
        @Path("id") id: Long,
        @Body request: TukarUpdateRequest
    ): Response<ApiResponse<TukarDto>>

    @PUT("tukar-giliran/{id}/keputusan")
    suspend fun keputusanTukar(
        @Path("id") id: Long,
        @Body request: TukarKeputusanRequest
    ): Response<ApiResponse<TukarDto>>

    @DELETE("tukar-giliran/{id}")
    suspend fun deleteTukar(
        @Path("id") id: Long
    ): Response<ApiResponse<Unit>>
}
