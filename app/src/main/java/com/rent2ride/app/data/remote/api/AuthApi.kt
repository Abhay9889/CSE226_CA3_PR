package com.rent2ride.app.data.remote.api

import com.rent2ride.app.data.remote.dto.*
import okhttp3.MultipartBody
import retrofit2.http.*

interface AuthApi {
    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("api/v1/auth/owner-login")
    suspend fun ownerLogin(@Body request: OwnerLoginRequest): AuthResponse

    @POST("api/v1/auth/signup")
    suspend fun signup(@Body request: SignupRequest): AuthResponse

    @POST("api/v1/auth/refresh-token")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): AuthResponse

    @POST("api/v1/auth/otp/send")
    suspend fun sendOtp(@Body request: OtpSendRequest)

    @POST("api/v1/auth/otp/verify")
    suspend fun verifyOtp(@Body request: OtpVerifyRequest): AuthResponse

    @POST("api/v1/auth/social-login")
    suspend fun socialLogin(@Body request: SocialLoginRequest): AuthResponse

    @GET("api/v1/users/me")
    suspend fun getProfile(): UserProfileDto

    @PUT("api/v1/users/me")
    suspend fun updateProfile(@Body request: UpdateProfileRequest): UserProfileDto

    @Multipart
    @POST("api/v1/users/me/kyc/documents")
    suspend fun uploadKycDocuments(
        @Part collegeIdImage: MultipartBody.Part?,
        @Part dlPhoto: MultipartBody.Part?
    ): KycDocumentResponse

    @Multipart
    @POST("api/v1/users/me/avatar")
    suspend fun uploadAvatar(@Part file: MultipartBody.Part): AvatarResponse

    @DELETE("api/v1/users/me/avatar")
    suspend fun deleteAvatar(): AvatarResponse
}
