package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.Roles
import com.example.siagaronda.modeldata.CatatanDto
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.modeldata.KehadiranDto
import com.example.siagaronda.modeldata.TukarDto
import com.example.siagaronda.modeldata.WargaDto
import com.example.siagaronda.repositori.ApiErrorException
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.AuthRepository
import com.example.siagaronda.repositori.DashboardRepository
import com.example.siagaronda.repositori.TokenStore
import java.io.IOException
import java.time.YearMonth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = false,
    @StringRes val errorRes: Int? = null,
    val jadwalList: List<JadwalDto> = emptyList(),
    val kehadiranList: List<KehadiranDto> = emptyList(),
    val tukarPending: List<TukarDto> = emptyList(),
    val tukarMenunggu: List<TukarDto> = emptyList(),
    val catatanTerbaru: CatatanDto? = null,
    val wargaList: List<WargaDto> = emptyList()
)

class BerandaViewModel(
    private val tokenStore: TokenStore,
    private val authRepository: AuthRepository,
    private val dashboardRepository: DashboardRepository
) : ViewModel() {

    val session = tokenStore.sessionFlow

    private val _isLoggingOut = MutableStateFlow(false)
    val isLoggingOut: StateFlow<Boolean> = _isLoggingOut.asStateFlow()

    private val _dashboardState = MutableStateFlow(DashboardUiState())
    val dashboardState: StateFlow<DashboardUiState> = _dashboardState.asStateFlow()

    fun logout() {
        if (_isLoggingOut.value) return
        viewModelScope.launch {
            _isLoggingOut.value = true
            authRepository.logout()
            _isLoggingOut.value = false
        }
    }

    /**
     * Memuat data ringkasan Beranda dari API yang sudah ada.
     * Pencatatan kehadiran tetap wewenang Ketua RT di server;
     * fungsi ini hanya membaca untuk ditampilkan.
     */
    fun loadDashboard() {
        if (_dashboardState.value.isLoading) return
        viewModelScope.launch {
            _dashboardState.value = DashboardUiState(isLoading = true)
            try {
                val currentSession = tokenStore.sessionFlow.first()
                val isKetua = currentSession?.role == Roles.KETUA_RT
                val periode = YearMonth.now().toString()
                val jadwal = dashboardRepository.listJadwal()
                val kehadiran = dashboardRepository.listKehadiran(periode)
                val tukarPending =
                    if (isKetua) emptyList() else dashboardRepository.listTukarMenungguSaya()
                val tukarMenunggu = if (isKetua) {
                    dashboardRepository.listTukarMenungguSemua()
                } else {
                    dashboardRepository.listTukarKeluarMenunggu()
                }
                val catatan = dashboardRepository.catatanTerbaru()
                val wargaList =
                    if (isKetua) dashboardRepository.listWargaSemua() else emptyList()
                _dashboardState.value = DashboardUiState(
                    jadwalList = jadwal,
                    kehadiranList = kehadiran,
                    tukarPending = tukarPending,
                    tukarMenunggu = tukarMenunggu,
                    catatanTerbaru = catatan,
                    wargaList = wargaList
                )
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                _dashboardState.value = DashboardUiState(
                    errorRes = when (error) {
                        is ApiErrorException ->
                            if (error.code >= 500) R.string.error_network else R.string.error_generic
                        is IOException -> R.string.error_network
                        else -> R.string.error_generic
                    }
                )
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                BerandaViewModel(
                    tokenStore = container.tokenStore,
                    authRepository = container.authRepository,
                    dashboardRepository = container.dashboardRepository
                )
            }
        }
    }
}
