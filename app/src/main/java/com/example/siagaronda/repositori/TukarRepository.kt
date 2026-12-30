package com.example.siagaronda.repositori

import com.example.siagaronda.modeldata.ApiResponse
import com.example.siagaronda.modeldata.KonstantaStatus
import com.example.siagaronda.modeldata.TukarApi
import com.example.siagaronda.modeldata.TukarCreateRequest
import com.example.siagaronda.modeldata.TukarDto
import com.example.siagaronda.modeldata.TukarKeputusanRequest
import com.example.siagaronda.modeldata.TukarUpdateRequest
import kotlinx.serialization.json.Json
import retrofit2.Response

/** Pengajuan tukar giliran: Warga mengajukan/memutuskan, Ketua RT memantau. */
class TukarRepository(
    private val api: TukarApi
) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun listTukar(
        peran: String? = null,
        status: String? = null,
        jadwalId: Long? = null,
        periode: String? = null,
        search: String? = null
    ): List<TukarDto> {
        val response = api.listTukar(
            peran = peran?.trim()?.takeIf { it.isNotEmpty() },
            status = status?.trim()?.takeIf { it.isNotEmpty() },
            jadwalId = jadwalId,
            periode = periode?.trim()?.takeIf { it.isNotEmpty() },
            search = search?.trim()?.takeIf { it.isNotEmpty() }
        )
        return response.bodyOrThrow("Daftar tukar giliran").data.orEmpty()
    }

    suspend fun createTukar(request: TukarCreateRequest) {
        api.createTukar(request).bodyOrThrow("Ajukan tukar giliran")
    }

    suspend fun updateTukar(id: Long, request: TukarUpdateRequest) {
        api.updateTukar(id, request).bodyOrThrow("Ubah tukar giliran")
    }

    /** Menyetujui atau menolak sebagai calon pengganti (FR-TKG-05). */
    suspend fun keputusanTukar(id: Long, disetujui: Boolean) {
        val nilai = if (disetujui) KonstantaStatus.TUKAR_DISETUJUI else KonstantaStatus.TUKAR_DITOLAK
        api.keputusanTukar(id, TukarKeputusanRequest(keputusan = nilai))
            .bodyOrThrow("Keputusan tukar giliran")
    }

    suspend fun deleteTukar(id: Long) {
        api.deleteTukar(id).bodyOrThrow("Batalkan tukar giliran")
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
