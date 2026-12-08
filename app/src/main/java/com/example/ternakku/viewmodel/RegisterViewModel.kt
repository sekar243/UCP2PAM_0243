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

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val usernameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

class RegisterViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    var uiState by mutableStateOf(RegisterUiState())
        private set

    fun onUsernameChange(v: String) { uiState = uiState.copy(username = v, usernameError = null, errorMessage = null) }
    fun onEmailChange(v: String) { uiState = uiState.copy(email = v, emailError = null, errorMessage = null) }
    fun onPasswordChange(v: String) { uiState = uiState.copy(password = v, passwordError = null, errorMessage = null) }
    fun onConfirmChange(v: String) { uiState = uiState.copy(confirmPassword = v, confirmError = null, errorMessage = null) }

    private fun validate(): Boolean {
        val s = uiState
        val username = s.username.trim()
        val usernameError = when {
            username.isBlank() -> "Username wajib diisi"
            username.length < 3 -> "Username minimal 3 karakter"
            username.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            else -> null
        }
        val emailError = when {
            s.email.isBlank() -> "Email wajib diisi"
            !Patterns.EMAIL_ADDRESS.matcher(s.email.trim()).matches() -> "Format email salah"
            else -> null
        }
        val passwordError = if (s.password.length < 8) "Password minimal 8 karakter" else null
        val confirmError = if (s.confirmPassword != s.password) "Konfirmasi password tidak sama" else null

        uiState = s.copy(
            usernameError = usernameError,
            emailError = emailError,
            passwordError = passwordError,
            confirmError = confirmError
        )
        return listOf(usernameError, emailError, passwordError, confirmError).all { it == null }
    }

    fun register() {
        if (!validate() || uiState.isLoading) return
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            val result = repositoryAuth.register(
                uiState.username.trim(), uiState.email.trim(), uiState.password
            )
            uiState = when (result) {
                is Resource.Success -> uiState.copy(isLoading = false, isSuccess = true)
                is Resource.Error -> uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }
}