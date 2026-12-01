package com.rent2ride.app.data.local

import android.content.Context
import android.content.SharedPreferences
import com.rent2ride.app.util.Constants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("rent2ride_prefs", Context.MODE_PRIVATE)

    fun saveTokens(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(Constants.TOKEN_KEY, accessToken)
            .putString(Constants.REFRESH_TOKEN_KEY, refreshToken)
            .apply()
    }

    fun getAccessToken(): String? = prefs.getString(Constants.TOKEN_KEY, null)

    fun getRefreshToken(): String? = prefs.getString(Constants.REFRESH_TOKEN_KEY, null)

    fun saveUserInfo(id: String, name: String, email: String, role: String) {
        prefs.edit()
            .putString(Constants.USER_ID_KEY, id)
            .putString(Constants.USER_NAME_KEY, name)
            .putString(Constants.USER_EMAIL_KEY, email)
            .putString(Constants.USER_ROLE_KEY, role)
            .apply()
    }

    fun getUserName(): String = prefs.getString(Constants.USER_NAME_KEY, "") ?: ""
    fun getUserEmail(): String = prefs.getString(Constants.USER_EMAIL_KEY, "") ?: ""
    fun getUserRole(): String = prefs.getString(Constants.USER_ROLE_KEY, "ROLE_RIDER") ?: "ROLE_RIDER"
    fun getUserId(): String = prefs.getString(Constants.USER_ID_KEY, "") ?: ""

    fun isLoggedIn(): Boolean = !getAccessToken().isNullOrBlank()

    fun isOwner(): Boolean = getUserRole() == "ROLE_OWNER"

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
