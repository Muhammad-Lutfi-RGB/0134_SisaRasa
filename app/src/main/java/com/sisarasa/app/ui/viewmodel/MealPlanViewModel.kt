package com.sisarasa.app.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisarasa.app.data.model.GroceryExportDto
import com.sisarasa.app.data.model.MealPlanDto
import com.sisarasa.app.data.model.MealPlanRequest
import com.sisarasa.app.data.model.ResepDto
import com.sisarasa.app.data.repository.SisaRasaRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MealPlanViewModel(private val repository: SisaRasaRepository) : ViewModel() {
    private val dateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")
    private val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    var startDate by mutableStateOf(dateOffset(0))
        private set

    var endDate by mutableStateOf(dateOffset(6))
        private set

    var mealPlans by mutableStateOf<List<MealPlanDto>>(emptyList())
        private set

    var availableResep by mutableStateOf<List<ResepDto>>(emptyList())
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isExporting by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var infoMessage by mutableStateOf<String?>(null)
        private set

    // State preview file .txt (dari API export maupun pembacaan file lokal)
    var previewTitle by mutableStateOf<String?>(null)
        private set
    var previewText by mutableStateOf("")
        private set
    var previewMeta by mutableStateOf<String?>(null)
        private set
    var lastExportDto by mutableStateOf<GroceryExportDto?>(null)
        private set
    var savedFilePath by mutableStateOf<String?>(null)
        private set

    init {
        loadAll()
    }

    fun dateOffset(daysFromToday: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysFromToday)
        return formatter.format(cal.time)
    }

    fun onStartDateChange(value: String) {
        startDate = value
    }

    fun onEndDateChange(value: String) {
        endDate = value
    }

    fun clearDateFilter() {
        startDate = ""
        endDate = ""
        loadMealPlans()
    }

    fun clearInfo() {
        infoMessage = null
    }

    fun closePreview() {
        previewTitle = null
    }

    fun setInfo(message: String) {
        infoMessage = message
    }

    fun loadAll() {
        loadMealPlans()
        loadSelectableResep()
    }

    fun loadMealPlans() {
        val s = startDate.trim()
        val e = endDate.trim()
        if (s.isNotEmpty() && !dateRegex.matches(s)) {
            infoMessage = "Format tanggal mulai harus YYYY-MM-DD."
            return
        }
        if (e.isNotEmpty() && !dateRegex.matches(e)) {
            infoMessage = "Format tanggal akhir harus YYYY-MM-DD."
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.getMealPlans(s.ifBlank { null }, e.ifBlank { null })
                .onSuccess { mealPlans = it }
                .onFailure { errorMessage = it.message ?: "Gagal memuat jadwal Meal Plan." }
            isLoading = false
        }
    }

    private fun loadSelectableResep() {
        viewModelScope.launch {
            val publicDeferred = async { repository.getPublicResep() }
            val mineDeferred = async { repository.getMyResep() }
            val publicList = publicDeferred.await().getOrDefault(emptyList())
            val mineList = mineDeferred.await().getOrDefault(emptyList())
            availableResep = (publicList + mineList).distinctBy { it.id }.sortedBy { it.judul.lowercase() }
        }
    }

    fun saveMealPlan(
        editId: Int?,
        resepId: Int,
        tanggal: String,
        waktuMakan: String,
        catatan: String,
        onDone: () -> Unit
    ) {
        if (resepId <= 0) {
            infoMessage = "Pilih resep terlebih dahulu."
            return
        }
        if (!dateRegex.matches(tanggal.trim())) {
            infoMessage = "Format tanggal harus YYYY-MM-DD."
            return
        }

        val req = MealPlanRequest(
            resepId = resepId,
            tanggalMasak = tanggal.trim(),
            waktuMakan = waktuMakan,
            catatan = catatan.trim().ifBlank { null }
        )

        viewModelScope.launch {
            val result = if (editId != null && editId > 0) {
                repository.updateMealPlan(editId, req)
            } else {
                repository.createMealPlan(req)
            }
            result
                .onSuccess {
                    infoMessage = if (editId != null && editId > 0) {
                        "Jadwal makan diperbarui."
                    } else {
                        "Jadwal makan ditambahkan."
                    }
                    loadMealPlans()
                    onDone()
                }
                .onFailure { infoMessage = it.message ?: "Gagal menyimpan jadwal makan." }
        }
    }

    fun deleteMealPlan(id: Int) {
        viewModelScope.launch {
            repository.deleteMealPlan(id)
                .onSuccess {
                    infoMessage = "Jadwal makan dihapus."
                    loadMealPlans()
                }
                .onFailure { infoMessage = it.message ?: "Gagal menghapus jadwal makan." }
        }
    }

    fun exportGroceryAndSaveLocal(context: Context) {
        val s = startDate.trim()
        val e = endDate.trim()
        if (s.isNotEmpty() && !dateRegex.matches(s)) {
            infoMessage = "Format tanggal mulai harus YYYY-MM-DD."
            return
        }
        if (e.isNotEmpty() && !dateRegex.matches(e)) {
            infoMessage = "Format tanggal akhir harus YYYY-MM-DD."
            return
        }

        viewModelScope.launch {
            isExporting = true
            repository.exportGroceryList(s.ifBlank { null }, e.ifBlank { null })
                .onSuccess { dto ->
                    lastExportDto = dto
                    val file = File(context.filesDir, LOCAL_TXT_FILENAME)
                    file.writeText(dto.textContent, Charsets.UTF_8)
                    savedFilePath = file.absolutePath

                    previewTitle = "Ekspor Daftar Belanja (.txt)"
                    previewText = dto.textContent
                    previewMeta = "Periode: ${dto.rentang} • ${dto.totalJadwal} jadwal • ${dto.totalItemBahan} bahan\nTersimpan lokal: ${file.name}"
                    infoMessage = "File ${file.name} berhasil dibuat dan disimpan."
                }
                .onFailure {
                    infoMessage = it.message ?: "Gagal mengekspor daftar belanja."
                }
            isExporting = false
        }
    }

    fun readSavedLocalTxt(context: Context) {
        val file = File(context.filesDir, LOCAL_TXT_FILENAME)
        if (!file.exists()) {
            infoMessage = "Belum ada file .txt tersimpan. Tekan \"Export .txt\" dulu."
            return
        }
        try {
            val content = file.readText(Charsets.UTF_8)
            val updatedAt = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
                .format(Date(file.lastModified()))
            savedFilePath = file.absolutePath
            lastExportDto = null
            previewTitle = "Baca File Lokal (.txt)"
            previewText = content
            previewMeta = "File: ${file.name} • Diperbarui: $updatedAt"
        } catch (e: Exception) {
            infoMessage = "Gagal membaca file lokal: ${e.localizedMessage}"
        }
    }

    companion object {
        const val LOCAL_TXT_FILENAME = "grocery-list-sisarasa.txt"
    }
}