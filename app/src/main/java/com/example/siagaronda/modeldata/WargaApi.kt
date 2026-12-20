package com.example.siagaronda.modeldata

import com.example.siagaronda.modeldata.ApiResponse
import com.example.siagaronda.modeldata.WargaCreateRequest
import com.example.siagaronda.modeldata.WargaDeleteData
import com.example.siagaronda.modeldata.WargaDto
import com.example.siagaronda.modeldata.WargaSummaryDto
import com.example.siagaronda.modeldata.WargaUpdateRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoint Manajemen Warga SRS B.5 no. 4–8 (khusus Ketua RT). */
interface WargaApi {

    @GET("warga")
    suspend fun listWarga(
        @Query("search") search: String? = null,
        @Query("includeInactive") includeInactive: String? = null,
        @Query("status") status: String? = null
    ): Response<ApiResponse<List<WargaDto>>>

    @GET("warga/{id}")
    suspend fun getWarga(@Path("id") id: Long): Response<ApiResponse<WargaDto>>

    @POST("warga")
    suspend fun createWarga(
        @Body request: WargaCreateRequest
    ): Response<ApiResponse<WargaSummaryDto>>

    @PUT("warga/{id}")
    suspend fun updateWarga(
        @Path("id") id: Long,
        @Body request: WargaUpdateRequest
    ): Response<ApiResponse<WargaSummaryDto>>

    @DELETE("warga/{id}")
    suspend fun deleteWarga(@Path("id") id: Long): Response<ApiResponse<WargaDeleteData>>
}
