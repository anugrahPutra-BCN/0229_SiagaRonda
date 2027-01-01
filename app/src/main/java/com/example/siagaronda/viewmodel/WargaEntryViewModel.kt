package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.modeldata.WargaCreateRequest
import com.example.siagaronda.modeldata.WargaUpdateRequest
import com.example.siagaronda.repositori.WargaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WargaFormViewModel(
    private val wargaRepository: WargaRepository,
    private val wargaId: Long?
) : ViewModel() {

    data class UiState(
        val nama: String = "",
        val username: String = "",
        val password: String = "",
        val passwordConfirm: String = "",
        val noHp: String = "",
        val alamat: String = "",
        val isSaving: Boolean = false,
        @StringRes val namaErrorRes: Int? = null,
        @StringRes val usernameErrorRes: Int? = null,
        @StringRes val passwordErrorRes: Int? = null,
        @StringRes val passwordConfirmErrorRes: Int? = null,
        @StringRes val noHpErrorRes: Int? = null,
        @StringRes val alamatErrorRes: Int? = null,
        @StringRes val errorRes: Int? = null,
        val serverMessage: String? = null,
        @StringRes val successRes: Int? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    private val isEdit: Boolean get() = wargaId != null

    init {
        if (wargaId != null) {
            viewModelScope.launch {
                runCatching { wargaRepository.getWarga(wargaId) }
                    .onSuccess { warga ->
                        _state.update {
                            it.copy(
                                nama = warga.nama,
                                username = warga.username,
                                noHp = warga.noHp.orEmpty(),
                                alamat = warga.alamat.orEmpty()
                            )
                        }
                    }
                    .onFailure { error ->
                        val (errorRes, serverMessage) = error.toUiError()
                        _state.update { it.copy(errorRes = errorRes, serverMessage = serverMessage) }
                    }
            }
        }
    }

    fun onNamaChange(value: String) = _state.update { it.copy(nama = value, namaErrorRes = null) }

    fun onUsernameChange(value: String) =
        _state.update { it.copy(username = value, usernameErrorRes = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordErrorRes = null) }

    fun onPasswordConfirmChange(value: String) =
        _state.update { it.copy(passwordConfirm = value, passwordConfirmErrorRes = null) }

    fun onNoHpChange(value: String) = _state.update { it.copy(noHp = value, noHpErrorRes = null) }

    fun onAlamatChange(value: String) = _state.update { it.copy(alamat = value, alamatErrorRes = null) }

    fun save(onSaved: () -> Unit) {
        val current = _state.value
        if (current.isSaving) return

        var valid = true
        var namaError: Int? = null
        var usernameError: Int? = null
        var passwordError: Int? = null
        var passwordConfirmError: Int? = null
        var noHpError: Int? = null
        var alamatError: Int? = null

        if (current.nama.isBlank()) {
            namaError = R.string.error_nama_empty; valid = false
        } else if (current.nama.trim().length > MAKS_NAMA) {
            namaError = R.string.error_nama_max; valid = false
        }
        if (current.username.isBlank()) {
            usernameError = R.string.error_username_empty; valid = false
        } else if (!USERNAME_REGEX.matches(current.username.trim())) {
            usernameError = R.string.error_username_invalid; valid = false
        }
        if (!isEdit || current.password.isNotEmpty()) {
            if (current.password.isEmpty()) {
                passwordError = R.string.error_password_empty; valid = false
            } else if (current.password.length < 8) {
                passwordError = R.string.error_password_short; valid = false
            }
            if (current.passwordConfirm != current.password) {
                passwordConfirmError = R.string.error_password_confirm; valid = false
            }
        }
        if (current.noHp.isBlank()) {
            noHpError = R.string.error_no_hp_empty; valid = false
        } else if (!NO_HP_REGEX.matches(current.noHp.trim())) {
            noHpError = R.string.error_no_hp_invalid; valid = false
        } else if (current.noHp.trim().length > MAKS_NO_HP) {
            noHpError = R.string.error_no_hp_max; valid = false
        }
        if (current.alamat.isBlank()) {
            alamatError = R.string.error_alamat_empty; valid = false
        } else if (current.alamat.trim().length > MAKS_ALAMAT) {
            alamatError = R.string.error_alamat_max; valid = false
        }

        if (!valid) {
            _state.update {
                it.copy(
                    namaErrorRes = namaError,
                    usernameErrorRes = usernameError,
                    passwordErrorRes = passwordError,
                    passwordConfirmErrorRes = passwordConfirmError,
                    noHpErrorRes = noHpError,
                    alamatErrorRes = alamatError,
                    errorRes = null,
                    serverMessage = null
                )
            }
            return
        }

        _state.update { it.copy(isSaving = true, errorRes = null, serverMessage = null, successRes = null) }
        viewModelScope.launch {
            runCatching {
                if (isEdit) {
                    wargaRepository.updateWarga(
                        id = wargaId!!,
                        request = WargaUpdateRequest(
                            nama = current.nama.trim(),
                            username = current.username.trim(),
                            noHp = current.noHp.trim(),
                            alamat = current.alamat.trim(),
                            password = current.password.takeIf { it.isNotEmpty() }
                        )
                    )
                } else {
                    wargaRepository.createWarga(
                        WargaCreateRequest(
                            nama = current.nama.trim(),
                            username = current.username.trim(),
                            password = current.password,
                            noHp = current.noHp.trim(),
                            alamat = current.alamat.trim()
                        )
                    )
                }
            }.onSuccess {
                _state.update {
                    it.copy(
                        isSaving = false,
                        successRes = if (isEdit) R.string.warga_updated else R.string.warga_created
                    )
                }
                onSaved()
            }.onFailure { error ->
                val (errorRes, serverMessage) = error.toUiError()
                _state.update { it.copy(isSaving = false, errorRes = errorRes, serverMessage = serverMessage) }
            }
        }
    }

    companion object {
        private val USERNAME_REGEX = Regex("^[A-Za-z0-9._]{3,50}$")
        private val NO_HP_REGEX = Regex("^[0-9]+$")
        private const val MAKS_NAMA = 100
        private const val MAKS_NO_HP = 20
        private const val MAKS_ALAMAT = 150

        fun factory(container: AppContainer, wargaId: Long?): ViewModelProvider.Factory =
            viewModelFactory {
                initializer { WargaFormViewModel(container.wargaRepository, wargaId) }
            }
    }
}
