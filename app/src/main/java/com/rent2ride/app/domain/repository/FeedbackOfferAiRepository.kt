package com.rent2ride.app.domain.repository

import com.rent2ride.app.data.remote.dto.ValidateCouponResponse
import com.rent2ride.app.domain.model.Feedback
import com.rent2ride.app.domain.model.Offer
import com.rent2ride.app.util.Resource

interface FeedbackRepository {
    suspend fun submitFeedback(vehicleModel: String, rating: Double, comment: String, vehicleId: String?, rideHours: Int?, bookingReference: String?): Resource<Feedback>
    suspend fun getRecentFeedback(): Resource<List<Feedback>>
    suspend fun getVehicleFeedback(vehicleIdOrModel: String): Resource<List<Feedback>>
}

interface OfferRepository {
    suspend fun getOffers(): Resource<List<Offer>>
    suspend fun validateCoupon(couponCode: String, vehicleId: String, startDate: String, endDate: String): Resource<ValidateCouponResponse>
}

interface AiRepository {
    suspend fun chat(message: String, history: List<Pair<String, String>> = emptyList()): Resource<String>
}
