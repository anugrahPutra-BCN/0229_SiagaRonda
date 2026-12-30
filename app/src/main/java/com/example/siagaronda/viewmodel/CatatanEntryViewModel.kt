package com.example.siagaronda.viewmodel

import android.content.ContentResolver
import android.net.Uri
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.CatatanCreateRequest
import com.example.siagaronda.modeldata.CatatanUpdateRequest
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.CatatanRepository
import com.example.siagaronda.repositori.SalinFotoHasil
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Form buat/ubah catatan kejadian untuk Warga pemilik (FR-CKJ-01, FR-CKJ-03).
 * Foto disalin ke penyimpanan lokal perangkat saat dipilih; yang dikirim
 * ke backend hanya nama berkasnya (FR-CKJ-07).
 */
class CatatanEntryViewModel(
    private val catatanRepository: CatatanRepository,
    private val catatanId: Long?
) : ViewModel() {

    data class UiState(
        val judul: String = "",
        val deskripsi: String = "",
        val tanggal: String = LocalDate.now().toString(),
        val jam: String = LocalTime.now().format(JAM_FORMATTER),
        // Nama berkas foto efektif yang akan disimpan dan ditampilkan.
        val fotoNama: String? = null,
        val isLoading: Boolean = false,
        val isSaving: Boolean = false,
        val isCopyingFoto: Boolean = false,
        @StringRes val judulErrorRes: Int? = null,
        @StringRes val deskripsiErrorRes: Int? = null,
        @StringRes val waktuErrorRes: Int? = null,
        @StringRes val fotoErrorRes: Int? = null,
        @StringRes val errorRes: Int? = null,
        val serverMessage: String? = null,
        @StringRes val successRes: Int? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val isEdit: Boolean get() = catatanId != null

    // Berkas foto lama dari server dan berkas salinan baru dari Photo Picker,
    // agar berkas lama tidak terhapus sebelum perubahan benar-benar tersimpan.
    private var fotoLamaNama: String? = null
    private var fotoBaruNama: String? = null
    private var sudahTersimpan = false

    init {
        if (isEdit) {
            loadEdit()
        }
    }

    fun onJudulChange(value: String) {
        _state.update { it.copy(judul = value, judulErrorRes = null) }
    }

    fun onDeskripsiChange(value: String) {
        _state.update { it.copy(deskripsi = value, deskripsiErrorRes = null) }
    }

    fun onTanggalChange(value: String) {
        _state.update { it.copy(tanggal = value, waktuErrorRes = null) }
    }

    fun onJamChange(value: String) {
        _state.update { it.copy(jam = value, waktuErrorRes = null) }
    }

    /** Menyalin foto Photo Picker ke folder catatan lokal perangkat. */
    fun onFotoDipilih(resolver: ContentResolver, uri: Uri) {
        if (_state.value.isCopyingFoto) return
        _state.update { it.copy(isCopyingFoto = true, fotoErrorRes = null) }
        viewModelScope.launch {
            val hasil = runCatching { catatanRepository.salinFotoTerpilih(resolver, uri) }
                .getOrElse { SalinFotoHasil.GagalDibaca }
            when (hasil) {
                is SalinFotoHasil.Berhasil -> {
                    // Salinan pratinjau sebelumnya (belum tersimpan) dibersihkan.
                    fotoBaruNama?.let { namaLama ->
                        if (namaLama != hasil.namaFile) {
                            catatanRepository.hapusFileFoto(namaLama)
                        }
                    }
                    fotoBaruNama = hasil.namaFile
                    _state.update {
                        it.copy(isCopyingFoto = false, fotoNama = hasil.namaFile, fotoErrorRes = null)
                    }
                }

                SalinFotoHasil.FormatTidakDidukung -> {
                    _state.update {
                        it.copy(isCopyingFoto = false, fotoErrorRes = R.string.error_catatan_foto_format)
                    }
                }

                SalinFotoHasil.UkuranMelebihiBatas -> {
                    _state.update {
                        it.copy(isCopyingFoto = false, fotoErrorRes = R.string.error_catatan_foto_ukuran)
                    }
                }

                SalinFotoHasil.GagalDibaca -> {
                    _state.update {
                        it.copy(isCopyingFoto = false, fotoErrorRes = R.string.error_catatan_foto_baca)
                    }
                }
            }
        }
    }

    /** Menghapus foto dari formulir (berkas lama baru dibersihkan setelah simpan). */
    fun onFotoDihapus() {
        fotoBaruNama?.let { namaBaru ->
            viewModelScope.launch { catatanRepository.hapusFileFoto(namaBaru) }
        }
        fotoBaruNama = null
        _state.update { it.copy(fotoNama = null, fotoErrorRes = null) }
    }

    fun save(onSaved: () -> Unit) {
        val current = _state.value
        if (current.isSaving || current.isCopyingFoto || current.isLoading) return

        var valid = true
        var judulError: Int? = null
        var deskripsiError: Int? = null
        var waktuError: Int? = null

        val judul = current.judul.trim()
        if (judul.isEmpty()) {
            judulError = R.string.error_catatan_judul_empty
            valid = false
        } else if (judul.length > MAKS_JUDUL) {
            judulError = R.string.error_catatan_judul_max
            valid = false
        }

        val deskripsi = current.deskripsi.trim()
        if (deskripsi.isEmpty()) {
            deskripsiError = R.string.error_catatan_deskripsi_empty
            valid = false
        } else if (deskripsi.length > MAKS_DESKRIPSI) {
            deskripsiError = R.string.error_catatan_deskripsi_max
            valid = false
        }

        val tanggal = current.tanggal.trim()
        val jam = current.jam.trim()
        if (tanggal.isEmpty() || jam.isEmpty()) {
            waktuError = R.string.error_catatan_waktu_empty
            valid = false
        }

        if (!valid) {
            _state.update {
                it.copy(
                    judulErrorRes = judulError,
                    deskripsiErrorRes = deskripsiError,
                    waktuErrorRes = waktuError,
                    errorRes = null,
                    serverMessage = null
                )
            }
            return
        }

        val waktuKejadian = "$tanggal $jam:00"
        _state.update { it.copy(isSaving = true, errorRes = null, serverMessage = null, successRes = null) }
        viewModelScope.launch {
            runCatching {
                if (isEdit) {
                    catatanRepository.updateCatatan(
                        id = catatanId!!,
                        request = CatatanUpdateRequest(
                            judul = judul,
                            deskripsi = deskripsi,
                            waktuKejadian = waktuKejadian,
                            fotoNama = current.fotoNama
                        )
                    )
                } else {
                    catatanRepository.createCatatan(
                        CatatanCreateRequest(
                            judul = judul,
                            deskripsi = deskripsi,
                            waktuKejadian = waktuKejadian,
                            fotoNama = current.fotoNama
                        )
                    )
                }
            }.onSuccess {
                sudahTersimpan = true
                // Berkas lama yang sudah tidak dipakai dibersihkan dari perangkat ini.
                if (isEdit && fotoLamaNama != null && fotoLamaNama != current.fotoNama) {
                    catatanRepository.hapusFileFoto(fotoLamaNama)
                }
                _state.update {
                    it.copy(
                        isSaving = false,
                        successRes = if (isEdit) R.string.catatan_updated else R.string.catatan_created
                    )
                }
                onSaved()
            }.onFailure { error ->
                val (errorRes, serverMessage) = error.toUiError()
                _state.update { it.copy(isSaving = false, errorRes = errorRes, serverMessage = serverMessage) }
            }
        }
    }

    private fun loadEdit() {
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            runCatching { catatanRepository.detailCatatan(catatanId!!) }
                .onSuccess { record ->
                    fotoLamaNama = record.fotoNama
                    val bagian = pisahTanggalJam(record.waktuKejadian ?: record.tanggalKejadian.orEmpty())
                    _state.update { current ->
                        current.copy(
                            judul = record.judul,
                            deskripsi = record.deskripsi,
                            tanggal = bagian.first ?: current.tanggal,
                            jam = bagian.second ?: current.jam,
                            fotoNama = record.fotoNama,
                            isLoading = false,
                            errorRes = null,
                            serverMessage = null
                        )
                    }
                }
                .onFailure { error ->
                    val (errorRes, serverMessage) = error.toUiError()
                    _state.update {
                        it.copy(isLoading = false, errorRes = errorRes, serverMessage = serverMessage)
                    }
                }
        }
    }

    /** "2026-12-29 21:30:00" -> ("2026-12-29" to "21:30"). */
    private fun pisahTanggalJam(waktu: String): Pair<String?, String?> {
        val tanggal = waktu.takeIf { it.length >= 10 }?.substring(0, 10)
        val jam = waktu.takeIf { it.length >= 16 }?.substring(11, 16)
        return tanggal to jam
    }

    override fun onCleared() {
        // Salinan foto pratinjau yang belum pernah tersimpan dibersihkan.
        if (!sudahTersimpan) {
            fotoBaruNama?.let { namaBaru ->
                catatanRepository.fileFoto(namaBaru)?.delete()
            }
        }
        super.onCleared()
    }

    companion object {
        private const val MAKS_JUDUL = 150
        private const val MAKS_DESKRIPSI = 5000
        private val JAM_FORMATTER = java.time.format.DateTimeFormatter.ofPattern("HH:mm")

        fun factory(
            container: AppContainer,
            catatanId: Long?
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CatatanEntryViewModel(container.catatanRepository, catatanId)
            }
        }
    }
}
