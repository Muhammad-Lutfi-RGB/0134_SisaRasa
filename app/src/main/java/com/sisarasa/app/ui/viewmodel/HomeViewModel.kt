package com.sisarasa.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisarasa.app.data.model.ResepDto
import com.sisarasa.app.data.repository.SisaRasaRepository
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: SisaRasaRepository) : ViewModel() {
    var searchQuery by mutableStateOf("")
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
        loadResep()
    }

    fun onSearchQueryChange(newQuery: String) {
        searchQuery = newQuery
    }

    fun clearInfo() {
        infoMessage = null
    }

    fun loadResep(query: String = searchQuery) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.getPublicResep(query)
                .onSuccess { resepList = it }
                .onFailure { errorMessage = it.message ?: "Gagal memuat resep." }
            isLoading = false
        }
    }

    fun toggleBookmark(resep: ResepDto) {
        viewModelScope.launch {
            val result = if (resep.isBookmarked) {
                repository.deleteKoleksiByResep(resep.id)
            } else {
                repository.addKoleksi(resep.id).map { "Disimpan ke koleksi pribadi." }
            }
            result
                .onSuccess {
                    resepList = resepList.map { item ->
                        if (item.id == resep.id) item.copy(isBookmarked = !resep.isBookmarked) else item
                    }
                    infoMessage = if (resep.isBookmarked) "Dihapus dari koleksi." else "Disimpan ke koleksi."
                }
                .onFailure { infoMessage = it.message ?: "Gagal memperbarui koleksi." }
        }
    }
}