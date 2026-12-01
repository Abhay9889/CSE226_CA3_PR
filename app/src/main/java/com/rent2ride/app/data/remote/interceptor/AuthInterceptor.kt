package com.rent2ride.app.data.remote.interceptor

import com.rent2ride.app.data.local.TokenManager
import com.rent2ride.app.util.Constants
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    private val refreshClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val token = tokenManager.getAccessToken()
        val hadAuth = !token.isNullOrBlank() && !originalRequest.url.encodedPath.contains("/auth/")

        val request = if (hadAuth) {
            originalRequest.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            originalRequest
        }

        val response = chain.proceed(request)

        // Only try refresh or clear session if we actually sent a token and it was rejected
        if (response.code == 401 && hadAuth) {
            val newAccessToken = synchronized(this) {
                val latestToken = tokenManager.getAccessToken()
                if (latestToken != null && latestToken != token) {
                    latestToken
                } else {
                    tryRefreshToken()
                }
            }

            if (!newAccessToken.isNullOrBlank()) {
                response.close()
                val retried = originalRequest.newBuilder()
                    .header("Authorization", "Bearer $newAccessToken")
                    .build()
                return chain.proceed(retried)
            } else {
                tokenManager.clearAll()
            }
        }

        return response
    }

    private fun tryRefreshToken(): String? {
        val refreshToken = tokenManager.getRefreshToken() ?: return null
        return try {
            val payload = JSONObject().put("refreshToken", refreshToken).toString()
            val body = payload.toRequestBody("application/json".toMediaType())
            val req = Request.Builder()
                .url("${Constants.BASE_URL}api/v1/auth/refresh-token")
                .post(body)
                .build()
            refreshClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return null
                val json = JSONObject(resp.body?.string() ?: return null)
                val access = json.optString("accessToken")
                val refresh = json.optString("refreshToken").ifBlank { refreshToken }
                if (access.isNotBlank()) {
                    tokenManager.saveTokens(access, refresh)
                    access
                } else {
                    null
                }
            }
        } catch (_: Exception) {
            null
        }
    }
}
