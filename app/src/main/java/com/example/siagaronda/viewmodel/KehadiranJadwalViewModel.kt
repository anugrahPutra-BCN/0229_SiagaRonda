package com.example.siagaronda.viewmodel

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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Kehadiran per jadwal: jadwal terpilih beserta status tiap pesertanya. */
class KehadiranJadwalViewModel(
    private val kehadiranRepository: KehadiranRepository,
    private val jadwalRepository: JadwalRepository,
    private val jadwalId: Long
) : ViewModel() {

    data class UiState(
        val jadwal: JadwalDto? = null,
        val recordsByUserId: Map<Long, KehadiranDto> = emptyMap(),
        val isLoading: Boolean = false,
        val errorRes: Int? = null,
        val serverMessage: String? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        load()
    }

    fun refresh() {
        _state.update { it.copy(isLoading = false) }
        load()
    }

    fun load() {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, errorRes = null, serverMessage = null) }
        viewModelScope.launch {
            runCatching {
                val jadwal = jadwalRepository.getJadwal(jadwalId)
                val records = kehadiranRepository.listKehadiran(jadwalId = jadwalId)
                jadwal to records
            }.onSuccess { (jadwal, records) ->
                _state.update {
                    it.copy(
                        jadwal = jadwal,
                        recordsByUserId = records.associateBy { record -> record.userId },
                        isLoading = false,
                        errorRes = null,
                        serverMessage = null
                    )
                }
            }.onFailure { error ->
                val (errorRes, serverMessage) = error.toUiError()
                _state.update {
                    it.copy(isLoading = false, errorRes = errorRes, serverMessage = serverMessage)
                }
            }
        }
    }

    companion object {
        fun factory(
            container: AppContainer,
            jadwalId: Long
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                KehadiranJadwalViewModel(
                    container.kehadiranRepository,
                    container.jadwalRepository,
                    jadwalId
                )
            }
        }
    }
}
