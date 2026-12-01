package com.rent2ride.app.domain.model

data class Feedback(
    val id: String,
    val vehicleId: String? = null,
    val vehicleModel: String = "",
    val userName: String = "",
    val rating: Double = 0.0,
    val comment: String = "",
    val rideHours: Int? = null,
    val bookingReference: String? = null,
    val createdAt: String = ""
)
