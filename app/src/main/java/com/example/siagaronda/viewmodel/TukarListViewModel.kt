package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.Roles
import com.example.siagaronda.modeldata.KonstantaStatus
import com.example.siagaronda.modeldata.TukarDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.TokenStore
import com.example.siagaronda.repositori.TukarRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TukarListViewModel(
    private val tukarRepository: TukarRepository,
    private val tokenStore: TokenStore
) : ViewModel() {

    data class UiState(
        val items: List<TukarDto> = emptyList(),
        val searchQuery: String = "",
        val peranFilter: String? = null,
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

    fun onPeranFilterChange(peran: String?) {
        _state.update { it.copy(peranFilter = peran) }
        load()
    }

    fun retry() {
        load()
    }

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
                val isKetua = tokenStore.sessionFlow.first()?.role == Roles.KETUA_RT
                tukarRepository.listTukar(
                    peran = if (isKetua) null else current.peranFilter,
                    search = current.searchQuery
                )
            }.onSuccess { items ->
                _state.update {
                    it.copy(items = items, isLoading = false, errorRes = null, serverMessage = null)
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
        val PERAN_OPTIONS = listOf(
            null,
            KonstantaStatus.PERAN_DIAJUKAN,
            KonstantaStatus.PERAN_DITERIMA
        )

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                TukarListViewModel(container.tukarRepository, container.tokenStore)
            }
        }
    }
}
