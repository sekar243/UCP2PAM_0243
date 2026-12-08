package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.repositori.RepositoryAuth
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SessionViewModel(private val repositoryAuth: RepositoryAuth) : ViewModel() {

    val isLoggedIn: StateFlow<Boolean?> = repositoryAuth.isLoggedIn
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val username: StateFlow<String> = repositoryAuth.username
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    fun logout() {
        viewModelScope.launch { repositoryAuth.logout() }
    }
}