package com.example.siagaronda.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.siagaronda.R
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.repositori.AuthRepository
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    data class UiState(
        val username: String = "",
        val password: String = "",
        val isLoading: Boolean = false,
        @StringRes val errorRes: Int? = null
    )

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun onUsernameChange(value: String) {
        _state.update { it.copy(username = value, errorRes = null) }
    }

    fun onPasswordChange(value: String) {
        _state.update { it.copy(password = value, errorRes = null) }
    }

    fun login(onSuccess: () -> Unit) {
        val current = _state.value
        if (current.isLoading) return

        when {
            current.username.isBlank() -> {
                _state.update { it.copy(errorRes = R.string.error_username_empty) }
                return
            }
            current.password.isEmpty() -> {
                _state.update { it.copy(errorRes = R.string.error_password_empty) }
                return
            }
        }

        _state.update { it.copy(isLoading = true, errorRes = null) }
        viewModelScope.launch {
            runCatching {
                authRepository.login(current.username, current.password)
            }.onSuccess {
                _state.update { state -> state.copy(isLoading = false) }
                onSuccess()
            }.onFailure { error ->
                val errorRes = when (error) {
                    is HttpException ->
                        if (error.code() == 401) R.string.error_login_failed else R.string.error_generic
                    is IOException -> R.string.error_network
                    else -> R.string.error_generic
                }
                _state.update { it.copy(isLoading = false, errorRes = errorRes) }
            }
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer { LoginViewModel(container.authRepository) }
        }
    }
}
