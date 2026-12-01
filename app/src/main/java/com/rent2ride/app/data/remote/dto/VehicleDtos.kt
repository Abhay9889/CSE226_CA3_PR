package com.rent2ride.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.rent2ride.app.domain.model.Brand
import com.rent2ride.app.domain.model.Vehicle
import com.rent2ride.app.domain.model.VehicleColor
import com.rent2ride.app.util.ImageUtils

data class VehicleDto(
    @SerializedName("id") val id: String,
    @SerializedName("brandId") val brandId: String? = null,
    @SerializedName("brandName") val brandName: String? = null,
    @SerializedName("brandLogoUrl") val brandLogoUrl: String? = null,
    @SerializedName("model") val model: String,
    @SerializedName("type") val type: String,
    @SerializedName("category") val category: String? = null,
    @SerializedName("engineCapacity") val engineCapacity: String? = null,
    @SerializedName("transmission") val transmission: String? = null,
    @SerializedName("seats") val seats: Int = 2,
    @SerializedName("pricePerDay") val pricePerDay: Double,
    @SerializedName("pricePerHour") val pricePerHour: Double? = null,
    @SerializedName("imageUrl") val imageUrl: String? = null,
    @SerializedName("isAvailable") val isAvailable: Boolean = true,
    @SerializedName("stockCount") val stockCount: Int = 0,
    @SerializedName("location") val location: String? = null,
    @SerializedName("bookable") val bookable: Boolean = true,
    @SerializedName("colors") val colors: List<VehicleColorDto>? = null,
    @SerializedName("description") val description: String? = null,
    @SerializedName("fuelType") val fuelType: String? = null,
    @SerializedName("mileage") val mileage: String? = null,
    @SerializedName("brandTagline") val brandTagline: String? = null,
    @SerializedName("brandColor") val brandColor: String? = null,
    @SerializedName("defaultCoupon") val defaultCoupon: String? = null
) {
    fun toVehicle() = Vehicle(
        id = id,
        brandId = brandId ?: "",
        brandName = brandName ?: "",
        brandLogoUrl = ImageUtils.resolveImageUrl(brandLogoUrl),
        model = model,
        type = type,
        category = category ?: "",
        engineCapacity = engineCapacity ?: "",
        transmission = transmission ?: "",
        seats = seats,
        pricePerDay = pricePerDay,
        pricePerHour = pricePerHour ?: 0.0,
        imageUrl = ImageUtils.resolveImageUrl(imageUrl),
        isAvailable = isAvailable,
        stockCount = stockCount,
        location = location ?: "",
        bookable = bookable,
        colors = colors?.map { it.toVehicleColor() } ?: emptyList(),
        description = description,
        fuelType = fuelType,
        mileage = mileage,
        brandTagline = brandTagline,
        brandColor = brandColor,
        defaultCoupon = defaultCoupon
    )
}

data class VehicleColorDto(
    @SerializedName("colorName") val colorName: String,
    @SerializedName("hexCode") val hexCode: String
) {
    fun toVehicleColor() = VehicleColor(colorName, hexCode)
}

data class BrandDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("type") val type: String,
    @SerializedName("logoUrl") val logoUrl: String? = null,
    @SerializedName("tagline") val tagline: String? = null,
    @SerializedName("brandColor") val brandColor: String? = null,
    @SerializedName("defaultCoupon") val defaultCoupon: String? = null,
    @SerializedName("vehicleCount") val vehicleCount: Int = 0
) {
    fun toBrand() = Brand(
        id = id,
        name = name,
        type = type,
        logoUrl = ImageUtils.resolveImageUrl(logoUrl),
        tagline = tagline ?: "",
        brandColor = brandColor ?: "",
        defaultCoupon = defaultCoupon ?: "",
        vehicleCount = vehicleCount
    )
}
