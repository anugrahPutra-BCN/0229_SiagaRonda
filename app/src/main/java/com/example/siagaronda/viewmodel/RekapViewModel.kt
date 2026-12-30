package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.RekapDataDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.RekapRepository
import java.io.File
import java.time.YearMonth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RekapViewModel(
    private val rekapRepository: RekapRepository
) : ViewModel() {

    data class UiState(
        val periode: String = YearMonth.now().toString(),
        val rekap: RekapDataDto? = null,
        val isLoading: Boolean = false,
        @StringRes val errorRes: Int? = null,
        val serverMessage: String? = null,
        val isExporting: Boolean = false,
        @StringRes val exportSuccessRes: Int? = null,
        val exportErrorMessage: String? = null,
        @StringRes val exportErrorRes: Int? = null,
        val files: List<File> = emptyList(),
        val selectedFileName: String? = null,
        val selectedContent: String? = null,
        val isLoadingFile: Boolean = false
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    init {
        loadRekap()
        loadFiles()
    }

    fun shiftPeriode(months: Long) {
        val current = runCatching { YearMonth.parse(_state.value.periode) }
            .getOrDefault(YearMonth.now())
        val next = current.plusMonths(months).toString()
        _state.update { it.copy(periode = next, selectedFileName = null, selectedContent = null) }
        loadRekap()
    }

    fun goToCurrentPeriode() {
        _state.update {
            it.copy(
                periode = YearMonth.now().toString(),
                selectedFileName = null,
                selectedContent = null
            )
        }
        loadRekap()
    }

    fun retry() {
        loadRekap()
    }

    fun exportCurrent() {
        val current = _state.value
        if (current.isExporting) return
        _state.update {
            it.copy(isExporting = true, exportSuccessRes = null, exportErrorMessage = null, exportErrorRes = null)
        }
        viewModelScope.launch {
            runCatching { rekapRepository.exportCsvToLocal(current.periode) }
                .onSuccess { file ->
                    // Langsung buka kembali isinya agar hasil ekspor terlihat
                    // tanpa pengguna harus mencarinya di daftar berkas.
                    val content = runCatching { rekapRepository.readLocalFile(file) }.getOrNull()
                    _state.update {
                        it.copy(
                            isExporting = false,
                            exportSuccessRes = R.string.rekap_exported,
                            selectedFileName = file.name,
                            selectedContent = content
                        )
                    }
                    loadFiles()
                }
                .onFailure { error ->
                    val (errorRes, serverMessage) = error.toUiError()
                    _state.update {
                        it.copy(
                            isExporting = false,
                            exportErrorRes = errorRes,
                            exportErrorMessage = serverMessage
                        )
                    }
                }
        }
    }

    fun openFile(file: File) {
        _state.update { it.copy(isLoadingFile = true) }
        viewModelScope.launch {
            runCatching { rekapRepository.readLocalFile(file) }
                .onSuccess { content ->
                    _state.update {
                        it.copy(
                            isLoadingFile = false,
                            selectedFileName = file.name,
                            selectedContent = content
                        )
                    }
                }
                .onFailure { error ->
                    val (errorRes, serverMessage) = error.toUiError()
                    _state.update {
                        it.copy(isLoadingFile = false, errorRes = errorRes, serverMessage = serverMessage)
                    }
                }
        }
    }

    fun closeFile() {
        _state.update { it.copy(selectedFileName = null, selectedContent = null) }
    }

    fun deleteFile(file: File) {
        viewModelScope.launch {
            runCatching { rekapRepository.deleteLocalFile(file) }
                .onSuccess { deleted ->
                    if (deleted) {
                        _state.update { current ->
                            current.copy(
                                exportSuccessRes = R.string.rekap_deleted,
                                selectedFileName = if (current.selectedFileName == file.name) {
                                    null
                                } else {
                                    current.selectedFileName
                                },
                                selectedContent = if (current.selectedFileName == file.name) {
                                    null
                                } else {
                                    current.selectedContent
                                }
                            )
                        }
                    }
                    loadFiles()
                }
                .onFailure { error ->
                    val (errorRes, serverMessage) = error.toUiError()
                    _state.update {
                        it.copy(exportErrorRes = errorRes, exportErrorMessage = serverMessage)
                    }
                }
        }
    }

    private fun loadRekap() {
        val periode = _state.value.periode
        if (_state.value.isLoading) return
        _state.update { it.copy(isLoading = true, errorRes = null, serverMessage = null) }
        viewModelScope.launch {
            runCatching { rekapRepository.getRekap(periode) }
                .onSuccess { rekap ->
                    _state.update {
                        it.copy(rekap = rekap, isLoading = false, errorRes = null, serverMessage = null)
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

    private fun loadFiles() {
        viewModelScope.launch {
            runCatching { rekapRepository.listLocalFiles() }
                .onSuccess { files ->
                    _state.update { it.copy(files = files) }
                }
                .onFailure {
                    _state.update { it.copy(files = emptyList()) }
                }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { RekapViewModel(container.rekapRepository) }
        }
    }
}
