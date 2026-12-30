package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.modeldata.KonstantaStatus
import com.example.siagaronda.modeldata.TukarCreateRequest
import com.example.siagaronda.modeldata.TukarDto
import com.example.siagaronda.modeldata.TukarUpdateRequest
import com.example.siagaronda.modeldata.WargaDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.JadwalRepository
import com.example.siagaronda.repositori.TokenStore
import com.example.siagaronda.repositori.TukarRepository
import com.example.siagaronda.repositori.WargaRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TukarEntryViewModel(
    private val tukarRepository: TukarRepository,
    private val jadwalRepository: JadwalRepository,
    private val wargaRepository: WargaRepository,
    private val tokenStore: TokenStore,
    private val tukarId: Long?,
    private val jadwalIdAwal: Long
) : ViewModel() {

    data class UiState(
        val jadwalOptions: List<JadwalDto> = emptyList(),
        val selectedJadwal: JadwalDto? = null,
        val penggantiOptions: List<WargaDto> = emptyList(),
        val selectedPenggantiId: Long? = null,
        val alasan: String = "",
        val existing: TukarDto? = null,
        val isLoadingOptions: Boolean = false,
        val isSaving: Boolean = false,
        @StringRes val jadwalErrorRes: Int? = null,
        @StringRes val penggantiErrorRes: Int? = null,
        @StringRes val alasanErrorRes: Int? = null,
        @StringRes val errorRes: Int? = null,
        val serverMessage: String? = null,
        @StringRes val successRes: Int? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val isEdit: Boolean get() = tukarId != null

    init {
        loadInitial()
    }

    fun onJadwalSelected(jadwal: JadwalDto) {
        val pesertaIds = jadwal.peserta.map { peserta -> peserta.userId }.toSet()
        _state.update { current ->
            current.copy(
                selectedJadwal = jadwal,
                selectedPenggantiId = current.selectedPenggantiId
                    ?.takeUnless { userId -> userId in pesertaIds },
                jadwalErrorRes = null
            )
        }
    }

    fun onPenggantiSelected(userId: Long) {
        _state.update { it.copy(selectedPenggantiId = userId, penggantiErrorRes = null) }
    }

    fun onAlasanChange(value: String) {
        _state.update { it.copy(alasan = value, alasanErrorRes = null) }
    }

    fun save(onSaved: () -> Unit) {
        val current = _state.value
        if (current.isSaving) return

        var valid = true
        var jadwalError: Int? = null
        var penggantiError: Int? = null
        var alasanError: Int? = null

        if (!isEdit && current.selectedJadwal == null) {
            jadwalError = R.string.error_tukar_jadwal_empty
            valid = false
        }
        if (current.selectedPenggantiId == null) {
            penggantiError = R.string.error_tukar_pengganti_empty
            valid = false
        }
        val alasanTrimmed = current.alasan.trim()
        if (alasanTrimmed.isEmpty()) {
            alasanError = R.string.error_tukar_alasan_empty
            valid = false
        } else if (alasanTrimmed.length > MAX_ALASAN) {
            alasanError = R.string.error_tukar_alasan_max
            valid = false
        }

        if (!valid) {
            _state.update {
                it.copy(
                    jadwalErrorRes = jadwalError,
                    penggantiErrorRes = penggantiError,
                    alasanErrorRes = alasanError,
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
                    tukarRepository.updateTukar(
                        id = tukarId!!,
                        request = TukarUpdateRequest(
                            penggantiId = current.selectedPenggantiId,
                            alasan = alasanTrimmed
                        )
                    )
                } else {
                    tukarRepository.createTukar(
                        TukarCreateRequest(
                            jadwalId = current.selectedJadwal!!.id,
                            penggantiId = current.selectedPenggantiId!!,
                            alasan = alasanTrimmed
                        )
                    )
                }
            }.onSuccess {
                _state.update {
                    it.copy(
                        isSaving = false,
                        successRes = if (isEdit) R.string.tukar_updated else R.string.tukar_created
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

    private suspend fun loadPenggantiOptions(currentUserId: Long): List<WargaDto> {
        return wargaRepository.listWarga(includeInactive = false)
            .filter { warga -> warga.isActive && warga.id != currentUserId }
            .sortedBy { warga -> warga.nama.lowercase() }
    }

    private fun loadCreateOptions() {
        viewModelScope.launch {
            runCatching {
                val currentUserId = tokenStore.sessionFlow.first()?.userId ?: 0L
                val today = LocalDate.now().toString()
                // Token Warga pada GET /jadwal hanya mengembalikan jadwal
                // miliknya; saring lagi yang masih mendatang dan terjadwal.
                val options = jadwalRepository.listJadwal()
                    .filter { jadwal ->
                        jadwal.status == KonstantaStatus.JADWAL_TERJADWAL && jadwal.tanggal >= today
                    }
                    .sortedWith(compareBy({ it.tanggal }, { it.shift }))
                val pengganti = loadPenggantiOptions(currentUserId)
                options to pengganti
            }.onSuccess { (options, pengganti) ->
                _state.update {
                    it.copy(
                        jadwalOptions = options,
                        penggantiOptions = pengganti,
                        selectedJadwal = options.firstOrNull { jadwal -> jadwal.id == jadwalIdAwal },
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

    private fun loadEdit() {
        viewModelScope.launch {
            runCatching {
                val currentUserId = tokenStore.sessionFlow.first()?.userId ?: 0L
                val records = tukarRepository.listTukar()
                val record = records.firstOrNull { it.id == tukarId }
                    ?: throw IllegalStateException("Data tukar kosong")
                val jadwal = jadwalRepository.getJadwal(record.jadwalId)
                val pengganti = loadPenggantiOptions(currentUserId)
                Triple(record, jadwal, pengganti)
            }.onSuccess { (record, jadwal, pengganti) ->
                _state.update {
                    it.copy(
                        existing = record,
                        selectedJadwal = jadwal,
                        penggantiOptions = pengganti,
                        selectedPenggantiId = record.penggantiId,
                        alasan = record.alasan,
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

    companion object {
        private const val MAX_ALASAN = 500

        fun factory(
            container: AppContainer,
            tukarId: Long?,
            jadwalIdAwal: Long
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TukarEntryViewModel(
                    tukarRepository = container.tukarRepository,
                    jadwalRepository = container.jadwalRepository,
                    wargaRepository = container.wargaRepository,
                    tokenStore = container.tokenStore,
                    tukarId = tukarId,
                    jadwalIdAwal = jadwalIdAwal
                )
            }
        }
    }
}
