package com.rent2ride.app.data.remote.api

import com.rent2ride.app.data.remote.dto.NewVehicleRequest
import com.rent2ride.app.data.remote.dto.OwnerVehicleDto
import com.rent2ride.app.data.remote.dto.VehicleAvailabilityRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

interface OwnerApi {
    @Multipart
    @POST("api/v1/owner/vehicles")
    suspend fun addVehicle(
        @Part("vehicle") vehicle: RequestBody,
        @Part image: MultipartBody.Part
    ): OwnerVehicleDto

    @GET("api/v1/owner/my-vehicles")
    suspend fun getMyVehicles(): List<OwnerVehicleDto>

    @GET("api/v1/owner/my-bookings")
    suspend fun getMyBookings(): List<Map<String, Any?>>

    @PATCH("api/v1/owner/vehicles/{id}/availability")
    suspend fun updateAvailability(
        @Path("id") id: String,
        @Body request: VehicleAvailabilityRequest
    ): OwnerVehicleDto
}
