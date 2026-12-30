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

class AuthViewModel(private val repository: SisaRasaRepository) : ViewModel() {
    val currentUser: StateFlow<UserDto?> = repository.currentUser

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun clearError() {
        errorMessage = null
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Email dan password wajib diisi."
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.login(email, password)
                .onFailure { errorMessage = it.message ?: "Login gagal." }
            isLoading = false
        }
    }

    fun register(nama: String, email: String, password: String, bio: String) {
        if (nama.isBlank() || email.isBlank() || password.isBlank()) {
            errorMessage = "Nama, email, dan password wajib diisi."
            return
        }
        if (password.length < 6) {
            errorMessage = "Password minimal 6 karakter."
            return
        }
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.register(nama, email, password, bio.ifBlank { null })
                .onFailure { errorMessage = it.message ?: "Registrasi gagal." }
            isLoading = false
        }
    }

    fun logout() {
        repository.logout()
    }
}