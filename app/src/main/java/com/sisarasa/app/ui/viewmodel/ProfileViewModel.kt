package com.sisarasa.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisarasa.app.data.model.UserDto
import com.sisarasa.app.data.repository.SisaRasaRepository
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: SisaRasaRepository) : ViewModel() {
    val currentUser: StateFlow<UserDto?> = repository.currentUser

    var allUsers by mutableStateOf<List<UserDto>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var infoMessage by mutableStateOf<String?>(null)
        private set

    fun clearInfo() {
        infoMessage = null
    }

    fun refreshData() {
        viewModelScope.launch {
            isLoading = true
            repository.refreshProfile()
                .onSuccess { user ->
                    if (user.role == "admin") {
                        repository.getAllUsers().onSuccess { allUsers = it }
                    }
                }
                .onFailure {
                    infoMessage = it.message ?: "Gagal memuat profil."
                }
            isLoading = false
        }
    }

    fun updateProfile(nama: String, bio: String) {
        if (nama.isBlank()) {
            infoMessage = "Nama tidak boleh kosong."
            return
        }
        viewModelScope.launch {
            isSaving = true
            repository.updateProfile(nama, bio.ifBlank { null })
                .onSuccess { infoMessage = "Profil berhasil diperbarui." }
                .onFailure { infoMessage = it.message ?: "Gagal memperbarui profil." }
            isSaving = false
        }
    }

    fun logout() {
        repository.logout()
    }
}