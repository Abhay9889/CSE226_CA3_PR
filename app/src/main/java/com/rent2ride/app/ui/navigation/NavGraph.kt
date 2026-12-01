package com.rent2ride.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.rent2ride.app.ui.screens.about.AboutScreen
import com.rent2ride.app.ui.screens.about.HowItWorksScreen
import com.rent2ride.app.ui.screens.ai.AiChatScreen
import com.rent2ride.app.ui.screens.auth.LoginScreen
import com.rent2ride.app.ui.screens.auth.RegisterScreen
import com.rent2ride.app.ui.screens.booking.BookingConfirmationScreen
import com.rent2ride.app.ui.screens.booking.BookingDetailScreen
import com.rent2ride.app.ui.screens.booking.BookingScreen
import com.rent2ride.app.ui.screens.booking.MyBookingsScreen
import com.rent2ride.app.ui.screens.feedback.WriteFeedbackScreen
import com.rent2ride.app.ui.screens.fleet.FleetScreen
import com.rent2ride.app.ui.screens.home.HomeScreen
import com.rent2ride.app.ui.screens.offers.OffersScreen
import com.rent2ride.app.ui.screens.onboarding.OnboardingScreen
import com.rent2ride.app.ui.screens.owner.OwnerDashboardScreen
import com.rent2ride.app.ui.screens.payment.PaymentHistoryScreen
import com.rent2ride.app.ui.screens.payment.PaymentScreen
import com.rent2ride.app.ui.screens.profile.EditProfileScreen
import com.rent2ride.app.ui.screens.profile.KycScreen
import com.rent2ride.app.ui.screens.profile.ProfileScreen
import com.rent2ride.app.ui.screens.splash.SplashScreen
import com.rent2ride.app.ui.screens.vehicle.VehicleDetailScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Splash.route) {

        composable(Screen.Splash.route) { SplashScreen(navController = navController) }
        composable(Screen.Onboarding.route) { OnboardingScreen(navController = navController) }
        composable(Screen.Login.route) { LoginScreen(navController = navController) }
        composable(Screen.Register.route) { RegisterScreen(navController = navController) }
        composable(Screen.Home.route) { HomeScreen(navController = navController) }

        composable(
            route = Screen.Fleet.route,
            arguments = listOf(
                navArgument("type") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("category") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) {
            FleetScreen(navController = navController)
        }

        composable(Screen.HowItWorks.route) { HowItWorksScreen(navController = navController) }

        composable(
            route = Screen.VehicleDetail.route,
            arguments = listOf(navArgument("vehicleId") { type = NavType.StringType })
        ) {
            VehicleDetailScreen(navController = navController)
        }

        composable(
            route = Screen.Booking.route,
            arguments = listOf(
                navArgument("vehicleId") { type = NavType.StringType },
                navArgument("color") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("startDate") { type = NavType.StringType; nullable = true; defaultValue = null },
                navArgument("endDate") { type = NavType.StringType; nullable = true; defaultValue = null }
            )
        ) {
            BookingScreen(navController = navController)
        }

        composable(
            route = Screen.Payment.route,
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) {
            PaymentScreen(navController = navController)
        }

        composable(
            route = Screen.BookingConfirmation.route,
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) { backStackEntry ->
            BookingConfirmationScreen(
                navController = navController,
                bookingId = backStackEntry.arguments?.getString("bookingId") ?: ""
            )
        }

        composable(
            route = Screen.BookingDetail.route,
            arguments = listOf(navArgument("bookingId") { type = NavType.StringType })
        ) {
            BookingDetailScreen(navController = navController)
        }

        composable(Screen.MyBookings.route) { MyBookingsScreen(navController = navController) }
        composable(Screen.Profile.route) { ProfileScreen(navController = navController) }
        composable(Screen.EditProfile.route) { EditProfileScreen(navController = navController) }
        composable(Screen.KycVerification.route) { KycScreen(navController = navController) }
        composable(Screen.PaymentHistory.route) { PaymentHistoryScreen(navController = navController) }
        composable(Screen.OwnerDashboard.route) { OwnerDashboardScreen(navController = navController) }
        composable(Screen.About.route) { AboutScreen(navController = navController) }
        composable(Screen.AiChat.route) { AiChatScreen(navController = navController) }
        composable(Screen.Offers.route) { OffersScreen(navController = navController) }

        composable(
            route = Screen.WriteFeedback.route,
            arguments = listOf(navArgument("vehicleModel") { type = NavType.StringType })
        ) {
            WriteFeedbackScreen(navController = navController)
        }
    }
}
