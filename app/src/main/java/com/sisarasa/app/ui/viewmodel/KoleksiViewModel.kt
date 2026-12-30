package com.sisarasa.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisarasa.app.data.model.KoleksiDto
import com.sisarasa.app.data.repository.SisaRasaRepository
import kotlinx.coroutines.launch

class KoleksiViewModel(private val repository: SisaRasaRepository) : ViewModel() {
    var koleksiList by mutableStateOf<List<KoleksiDto>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var infoMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadKoleksi()
    }

    fun clearInfo() {
        infoMessage = null
    }

    fun loadKoleksi() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.getKoleksi()
                .onSuccess { koleksiList = it }
                .onFailure { errorMessage = it.message ?: "Gagal memuat koleksi pribadi." }
            isLoading = false
        }
    }

    fun updateCatatan(koleksiId: Int, catatan: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.updateKoleksi(koleksiId, catatan.trim().ifBlank { null })
                .onSuccess {
                    infoMessage = "Catatan koleksi berhasil diperbarui."
                    loadKoleksi()
                    onDone()
                }
                .onFailure { infoMessage = it.message ?: "Gagal memperbarui catatan." }
        }
    }

    fun deleteKoleksi(koleksiId: Int) {
        viewModelScope.launch {
            repository.deleteKoleksi(koleksiId)
                .onSuccess {
                    infoMessage = "Resep dihapus dari koleksi."
                    loadKoleksi()
                }
                .onFailure { infoMessage = it.message ?: "Gagal menghapus koleksi." }
        }
    }
}