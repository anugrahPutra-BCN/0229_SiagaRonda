package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.modeldata.KehadiranDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.JadwalRepository
import com.example.siagaronda.repositori.KehadiranRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Satu kelompok daftar kehadiran Ketua RT: sebuah jadwal beserta catatan per warganya. */
data class KehadiranJadwalGroup(
    val jadwal: JadwalDto,
    val recordsByUserId: Map<Long, KehadiranDto>
)

class KehadiranListViewModel(
    private val kehadiranRepository: KehadiranRepository,
    private val jadwalRepository: JadwalRepository
) : ViewModel() {

    data class UiState(
        val items: List<KehadiranDto> = emptyList(),
        val groups: List<KehadiranJadwalGroup> = emptyList(),
        val searchQuery: String = "",
        val isLoading: Boolean = false,
        @StringRes val errorRes: Int? = null,
        val serverMessage: String? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var searchJob: Job? = null

    init {
        load()
    }

    fun onSearchChange(value: String) {
        _state.update { it.copy(searchQuery = value) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300)
            applyFilter()
        }
    }

    fun retry() {
        load()
    }

    /** Muat ulang paksa, misalnya setelah kembali dari form tambah/ubah. */
    fun refresh() {
        _state.update { it.copy(isLoading = false) }
        load()
    }

    private fun load() {
        val current = _state.value
        if (current.isLoading) return

        _state.update {
            it.copy(isLoading = true, errorRes = null, serverMessage = null)
        }

        viewModelScope.launch {
            runCatching {
                val records = kehadiranRepository.listKehadiran()
                val jadwals = jadwalRepository.listJadwal()
                records to jadwals
            }.onSuccess { (records, jadwals) ->
                cachedRecords = records
                cachedJadwals = jadwals
                _state.update { it.copy(isLoading = false, errorRes = null, serverMessage = null) }
                applyFilter()
            }.onFailure { error ->
                val (errorRes, serverMessage) = error.toUiError()
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorRes = errorRes,
                        serverMessage = serverMessage
                    )
                }
            }
        }
    }

    private fun applyFilter() {
        val query = _state.value.searchQuery.trim().lowercase()
        val records = cachedRecords
        val jadwals = cachedJadwals

        val filteredRecords = if (query.isEmpty()) {
            records
        } else {
            records.filter { record -> record.matches(query) }
        }

        val groups = jadwals
            .map { jadwal ->
                KehadiranJadwalGroup(
                    jadwal = jadwal,
                    recordsByUserId = records
                        .filter { it.jadwalId == jadwal.id }
                        .associateBy { it.userId }
                )
            }
            .filter { group -> query.isEmpty() || group.matches(query) }

        _state.update { it.copy(items = filteredRecords, groups = groups) }
    }

    private fun KehadiranDto.matches(query: String): Boolean {
        val haystacks = listOf(
            warga?.nama.orEmpty(),
            warga?.username.orEmpty(),
            tanggal.orEmpty(),
            pos.orEmpty(),
            shift.orEmpty(),
            status,
            statusLabel.orEmpty()
        )
        return haystacks.any { it.lowercase().contains(query) } ||
            STATUS_SEARCH_WORDS[status].orEmpty().contains(query)
    }

    private fun KehadiranJadwalGroup.matches(query: String): Boolean {
        if (jadwal.tanggal.lowercase().contains(query)) return true
        if (jadwal.pos.lowercase().contains(query)) return true
        if (jadwal.shift.lowercase().contains(query)) return true
        if (jadwal.peserta.any {
                it.nama.lowercase().contains(query) || it.username.lowercase().contains(query)
            }
        ) {
            return true
        }
        return recordsByUserId.values.any { it.matches(query) }
    }

    private var cachedRecords: List<KehadiranDto> = emptyList()
    private var cachedJadwals: List<JadwalDto> = emptyList()

    companion object {
        private val STATUS_SEARCH_WORDS = mapOf(
            "hadir" to "hadir",
            "izin" to "izin",
            "sakit" to "sakit",
            "tidak_hadir" to "tidak hadir"
        )

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                KehadiranListViewModel(
                    container.kehadiranRepository,
                    container.jadwalRepository
                )
            }
        }
    }
}
