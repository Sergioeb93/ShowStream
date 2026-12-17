package com.example.showstream.ui.login

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.showstream.data.AuthRepository
import com.example.showstream.data.LoginResult
import com.example.showstream.data.local.SessionManager
import com.example.showstream.data.remote.ApiClient
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false
)

sealed interface LoginEvent {
    data object LoginSuccess : LoginEvent
    data class ShowMessage(val text: String) : LoginEvent
}

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(ApiClient.authApi, SessionManager(application))

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun onLoginClick() {
        val state = _uiState.value
        if (state.isLoading) return

        val email = state.email.trim()
        val emailError =
            if (Patterns.EMAIL_ADDRESS.matcher(email).matches()) null
            else "Introduce un email válido"
        val passwordError =
            if (state.password.isEmpty()) "La contraseña no puede estar vacía" else null

        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (repository.login(email, state.password)) {
                LoginResult.Success -> _events.send(LoginEvent.LoginSuccess)
                LoginResult.InvalidCredentials ->
                    _events.send(LoginEvent.ShowMessage("Email o contraseña incorrectos"))
                LoginResult.Error ->
                    _events.send(LoginEvent.ShowMessage("No se pudo conectar. Inténtalo de nuevo"))
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }
}