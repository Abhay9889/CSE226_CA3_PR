package com.rent2ride.app.data.remote.api

import com.rent2ride.app.data.remote.dto.*
import retrofit2.http.*

interface BookingApi {
    @POST("api/v1/bookings")
    suspend fun createBooking(@Body request: CreateBookingRequest): BookingDto

    @POST("api/v1/bookings/calculate-quote")
    suspend fun calculateQuote(@Body request: QuoteRequest): QuoteDto

    @GET("api/v1/bookings/my-bookings")
    suspend fun getMyBookings(): List<BookingDto>

    @GET("api/v1/bookings/{id}")
    suspend fun getBookingById(@Path("id") id: String): BookingDto

    @PATCH("api/v1/bookings/{id}/status")
    suspend fun updateBookingStatus(
        @Path("id") id: String,
        @Body request: UpdateBookingStatusRequest
    ): BookingDto

    @POST("api/v1/bookings/{id}/extend")
    suspend fun extendBooking(
        @Path("id") id: String,
        @Body request: ExtendBookingRequest
    ): BookingDto
}
