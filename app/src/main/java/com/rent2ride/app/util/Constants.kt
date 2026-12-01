package com.rent2ride.app.util

object Constants {
    const val BASE_URL = "https://renteridee-backend.onrender.com/"
    const val FRONTEND_BASE_URL = "https://rent2ride-eight.vercel.app"
    const val GOOGLE_WEB_CLIENT_ID = "668312339788-agmvk3glkp8h2a68knm27sarfvrdjov2.apps.googleusercontent.com"
    const val TOKEN_KEY = "access_token"
    const val REFRESH_TOKEN_KEY = "refresh_token"
    const val USER_ROLE_KEY = "user_role"
    const val USER_NAME_KEY = "user_name"
    const val USER_EMAIL_KEY = "user_email"
    const val USER_ID_KEY = "user_id"

    val VEHICLE_TYPES = listOf("BIKE", "CAR")
    val BIKE_CATEGORIES = listOf("ROADSTER", "CRUISER", "NAKED", "CLASSIC", "SCRAMBLER", "SPORT", "ADVENTURE", "SCOOTER")
    val CAR_CATEGORIES = listOf("SUV", "COMPACT_SUV", "HATCHBACK")
    val ALL_CATEGORIES = BIKE_CATEGORIES + CAR_CATEGORIES

    val BOOKING_STATUSES = listOf("DRAFT", "PENDING_PAYMENT", "CONFIRMED", "ACTIVE", "COMPLETED", "CANCELLED")

    val DELIVERY_MODES = listOf("HUB_PICKUP", "DOORSTEP")
    val RENTAL_TYPES = listOf("DAILY", "HOURLY")
    val HOURLY_PACKAGES = listOf(3, 6, 12, 24)
}
