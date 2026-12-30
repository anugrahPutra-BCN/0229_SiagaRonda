package com.example.siagaronda.modeldata

import kotlinx.serialization.json.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint Kehadiran SRS B.5 (warga: miliknya, Ketua RT: semua; tulis khusus Ketua RT). */
interface KehadiranApi {

    @GET("kehadiran")
    suspend fun listKehadiran(
        @Query("jadwalId") jadwalId: Long? = null,
        @Query("periode") periode: String? = null,
        @Query("status") status: String? = null,
        @Query("search") search: String? = null,
        @Query("userId") userId: Long? = null
    ): Response<ApiResponse<List<KehadiranDto>>>

    // Respons tulis backend hanya berisi potongan data; cukup diperiksa keberhasilannya.
    @POST("kehadiran")
    suspend fun createKehadiran(
        @Body request: KehadiranCreateRequest
    ): Response<ApiResponse<JsonObject>>

    @PUT("kehadiran/{id}")
    suspend fun updateKehadiran(
        @Path("id") id: Long,
        @Body request: KehadiranUpdateRequest
    ): Response<ApiResponse<JsonObject>>

    @DELETE("kehadiran/{id}")
    suspend fun deleteKehadiran(
        @Path("id") id: Long
    ): Response<ApiResponse<Unit>>
}
