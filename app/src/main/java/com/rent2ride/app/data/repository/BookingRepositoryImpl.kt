package com.rent2ride.app.data.repository

import com.rent2ride.app.data.remote.api.BookingApi
import com.rent2ride.app.data.remote.dto.CreateBookingRequest
import com.rent2ride.app.data.remote.dto.ExtendBookingRequest
import com.rent2ride.app.data.remote.dto.QuoteRequest
import com.rent2ride.app.data.remote.dto.UpdateBookingStatusRequest
import com.rent2ride.app.domain.model.Booking
import com.rent2ride.app.domain.model.Quote
import com.rent2ride.app.domain.repository.BookingRepository
import com.rent2ride.app.util.ApiErrorParser
import com.rent2ride.app.util.Resource
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookingRepositoryImpl @Inject constructor(
    private val api: BookingApi
) : BookingRepository {

    override suspend fun createBooking(
        vehicleId: String,
        pickupHub: String,
        startDate: String,
        endDate: String,
        deliveryMode: String,
        selectedColor: String?,
        couponCode: String?,
        rentalType: String?,
        durationHours: Int?
    ): Resource<Booking> {
        return try {
            val booking = api.createBooking(
                CreateBookingRequest(
                    vehicleId = vehicleId,
                    selectedColor = selectedColor,
                    pickupHub = pickupHub,
                    startDate = startDate,
                    endDate = endDate,
                    couponCode = couponCode,
                    deliveryMode = deliveryMode,
                    idempotencyKey = UUID.randomUUID().toString(),
                    rentalType = rentalType,
                    durationHours = durationHours
                )
            )
            Resource.Success(booking.toBooking())
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to create booking"))
        }
    }

    override suspend fun calculateQuote(
        vehicleId: String,
        startDate: String,
        endDate: String,
        deliveryMode: String,
        couponCode: String?,
        rentalType: String?,
        durationHours: Int?
    ): Resource<Quote> {
        return try {
            val quote = api.calculateQuote(
                QuoteRequest(vehicleId, startDate, endDate, couponCode, deliveryMode, rentalType, durationHours)
            )
            Resource.Success(quote.toQuote())
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to calculate quote"))
        }
    }

    override suspend fun getMyBookings(): Resource<List<Booking>> {
        return try {
            Resource.Success(api.getMyBookings().map { it.toBooking() })
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load bookings"))
        }
    }

    override suspend fun getBookingById(id: String): Resource<Booking> {
        return try {
            Resource.Success(api.getBookingById(id).toBooking())
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load booking"))
        }
    }

    override suspend fun updateBookingStatus(id: String, status: String): Resource<Booking> {
        return try {
            Resource.Success(api.updateBookingStatus(id, UpdateBookingStatusRequest(status)).toBooking())
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to update booking status"))
        }
    }

    override suspend fun extendBooking(id: String, additionalHours: Int, paymentMethod: String?): Resource<Booking> {
        return try {
            Resource.Success(api.extendBooking(id, ExtendBookingRequest(additionalHours, paymentMethod)).toBooking())
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to extend booking"))
        }
    }

    override suspend fun cancelBooking(id: String): Resource<Booking> = updateBookingStatus(id, "CANCELLED")
}
