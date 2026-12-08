package com.example.ternakku.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Resource
import com.example.ternakku.repositori.RepositoryAuth
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class LoginViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, emailError = null, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, passwordError = null, errorMessage = null)
    }

    private fun validate(): Boolean {
        val email = uiState.email.trim()
        val emailError = when {
            email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email salah"
            else -> null
        }
        val passwordError = if (uiState.password.isBlank()) "Password wajib diisi" else null
        uiState = uiState.copy(emailError = emailError, passwordError = passwordError)
        return emailError == null && passwordError == null
    }

    fun login() {
        if (!validate() || uiState.isLoading) return
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            when (val result = repositoryAuth.login(uiState.email.trim(), uiState.password)) {
                is Resource.Success -> uiState = LoginUiState()
                is Resource.Error -> uiState = uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }
}