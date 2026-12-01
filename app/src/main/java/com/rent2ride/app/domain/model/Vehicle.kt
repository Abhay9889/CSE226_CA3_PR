package com.rent2ride.app.domain.model

data class Vehicle(
    val id: String,
    val brandId: String = "",
    val brandName: String = "",
    val brandLogoUrl: String = "",
    val model: String,
    val type: String,
    val category: String = "",
    val engineCapacity: String = "",
    val transmission: String = "",
    val seats: Int = 2,
    val pricePerDay: Double,
    val pricePerHour: Double = 0.0,
    val imageUrl: String = "",
    val isAvailable: Boolean = true,
    val stockCount: Int = 0,
    val location: String = "",
    val bookable: Boolean = true,
    val colors: List<VehicleColor> = emptyList(),
    val description: String? = null,
    val fuelType: String? = null,
    val mileage: String? = null,
    val brandTagline: String? = null,
    val brandColor: String? = null,
    val defaultCoupon: String? = null
)

data class VehicleColor(
    val colorName: String,
    val hexCode: String
)
