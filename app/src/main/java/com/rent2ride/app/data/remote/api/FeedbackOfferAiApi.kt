package com.rent2ride.app.data.remote.api

import com.rent2ride.app.data.remote.dto.*
import retrofit2.http.*

interface FeedbackApi {
    @POST("api/v1/feedback")
    suspend fun submitFeedback(@Body request: CreateFeedbackRequest): FeedbackDto

    @GET("api/v1/feedback/recent")
    suspend fun getRecentFeedback(): List<FeedbackDto>

    @GET("api/v1/feedback/vehicle/{vehicleIdOrModel}")
    suspend fun getVehicleFeedback(@Path("vehicleIdOrModel") id: String): List<FeedbackDto>
}

interface OfferApi {
    @GET("api/v1/offers")
    suspend fun getOffers(): List<OfferDto>

    @POST("api/v1/offers/validate")
    suspend fun validateCoupon(@Body request: ValidateCouponRequest): ValidateCouponResponse
}

interface AiApi {
    @POST("api/v1/ai/chat")
    suspend fun chat(@Body request: AiChatRequest): AiChatResponse

    @GET("api/v1/ai/status")
    suspend fun getStatus(): Map<String, Any>
}
