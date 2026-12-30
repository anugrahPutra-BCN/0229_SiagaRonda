package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.JadwalCreateRequest
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.modeldata.JadwalUpdateRequest
import com.example.siagaronda.modeldata.KonstantaStatus
import com.example.siagaronda.modeldata.WargaDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.JadwalRepository
import com.example.siagaronda.repositori.WargaRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class JadwalFormViewModel(
    private val jadwalRepository: JadwalRepository,
    private val wargaRepository: WargaRepository,
    private val jadwalId: Long?
) : ViewModel() {

    data class UiState(
        val tanggal: String = LocalDate.now().toString(),
        val tanggalAwal: String = LocalDate.now().toString(),
        val shift: String = KonstantaStatus.SHIFT_1,
        val pos: String = "",
        val status: String = KonstantaStatus.JADWAL_TERJADWAL,
        val pesertaIds: Set<Long> = emptySet(),
        val conflictUserIds: Set<Long> = emptySet(),
        val wargaOptions: List<WargaDto> = emptyList(),
        val isLoadingOptions: Boolean = false,
        val isSaving: Boolean = false,
        @StringRes val tanggalErrorRes: Int? = null,
        @StringRes val shiftErrorRes: Int? = null,
        @StringRes val posErrorRes: Int? = null,
        @StringRes val pesertaErrorRes: Int? = null,
        @StringRes val errorRes: Int? = null,
        val serverMessage: String? = null,
        @StringRes val successRes: Int? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var allJadwals: List<JadwalDto> = emptyList()

    private val isEdit: Boolean get() = jadwalId != null

    init {
        loadOptionsAndInitial()
    }

    fun onTanggalChange(value: String) {
        _state.update { it.copy(tanggal = value, tanggalErrorRes = null) }
        refreshConflicts(tanggal = value, shift = _state.value.shift)
    }

    fun onShiftChange(value: String) {
        _state.update { it.copy(shift = value, shiftErrorRes = null) }
        refreshConflicts(tanggal = _state.value.tanggal, shift = value)
    }

    /**
     * FR-JDW-08 dicerminkan di UI: warga yang sudah bertugas pada tanggal +
     * shift yang sama (jadwal lain) dinonaktifkan agar tidak bisa dipilih,
     * dan pilihan yang kini bentrok otomatis dilepas. Server tetap menjadi
     * penegak terakhirnya.
     */
    private fun refreshConflicts(tanggal: String, shift: String) {
        val conflicts = allJadwals
            .filter { jadwal ->
                jadwal.tanggal == tanggal.trim() && jadwal.shift == shift && jadwal.id != jadwalId
            }
            .flatMap { jadwal -> jadwal.peserta.map { peserta -> peserta.userId } }
            .toSet()
        _state.update { current ->
            current.copy(
                conflictUserIds = conflicts,
                pesertaIds = current.pesertaIds - conflicts
            )
        }
    }

    fun onPosChange(value: String) =
        _state.update { it.copy(pos = value, posErrorRes = null) }

    fun onStatusChange(value: String) =
        _state.update { it.copy(status = value) }

    fun onPesertaChecked(wargaId: Long, checked: Boolean) {
        if (checked && wargaId in _state.value.conflictUserIds) return
        _state.update { current ->
            val next = if (checked) {
                current.pesertaIds + wargaId
            } else {
                current.pesertaIds - wargaId
            }
            current.copy(pesertaIds = next, pesertaErrorRes = null)
        }
    }

    fun save(onSaved: () -> Unit) {
        val current = _state.value
        if (current.isSaving) return

        var valid = true
        var tanggalError: Int? = null
        var shiftError: Int? = null
        var posError: Int? = null
        var pesertaError: Int? = null

        val parsedTanggal = runCatching { LocalDate.parse(current.tanggal.trim()) }.getOrNull()
        if (current.tanggal.isBlank()) {
            tanggalError = R.string.error_tanggal_empty
            valid = false
        } else if (parsedTanggal == null) {
            tanggalError = R.string.error_tanggal_format
            valid = false
        } else if (
            parsedTanggal.isBefore(LocalDate.now()) &&
            parsedTanggal.toString() != current.tanggalAwal
        ) {
            // Cermin aturan backend: tanggal baru tidak boleh lampau,
            // sedangkan tanggal lama yang tidak diubah tetap boleh diperbaiki
            // status/posnya saat mengubah jadwal yang sudah lewat.
            tanggalError = R.string.error_tanggal_lampau
            valid = false
        }

        if (current.shift !in listOf(KonstantaStatus.SHIFT_1, KonstantaStatus.SHIFT_2)) {
            shiftError = R.string.error_shift_empty
            valid = false
        }
        if (current.pos.isBlank()) {
            posError = R.string.error_pos_empty
            valid = false
        } else if (current.pos.trim().length > MAKS_POS) {
            posError = R.string.error_pos_max
            valid = false
        }
        if (current.pesertaIds.isEmpty()) {
            pesertaError = R.string.error_peserta_empty
            valid = false
        }

        if (!valid) {
            _state.update {
                it.copy(
                    tanggalErrorRes = tanggalError,
                    shiftErrorRes = shiftError,
                    posErrorRes = posError,
                    pesertaErrorRes = pesertaError,
                    errorRes = null,
                    serverMessage = null
                )
            }
            return
        }

        _state.update { it.copy(isSaving = true, errorRes = null, serverMessage = null, successRes = null) }
        viewModelScope.launch {
            runCatching {
                if (isEdit) {
                    jadwalRepository.updateJadwal(
                        id = jadwalId!!,
                        request = JadwalUpdateRequest(
                            tanggal = current.tanggal.trim(),
                            shift = current.shift,
                            pos = current.pos.trim(),
                            status = current.status,
                            peserta = current.pesertaIds.toList().sorted()
                        )
                    )
                } else {
                    jadwalRepository.createJadwal(
                        JadwalCreateRequest(
                            tanggal = current.tanggal.trim(),
                            shift = current.shift,
                            pos = current.pos.trim(),
                            status = KonstantaStatus.JADWAL_TERJADWAL,
                            peserta = current.pesertaIds.toList().sorted()
                        )
                    )
                }
            }.onSuccess {
                _state.update {
                    it.copy(
                        isSaving = false,
                        successRes = if (isEdit) R.string.jadwal_updated else R.string.jadwal_created
                    )
                }
                onSaved()
            }.onFailure { error ->
                val (errorRes, serverMessage) = error.toUiError()
                _state.update { it.copy(isSaving = false, errorRes = errorRes, serverMessage = serverMessage) }
            }
        }
    }

    private fun loadOptionsAndInitial() {
        _state.update { it.copy(isLoadingOptions = true) }
        viewModelScope.launch {
            runCatching {
                val warga = wargaRepository.listWarga(includeInactive = false)
                    .filter { it.isActive }
                    .sortedBy { it.nama.lowercase() }
                val initial = if (jadwalId != null) {
                    jadwalRepository.getJadwal(jadwalId)
                } else {
                    null
                }
                val allJadwals = runCatching { jadwalRepository.listJadwal() }
                    .getOrDefault(emptyList())
                Triple(warga, initial, allJadwals)
            }.onSuccess { (warga, initial, jadwals) ->
                this@JadwalFormViewModel.allJadwals = jadwals
                _state.update { current ->
                    current.copy(
                        wargaOptions = warga,
                        isLoadingOptions = false,
                        tanggal = initial?.tanggal ?: current.tanggal,
                        tanggalAwal = initial?.tanggal ?: current.tanggalAwal,
                        shift = initial?.shift ?: current.shift,
                        pos = initial?.pos ?: current.pos,
                        status = initial?.status ?: current.status,
                        pesertaIds = initial?.peserta?.map { it.userId }?.toSet() ?: current.pesertaIds,
                        errorRes = null,
                        serverMessage = null
                    )
                }
                refreshConflicts(
                    tanggal = _state.value.tanggal,
                    shift = _state.value.shift
                )
            }.onFailure { error ->
                val (errorRes, serverMessage) = error.toUiError()
                _state.update {
                    it.copy(isLoadingOptions = false, errorRes = errorRes, serverMessage = serverMessage)
                }
            }
        }
    }

    companion object {
        private const val MAKS_POS = 100

        fun factory(container: AppContainer, jadwalId: Long?): ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    JadwalFormViewModel(
                        jadwalRepository = container.jadwalRepository,
                        wargaRepository = container.wargaRepository,
                        jadwalId = jadwalId
                    )
                }
            }
    }
}
