package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.TukarDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.TukarRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TukarDetailViewModel(
    private val tukarRepository: TukarRepository,
    private val tukarId: Long
) : ViewModel() {

    data class UiState(
        val record: TukarDto? = null,
        val isLoading: Boolean = false,
        val errorRes: Int? = null,
        val serverMessage: String? = null,
        val isProcessing: Boolean = false,
        @StringRes val successRes: Int? = null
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
                // Backend tidak menyediakan GET /tukar-giliran/:id; detail
                // diambil dari daftar yang sudah terfilter per hak akses.
                tukarRepository.listTukar().firstOrNull { it.id == tukarId }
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

    /** Keputusan calon pengganti: menyetujui atau menolak (FR-TKG-05). */
    fun keputusan(disetujui: Boolean, onDone: () -> Unit) {
        val record = _state.value.record ?: return
        if (_state.value.isProcessing) return
        _state.update { it.copy(isProcessing = true) }
        viewModelScope.launch {
            runCatching { tukarRepository.keputusanTukar(record.id, disetujui) }
                .onSuccess {
                    _state.update {
                        it.copy(
                            isProcessing = false,
                            successRes = if (disetujui) {
                                R.string.tukar_approved
                            } else {
                                R.string.tukar_rejected
                            }
                        )
                    }
                    onDone()
                }
                .onFailure { error ->
                    val (errorRes, serverMessage) = error.toUiError()
                    _state.update {
                        it.copy(isProcessing = false, errorRes = errorRes, serverMessage = serverMessage)
                    }
                }
        }
    }

    /** Pembatalan oleh pengaju selama masih menunggu (FR-TKG-04). */
    fun batalkan(onDone: () -> Unit) {
        val record = _state.value.record ?: return
        if (_state.value.isProcessing) return
        _state.update { it.copy(isProcessing = true) }
        viewModelScope.launch {
            runCatching { tukarRepository.deleteTukar(record.id) }
                .onSuccess {
                    _state.update {
                        it.copy(isProcessing = false, successRes = R.string.tukar_cancelled)
                    }
                    onDone()
                }
                .onFailure { error ->
                    val (errorRes, serverMessage) = error.toUiError()
                    _state.update {
                        it.copy(isProcessing = false, errorRes = errorRes, serverMessage = serverMessage)
                    }
                }
        }
    }

    companion object {
        fun factory(
            container: AppContainer,
            tukarId: Long
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { TukarDetailViewModel(container.tukarRepository, tukarId) }
        }
    }
}
