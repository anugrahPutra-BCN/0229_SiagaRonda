package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.modeldata.KehadiranCreateRequest
import com.example.siagaronda.modeldata.KehadiranDto
import com.example.siagaronda.modeldata.KehadiranUpdateRequest
import com.example.siagaronda.modeldata.KonstantaStatus
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.JadwalRepository
import com.example.siagaronda.repositori.KehadiranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class KehadiranEntryViewModel(
    private val kehadiranRepository: KehadiranRepository,
    private val jadwalRepository: JadwalRepository,
    private val kehadiranId: Long?,
    private val jadwalIdAwal: Long,
    private val userIdAwal: Long = 0L
) : ViewModel() {

    data class UiState(
        val jadwalOptions: List<JadwalDto> = emptyList(),
        val selectedJadwal: JadwalDto? = null,
        val recordedUserIds: Set<Long> = emptySet(),
        val recordedCountByJadwal: Map<Long, Int> = emptyMap(),
        val allJadwalComplete: Boolean = false,
        val selectedUserId: Long? = null,
        val status: String = KonstantaStatus.KEHADIRAN_HADIR,
        val existing: KehadiranDto? = null,
        val isLoadingOptions: Boolean = false,
        val isSaving: Boolean = false,
        @StringRes val jadwalErrorRes: Int? = null,
        @StringRes val wargaErrorRes: Int? = null,
        @StringRes val statusErrorRes: Int? = null,
        @StringRes val errorRes: Int? = null,
        val serverMessage: String? = null,
        @StringRes val successRes: Int? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val isEdit: Boolean get() = kehadiranId != null

    init {
        loadInitial()
    }

    fun onJadwalSelected(jadwal: JadwalDto) {
        _state.update {
            it.copy(
                selectedJadwal = jadwal,
                selectedUserId = null,
                recordedUserIds = emptySet(),
                jadwalErrorRes = null,
                wargaErrorRes = null
            )
        }
        loadRecorded(jadwal.id)
    }

    fun onUserSelected(userId: Long) {
        _state.update { it.copy(selectedUserId = userId, wargaErrorRes = null) }
    }

    fun onStatusChange(value: String) {
        _state.update { it.copy(status = value, statusErrorRes = null) }
    }

    fun save(onSaved: () -> Unit) {
        val current = _state.value
        if (current.isSaving) return

        var valid = true
        var jadwalError: Int? = null
        var wargaError: Int? = null
        var statusError: Int? = null

        if (!isEdit && current.selectedJadwal == null) {
            jadwalError = R.string.error_kehadiran_jadwal_empty
            valid = false
        }
        if (!isEdit && current.selectedUserId == null) {
            wargaError = R.string.error_kehadiran_warga_empty
            valid = false
        }
        if (current.status !in STATUS_OPTIONS) {
            statusError = R.string.error_status_kehadiran_empty
            valid = false
        }

        if (!valid) {
            _state.update {
                it.copy(
                    jadwalErrorRes = jadwalError,
                    wargaErrorRes = wargaError,
                    statusErrorRes = statusError,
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
                    kehadiranRepository.updateKehadiran(
                        id = kehadiranId!!,
                        request = KehadiranUpdateRequest(status = current.status)
                    )
                } else {
                    kehadiranRepository.createKehadiran(
                        KehadiranCreateRequest(
                            jadwalId = current.selectedJadwal!!.id,
                            userId = current.selectedUserId!!,
                            status = current.status
                        )
                    )
                }
            }.onSuccess {
                _state.update {
                    it.copy(
                        isSaving = false,
                        successRes = if (isEdit) R.string.kehadiran_updated else R.string.kehadiran_created
                    )
                }
                onSaved()
            }.onFailure { error ->
                val (errorRes, serverMessage) = error.toUiError()
                _state.update { it.copy(isSaving = false, errorRes = errorRes, serverMessage = serverMessage) }
            }
        }
    }

    private fun loadInitial() {
        _state.update { it.copy(isLoadingOptions = true) }
        if (isEdit) {
            loadEdit()
        } else {
            loadCreateOptions()
        }
    }

    private fun loadEdit() {
        viewModelScope.launch {
            runCatching {
                val records = kehadiranRepository.listKehadiran()
                val record = records.firstOrNull { it.id == kehadiranId }
                    ?: throw IllegalStateException("Data kehadiran kosong")
                val jadwal = jadwalRepository.getJadwal(record.jadwalId)
                record to jadwal
            }.onSuccess { (record, jadwal) ->
                _state.update {
                    it.copy(
                        existing = record,
                        selectedJadwal = jadwal,
                        selectedUserId = record.userId,
                        status = record.status,
                        isLoadingOptions = false,
                        errorRes = null,
                        serverMessage = null
                    )
                }
            }.onFailure { error ->
                val (errorRes, serverMessage) = error.toUiError()
                _state.update {
                    it.copy(isLoadingOptions = false, errorRes = errorRes, serverMessage = serverMessage)
                }
            }
        }
    }

    private fun loadCreateOptions() {
        viewModelScope.launch {
            runCatching {
                val options = jadwalRepository.listJadwal()
                    .sortedWith(compareBy({ it.tanggal }, { it.shift }))
                // Hitungan tercatat dipakai untuk menyembunyikan jadwal yang
                // sudah lengkap dari pilihan form tambah. Bila gagal dimuat,
                // semua jadwal tetap ditampilkan dan server tetap menjaga
                // duplikasi (409), jadi kegagalan hitungan tidak fatal.
                val counts = runCatching { kehadiranRepository.listKehadiran() }
                    .getOrDefault(emptyList())
                    .groupBy { record -> record.jadwalId }
                    .mapValues { entry -> entry.value.size }
                options to counts
            }.onSuccess { (options, counts) ->
                // Jadwal yang semua pesertanya sudah tercatat tidak ditawarkan
                // lagi di form tambah, supaya daftarnya hanya berisi yang
                // masih bisa dicatat.
                val visible = options.filter { jadwal ->
                    jadwal.peserta.isEmpty() || (counts[jadwal.id] ?: 0) < jadwal.peserta.size
                }
                val selected = visible.firstOrNull { jadwal -> jadwal.id == jadwalIdAwal }
                _state.update {
                    it.copy(
                        jadwalOptions = visible,
                        recordedCountByJadwal = counts,
                        allJadwalComplete = options.isNotEmpty() && visible.isEmpty(),
                        selectedJadwal = selected,
                        selectedUserId = selected
                            ?.peserta
                            ?.firstOrNull { peserta -> peserta.userId == userIdAwal }
                            ?.userId,
                        isLoadingOptions = false,
                        errorRes = null,
                        serverMessage = null
                    )
                }
                selected?.let { loadRecorded(it.id) }
            }.onFailure { error ->
                val (errorRes, serverMessage) = error.toUiError()
                _state.update {
                    it.copy(isLoadingOptions = false, errorRes = errorRes, serverMessage = serverMessage)
                }
            }
        }
    }

    private fun loadRecorded(jadwalId: Long) {
        viewModelScope.launch {
            runCatching { kehadiranRepository.listKehadiran(jadwalId = jadwalId) }
                .onSuccess { records ->
                    val recordedIds = records.map { r -> r.userId }.toSet()
                    _state.update { current ->
                        current.copy(
                            recordedUserIds = recordedIds,
                            selectedUserId = current.selectedUserId
                                ?.takeUnless { userId -> userId in recordedIds }
                        )
                    }
                }
                .onFailure { error ->
                    val (errorRes, serverMessage) = error.toUiError()
                    _state.update { it.copy(errorRes = errorRes, serverMessage = serverMessage) }
                }
        }
    }

    companion object {
        val STATUS_OPTIONS = listOf(
            KonstantaStatus.KEHADIRAN_HADIR,
            KonstantaStatus.KEHADIRAN_IZIN,
            KonstantaStatus.KEHADIRAN_SAKIT,
            KonstantaStatus.KEHADIRAN_TIDAK_HADIR
        )

        fun factory(
            container: AppContainer,
            kehadiranId: Long?,
            jadwalIdAwal: Long,
            userIdAwal: Long = 0L
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                KehadiranEntryViewModel(
                    kehadiranRepository = container.kehadiranRepository,
                    jadwalRepository = container.jadwalRepository,
                    kehadiranId = kehadiranId,
                    jadwalIdAwal = jadwalIdAwal,
                    userIdAwal = userIdAwal
                )
            }
        }
    }
}
