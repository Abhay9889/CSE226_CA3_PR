package com.rent2ride.app.domain.model

data class Offer(
    val id: String,
    val code: String,
    val discountType: String = "",
    val discountValue: Double = 0.0,
    val minDurationDays: Int = 0,
    val categoryRestriction: String? = null,
    val validTill: String = "",
    val isActive: Boolean = true
)
