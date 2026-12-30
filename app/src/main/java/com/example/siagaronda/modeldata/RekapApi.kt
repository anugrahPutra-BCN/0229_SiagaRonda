package com.example.siagaronda.modeldata

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

/** Endpoint Rekap Kehadiran SRS B.5 no. 28, khusus Ketua RT di backend. */
interface RekapApi {

    @GET("rekap")
    suspend fun getRekap(
        @Query("periode") periode: String
    ): Response<ApiResponse<RekapDataDto>>

    /** Isi CSV mentah untuk disimpan pada penyimpanan lokal perangkat. */
    @GET("rekap")
    suspend fun exportCsv(
        @Query("periode") periode: String,
        @Query("format") format: String = "csv"
    ): Response<ResponseBody>
}
