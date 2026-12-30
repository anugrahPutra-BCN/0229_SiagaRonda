package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.JadwalRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class JadwalListViewModel(
    private val jadwalRepository: JadwalRepository
) : ViewModel() {

    data class UiState(
        val items: List<JadwalDto> = emptyList(),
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
            delay(400)
            load()
        }
    }

    fun retry() {
        load()
    }

    /** Muat ulang paksa, misalnya setelah kembali dari tambah/ubah/hapus. */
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
                jadwalRepository.listJadwal(search = current.searchQuery)
            }.onSuccess { items ->
                _state.update {
                    it.copy(
                        items = items,
                        isLoading = false,
                        errorRes = null,
                        serverMessage = null
                    )
                }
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

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { JadwalListViewModel(container.jadwalRepository) }
        }
    }
}
