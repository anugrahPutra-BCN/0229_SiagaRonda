package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.CatatanDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.CatatanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CatatanDetailViewModel(
    private val catatanRepository: CatatanRepository,
    private val catatanId: Long
) : ViewModel() {

    data class UiState(
        val record: CatatanDto? = null,
        val isLoading: Boolean = false,
        val errorRes: Int? = null,
        val serverMessage: String? = null,
        val isDeleting: Boolean = false,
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
            runCatching { catatanRepository.detailCatatan(catatanId) }
                .onSuccess { record ->
                    _state.update {
                        it.copy(record = record, isLoading = false, errorRes = null, serverMessage = null)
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

    /** Hapus hanya oleh Warga pemilik (FR-CKJ-04, FR-CKJ-09). */
    fun delete(onDeleted: () -> Unit) {
        val record = _state.value.record ?: return
        if (_state.value.isDeleting) return
        _state.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            runCatching { catatanRepository.deleteCatatan(record.id) }
                .onSuccess {
                    // Foto lokal ikut dibersihkan dari perangkat ini.
                    catatanRepository.hapusFileFoto(record.fotoNama)
                    _state.update {
                        it.copy(isDeleting = false, successRes = R.string.catatan_deleted)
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
            catatanId: Long
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer { CatatanDetailViewModel(container.catatanRepository, catatanId) }
        }
    }
}
