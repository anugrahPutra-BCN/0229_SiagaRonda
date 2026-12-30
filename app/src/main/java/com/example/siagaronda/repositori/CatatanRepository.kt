package com.example.siagaronda.repositori

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.siagaronda.modeldata.ApiResponse
import com.example.siagaronda.modeldata.CatatanApi
import com.example.siagaronda.modeldata.CatatanCreateRequest
import com.example.siagaronda.modeldata.CatatanDto
import com.example.siagaronda.modeldata.CatatanUpdateRequest
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import retrofit2.Response

/** Hasil penyalinan foto terpilih ke penyimpanan lokal perangkat. */
sealed interface SalinFotoHasil {
    data class Berhasil(val namaFile: String) : SalinFotoHasil
    data object FormatTidakDidukung : SalinFotoHasil
    data object UkuranMelebihiBatas : SalinFotoHasil
    data object GagalDibaca : SalinFotoHasil
}

/**
 * Catatan kejadian: data teks lewat REST API, foto hanya di penyimpanan
 * lokal perangkat (FR-CKJ-07). Backend hanya menerima nama berkas foto.
 */
class CatatanRepository(
    private val api: CatatanApi,
    context: Context
) {

    private val appContext = context.applicationContext

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun listCatatan(search: String? = null): List<CatatanDto> {
        val response = api.listCatatan(
            search = search?.trim()?.takeIf { it.isNotEmpty() },
            limit = 100
        )
        return response.bodyOrThrow("Daftar catatan kejadian").data.orEmpty()
    }

    suspend fun detailCatatan(id: Long): CatatanDto {
        return api.detailCatatan(id).bodyOrThrow("Detail catatan kejadian").data
            ?: throw IllegalStateException("Data catatan kosong")
    }

    suspend fun createCatatan(request: CatatanCreateRequest): CatatanDto {
        return api.createCatatan(request).bodyOrThrow("Simpan catatan kejadian").data
            ?: throw IllegalStateException("Data catatan kosong")
    }

    suspend fun updateCatatan(id: Long, request: CatatanUpdateRequest): CatatanDto {
        return api.updateCatatan(id, request).bodyOrThrow("Ubah catatan kejadian").data
            ?: throw IllegalStateException("Data catatan kosong")
    }

    suspend fun deleteCatatan(id: Long) {
        api.deleteCatatan(id).bodyOrThrow("Hapus catatan kejadian")
    }

    /**
     * Menyalin foto hasil Photo Picker ke folder catatan lokal perangkat
     * (FR-CKJ-06: JPG/PNG maks 5 MB; FR-CKJ-07: simpan lokal, catat nama
     * berkasnya). Berkas asal Photo Picker hanya bisa dibaca sekali, jadi
     * salinan inilah yang dipakai menampilkan foto sesudahnya.
     */
    suspend fun salinFotoTerpilih(resolver: ContentResolver, uri: Uri): SalinFotoHasil =
        withContext(Dispatchers.IO) {
            val mime = resolver.getType(uri)?.lowercase()
            val extension = when (mime) {
                "image/jpeg", "image/jpg" -> "jpg"
                "image/png" -> "png"
                else -> return@withContext SalinFotoHasil.FormatTidakDidukung
            }

            var ukuran: Long? = null
            runCatching {
                resolver.query(uri, null, null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val index = cursor.getColumnIndex(OpenableColumns.SIZE)
                        if (index >= 0 && !cursor.isNull(index)) {
                            ukuran = cursor.getLong(index)
                        }
                    }
                }
            }
            if ((ukuran ?: 0L) > MAKS_UKURAN_FOTO) {
                return@withContext SalinFotoHasil.UkuranMelebihiBatas
            }

            val namaFile = "catatan_${System.currentTimeMillis()}.$extension"
            val tujuan = File(folderCatatan(), namaFile)
            val tersalin = runCatching {
                resolver.openInputStream(uri)?.use { input ->
                    tujuan.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: 0L
            }.getOrDefault(0L)

            if (tersalin <= 0L) {
                tujuan.delete()
                return@withContext SalinFotoHasil.GagalDibaca
            }
            if (tujuan.length() > MAKS_UKURAN_FOTO) {
                tujuan.delete()
                return@withContext SalinFotoHasil.UkuranMelebihiBatas
            }
            SalinFotoHasil.Berhasil(namaFile)
        }

    /** Berkas foto lokal untuk sebuah nama berkas, atau null bila tidak ada di perangkat ini. */
    fun fileFoto(namaFile: String?): File? {
        if (namaFile.isNullOrBlank()) return null
        // Hanya nama berkas polos yang boleh dipakai sebagai nama file
        // (pola backend FR-CKJ-07), bukan jalur dari luar.
        if (namaFile.contains('/') || namaFile.contains('\\') || namaFile.contains("..")) {
            return null
        }
        val file = File(folderCatatan(), namaFile)
        return file.takeIf { it.isFile }
    }

    suspend fun hapusFileFoto(namaFile: String?) {
        withContext(Dispatchers.IO) {
            fileFoto(namaFile)?.delete()
        }
    }

    private fun folderCatatan(): File =
        File(appContext.filesDir, FOLDER_CATATAN).apply { mkdirs() }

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

    companion object {
        private const val FOLDER_CATATAN = "catatan"
        const val MAKS_UKURAN_FOTO = 5L * 1024L * 1024L
    }
}
