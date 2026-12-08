package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.repositori.AplikasiTernak

object PenyediaanViewModel {
    val Factory = viewModelFactory {
        initializer { SessionViewModel(aplikasiTernak().container.repositoryAuth) }
        initializer { LoginViewModel(aplikasiTernak().container.repositoryAuth) }
        initializer { RegisterViewModel(aplikasiTernak().container.repositoryAuth) }
        initializer { HomeViewModel(aplikasiTernak().container.repositoryDataHewan) }
        initializer {
            DetailViewModel(createSavedStateHandle(), aplikasiTernak().container.repositoryDataHewan)
        }
        initializer { EntryViewModel(aplikasiTernak().container.repositoryDataHewan) }
        initializer {
            EditViewModel(createSavedStateHandle(), aplikasiTernak().container.repositoryDataHewan)
        }
    }
}

fun CreationExtras.aplikasiTernak(): AplikasiTernak =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as AplikasiTernak