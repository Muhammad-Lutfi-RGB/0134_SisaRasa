package com.sisarasa.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisarasa.app.data.model.MealPlanRequest
import com.sisarasa.app.data.model.ResepDto
import com.sisarasa.app.data.repository.SisaRasaRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ResepDetailViewModel(private val repository: SisaRasaRepository) : ViewModel() {
    var resep by mutableStateOf<ResepDto?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isProcessing by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var infoMessage by mutableStateOf<String?>(null)
        private set

    var deletedSuccess by mutableStateOf(false)
        private set

    fun todayString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    fun clearInfo() {
        infoMessage = null
    }

    fun loadDetail(resepId: Int) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.getResepById(resepId)
                .onSuccess { resep = it }
                .onFailure { errorMessage = it.message ?: "Gagal memuat detail resep." }
            isLoading = false
        }
    }

    fun toggleBookmark() {
        val current = resep ?: return
        viewModelScope.launch {
            isProcessing = true
            val result = if (current.isBookmarked) {
                repository.deleteKoleksiByResep(current.id)
            } else {
                repository.addKoleksi(current.id).map { "Disimpan ke koleksi." }
            }
            result
                .onSuccess {
                    resep = current.copy(isBookmarked = !current.isBookmarked)
                    infoMessage = if (current.isBookmarked) "Dihapus dari koleksi." else "Disimpan ke koleksi pribadi."
                }
                .onFailure { infoMessage = it.message ?: "Gagal memperbarui koleksi." }
            isProcessing = false
        }
    }

    fun submitForModeration() {
        val current = resep ?: return
        viewModelScope.launch {
            isProcessing = true
            repository.submitResep(current.id)
                .onSuccess {
                    resep = current.copy(statusPublikasi = "PENDING", catatanModerasi = null)
                    infoMessage = "Resep berhasil diajukan ke moderasi Admin."
                }
                .onFailure { infoMessage = it.message ?: "Gagal mengajukan resep." }
            isProcessing = false
        }
    }

    fun deleteCurrentResep() {
        val current = resep ?: return
        viewModelScope.launch {
            isProcessing = true
            repository.deleteResep(current.id)
                .onSuccess { deletedSuccess = true }
                .onFailure { infoMessage = it.message ?: "Gagal menghapus resep." }
            isProcessing = false
        }
    }

    fun addToMealPlan(tanggal: String, waktuMakan: String, catatan: String, onDone: () -> Unit) {
        val current = resep ?: return
        if (!Regex("""^\d{4}-\d{2}-\d{2}$""").matches(tanggal.trim())) {
            infoMessage = "Format tanggal harus YYYY-MM-DD."
            return
        }
        viewModelScope.launch {
            isProcessing = true
            repository.createMealPlan(
                MealPlanRequest(
                    resepId = current.id,
                    tanggalMasak = tanggal.trim(),
                    waktuMakan = waktuMakan,
                    catatan = catatan.trim().ifBlank { null }
                )
            )
                .onSuccess {
                    infoMessage = "Dijadwalkan ke Meal Plan ($tanggal - $waktuMakan)."
                    onDone()
                }
                .onFailure { infoMessage = it.message ?: "Gagal menambahkan ke Meal Plan." }
            isProcessing = false
        }
    }
}