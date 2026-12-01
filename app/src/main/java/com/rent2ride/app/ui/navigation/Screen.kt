package com.rent2ride.app.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Login : Screen("login")
    object Register : Screen("register")
    object Home : Screen("home")
    object Fleet : Screen("fleet?type={type}&category={category}") {
        const val baseRoute = "fleet"
        fun createRoute(type: String? = null, category: String? = null): String {
            val params = buildList {
                if (!type.isNullOrBlank()) add("type=${Uri.encode(type)}")
                if (!category.isNullOrBlank()) add("category=${Uri.encode(category)}")
            }
            return if (params.isEmpty()) baseRoute else "$baseRoute?${params.joinToString("&")}"
        }
    }
    object HowItWorks : Screen("how_it_works")
    object VehicleDetail : Screen("vehicle_detail/{vehicleId}") {
        fun createRoute(vehicleId: String) = "vehicle_detail/${Uri.encode(vehicleId)}"
    }
    object Booking : Screen("booking/{vehicleId}?color={color}&startDate={startDate}&endDate={endDate}") {
        fun createRoute(
            vehicleId: String,
            color: String? = null,
            startDate: String? = null,
            endDate: String? = null
        ): String {
            val params = buildList {
                if (!color.isNullOrBlank()) add("color=${Uri.encode(color)}")
                if (!startDate.isNullOrBlank()) add("startDate=${Uri.encode(startDate)}")
                if (!endDate.isNullOrBlank()) add("endDate=${Uri.encode(endDate)}")
            }
            val base = "booking/${Uri.encode(vehicleId)}"
            return if (params.isEmpty()) base else "$base?${params.joinToString("&")}"
        }
    }
    object Payment : Screen("payment/{bookingId}") {
        fun createRoute(bookingId: String) = "payment/${Uri.encode(bookingId)}"
    }
    object BookingConfirmation : Screen("booking_confirmation/{bookingId}") {
        fun createRoute(bookingId: String) = "booking_confirmation/${Uri.encode(bookingId)}"
    }
    object BookingDetail : Screen("booking_detail/{bookingId}") {
        fun createRoute(bookingId: String) = "booking_detail/${Uri.encode(bookingId)}"
    }
    object MyBookings : Screen("my_bookings")
    object Profile : Screen("profile")
    object EditProfile : Screen("edit_profile")
    object KycVerification : Screen("kyc_verification")
    object PaymentHistory : Screen("payment_history")
    object OwnerDashboard : Screen("owner_dashboard")
    object About : Screen("about")
    object AiChat : Screen("ai_chat")
    object Offers : Screen("offers")
    object WriteFeedback : Screen("write_feedback/{vehicleModel}") {
        fun createRoute(vehicleModel: String) = "write_feedback/${Uri.encode(vehicleModel)}"
    }
}
