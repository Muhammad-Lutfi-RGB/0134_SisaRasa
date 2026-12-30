package com.sisarasa.app.data.repository

import com.google.gson.Gson
import com.sisarasa.app.data.local.TokenManager
import com.sisarasa.app.data.model.*
import com.sisarasa.app.data.network.ApiService
import kotlinx.coroutines.flow.StateFlow
import retrofit2.Response

class SisaRasaRepository(
    private val api: ApiService,
    private val tokenManager: TokenManager
) {
    private val gson = Gson()

    val currentUser: StateFlow<UserDto?> = tokenManager.currentUser

    private suspend fun <T> safeCall(call: suspend () -> Response<ApiResponse<T>>): Result<T> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                val body = response.body()
                if (body != null && body.success && body.data != null) {
                    Result.success(body.data)
                } else {
                    Result.failure(Exception(body?.message ?: "Data respons kosong."))
                }
            } else {
                val msg = extractErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server."))
        }
    }

    private suspend fun safeUnitCall(call: suspend () -> Response<ApiResponse<Unit>>): Result<String> {
        return try {
            val response = call()
            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Berhasil.")
            } else {
                val msg = extractErrorMessage(response.errorBody()?.string(), response.code())
                Result.failure(Exception(msg))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.localizedMessage ?: "Gagal terhubung ke server."))
        }
    }

    private fun extractErrorMessage(raw: String?, statusCode: Int): String {
        if (!raw.isNullOrBlank()) {
            try {
                val parsed = gson.fromJson(raw, ApiResponse::class.java)
                if (!parsed?.message.isNullOrBlank()) return parsed.message!!
            } catch (_: Exception) { }
        }
        return "Terjadi kesalahan (HTTP $statusCode)."
    }

    // Auth
    suspend fun login(email: String, password: String): Result<AuthData> {
        return safeCall { api.login(LoginRequest(email.trim(), password)) }
            .onSuccess { tokenManager.saveAuthSession(it) }
    }

    suspend fun register(nama: String, email: String, password: String, bio: String?): Result<AuthData> {
        return safeCall {
            api.register(RegisterRequest(nama.trim(), email.trim(), password, bio?.trim().orEmpty().ifBlank { null }))
        }.onSuccess { tokenManager.saveAuthSession(it) }
    }

    fun logout() {
        tokenManager.clearSession()
    }

    // Profile & Users
    suspend fun refreshProfile(): Result<UserDto> {
        return safeCall { api.getMyProfile() }
            .onSuccess { tokenManager.updateUser(it) }
    }

    suspend fun updateProfile(nama: String, bio: String?): Result<UserDto> {
        return safeCall { api.updateMyProfile(UpdateProfileRequest(nama.trim(), bio?.trim())) }
            .onSuccess { tokenManager.updateUser(it) }
    }

    suspend fun getAllUsers(): Result<List<UserDto>> = safeCall { api.getAllUsers() }

    // Resep
    suspend fun getPublicResep(query: String? = null): Result<List<ResepDto>> =
        safeCall { api.getPublicResep(query?.trim()?.ifBlank { null }) }

    suspend fun getMyResep(status: String? = null): Result<List<ResepDto>> =
        safeCall { api.getMyResep(status?.ifBlank { null }) }

    suspend fun getResepById(id: Int): Result<ResepDto> =
        safeCall { api.getResepById(id) }

    suspend fun createResep(request: ResepRequest): Result<ResepDto> =
        safeCall { api.createResep(request) }

    suspend fun updateResep(id: Int, request: ResepRequest): Result<ResepDto> =
        safeCall { api.updateResep(id, request) }

    suspend fun submitResep(id: Int): Result<SubmitResepData> =
        safeCall { api.submitResep(id) }

    suspend fun deleteResep(id: Int): Result<String> =
        safeUnitCall { api.deleteResep(id) }

    // Admin
    suspend fun getAdminStats(): Result<AdminStatsDto> =
        safeCall { api.getAdminStats() }

    suspend fun getAdminResep(status: String? = null, query: String? = null): Result<List<ResepDto>> =
        safeCall { api.getAdminResep(status?.ifBlank { null }, query?.trim()?.ifBlank { null }) }

    suspend fun moderateResep(id: Int, statusPublikasi: String, catatan: String): Result<ModerasiResultDto> =
        safeCall { api.moderateResep(id, ModerasiRequest(statusPublikasi, catatan.trim())) }

    // Meal Plan
    suspend fun getMealPlans(start: String? = null, end: String? = null): Result<List<MealPlanDto>> =
        safeCall { api.getMealPlans(start?.ifBlank { null }, end?.ifBlank { null }) }

    suspend fun exportGroceryList(start: String? = null, end: String? = null): Result<GroceryExportDto> =
        safeCall { api.exportGroceryList(start?.ifBlank { null }, end?.ifBlank { null }) }

    suspend fun createMealPlan(request: MealPlanRequest): Result<MealPlanDto> =
        safeCall { api.createMealPlan(request) }

    suspend fun updateMealPlan(id: Int, request: MealPlanRequest): Result<MealPlanDto> =
        safeCall { api.updateMealPlan(id, request) }

    suspend fun deleteMealPlan(id: Int): Result<String> =
        safeUnitCall { api.deleteMealPlan(id) }

    // Koleksi
    suspend fun getKoleksi(): Result<List<KoleksiDto>> =
        safeCall { api.getKoleksi() }

    suspend fun addKoleksi(resepId: Int, catatan: String? = null): Result<KoleksiResultDto> =
        safeCall { api.addKoleksi(AddKoleksiRequest(resepId, catatan?.trim())) }

    suspend fun updateKoleksi(id: Int, catatan: String?): Result<KoleksiResultDto> =
        safeCall { api.updateKoleksi(id, UpdateKoleksiRequest(catatan?.trim())) }

    suspend fun deleteKoleksi(id: Int): Result<String> =
        safeUnitCall { api.deleteKoleksi(id) }

    suspend fun deleteKoleksiByResep(resepId: Int): Result<String> =
        safeUnitCall { api.deleteKoleksiByResep(resepId) }
}