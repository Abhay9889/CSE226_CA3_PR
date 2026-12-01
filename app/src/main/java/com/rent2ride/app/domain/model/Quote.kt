package com.rent2ride.app.domain.model

data class Quote(
    val vehicleModel: String = "",
    val brandName: String = "",
    val durationDays: Int = 0,
    val baseTariff: Double = 0.0,
    val helmetRsaFee: Double = 0.0,
    val discountAmount: Double = 0.0,
    val couponApplied: String = "",
    val gstAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val breakdownNote: String = ""
)
