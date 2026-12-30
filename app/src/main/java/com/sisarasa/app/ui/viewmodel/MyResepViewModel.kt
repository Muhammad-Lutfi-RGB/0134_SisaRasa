package com.sisarasa.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisarasa.app.data.model.ResepDto
import com.sisarasa.app.data.repository.SisaRasaRepository
import kotlinx.coroutines.launch

class MyResepViewModel(private val repository: SisaRasaRepository) : ViewModel() {
    var selectedStatus by mutableStateOf<String?>(null)
        private set

    var resepList by mutableStateOf<List<ResepDto>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var infoMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadMyResep()
    }

    fun clearInfo() {
        infoMessage = null
    }

    fun selectStatus(status: String?) {
        selectedStatus = status
        loadMyResep(status)
    }

    fun loadMyResep(status: String? = selectedStatus) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.getMyResep(status)
                .onSuccess { resepList = it }
                .onFailure { errorMessage = it.message ?: "Gagal memuat resep milikmu." }
            isLoading = false
        }
    }

    fun submitResep(resepId: Int) {
        viewModelScope.launch {
            repository.submitResep(resepId)
                .onSuccess {
                    infoMessage = "Resep diajukan untuk moderasi Admin (PENDING)."
                    loadMyResep()
                }
                .onFailure { infoMessage = it.message ?: "Gagal mengajukan resep." }
        }
    }

    fun deleteResep(resepId: Int) {
        viewModelScope.launch {
            repository.deleteResep(resepId)
                .onSuccess {
                    infoMessage = "Resep berhasil dihapus."
                    loadMyResep()
                }
                .onFailure { infoMessage = it.message ?: "Gagal menghapus resep." }
        }
    }
}