package com.example.siagaronda.repositori

import com.example.siagaronda.modeldata.ApiResponse
import com.example.siagaronda.modeldata.JadwalApi
import com.example.siagaronda.modeldata.JadwalCreateRequest
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.modeldata.JadwalUpdateRequest
import kotlinx.serialization.json.Json
import retrofit2.Response

class JadwalRepository(
    private val api: JadwalApi
) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun listJadwal(
        tanggal: String? = null,
        shift: String? = null,
        status: String? = null,
        search: String? = null
    ): List<JadwalDto> {
        val response = api.listJadwal(
            tanggal = tanggal?.trim()?.takeIf { it.isNotEmpty() },
            shift = shift?.trim()?.takeIf { it.isNotEmpty() },
            status = status?.trim()?.takeIf { it.isNotEmpty() },
            search = search?.trim()?.takeIf { it.isNotEmpty() }
        )
        return response.bodyOrThrow("Daftar jadwal").data.orEmpty()
    }

    suspend fun getJadwal(id: Long): JadwalDto {
        val response = api.getJadwal(id)
        return response.bodyOrThrow("Detail jadwal").data
            ?: throw IllegalStateException("Data jadwal kosong")
    }

    suspend fun createJadwal(request: JadwalCreateRequest): JadwalDto {
        val response = api.createJadwal(request)
        return response.bodyOrThrow("Tambah jadwal").data
            ?: throw IllegalStateException("Data jadwal kosong")
    }

    suspend fun updateJadwal(id: Long, request: JadwalUpdateRequest): JadwalDto {
        val response = api.updateJadwal(id, request)
        return response.bodyOrThrow("Ubah jadwal").data
            ?: throw IllegalStateException("Data jadwal kosong")
    }

    suspend fun deleteJadwal(id: Long) {
        val response = api.deleteJadwal(id)
        response.bodyOrThrow("Hapus jadwal")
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
