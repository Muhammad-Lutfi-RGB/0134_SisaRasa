package com.sisarasa.app.data.network

import com.sisarasa.app.data.model.*
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.*

interface RefreshApiService {
    @POST("auth/refresh")
    fun refreshTokenSync(@Body request: RefreshRequest): Call<ApiResponse<TokenPair>>
}

interface ApiService {
    // Auth
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<AuthData>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<AuthData>>

    @GET("auth/me")
    suspend fun getAuthMe(): Response<ApiResponse<UserDto>>

    // Users
    @GET("users/me")
    suspend fun getMyProfile(): Response<ApiResponse<UserDto>>

    @PUT("users/me")
    suspend fun updateMyProfile(@Body request: UpdateProfileRequest): Response<ApiResponse<UserDto>>

    @GET("users")
    suspend fun getAllUsers(): Response<ApiResponse<List<UserDto>>>

    // Resep
    @GET("resep")
    suspend fun getPublicResep(@Query("q") query: String? = null): Response<ApiResponse<List<ResepDto>>>

    @GET("resep/mine")
    suspend fun getMyResep(@Query("status") status: String? = null): Response<ApiResponse<List<ResepDto>>>

    @GET("resep/{id}")
    suspend fun getResepById(@Path("id") id: Int): Response<ApiResponse<ResepDto>>

    @POST("resep")
    suspend fun createResep(@Body request: ResepRequest): Response<ApiResponse<ResepDto>>

    @PUT("resep/{id}")
    suspend fun updateResep(@Path("id") id: Int, @Body request: ResepRequest): Response<ApiResponse<ResepDto>>

    @PATCH("resep/{id}/submit")
    suspend fun submitResep(@Path("id") id: Int): Response<ApiResponse<SubmitResepData>>

    @DELETE("resep/{id}")
    suspend fun deleteResep(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Admin
    @GET("admin/stats")
    suspend fun getAdminStats(): Response<ApiResponse<AdminStatsDto>>

    @GET("admin/resep")
    suspend fun getAdminResep(
        @Query("status") status: String? = null,
        @Query("q") query: String? = null
    ): Response<ApiResponse<List<ResepDto>>>

    @PATCH("admin/resep/{id}/moderasi")
    suspend fun moderateResep(
        @Path("id") id: Int,
        @Body request: ModerasiRequest
    ): Response<ApiResponse<ModerasiResultDto>>

    // Meal Plan
    @GET("mealplan")
    suspend fun getMealPlans(
        @Query("start") start: String? = null,
        @Query("end") end: String? = null
    ): Response<ApiResponse<List<MealPlanDto>>>

    @GET("mealplan/export")
    suspend fun exportGroceryList(
        @Query("start") start: String? = null,
        @Query("end") end: String? = null
    ): Response<ApiResponse<GroceryExportDto>>

    @POST("mealplan")
    suspend fun createMealPlan(@Body request: MealPlanRequest): Response<ApiResponse<MealPlanDto>>

    @PUT("mealplan/{id}")
    suspend fun updateMealPlan(
        @Path("id") id: Int,
        @Body request: MealPlanRequest
    ): Response<ApiResponse<MealPlanDto>>

    @DELETE("mealplan/{id}")
    suspend fun deleteMealPlan(@Path("id") id: Int): Response<ApiResponse<Unit>>

    // Koleksi
    @GET("koleksi")
    suspend fun getKoleksi(): Response<ApiResponse<List<KoleksiDto>>>

    @POST("koleksi")
    suspend fun addKoleksi(@Body request: AddKoleksiRequest): Response<ApiResponse<KoleksiResultDto>>

    @PUT("koleksi/{id}")
    suspend fun updateKoleksi(
        @Path("id") id: Int,
        @Body request: UpdateKoleksiRequest
    ): Response<ApiResponse<KoleksiResultDto>>

    @DELETE("koleksi/{id}")
    suspend fun deleteKoleksi(@Path("id") id: Int): Response<ApiResponse<Unit>>

    @DELETE("koleksi/resep/{resepId}")
    suspend fun deleteKoleksiByResep(@Path("resepId") resepId: Int): Response<ApiResponse<Unit>>
}