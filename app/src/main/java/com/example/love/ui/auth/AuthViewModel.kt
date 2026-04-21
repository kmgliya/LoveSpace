package com.example.love.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.love.data.di.AppLogger
import com.example.love.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class AuthViewModel(private val authRepository: AuthRepository = AuthRepository()) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            _uiState.value = authRepository.login(email, password)
                .fold(
                    onSuccess = {
                        AppLogger.logLoginSuccess()
                        AuthUiState.Success
                    },
                    onFailure = {
                        AppLogger.logLoginError(it.message)
                        AuthUiState.Error(userFriendlyMessage(it.message))
                    }
                )
        }
    }

    fun register(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            _uiState.value = authRepository.register(email, password)
                .fold(
                    onSuccess = { AuthUiState.Success },
                    onFailure = { AuthUiState.Error(userFriendlyMessage(it.message)) }
                )
        }
    }

    private fun userFriendlyMessage(firebaseMessage: String?): String {
        if (firebaseMessage.isNullOrBlank()) return "Ошибка. Попробуйте ещё раз."
        return when {
            firebaseMessage.contains("already in use", ignoreCase = true) ||
            firebaseMessage.contains("EMAIL_EXISTS", ignoreCase = true) ->
                "Этот email уже зарегистрирован. Войдите или восстановите пароль."
            firebaseMessage.contains("network", ignoreCase = true) ||
            firebaseMessage.contains("unable to resolve host", ignoreCase = true) ->
                "Нет доступа в интернет. Проверьте подключение к интернету."
            firebaseMessage.contains("invalid", ignoreCase = true) && firebaseMessage.contains("email", ignoreCase = true) ->
                "Неверный формат email."
            firebaseMessage.contains("PASSWORD_DO_NOT_MATCH", ignoreCase = true) ||
            firebaseMessage.contains("пароли не совпадают", ignoreCase = true) ->
                "Пароли не совпадают. Введите один и тот же пароль в оба поля."
            firebaseMessage.contains("weak password", ignoreCase = true) ||
            firebaseMessage.contains("password", ignoreCase = true) && firebaseMessage.contains("short", ignoreCase = true) ->
                "Пароль должен быть не менее 6 символов."
            firebaseMessage.contains("invalid", ignoreCase = true) && firebaseMessage.contains("credential", ignoreCase = true) ->
                "Неверный email или пароль."
            else -> firebaseMessage
        }
    }

    fun clearState() {
        _uiState.value = AuthUiState.Idle
    }

    sealed class AuthUiState {
        data object Idle : AuthUiState()
        data object Loading : AuthUiState()
        data object Success : AuthUiState()
        data class Error(val message: String) : AuthUiState()
    }
}
