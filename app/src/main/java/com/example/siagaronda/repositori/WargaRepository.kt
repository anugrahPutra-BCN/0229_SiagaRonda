package com.example.siagaronda.repositori

import com.example.siagaronda.modeldata.WargaApi
import com.example.siagaronda.modeldata.ApiResponse
import com.example.siagaronda.modeldata.WargaCreateRequest
import com.example.siagaronda.modeldata.WargaDeleteData
import com.example.siagaronda.modeldata.WargaDto
import com.example.siagaronda.modeldata.WargaSummaryDto
import com.example.siagaronda.modeldata.WargaUpdateRequest
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Response

class WargaRepository(
    private val api: WargaApi
) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun listWarga(
        search: String? = null,
        includeInactive: Boolean = false,
        statusNonaktif: Boolean = false
    ): List<WargaDto> {
        val response = api.listWarga(
            search = search?.trim()?.takeIf { it.isNotEmpty() },
            includeInactive = if (includeInactive) "1" else null,
            status = if (statusNonaktif) "nonaktif" else null
        )
        return response.bodyOrThrow("Daftar warga").data.orEmpty()
    }

    suspend fun getWarga(id: Long): WargaDto {
        val response = api.getWarga(id)
        return response.bodyOrThrow("Detail warga").data
            ?: throw IllegalStateException("Data warga kosong")
    }

    suspend fun createWarga(request: WargaCreateRequest): WargaSummaryDto {
        val response = api.createWarga(request)
        return response.bodyOrThrow("Tambah warga").data
            ?: throw IllegalStateException("Data warga kosong")
    }

    suspend fun updateWarga(id: Long, request: WargaUpdateRequest): WargaSummaryDto {
        val response = api.updateWarga(id, request)
        return response.bodyOrThrow("Ubah warga").data
            ?: throw IllegalStateException("Data warga kosong")
    }

    suspend fun deleteWarga(id: Long): WargaDeleteData {
        val response = api.deleteWarga(id)
        return response.bodyOrThrow("Hapus warga").data
            ?: throw IllegalStateException("Hasil hapus kosong")
    }

    private fun <T> Response<ApiResponse<T>>.bodyOrThrow(label: String): ApiResponse<T> {
        val body = body()
        if (isSuccessful && body != null) return body
        throw ApiErrorException(
            code = code(),
            serverMessage = body?.message ?: errorBodyMessage(),
            label = label
        )
    }

    private fun Response<*>.errorBodyMessage(): String? {
        val raw = errorBody()?.string()?.trim().orEmpty()
        if (raw.isEmpty()) return null
        return runCatching {
            json.decodeFromString<ApiResponse<*>>(raw).message
        }.getOrNull()
    }
}

/** Error HTTP yang membawa pesan server (JSON) agar bisa ditampilkan apa adanya. */
class ApiErrorException(
    val code: Int,
    val serverMessage: String? = null,
    val label: String = ""
) : HttpException(
    retrofit2.Response.error<Any>(code, okhttp3.ResponseBody.create(null, ""))
) {
    override val message: String
        get() = serverMessage ?: super.message.orEmpty()
}
