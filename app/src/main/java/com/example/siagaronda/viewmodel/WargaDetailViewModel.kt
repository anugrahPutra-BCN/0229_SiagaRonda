package com.example.siagaronda.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.modeldata.WargaDto
import com.example.siagaronda.repositori.WargaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WargaDetailViewModel(
    private val wargaRepository: WargaRepository,
    private val wargaId: Long
) : ViewModel() {

    data class UiState(
        val warga: WargaDto? = null,
        val isLoading: Boolean = false,
        val errorRes: Int? = null,
        val serverMessage: String? = null,
        val isDeleting: Boolean = false,
        val deleteMessageRes: Int? = null,
        val deleteMessageArg: String? = null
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
            runCatching { wargaRepository.getWarga(wargaId) }
                .onSuccess { warga ->
                    _state.update {
                        it.copy(warga = warga, isLoading = false, errorRes = null, serverMessage = null)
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

    fun delete(onDeleted: () -> Unit) {
        val warga = _state.value.warga ?: return
        if (_state.value.isDeleting) return
        _state.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            runCatching { wargaRepository.deleteWarga(warga.id) }
                .onSuccess { result ->
                    _state.update {
                        it.copy(
                            isDeleting = false,
                            deleteMessageRes = if (result.mode == "soft") {
                                R.string.warga_deactivated
                            } else {
                                R.string.warga_deleted
                            },
                            deleteMessageArg = warga.nama
                        )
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
        fun factory(container: AppContainer, wargaId: Long): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { WargaDetailViewModel(container.wargaRepository, wargaId) }
            }
    }
}
