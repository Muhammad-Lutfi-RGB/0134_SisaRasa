package com.sisarasa.app.data.network

import com.sisarasa.app.data.local.TokenManager
import com.sisarasa.app.data.model.RefreshRequest
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: RefreshApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        val path = response.request.url.encodedPath
        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return null
        }

        if (responseCount(response) >= 2) {
            tokenManager.clearSession()
            return null
        }

        synchronized(this) {
            val requestToken = response.request.header("Authorization")
                ?.removePrefix("Bearer ")
                ?.trim()
            val currentToken = tokenManager.getAccessToken()

            // Jika request paralel lain sudah memperbarui token, pakai token terbaru
            if (!currentToken.isNullOrBlank() && currentToken != requestToken) {
                return response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .build()
            }

            val refreshToken = tokenManager.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                tokenManager.clearSession()
                return null
            }

            return try {
                val refreshResponse = refreshApi.refreshTokenSync(RefreshRequest(refreshToken)).execute()
                val newPair = refreshResponse.body()?.data
                if (refreshResponse.isSuccessful && newPair != null) {
                    tokenManager.saveTokens(newPair)
                    response.request.newBuilder()
                        .header("Authorization", "Bearer ${newPair.accessToken}")
                        .build()
                } else {
                    tokenManager.clearSession()
                    null
                }
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}