package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.modeldata.Resource
import com.example.ternakku.repositori.RepositoryDataHewan
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FormHewanUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val namaError: String? = null,
    val jenisError: String? = null,
    val tanggalError: String? = null,
    val hargaError: String? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val savedMessage: String? = null
) {
    val isValid: Boolean
        get() = namaError == null && jenisError == null && tanggalError == null && hargaError == null
}

fun hariIniIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
fun FormHewanUiState.denganValidasi(): FormHewanUiState {
    val hargaValue = harga.toLongOrNull()
    return copy(
        namaError = if (nama.isBlank()) "Nama hewan wajib diisi" else null,
        jenisError = if (jenis.isBlank()) "Jenis hewan wajib diisi" else null,
        tanggalError = if (tanggalLahir.isNotBlank() && tanggalLahir > hariIniIso()) {
            "Tanggal lahir tidak boleh melebihi hari ini"
        } else null,
        hargaError = when {
            harga.isBlank() -> "Harga wajib diisi"
            hargaValue == null || hargaValue <= 0 -> "Harga harus lebih dari 0"
            hargaValue > Int.MAX_VALUE -> "Harga terlalu besar"
            else -> null
        }
    )
}

fun FormHewanUiState.toHewanRequest(): HewanRequest = HewanRequest(
    nama = nama.trim(),
    jenis = jenis.trim(),
    tanggalLahir = tanggalLahir.ifBlank { null },
    harga = harga.toInt(),
    status = status
)

fun Hewan.toFormHewanUiState(): FormHewanUiState = FormHewanUiState(
    nama = nama,
    jenis = jenis,
    tanggalLahir = tanggalLahir ?: "",
    harga = harga.toString(),
    status = status
)

class EntryViewModel(private val repository: RepositoryDataHewan) : ViewModel() {

    var uiState by mutableStateOf(FormHewanUiState())
        private set

    fun updateUiState(newState: FormHewanUiState) {
        uiState = newState.copy(errorMessage = null)
    }

    fun simpanHewan() {
        val validated = uiState.denganValidasi()
        uiState = validated
        if (!validated.isValid || validated.isSaving) return

        viewModelScope.launch {
            uiState = uiState.copy(isSaving = true, errorMessage = null)
            uiState = when (val result = repository.create(uiState.toHewanRequest())) {
                is Resource.Success -> uiState.copy(isSaving = false, savedMessage = "Data hewan berhasil ditambahkan")
                is Resource.Error -> uiState.copy(isSaving = false, errorMessage = result.message)
            }
        }
    }
}