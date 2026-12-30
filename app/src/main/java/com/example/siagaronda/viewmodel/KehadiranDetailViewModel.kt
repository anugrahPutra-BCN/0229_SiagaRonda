package com.example.siagaronda.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.KehadiranDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.KehadiranRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class KehadiranDetailViewModel(
    private val kehadiranRepository: KehadiranRepository,
    private val kehadiranId: Long,
    private val jadwalId: Long
) : ViewModel() {

    data class UiState(
        val record: KehadiranDto? = null,
        val isLoading: Boolean = false,
        val errorRes: Int? = null,
        val serverMessage: String? = null,
        val isDeleting: Boolean = false,
        val deleteMessageRes: Int? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        load()
    }

    /** Muat ulang paksa, misalnya setelah kembali dari form ubah. */
    fun refresh() {
        _state.update { it.copy(isLoading = false) }
        load()
    }

    fun load() {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, errorRes = null, serverMessage = null) }
        viewModelScope.launch {
            runCatching {
                // Backend tidak menyediakan GET /kehadiran/:id; detail diambil
                // dari daftar (terfilter per jadwal bila ID jadwal diketahui).
                val items = if (jadwalId > 0) {
                    kehadiranRepository.listKehadiran(jadwalId = jadwalId)
                } else {
                    kehadiranRepository.listKehadiran()
                }
                items.firstOrNull { it.id == kehadiranId }
            }.onSuccess { record ->
                if (record == null) {
                    _state.update {
                        it.copy(isLoading = false, errorRes = R.string.error_generic)
                    }
                } else {
                    _state.update {
                        it.copy(record = record, isLoading = false, errorRes = null, serverMessage = null)
                    }
                }
            }.onFailure { error ->
                val (errorRes, serverMessage) = error.toUiError()
                _state.update {
                    it.copy(isLoading = false, errorRes = errorRes, serverMessage = serverMessage)
                }
            }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val record = _state.value.record ?: return
        if (_state.value.isDeleting) return
        _state.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            runCatching { kehadiranRepository.deleteKehadiran(record.id) }
                .onSuccess {
                    _state.update {
                        it.copy(isDeleting = false, deleteMessageRes = R.string.kehadiran_deleted)
                    }
                    onDeleted()
                }
                .onFailure { error ->
                    val (errorRes, serverMessage) = error.toUiError()
                    _state.update {
                        it.copy(isDeleting = false, errorRes = errorRes, serverMessage = serverMessage)
                    }
                }
        }
    }

    companion object {
        fun factory(
            container: AppContainer,
            kehadiranId: Long,
            jadwalId: Long
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                KehadiranDetailViewModel(
                    container.kehadiranRepository,
                    kehadiranId,
                    jadwalId
                )
            }
        }
    }
}
