package com.sisarasa.app.di

import android.content.Context
import com.sisarasa.app.data.local.TokenManager
import com.sisarasa.app.data.network.ApiService
import com.sisarasa.app.data.network.AuthInterceptor
import com.sisarasa.app.data.network.RefreshApiService
import com.sisarasa.app.data.network.TokenAuthenticator
import com.sisarasa.app.data.repository.SisaRasaRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface AppContainer {
    val tokenManager: TokenManager
    val repository: SisaRasaRepository
}

class ContainerApp(context: Context) : AppContainer {

    companion object {
        // 10.0.2.2 mengarah ke localhost komputer dari Emulator Android
        // Jika pakai HP fisik satu Wi-Fi, ganti ke http://IPv4-laptop:3000/api/
        private const val BASE_URL = "http://127.0.0.1:3000/api/"
    }

    override val tokenManager: TokenManager = TokenManager(context.applicationContext)

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val refreshClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val refreshApi: RefreshApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(refreshClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(RefreshApiService::class.java)

    private val apiClient = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor(tokenManager))
        .authenticator(TokenAuthenticator(tokenManager, refreshApi))
        .addInterceptor(loggingInterceptor)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val apiService: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(apiClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)

    override val repository: SisaRasaRepository = SisaRasaRepository(apiService, tokenManager)
}