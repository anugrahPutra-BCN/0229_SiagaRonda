package com.example.siagaronda.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.repositori.ApiErrorException
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.JadwalRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class JadwalDetailViewModel(
    private val jadwalRepository: JadwalRepository,
    private val jadwalId: Long
) : ViewModel() {

    data class UiState(
        val jadwal: JadwalDto? = null,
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

    fun load() {
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, errorRes = null, serverMessage = null) }
        viewModelScope.launch {
            runCatching { jadwalRepository.getJadwal(jadwalId) }
                .onSuccess { jadwal ->
                    _state.update {
                        it.copy(jadwal = jadwal, isLoading = false, errorRes = null, serverMessage = null)
                    }
                }
                .onFailure { error ->
                    if ((error as? ApiErrorException)?.code == 404) {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                errorRes = R.string.jadwal_not_found,
                                serverMessage = null
                            )
                        }
                    } else {
                        val (errorRes, serverMessage) = error.toUiError()
                        _state.update {
                            it.copy(isLoading = false, errorRes = errorRes, serverMessage = serverMessage)
                        }
                    }
                }
        }
    }

    fun delete(onDeleted: () -> Unit) {
        val jadwal = _state.value.jadwal ?: return
        if (_state.value.isDeleting) return
        _state.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            runCatching { jadwalRepository.deleteJadwal(jadwal.id) }
                .onSuccess {
                    _state.update {
                        it.copy(isDeleting = false, deleteMessageRes = R.string.jadwal_deleted)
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
        fun factory(container: AppContainer, jadwalId: Long): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { JadwalDetailViewModel(container.jadwalRepository, jadwalId) }
            }
    }
}
