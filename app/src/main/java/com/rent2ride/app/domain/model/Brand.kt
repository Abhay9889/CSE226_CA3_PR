package com.rent2ride.app.domain.model

data class Brand(
    val id: String,
    val name: String,
    val type: String,
    val logoUrl: String = "",
    val tagline: String = "",
    val brandColor: String = "",
    val defaultCoupon: String = "",
    val vehicleCount: Int = 0
)
