package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.Resource
import com.example.ternakku.repositori.RepositoryDataHewan
import kotlinx.coroutines.launch

enum class StatusFilter(val labelRes: Int, val value: String?) {
    SEMUA(R.string.filter_semua, null),
    TERSEDIA(R.string.status_tersedia, "tersedia"),
    TERJUAL(R.string.status_terjual, "terjual")
}

data class HomeUiState(
    val items: List<Hewan> = emptyList(),
    val query: String = "",
    val filter: StatusFilter = StatusFilter.SEMUA,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val actionMessage: String? = null
) {

    val filteredItems: List<Hewan>
        get() = items.filter { h ->
            val q = query.trim()
            val matchQuery = q.isEmpty() ||
                    h.nama.contains(q, ignoreCase = true) ||
                    h.jenis.contains(q, ignoreCase = true)
            val matchStatus = filter.value == null || h.status == filter.value
            matchQuery && matchStatus
        }
}

class HomeViewModel(private val repository: RepositoryDataHewan) : ViewModel() {

    var uiState by mutableStateOf(HomeUiState())
        private set

    fun loadHewan() {
        viewModelScope.launch {
            uiState = uiState.copy(isLoading = true, errorMessage = null)
            uiState = when (val result = repository.getAll()) {
                is Resource.Success -> uiState.copy(isLoading = false, items = result.data)
                is Resource.Error -> uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    fun onQueryChange(value: String) {
        uiState = uiState.copy(query = value)
    }

    fun onFilterChange(filter: StatusFilter) {
        uiState = uiState.copy(filter = filter)
    }

    fun deleteHewan(id: Int) {
        viewModelScope.launch {
            when (val result = repository.delete(id)) {
                is Resource.Success -> {
                    uiState = uiState.copy(
                        items = uiState.items.filterNot { it.id == id },
                        actionMessage = result.data
                    )
                }
                is Resource.Error -> uiState = uiState.copy(actionMessage = result.message)
            }
        }
    }

    fun clearActionMessage() {
        uiState = uiState.copy(actionMessage = null)
    }
}