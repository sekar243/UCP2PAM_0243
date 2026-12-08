package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.local.TokenManager
import com.example.ternakku.modeldata.LoginRequest
import com.example.ternakku.modeldata.LoginResponse
import com.example.ternakku.modeldata.RegisterRequest
import com.example.ternakku.modeldata.RegisterResponse
import com.example.ternakku.modeldata.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RepositoryAuth(
    private val api: ServiceApiTernak,
    private val tokenManager: TokenManager
) {
    val isLoggedIn: Flow<Boolean> = tokenManager.tokenFlow.map { !it.isNullOrBlank() }

    val username: Flow<String> = tokenManager.usernameFlow

    suspend fun login(email: String, password: String): Resource<LoginResponse> {
        // tokenManager tidak dikirim: 401 di sini artinya email/password salah, bukan sesi habis
        val result = safeApiCall { api.login(LoginRequest(email, password)) }
        if (result is Resource.Success) {
            val token = result.data.token
            if (token.isNullOrBlank()) return Resource.Error("Token tidak diterima dari server")
            tokenManager.saveSession(token, result.data.user?.username ?: "")
        }
        return result
    }

    suspend fun register(username: String, email: String, password: String): Resource<RegisterResponse> =
        safeApiCall { api.register(RegisterRequest(username, email, password)) }

    suspend fun logout() = tokenManager.clearSession()

}