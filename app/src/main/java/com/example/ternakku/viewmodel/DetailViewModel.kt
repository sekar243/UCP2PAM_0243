package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.Resource
import com.example.ternakku.repositori.RepositoryDataHewan
import com.example.ternakku.uicontroller.route.DestinasiDetail
import kotlinx.coroutines.launch

data class DetailUiState(
    val hewan: Hewan? = null,
    val isLoading: Boolean = false,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null,
    val isDeleted: Boolean = false
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryDataHewan
) : ViewModel() {

    val hewanId: Int = checkNotNull(savedStateHandle.get<Int>(DestinasiDetail.itemIdArg))

    var uiState by mutableStateOf(DetailUiState())
        private set

    fun loadDetail() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            uiState = when (val result = repository.getById(hewanId)) {
                is Resource.Success -> uiState.copy(isLoading = false, hewan = result.data)
                is Resource.Error -> uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    fun deleteHewan() {
        if (uiState.isDeleting) return
        viewModelScope.launch {
            uiState = uiState.copy(isDeleting = true)
            uiState = when (val result = repository.delete(hewanId)) {
                is Resource.Success -> uiState.copy(isDeleting = false, isDeleted = true, actionMessage = result.data)
                is Resource.Error -> uiState.copy(isDeleting = false, actionMessage = result.message)
            }
        }
    }

    fun clearActionMessage() {
        uiState = uiState.copy(actionMessage = null)
    }
}