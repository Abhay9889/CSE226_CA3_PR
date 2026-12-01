package com.rent2ride.app.data.remote.api

import com.rent2ride.app.data.remote.dto.VehicleDto
import com.rent2ride.app.data.remote.dto.BrandDto
import retrofit2.http.*

interface VehicleApi {
    @GET("api/v1/vehicles")
    suspend fun getVehicles(
        @Query("type") type: String? = null,
        @Query("brand") brand: String? = null,
        @Query("category") category: String? = null,
        @Query("search") search: String? = null
    ): List<VehicleDto>

    @GET("api/v1/vehicles/{id}")
    suspend fun getVehicleById(@Path("id") id: String): VehicleDto

    @GET("api/v1/brands")
    suspend fun getBrands(): List<BrandDto>

    @GET("api/v1/brands/{id}")
    suspend fun getBrandById(@Path("id") id: String): BrandDto
}
