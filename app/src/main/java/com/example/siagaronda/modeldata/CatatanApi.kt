package com.example.siagaronda.modeldata

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Endpoint Catatan Kejadian SRS B.5 no. 23-27.
 * Semua catatan terbaca semua peran; tulis hanya Warga pemilik.
 */
interface CatatanApi {

    @GET("catatan")
    suspend fun listCatatan(
        @Query("search") search: String? = null,
        @Query("limit") limit: Int? = null,
        @Query("offset") offset: Int? = null
    ): Response<ApiResponse<List<CatatanDto>>>

    @GET("catatan/{id}")
    suspend fun detailCatatan(
        @Path("id") id: Long
    ): Response<ApiResponse<CatatanDto>>

    @POST("catatan")
    suspend fun createCatatan(
        @Body request: CatatanCreateRequest
    ): Response<ApiResponse<CatatanDto>>

    @PUT("catatan/{id}")
    suspend fun updateCatatan(
        @Path("id") id: Long,
        @Body request: CatatanUpdateRequest
    ): Response<ApiResponse<CatatanDto>>

    @DELETE("catatan/{id}")
    suspend fun deleteCatatan(
        @Path("id") id: Long
    ): Response<ApiResponse<Unit>>
}
