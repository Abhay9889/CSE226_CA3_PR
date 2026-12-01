package com.rent2ride.app.domain.model

data class Booking(
    val id: String,
    val bookingReference: String = "",
    val vehicleModel: String = "",
    val brandName: String = "",
    val vehicleImageUrl: String = "",
    val selectedColor: String = "",
    val pickupHub: String = "",
    val startDate: String,
    val endDate: String,
    val durationDays: Int = 0,
    val baseTariff: Double = 0.0,
    val helmetRsaFee: Double = 0.0,
    val discountAmount: Double = 0.0,
    val gstAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val couponCode: String = "",
    val status: String = "DRAFT",
    val deliveryMode: String = "",
    val createdAt: String = "",
    val rentalType: String = "",
    val durationHours: Int = 0,
    val extensionHours: Int = 0,
    val extendedAt: String? = null
)
