package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.modeldata.WargaDto
import com.example.siagaronda.repositori.ApiErrorException
import com.example.siagaronda.repositori.WargaRepository
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WargaListViewModel(
    private val wargaRepository: WargaRepository
) : ViewModel() {

    data class UiState(
        val items: List<WargaDto> = emptyList(),
        val searchQuery: String = "",
        val includeInactive: Boolean = false,
        val isLoading: Boolean = false,
        val isRefreshing: Boolean = false,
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

    fun onIncludeInactiveChange(value: Boolean) {
        _state.update { it.copy(includeInactive = value) }
        load()
    }

    fun refresh() {
        load(refreshing = true)
    }

    fun retry() {
        load()
    }

    private fun load(refreshing: Boolean = false) {
        val current = _state.value
        if (current.isLoading || current.isRefreshing) return

        _state.update {
            it.copy(
                isLoading = !refreshing,
                isRefreshing = refreshing,
                errorRes = null,
                serverMessage = null
            )
        }

        viewModelScope.launch {
            runCatching {
                wargaRepository.listWarga(
                    search = current.searchQuery,
                    includeInactive = current.includeInactive
                )
            }.onSuccess { items ->
                _state.update {
                    it.copy(
                        items = items,
                        isLoading = false,
                        isRefreshing = false,
                        errorRes = null,
                        serverMessage = null
                    )
                }
            }.onFailure { error ->
                val (errorRes, serverMessage) = error.toUiError()
                _state.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        errorRes = errorRes,
                        serverMessage = serverMessage
                    )
                }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { WargaListViewModel(container.wargaRepository) }
        }
    }
}

internal fun Throwable.toUiError(): Pair<Int, String?> {
    return when (this) {
        is ApiErrorException -> R.string.error_generic to serverMessage
        is IOException -> R.string.error_network to null
        else -> R.string.error_generic to message
    }
}
