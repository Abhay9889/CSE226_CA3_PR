package com.rent2ride.app.ui.screens.vehicle

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rent2ride.app.ui.components.*
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.ui.theme.*
import com.rent2ride.app.util.Resource
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VehicleDetailScreen(navController: NavController, viewModel: VehicleDetailViewModel = hiltViewModel()) {
    val vehicleState by viewModel.vehicleState.collectAsStateWithLifecycle()
    val feedbackState by viewModel.feedbackState.collectAsStateWithLifecycle()
    val selectedColor by viewModel.selectedColor.collectAsStateWithLifecycle()
    val savedWishlistIds by viewModel.savedWishlistIds.collectAsStateWithLifecycle()
    val isWishlisted = savedWishlistIds.contains(viewModel.vehicleId)
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vehicle Specifications") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleWishlist() }) {
                        Icon(
                            imageVector = if (isWishlisted) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Wishlist",
                            tint = if (isWishlisted) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when (val state = vehicleState) {
            is Resource.Loading -> LoadingScreen(Modifier.padding(padding))
            is Resource.Error -> ErrorScreen(state.message ?: "Error", { viewModel.loadVehicle() }, Modifier.padding(padding))
            is Resource.Success -> {
                val vehicle = state.data ?: return@Scaffold
                Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 92.dp)
                    ) {
                        // Hero Image
                        Box(modifier = Modifier.fillMaxWidth().height(260.dp).background(Color.White)) {
                            VehicleAsyncImage(
                                url = vehicle.imageUrl,
                                contentDescription = vehicle.model,
                                modifier = Modifier.fillMaxSize()
                            )
                            Surface(
                                modifier = Modifier.padding(12.dp).align(Alignment.TopStart),
                                shape = RoundedCornerShape(50),
                                color = ObsidianNavy.copy(alpha = 0.85f)
                            ) {
                                Text(
                                    "${vehicle.type} · ${if (vehicle.isAvailable) "AVAILABLE NOW" else "UNAVAILABLE"}",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (vehicle.isAvailable) EmeraldPrice else CancelledRed,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "${vehicle.brandName} · ${vehicle.category.replace("_", " ")}",
                                style = MaterialTheme.typography.labelLarge,
                                color = RoyalBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(vehicle.model, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                            if (!vehicle.brandTagline.isNullOrBlank()) {
                                Text(vehicle.brandTagline, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Spacer(Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                PriceTag(vehicle.pricePerDay, "day", large = true)
                                if (vehicle.pricePerHour > 0) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = RoyalBlue.copy(alpha = 0.1f)) {
                                        Text(
                                            "or ₹${vehicle.pricePerHour.toInt()}/hr",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = RoyalBlue,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            // Default promo removed per request

                            Spacer(Modifier.height(18.dp))

                            // Specs Grid
                            Text("Technical Specifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SpecBox(Icons.Rounded.Settings, "Engine", vehicle.engineCapacity.ifBlank { "Standard" }, Modifier.weight(1f))
                                SpecBox(Icons.Rounded.Speed, "Gearbox", vehicle.transmission.ifBlank { "Manual" }, Modifier.weight(1f))
                                SpecBox(Icons.Rounded.Person, "Seats", "${vehicle.seats} Persons", Modifier.weight(1f))
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SpecBox(Icons.Rounded.LocationOn, "Hub", vehicle.location.ifBlank { "LPU" }, Modifier.weight(1f))
                                SpecBox(Icons.Rounded.LocalGasStation, "Fuel", vehicle.fuelType ?: "Petrol", Modifier.weight(1f))
                                SpecBox(Icons.Rounded.Inventory, "Stock", "${vehicle.stockCount} Ready", Modifier.weight(1f))
                            }

                            // Color selection removed per request

                            // Trust highlights
                            Spacer(Modifier.height(18.dp))
                            ElevatedCard(shape = RoundedCornerShape(14.dp)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.Security, null, tint = SuccessGreen, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Comprehensive Insurance & 24/7 Roadside Assistance", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.VerifiedUser, null, tint = RoyalBlue, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Zero Security Deposit on verified digital KYC profiles", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }

                            if (!vehicle.description.isNullOrBlank()) {
                                Spacer(Modifier.height(18.dp))
                                Text("Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(4.dp))
                                Text(vehicle.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            // Reviews
                            Spacer(Modifier.height(18.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Rider Reviews", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (viewModel.isLoggedIn) {
                                    TextButton(onClick = { navController.navigate(Screen.WriteFeedback.createRoute(vehicle.model)) }) {
                                        Icon(Icons.Outlined.RateReview, null, Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Write Review")
                                    }
                                }
                            }
                            if (!viewModel.isLoggedIn) {
                                Surface(
                                    onClick = { navController.navigate(Screen.Login.route) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "Sign in to view & submit verified rider reviews →",
                                        modifier = Modifier.padding(14.dp),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = RoyalBlue,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            } else {
                                when (val fb = feedbackState) {
                                    is Resource.Success -> {
                                        val feedbacks = fb.data ?: emptyList()
                                        if (feedbacks.isEmpty()) {
                                            Text("No reviews yet — be the first to review!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        } else {
                                            feedbacks.take(5).forEach { feedback ->
                                                ElevatedCard(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(12.dp)) {
                                                    Column(modifier = Modifier.padding(12.dp)) {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(feedback.userName.ifBlank { "Verified Rider" }, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                                            Spacer(Modifier.weight(1f))
                                                            RatingBar(feedback.rating, size = 14.dp)
                                                        }
                                                        Spacer(Modifier.height(4.dp))
                                                        Text(feedback.comment, style = MaterialTheme.typography.bodySmall)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    is Resource.Error -> Text(fb.message ?: "Reviews unavailable", style = MaterialTheme.typography.bodySmall)
                                    is Resource.Loading -> CircularProgressIndicator(Modifier.size(20.dp))
                                }
                            }
                        }
                    }

                    // Sticky bottom bar
                    Surface(
                        modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth(),
                        shadowElevation = 10.dp,
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Rental Tariff", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                PriceTag(vehicle.pricePerDay, "day", large = true)
                            }
                            Button(
                                onClick = {
                                    if (viewModel.isLoggedIn) {
                                        navController.navigate(
                                            Screen.Booking.createRoute(
                                                vehicleId = vehicle.id,
                                                color = selectedColor
                                            )
                                        )
                                    } else {
                                        navController.navigate(Screen.Login.route)
                                    }
                                },
                                enabled = vehicle.isAvailable,
                                modifier = Modifier.height(50.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text(
                                    if (!vehicle.isAvailable) "Unavailable"
                                    else if (viewModel.isLoggedIn) "Book Now"
                                    else "Sign In to Book",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecBox(icon: ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, Modifier.size(20.dp), tint = RoyalBlue)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
