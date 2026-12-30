package com.sisarasa.app.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val code: String? = null,
    val data: T? = null
)

// --- Auth & User ---
data class UserDto(
    val id: Int,
    val nama: String,
    val email: String? = null,
    val role: String,
    val bio: String? = null,
    @SerializedName("created_at") val createdAt: String? = null
)

data class AuthData(
    val user: UserDto,
    val accessToken: String,
    val refreshToken: String
)

data class TokenPair(
    val accessToken: String,
    val refreshToken: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    val bio: String? = null
)

data class RefreshRequest(
    val refreshToken: String
)

data class UpdateProfileRequest(
    val nama: String,
    val bio: String? = null
)

// --- Resep & Bahan ---
data class BahanDto(
    val id: Int? = null,
    @SerializedName("resep_id") val resepId: Int? = null,
    @SerializedName("nama_bahan") val namaBahan: String,
    val jumlah: String,
    val satuan: String,
    @SerializedName("is_bahan_utama") val isBahanUtama: Boolean = false
)

data class ResepDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    val penulis: String? = null,
    @SerializedName("email_penulis") val emailPenulis: String? = null,
    val judul: String,
    val deskripsi: String,
    val porsi: Int,
    @SerializedName("waktu_masak_menit") val waktuMasakMenit: Int,
    @SerializedName("langkah_masak") val langkahMasak: String,
    @SerializedName("status_publikasi") val statusPublikasi: String,
    @SerializedName("catatan_moderasi") val catatanModerasi: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("is_bookmarked") val isBookmarked: Boolean = false,
    val bahan: List<BahanDto> = emptyList()
)

data class BahanRequest(
    @SerializedName("nama_bahan") val namaBahan: String,
    val jumlah: String,
    val satuan: String,
    @SerializedName("is_bahan_utama") val isBahanUtama: Boolean = false
)

data class ResepRequest(
    val judul: String,
    val deskripsi: String,
    val porsi: Int,
    @SerializedName("waktu_masak_menit") val waktuMasakMenit: Int,
    @SerializedName("langkah_masak") val langkahMasak: String,
    @SerializedName("status_publikasi") val statusPublikasi: String,
    val bahan: List<BahanRequest>
)

data class SubmitResepData(
    val id: Int,
    @SerializedName("status_publikasi") val statusPublikasi: String
)

// --- Admin ---
data class AdminResepCount(
    @SerializedName("PRIVATE") val privateCount: Int = 0,
    @SerializedName("PENDING") val pendingCount: Int = 0,
    @SerializedName("APPROVED") val approvedCount: Int = 0,
    @SerializedName("REJECTED") val rejectedCount: Int = 0
)

data class AdminStatsDto(
    @SerializedName("total_users") val totalUsers: Int = 0,
    val resep: AdminResepCount = AdminResepCount()
)

data class ModerasiRequest(
    @SerializedName("status_publikasi") val statusPublikasi: String,
    @SerializedName("catatan_moderasi") val catatanModerasi: String
)

data class ModerasiResultDto(
    val id: Int,
    @SerializedName("status_publikasi") val statusPublikasi: String,
    @SerializedName("catatan_moderasi") val catatanModerasi: String? = null
)

// --- Meal Plan & Grocery Export ---
data class MealPlanDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("resep_id") val resepId: Int,
    @SerializedName("tanggal_masak") val tanggalMasak: String,
    @SerializedName("waktu_makan") val waktuMakan: String,
    val catatan: String? = null,
    @SerializedName("judul_resep") val judulResep: String,
    val porsi: Int,
    @SerializedName("waktu_masak_menit") val waktuMasakMenit: Int,
    @SerializedName("status_publikasi") val statusPublikasi: String
)

data class MealPlanRequest(
    @SerializedName("resep_id") val resepId: Int,
    @SerializedName("tanggal_masak") val tanggalMasak: String,
    @SerializedName("waktu_makan") val waktuMakan: String,
    val catatan: String? = null
)

data class GroceryItemDto(
    @SerializedName("nama_bahan") val namaBahan: String,
    @SerializedName("total_jumlah") val totalJumlah: String,
    val satuan: String,
    @SerializedName("digunakan_di") val digunakanDi: List<String> = emptyList()
)

data class GroceryExportDto(
    val rentang: String,
    @SerializedName("total_jadwal") val totalJadwal: Int,
    @SerializedName("total_item_bahan") val totalItemBahan: Int,
    @SerializedName("daftar_belanja") val daftarBelanja: List<GroceryItemDto> = emptyList(),
    @SerializedName("text_content") val textContent: String = ""
)

// --- Koleksi Pribadi ---
data class KoleksiDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("resep_id") val resepId: Int,
    @SerializedName("catatan_pribadi") val catatanPribadi: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    val judul: String,
    val deskripsi: String,
    val porsi: Int,
    @SerializedName("waktu_masak_menit") val waktuMasakMenit: Int,
    @SerializedName("status_publikasi") val statusPublikasi: String,
    val penulis: String,
    val bahan: List<BahanDto> = emptyList()
)

data class AddKoleksiRequest(
    @SerializedName("resep_id") val resepId: Int,
    @SerializedName("catatan_pribadi") val catatanPribadi: String? = null
)

data class UpdateKoleksiRequest(
    @SerializedName("catatan_pribadi") val catatanPribadi: String? = null
)

data class KoleksiResultDto(
    val id: Int,
    @SerializedName("user_id") val userId: Int? = null,
    @SerializedName("resep_id") val resepId: Int? = null,
    @SerializedName("catatan_pribadi") val catatanPribadi: String? = null
)