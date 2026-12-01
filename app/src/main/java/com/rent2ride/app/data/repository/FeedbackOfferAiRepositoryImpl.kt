package com.rent2ride.app.data.repository

import com.rent2ride.app.data.remote.api.AiApi
import com.rent2ride.app.data.remote.api.FeedbackApi
import com.rent2ride.app.data.remote.api.OfferApi
import com.rent2ride.app.data.remote.dto.*
import com.rent2ride.app.domain.model.Feedback
import com.rent2ride.app.domain.model.Offer
import com.rent2ride.app.domain.repository.AiRepository
import com.rent2ride.app.domain.repository.FeedbackRepository
import com.rent2ride.app.domain.repository.OfferRepository
import com.rent2ride.app.util.ApiErrorParser
import com.rent2ride.app.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedbackRepositoryImpl @Inject constructor(
    private val api: FeedbackApi
) : FeedbackRepository {
    override suspend fun submitFeedback(
        vehicleModel: String,
        rating: Double,
        comment: String,
        vehicleId: String?,
        rideHours: Int?,
        bookingReference: String?
    ): Resource<Feedback> {
        return try {
            val fb = api.submitFeedback(CreateFeedbackRequest(vehicleId, vehicleModel, null, rating, comment, rideHours, bookingReference))
            Resource.Success(fb.toFeedback())
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to submit feedback"))
        }
    }

    override suspend fun getRecentFeedback(): Resource<List<Feedback>> {
        return try {
            Resource.Success(api.getRecentFeedback().map { it.toFeedback() })
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load feedback"))
        }
    }

    override suspend fun getVehicleFeedback(vehicleIdOrModel: String): Resource<List<Feedback>> {
        return try {
            Resource.Success(api.getVehicleFeedback(vehicleIdOrModel).map { it.toFeedback() })
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load feedback"))
        }
    }
}

@Singleton
class OfferRepositoryImpl @Inject constructor(
    private val api: OfferApi
) : OfferRepository {
    override suspend fun getOffers(): Resource<List<Offer>> {
        return try {
            Resource.Success(api.getOffers().map { it.toOffer() })
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load offers"))
        }
    }

    override suspend fun validateCoupon(
        couponCode: String,
        vehicleId: String,
        startDate: String,
        endDate: String
    ): Resource<ValidateCouponResponse> {
        return try {
            val res = api.validateCoupon(ValidateCouponRequest(couponCode, vehicleId, startDate, endDate))
            if (res.valid) Resource.Success(res)
            else Resource.Error(res.message ?: "Coupon not applicable")
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Invalid or unavailable coupon"))
        }
    }
}

@Singleton
class AiRepositoryImpl @Inject constructor(
    private val api: AiApi
) : AiRepository {
    override suspend fun chat(message: String, history: List<Pair<String, String>>): Resource<String> {
        return try {
            val chatHistory = history.map { AiChatMessage(it.first, it.second) }
            val response = api.chat(AiChatRequest(message, chatHistory))
            Resource.Success(response.reply)
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "AI assistant unavailable"))
        }
    }
}
