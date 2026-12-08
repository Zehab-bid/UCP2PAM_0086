
package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.remote.LoginRequest
import com.example.ternakku.data.remote.RegisterRequest
import com.example.ternakku.data.remote.UserData
import com.example.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val message: String = "",
    val isLoggedIn: Boolean = false,
    val user: UserData? = null
)

class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState

    fun register(username: String, email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            val result = repository.register(
                RegisterRequest(username, email, password)
            )

            _uiState.value = AuthUiState(
                message = result.fold(
                    onSuccess = { it },
                    onFailure = { it.message ?: "Registrasi gagal" }
                )
            )
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)

            val result = repository.login(
                LoginRequest(email, password)
            )

            _uiState.value = result.fold(
                onSuccess = {
                    AuthUiState(
                        message = it.message,
                        isLoggedIn = true,
                        user = it.user
                    )
                },
                onFailure = {
                    AuthUiState(
                        message = it.message ?: "Login gagal"
                    )
                }
            )
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = "")
    }

    fun logout() {
        repository.logout()
        _uiState.value = AuthUiState()
    }
}