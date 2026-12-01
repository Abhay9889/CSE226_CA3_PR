package com.rent2ride.app.domain.repository

import com.rent2ride.app.domain.model.Booking
import com.rent2ride.app.domain.model.Quote
import com.rent2ride.app.util.Resource

interface BookingRepository {
    suspend fun createBooking(
        vehicleId: String,
        pickupHub: String,
        startDate: String,
        endDate: String,
        deliveryMode: String,
        selectedColor: String?,
        couponCode: String?,
        rentalType: String?,
        durationHours: Int?
    ): Resource<Booking>
    suspend fun calculateQuote(
        vehicleId: String,
        startDate: String,
        endDate: String,
        deliveryMode: String,
        couponCode: String?,
        rentalType: String?,
        durationHours: Int?
    ): Resource<Quote>
    suspend fun getMyBookings(): Resource<List<Booking>>
    suspend fun getBookingById(id: String): Resource<Booking>
    suspend fun updateBookingStatus(id: String, status: String): Resource<Booking>
    suspend fun extendBooking(id: String, additionalHours: Int, paymentMethod: String? = "UPI"): Resource<Booking>
    suspend fun cancelBooking(id: String): Resource<Booking>
}
