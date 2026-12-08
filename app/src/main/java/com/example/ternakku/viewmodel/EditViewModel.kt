package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Resource
import com.example.ternakku.repositori.RepositoryDataHewan
import com.example.ternakku.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: RepositoryDataHewan
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle.get<Int>(DestinasiEdit.itemIdArg))

    var uiState by mutableStateOf(FormHewanUiState(isLoading = true))
        private set

    init {
        loadHewan()
    }

    private fun loadHewan() {
        viewModelScope.launch {
            uiState = when (val result = repository.getById(hewanId)) {
                is Resource.Success -> result.data.toFormHewanUiState()
                is Resource.Error -> FormHewanUiState(errorMessage = result.message)
            }
        }
    }

    fun updateUiState(newState: FormHewanUiState) {
        uiState = newState.copy(errorMessage = null)
    }

    fun updateHewan() {
        val validated = uiState.denganValidasi()
        uiState = validated
        if (!validated.isValid || validated.isSaving) return

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null)
            uiState = when (val result = repository.update(hewanId, uiState.toHewanRequest())) {
                is Resource.Success -> uiState.copy(isSaving = false, savedMessage = "Data hewan berhasil diperbarui")
                is Resource.Error -> uiState.copy(isSaving = false, errorMessage = result.message)
            }
        }
    }
}