package com.example.ternakku.repositori

import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.local.TokenManager
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.modeldata.Resource

class RepositoryDataHewan(
    private val api: ServiceApiTernak,
    private val tokenManager: TokenManager
) {
    suspend fun getAll(): Resource<List<Hewan>> =
        safeApiCall(tokenManager) { api.getAllHewan() }.unwrap()

    suspend fun getById(id: Int): Resource<Hewan> =
        safeApiCall(tokenManager) { api.getHewanById(id) }.unwrap()

    suspend fun create(request: HewanRequest): Resource<Hewan> =
        safeApiCall(tokenManager) { api.createHewan(request) }.unwrap()

    suspend fun update(id: Int, request: HewanRequest): Resource<Hewan> =
        safeApiCall(tokenManager) { api.updateHewan(id, request) }.unwrap()

    suspend fun delete(id: Int): Resource<String> =
        when (val r = safeApiCall(tokenManager) { api.deleteHewan(id) }) {
            is Resource.Success -> Resource.Success(r.data.message ?: "Data hewan berhasil dihapus")
            is Resource.Error -> r
        }
}