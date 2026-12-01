package com.rent2ride.app.domain.repository

import com.rent2ride.app.domain.model.User
import com.rent2ride.app.util.Resource

interface AuthRepository {
    suspend fun login(email: String, password: String): Resource<User>
    suspend fun ownerLogin(email: String): Resource<User>
    suspend fun signup(fullName: String, email: String, password: String, phone: String, licenseNumber: String?): Resource<User>
    suspend fun sendOtp(phone: String): Resource<Unit>
    suspend fun verifyOtp(phone: String, otp: String): Resource<User>
    suspend fun socialLogin(provider: String, providerToken: String, providerId: String? = null, email: String? = null, fullName: String? = null, avatarUrl: String? = null): Resource<User>
    suspend fun getProfile(): Resource<User>
    suspend fun updateProfile(
        fullName: String?,
        phone: String?,
        email: String?,
        cityHub: String?,
        address: String?,
        emergencyContact: String?,
        licenseNumber: String?,
        aadhaarMasked: String? = null
    ): Resource<User>
    suspend fun uploadKycDocuments(
        collegeIdBytes: ByteArray?,
        collegeIdMime: String?,
        dlBytes: ByteArray?,
        dlMime: String?
    ): Resource<String>
    suspend fun uploadAvatar(imageBytes: ByteArray, mimeType: String): Resource<String>
    fun isLoggedIn(): Boolean
    fun isOwner(): Boolean
    fun getUserRole(): String
    fun getUserName(): String
    fun getUserEmail(): String
    fun logout()
}
