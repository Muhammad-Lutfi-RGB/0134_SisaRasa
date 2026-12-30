package com.sisarasa.app.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisarasa.app.data.model.BahanRequest
import com.sisarasa.app.data.model.ResepRequest
import com.sisarasa.app.data.repository.SisaRasaRepository
import kotlinx.coroutines.launch

data class BahanFormRow(
    val rowId: Long,
    val namaBahan: String = "",
    val jumlah: String = "",
    val satuan: String = "",
    val isBahanUtama: Boolean = false
)

class ResepFormViewModel(private val repository: SisaRasaRepository) : ViewModel() {
    private var nextRowId = 1L
    private var initializedForId: Int? = null

    var editingResepId by mutableStateOf(-1)
        private set

    var judul by mutableStateOf("")
    var deskripsi by mutableStateOf("")
    var porsi by mutableStateOf("1")
    var waktuMasak by mutableStateOf("15")
    var langkahMasak by mutableStateOf("")

    var bahanRows by mutableStateOf(listOf(BahanFormRow(rowId = nextRowId++, isBahanUtama = true)))
        private set

    var isLoading by mutableStateOf(false)
        private set

    var isSaving by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var savedResepId by mutableStateOf<Int?>(null)
        private set

    fun clearError() {
        errorMessage = null
    }

    fun initForm(resepId: Int) {
        if (initializedForId == resepId) return
        initializedForId = resepId
        editingResepId = resepId

        if (resepId <= 0) {
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            repository.getResepById(resepId)
                .onSuccess { r ->
                    judul = r.judul
                    deskripsi = r.deskripsi
                    porsi = r.porsi.toString()
                    waktuMasak = r.waktuMasakMenit.toString()
                    langkahMasak = r.langkahMasak
                    bahanRows = if (r.bahan.isNotEmpty()) {
                        r.bahan.map { b ->
                            BahanFormRow(
                                rowId = nextRowId++,
                                namaBahan = b.namaBahan,
                                jumlah = b.jumlah,
                                satuan = b.satuan,
                                isBahanUtama = b.isBahanUtama
                            )
                        }
                    } else {
                        listOf(BahanFormRow(rowId = nextRowId++, isBahanUtama = true))
                    }
                }
                .onFailure { errorMessage = it.message ?: "Gagal memuat data resep." }
            isLoading = false
        }
    }

    fun addBahanRow() {
        bahanRows = bahanRows + BahanFormRow(rowId = nextRowId++)
    }

    fun removeBahanRow(rowId: Long) {
        if (bahanRows.size <= 1) return
        bahanRows = bahanRows.filterNot { it.rowId == rowId }
    }

    fun updateBahanRow(rowId: Long, transform: (BahanFormRow) -> BahanFormRow) {
        bahanRows = bahanRows.map { if (it.rowId == rowId) transform(it) else it }
    }

    fun saveResep(targetStatus: String) {
        val parsedPorsi = porsi.trim().toIntOrNull()
        val parsedWaktu = waktuMasak.trim().toIntOrNull()

        if (judul.isBlank() || deskripsi.isBlank() || langkahMasak.isBlank()) {
            errorMessage = "Judul, deskripsi, dan langkah memasak wajib diisi."
            return
        }
        if (parsedPorsi == null || parsedPorsi <= 0) {
            errorMessage = "Porsi harus berupa angka bulat lebih dari 0."
            return
        }
        if (parsedWaktu == null || parsedWaktu <= 0) {
            errorMessage = "Waktu masak (menit) harus angka bulat lebih dari 0."
            return
        }

        val validBahan = bahanRows.mapNotNull { row ->
            if (row.namaBahan.isBlank() && row.jumlah.isBlank() && row.satuan.isBlank()) null
            else row
        }
        if (validBahan.isEmpty()) {
            errorMessage = "Tambahkan minimal 1 bahan lengkap."
            return
        }
        validBahan.forEachIndexed { idx, row ->
            if (row.namaBahan.isBlank() || row.jumlah.isBlank() || row.satuan.isBlank()) {
                errorMessage = "Data bahan ke-${idx + 1} belum lengkap (nama, jumlah, satuan wajib diisi)."
                return
            }
        }

        val request = ResepRequest(
            judul = judul.trim(),
            deskripsi = deskripsi.trim(),
            porsi = parsedPorsi,
            waktuMasakMenit = parsedWaktu,
            langkahMasak = langkahMasak.trim(),
            statusPublikasi = targetStatus,
            bahan = validBahan.map {
                BahanRequest(
                    namaBahan = it.namaBahan.trim(),
                    jumlah = it.jumlah.trim(),
                    satuan = it.satuan.trim(),
                    isBahanUtama = it.isBahanUtama
                )
            }
        )

        viewModelScope.launch {
            isSaving = true
            errorMessage = null
            val result = if (editingResepId > 0) {
                repository.updateResep(editingResepId, request)
            } else {
                repository.createResep(request)
            }
            result
                .onSuccess { savedResepId = it.id }
                .onFailure { errorMessage = it.message ?: "Gagal menyimpan resep." }
            isSaving = false
        }
    }
}