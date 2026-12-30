package com.example.siagaronda.repositori

import com.example.siagaronda.modeldata.ApiResponse
import com.example.siagaronda.modeldata.KehadiranApi
import com.example.siagaronda.modeldata.KehadiranCreateRequest
import com.example.siagaronda.modeldata.KehadiranDto
import com.example.siagaronda.modeldata.KehadiranUpdateRequest
import kotlinx.serialization.json.Json
import retrofit2.Response

/** Akses data kehadiran: Ketua RT membaca semua dan menulis; warga hanya miliknya. */
class KehadiranRepository(
    private val api: KehadiranApi
) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun listKehadiran(
        jadwalId: Long? = null,
        periode: String? = null,
        status: String? = null,
        search: String? = null,
        userId: Long? = null
    ): List<KehadiranDto> {
        val response = api.listKehadiran(
            jadwalId = jadwalId,
            periode = periode?.trim()?.takeIf { it.isNotEmpty() },
            status = status?.trim()?.takeIf { it.isNotEmpty() },
            search = search?.trim()?.takeIf { it.isNotEmpty() },
            userId = userId
        )
        return response.bodyOrThrow("Daftar kehadiran").data.orEmpty()
    }

    suspend fun createKehadiran(request: KehadiranCreateRequest) {
        val response = api.createKehadiran(request)
        response.bodyOrThrow("Catat kehadiran")
    }

    suspend fun updateKehadiran(id: Long, request: KehadiranUpdateRequest) {
        val response = api.updateKehadiran(id, request)
        response.bodyOrThrow("Ubah kehadiran")
    }

    suspend fun deleteKehadiran(id: Long) {
        val response = api.deleteKehadiran(id)
        response.bodyOrThrow("Hapus kehadiran")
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
