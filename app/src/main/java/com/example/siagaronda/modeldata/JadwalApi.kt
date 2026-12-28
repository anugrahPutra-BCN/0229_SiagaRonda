package com.example.siagaronda.modeldata

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint Jadwal Ronda SRS B.5. List terfilter per peran di server; tulis khusus Ketua RT. */
interface JadwalApi {

    @GET("jadwal")
    suspend fun listJadwal(
        @Query("tanggal") tanggal: String? = null,
        @Query("shift") shift: String? = null,
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<JadwalDto>>>

    @GET("jadwal/{id}")
    suspend fun getJadwal(@Path("id") id: Long): Response<ApiResponse<JadwalDto>>

    @POST("jadwal")
    suspend fun createJadwal(
        @Body request: JadwalCreateRequest
    ): Response<ApiResponse<JadwalDto>>

    @PUT("jadwal/{id}")
    suspend fun updateJadwal(
        @Path("id") id: Long,
        @Body request: JadwalUpdateRequest
    ): Response<ApiResponse<JadwalDto>>

    @DELETE("jadwal/{id}")
    suspend fun deleteJadwal(@Path("id") id: Long): Response<ApiResponse<Unit>>
}
