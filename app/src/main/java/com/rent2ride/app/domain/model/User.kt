package com.rent2ride.app.domain.model

data class User(
    val id: String,
    val email: String,
    val phone: String,
    val fullName: String,
    val avatarUrl: String? = null,
    val roles: List<String> = listOf("ROLE_RIDER"),
    val kycVerified: Boolean = false,
    val dob: String? = null,
    val cityHub: String? = null,
    val address: String? = null,
    val emergencyContact: String? = null,
    val licenseNumber: String? = null,
    val aadhaarMasked: String? = null,
    val licenseStatus: String? = null,
    val aadhaarKycStatus: String? = null,
    val zeroDepositEligible: Boolean = false,
    val collegeIdUrl: String? = null,
    val dlPhotoUrl: String? = null,
    val createdAt: String? = null
)
