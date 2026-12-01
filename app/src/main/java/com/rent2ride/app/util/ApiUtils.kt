package com.rent2ride.app.util

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

object ImageUtils {
    /**
     * Resolves relative asset paths (e.g. `/imges/hunter_350.avif`) returned by the
     * backend against the hosted web frontend origin so Coil can load them.
     */
    fun resolveImageUrl(rawUrl: String?): String {
        if (rawUrl.isNullOrBlank()) return ""
        val trimmed = rawUrl.trim()
        return when {
            trimmed.startsWith("http://", ignoreCase = true) ||
                trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("/") -> "${Constants.FRONTEND_BASE_URL}$trimmed"
            else -> "${Constants.FRONTEND_BASE_URL}/$trimmed"
        }
    }
}

object ApiErrorParser {
    fun parse(throwable: Throwable, fallback: String = "Something went wrong"): String {
        return when (throwable) {
            is HttpException -> {
                val rawBody = try {
                    throwable.response()?.errorBody()?.string()
                } catch (_: Exception) {
                    null
                }
                val parsed = extractMessageFromJson(rawBody)
                if (!parsed.isNullOrBlank()) return parsed
                when (throwable.code()) {
                    400 -> "Invalid request. Please check your details."
                    401 -> "Please sign in to continue."
                    403 -> "You don't have permission for this action."
                    404 -> "Requested item not found."
                    409 -> "Conflict: this slot or item already exists."
                    in 500..599 -> "Server is warming up or busy. Please try again in a moment."
                    else -> fallback
                }
            }
            is SocketTimeoutException -> "Server took too long to respond (Render cold start). Please retry."
            is IOException -> "Network error. Please check your internet connection."
            else -> throwable.localizedMessage?.takeIf { it.isNotBlank() } ?: fallback
        }
    }

    private fun extractMessageFromJson(json: String?): String? {
        if (json.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(json)
            obj.optString("message").takeIf { it.isNotBlank() }
                ?: obj.optString("error").takeIf { it.isNotBlank() }
                ?: obj.optString("detail").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            json.takeIf { it.length < 180 && !it.trim().startsWith("<") }
        }
    }
}
