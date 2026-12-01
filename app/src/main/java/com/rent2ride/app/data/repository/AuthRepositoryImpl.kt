package com.rent2ride.app.data.repository

import com.rent2ride.app.data.local.TokenManager
import com.rent2ride.app.data.remote.api.AuthApi
import com.rent2ride.app.data.remote.dto.*
import com.rent2ride.app.domain.model.User
import com.rent2ride.app.domain.repository.AuthRepository
import com.rent2ride.app.util.ApiErrorParser
import com.rent2ride.app.util.Resource
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val tokenManager: TokenManager
) : AuthRepository {

    private fun saveSession(response: AuthResponse): User {
        tokenManager.saveTokens(response.accessToken, response.refreshToken)
        val user = response.user.toUser()
        tokenManager.saveUserInfo(
            user.id,
            user.fullName,
            user.email,
            user.roles.firstOrNull() ?: "ROLE_RIDER"
        )
        return user
    }

    override suspend fun login(email: String, password: String): Resource<User> {
        return try {
            Resource.Success(saveSession(api.login(LoginRequest(email.trim().lowercase(), password))))
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Login failed"))
        }
    }

    override suspend fun ownerLogin(email: String): Resource<User> {
        return try {
            Resource.Success(saveSession(api.ownerLogin(OwnerLoginRequest(email.trim().lowercase()))))
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Owner login failed"))
        }
    }

    override suspend fun signup(
        fullName: String,
        email: String,
        password: String,
        phone: String,
        licenseNumber: String?
    ): Resource<User> {
        return try {
            Resource.Success(saveSession(api.signup(SignupRequest(email.trim().lowercase(), password, fullName.trim(), phone.replace(Regex("\\D"), "").takeLast(10), licenseNumber?.trim()?.uppercase()))))
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Registration failed"))
        }
    }

    override suspend fun sendOtp(phone: String): Resource<Unit> {
        return try {
            api.sendOtp(OtpSendRequest(phone))
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to send OTP"))
        }
    }

    override suspend fun verifyOtp(phone: String, otp: String): Resource<User> {
        return try {
            Resource.Success(saveSession(api.verifyOtp(OtpVerifyRequest(phone, otp))))
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Invalid OTP"))
        }
    }

    override suspend fun socialLogin(provider: String, providerToken: String, providerId: String?, email: String?, fullName: String?, avatarUrl: String?): Resource<User> {
        return try {
            Resource.Success(saveSession(api.socialLogin(SocialLoginRequest(provider, email, fullName, avatarUrl, null, providerToken, providerId))))
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Social login failed"))
        }
    }

    override suspend fun getProfile(): Resource<User> {
        return try {
            val profile = api.getProfile()
            val user = profile.toUser()
            tokenManager.saveUserInfo(
                user.id,
                user.fullName,
                user.email,
                user.roles.firstOrNull() ?: "ROLE_RIDER"
            )
            Resource.Success(user)
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load profile"))
        }
    }

    override suspend fun updateProfile(
        fullName: String?,
        phone: String?,
        email: String?,
        cityHub: String?,
        address: String?,
        emergencyContact: String?,
        licenseNumber: String?,
        aadhaarMasked: String?
    ): Resource<User> {
        return try {
            val profile = api.updateProfile(
                UpdateProfileRequest(
                    fullName = fullName,
                    dob = null,
                    phone = phone,
                    email = email?.trim()?.lowercase(),
                    cityHub = cityHub,
                    address = address,
                    emergencyContact = emergencyContact,
                    licenseNumber = licenseNumber,
                    aadhaarMasked = aadhaarMasked
                )
            )
            val user = profile.toUser()
            tokenManager.saveUserInfo(user.id, user.fullName, user.email, user.roles.firstOrNull() ?: "ROLE_RIDER")
            Resource.Success(user)
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to update profile"))
        }
    }

    override suspend fun uploadKycDocuments(
        collegeIdBytes: ByteArray?,
        collegeIdMime: String?,
        dlBytes: ByteArray?,
        dlMime: String?
    ): Resource<String> {
        return try {
            val collegePart = collegeIdBytes?.let {
                val rb = it.toRequestBody((collegeIdMime ?: "image/jpeg").toMediaTypeOrNull())
                MultipartBody.Part.createFormData("collegeIdImage", "college_id.jpg", rb)
            }
            val dlPart = dlBytes?.let {
                val rb = it.toRequestBody((dlMime ?: "image/jpeg").toMediaTypeOrNull())
                MultipartBody.Part.createFormData("dlPhoto", "dl_photo.jpg", rb)
            }
            val res = api.uploadKycDocuments(collegePart, dlPart)
            Resource.Success(res.message ?: "KYC documents uploaded successfully")
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to upload KYC documents"))
        }
    }

    override suspend fun uploadAvatar(imageBytes: ByteArray, mimeType: String): Resource<String> {
        return try {
            val rb = imageBytes.toRequestBody(mimeType.toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("file", "avatar.jpg", rb)
            val res = api.uploadAvatar(part)
            Resource.Success(res.avatarUrl ?: "")
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to upload avatar"))
        }
    }

    override fun isLoggedIn(): Boolean = tokenManager.isLoggedIn()
    override fun isOwner(): Boolean = tokenManager.isOwner()
    override fun getUserRole(): String = tokenManager.getUserRole()
    override fun getUserName(): String = tokenManager.getUserName()
    override fun getUserEmail(): String = tokenManager.getUserEmail()
    override fun logout() = tokenManager.clearAll()
}
