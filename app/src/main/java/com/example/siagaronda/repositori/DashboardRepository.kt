package com.example.siagaronda.repositori

import com.example.siagaronda.modeldata.ApiResponse
import com.example.siagaronda.modeldata.CatatanApi
import com.example.siagaronda.modeldata.CatatanDto
import com.example.siagaronda.modeldata.KonstantaStatus
import com.example.siagaronda.modeldata.WargaApi
import com.example.siagaronda.modeldata.WargaDto
import com.example.siagaronda.modeldata.JadwalApi
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.modeldata.KehadiranApi
import com.example.siagaronda.modeldata.KehadiranDto
import com.example.siagaronda.modeldata.TukarApi
import com.example.siagaronda.modeldata.TukarDto
import kotlinx.serialization.json.Json
import retrofit2.Response

/** Sumber data ringkasan dashboard: jadwal, kehadiran, tukar, dan catatan terbaru. */
class DashboardRepository(
    private val jadwalApi: JadwalApi,
    private val kehadiranApi: KehadiranApi,
    private val tukarApi: TukarApi,
    private val catatanApi: CatatanApi,
    private val wargaApi: WargaApi
) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun listJadwal(): List<JadwalDto> {
        val response = jadwalApi.listJadwal()
        return response.bodyOrThrow("Daftar jadwal").data.orEmpty()
    }

    suspend fun listKehadiran(periode: String): List<KehadiranDto> {
        val response = kehadiranApi.listKehadiran(periode = periode)
        return response.bodyOrThrow("Daftar kehadiran").data.orEmpty()
    }

    /** Pengajuan tukar yang menungguku sebagai calon pengganti (peran warga). */
    suspend fun listTukarMenungguSaya(): List<TukarDto> {
        val response = tukarApi.listTukar(
            peran = KonstantaStatus.PERAN_DITERIMA,
            status = KonstantaStatus.TUKAR_MENUNGGU
        )
        return response.bodyOrThrow("Daftar tukar giliran").data.orEmpty()
    }

    /** Seluruh pengajuan tukar yang masih menunggu keputusan, untuk pantauan Ketua RT. */
    suspend fun listTukarMenungguSemua(): List<TukarDto> {
        val response = tukarApi.listTukar(
            status = KonstantaStatus.TUKAR_MENUNGGU
        )
        return response.bodyOrThrow("Daftar tukar giliran").data.orEmpty()
    }

    /** Pengajuan tukarku sendiri yang masih menunggu keputusan calon pengganti. */
    suspend fun listTukarKeluarMenunggu(): List<TukarDto> {
        val response = tukarApi.listTukar(
            peran = KonstantaStatus.PERAN_DIAJUKAN,
            status = KonstantaStatus.TUKAR_MENUNGGU
        )
        return response.bodyOrThrow("Daftar tukar giliran").data.orEmpty()
    }

    suspend fun catatanTerbaru(): CatatanDto? {
        val response = catatanApi.listCatatan(limit = 1)
        return response.bodyOrThrow("Catatan terbaru").data.orEmpty().firstOrNull()
    }

    /** Seluruh warga termasuk nonaktif, untuk ringkasan dashboard Ketua RT. */
    suspend fun listWargaSemua(): List<WargaDto> {
        val response = wargaApi.listWarga(includeInactive = "1")
        return response.bodyOrThrow("Daftar warga").data.orEmpty()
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
