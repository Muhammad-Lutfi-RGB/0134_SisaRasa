package com.sisarasa.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisarasa.app.data.model.AdminStatsDto
import com.sisarasa.app.data.model.ResepDto
import com.sisarasa.app.data.repository.SisaRasaRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.launch

class AdminViewModel(private val repository: SisaRasaRepository) : ViewModel() {
    var selectedStatus by mutableStateOf<String?>("PENDING")
        private set

    var searchQuery by mutableStateOf("")
        private set

    var stats by mutableStateOf(AdminStatsDto())
        private set

    var resepList by mutableStateOf<List<ResepDto>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isProcessing by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var infoMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadAll()
    }

    fun clearInfo() {
        infoMessage = null
    }

    fun onSearchQueryChange(value: String) {
        searchQuery = value
    }

    fun selectStatus(status: String?) {
        selectedStatus = status
        loadResep(status, searchQuery)
    }

    fun loadAll() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            val statsDeferred = async { repository.getAdminStats() }
            val resepDeferred = async { repository.getAdminResep(selectedStatus, searchQuery) }

            statsDeferred.await().onSuccess { stats = it }
            resepDeferred.await()
                .onSuccess { resepList = it }
                .onFailure { errorMessage = it.message ?: "Gagal memuat antrean moderasi." }
            isLoading = false
        }
    }

    fun loadResep(status: String? = selectedStatus, query: String = searchQuery) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.getAdminResep(status, query)
                .onSuccess { resepList = it }
                .onFailure { errorMessage = it.message ?: "Gagal memuat daftar resep." }
            isLoading = false
        }
    }

    fun moderate(resepId: Int, statusPublikasi: String, catatan: String, onDone: () -> Unit) {
        if (statusPublikasi == "REJECTED" && catatan.isBlank()) {
            infoMessage = "Alasan penolakan wajib diisi."
            return
        }
        viewModelScope.launch {
            isProcessing = true
            repository.moderateResep(resepId, statusPublikasi, catatan)
                .onSuccess {
                    infoMessage = "Status resep diubah menjadi $statusPublikasi."
                    onDone()
                    loadAll()
                }
                .onFailure {
                    infoMessage = it.message ?: "Gagal memoderasi resep."
                }
            isProcessing = false
        }
    }
}