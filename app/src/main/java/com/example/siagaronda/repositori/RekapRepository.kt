package com.example.siagaronda.repositori

import android.content.Context
import android.os.Environment
import com.example.siagaronda.modeldata.ApiResponse
import com.example.siagaronda.modeldata.RekapApi
import com.example.siagaronda.modeldata.RekapDataDto
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import retrofit2.Response

/**
 * Rekap kehadiran: baca data per periode dari API (khusus Ketua RT),
 * ekspor CSV ke penyimpanan lokal perangkat, lalu baca/hapus berkasnya.
 */
class RekapRepository(
    private val api: RekapApi,
    context: Context
) {

    private val appContext = context.applicationContext
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun getRekap(periode: String): RekapDataDto {
        val response = api.getRekap(periode)
        return response.bodyOrThrow("Rekap kehadiran").data
            ?: throw IllegalStateException("Data rekap kosong")
    }

    /**
     * Mengunduh CSV periode ini lalu menyimpannya sebagai
     * `rekap_ronda_YYYY-MM.csv` di penyimpanan lokal aplikasi.
     * Periode kosong ditolak server (404) dan tidak dibuatkan berkas.
     */
    suspend fun exportCsvToLocal(periode: String): File = withContext(Dispatchers.IO) {
        val response = api.exportCsv(periode = periode, format = "csv")
        if (!response.isSuccessful) {
            throw ApiErrorException(
                code = response.code(),
                serverMessage = response.errorBodyMessage(),
                label = "Ekspor rekap"
            )
        }
        val bytes = response.body()?.bytes()
            ?: throw ApiErrorException(
                code = response.code(),
                serverMessage = null,
                label = "Ekspor rekap"
            )
        val file = File(rekapDir(), "rekap_ronda_$periode.csv")
        file.writeBytes(bytes)
        file
    }

    suspend fun listLocalFiles(): List<File> = withContext(Dispatchers.IO) {
        rekapDir().listFiles()
            ?.filter { file ->
                file.isFile && file.name.startsWith("rekap_ronda_") && file.name.endsWith(".csv")
            }
            ?.sortedByDescending { file -> file.lastModified() }
            ?: emptyList()
    }

    suspend fun readLocalFile(file: File): String = withContext(Dispatchers.IO) {
        file.readText(Charsets.UTF_8).trimStart('\uFEFF')
    }

    suspend fun deleteLocalFile(file: File): Boolean = withContext(Dispatchers.IO) {
        if (file.exists()) file.delete() else false
    }

    /**
     * Folder Download milik aplikasi di penyimpanan perangkat
     * (`Android/data/<package>/files/Download`) agar berkas ekspor bisa
     * ditemukan lewat file manager dan kabel USB, tanpa izin penyimpanan.
     * Bila tidak tersedia, kembali ke penyimpanan internal aplikasi.
     */
    private fun rekapDir(): File {
        val external = appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        return (external ?: appContext.filesDir).apply { mkdirs() }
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
