package com.rent2ride.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.rent2ride.app.domain.model.User
import com.rent2ride.app.util.ImageUtils

data class AuthResponse(
    @SerializedName("accessToken") val accessToken: String,
    @SerializedName("refreshToken") val refreshToken: String,
    @SerializedName("tokenType") val tokenType: String = "Bearer",
    @SerializedName("expiresIn") val expiresIn: Long = 3600000,
    @SerializedName("user") val user: UserDto,
    @SerializedName("isNewUser") val isNewUser: Boolean = false
)

data class UserDto(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("avatarUrl") val avatarUrl: String? = null,
    @SerializedName("roles") val roles: List<String> = listOf("ROLE_RIDER"),
    @SerializedName("kycVerified") val kycVerified: Boolean = false
) {
    fun toUser() = User(
        id = id,
        email = email,
        phone = phone ?: "",
        fullName = fullName,
        avatarUrl = avatarUrl?.let { ImageUtils.resolveImageUrl(it) }?.ifBlank { null },
        roles = roles,
        kycVerified = kycVerified
    )
}

data class UserProfileDto(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("phone") val phone: String? = null,
    @SerializedName("fullName") val fullName: String,
    @SerializedName("dob") val dob: String? = null,
    @SerializedName("cityHub") val cityHub: String? = null,
    @SerializedName("address") val address: String? = null,
    @SerializedName("emergencyContact") val emergencyContact: String? = null,
    @SerializedName("avatarUrl") val avatarUrl: String? = null,
    @SerializedName("roles") val roles: List<String> = listOf("ROLE_RIDER"),
    @SerializedName("kyc") val kyc: KycDto? = null,
    @SerializedName("createdAt") val createdAt: String? = null
) {
    fun toUser() = User(
        id = id,
        email = email,
        phone = phone ?: "",
        fullName = fullName,
        avatarUrl = avatarUrl?.let { ImageUtils.resolveImageUrl(it) }?.ifBlank { null },
        roles = roles,
        kycVerified = kyc?.licenseStatus == "VERIFIED" || kyc?.zeroDepositEligible == true,
        dob = dob,
        cityHub = cityHub,
        address = address,
        emergencyContact = emergencyContact,
        licenseNumber = kyc?.licenseNumber,
        aadhaarMasked = kyc?.aadhaarMasked,
        licenseStatus = kyc?.licenseStatus,
        aadhaarKycStatus = kyc?.aadhaarKycStatus,
        zeroDepositEligible = kyc?.zeroDepositEligible ?: false,
        collegeIdUrl = kyc?.collegeIdUrl,
        dlPhotoUrl = kyc?.dlPhotoUrl,
        createdAt = createdAt
    )
}

data class KycDto(
    @SerializedName("licenseNumber") val licenseNumber: String? = null,
    @SerializedName("licenseStatus") val licenseStatus: String? = null,
    @SerializedName("aadhaarMasked") val aadhaarMasked: String? = null,
    @SerializedName("aadhaarKycStatus") val aadhaarKycStatus: String? = null,
    @SerializedName("zeroDepositEligible") val zeroDepositEligible: Boolean = false,
    @SerializedName("verifiedAt") val verifiedAt: String? = null,
    @SerializedName("collegeIdUrl") val collegeIdUrl: String? = null,
    @SerializedName("dlPhotoUrl") val dlPhotoUrl: String? = null
)

data class KycDocumentResponse(
    @SerializedName("collegeIdUrl") val collegeIdUrl: String? = null,
    @SerializedName("dlPhotoUrl") val dlPhotoUrl: String? = null,
    @SerializedName("message") val message: String? = null
)

data class AvatarResponse(
    @SerializedName("avatarUrl") val avatarUrl: String? = null,
    @SerializedName("message") val message: String? = null
)

// Request DTOs
data class LoginRequest(val email: String, val password: String)
data class OwnerLoginRequest(val email: String)
data class SignupRequest(
    val email: String,
    val password: String,
    val fullName: String,
    val phone: String,
    val licenseNumber: String? = null
)
data class RefreshTokenRequest(val refreshToken: String)

data class SocialLoginRequest(
    val provider: String,
    val email: String? = null,
    val fullName: String? = null,
    val avatarUrl: String? = null,
    val phone: String? = null,
    val providerToken: String,
    val providerId: String? = null
)
data class OtpSendRequest(val phone: String)
data class OtpVerifyRequest(val phone: String, val otp: String)
data class UpdateProfileRequest(
    val fullName: String? = null,
    val dob: String? = null,
    val phone: String? = null,
    val email: String? = null,
    val cityHub: String? = null,
    val address: String? = null,
    val emergencyContact: String? = null,
    val licenseNumber: String? = null,
    val aadhaarMasked: String? = null
)
