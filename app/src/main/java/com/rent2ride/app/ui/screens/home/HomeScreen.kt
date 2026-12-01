package com.rent2ride.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rent2ride.app.ui.components.*
import com.rent2ride.app.ui.navigation.BottomNavBar
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.ui.theme.*
import com.rent2ride.app.util.DateUtils
import com.rent2ride.app.util.Resource
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: HomeViewModel = hiltViewModel()) {
    val vehiclesState by viewModel.vehiclesState.collectAsStateWithLifecycle()
    val feedbackState by viewModel.feedbackState.collectAsStateWithLifecycle()
    val selectedQuickType by viewModel.selectedQuickType.collectAsStateWithLifecycle()
    val startDate by viewModel.startDate.collectAsStateWithLifecycle()
    val endDate by viewModel.endDate.collectAsStateWithLifecycle()
    val savedWishlistIds by viewModel.savedWishlistIds.collectAsStateWithLifecycle()

    var pickingStartDate by remember { mutableStateOf(false) }
    var pickingEndDate by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = { BottomNavBar(navController) },
        floatingActionButton = {
            FloatingAiHelpFab(onClick = { navController.navigate(Screen.AiChat.route) })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Obsidian Hero Section matching Website
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(ObsidianNavy, Color(0xFF172554))))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (viewModel.isLoggedIn && viewModel.userName.isNotBlank()) {
                                    "Hello, ${viewModel.userName}"
                                } else {
                                    "Rent2Ride Portal"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "Cars & Bikes · One Journey",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.72f)
                            )
                        }
                        if (!viewModel.isLoggedIn) {
                            FilledTonalButton(
                                onClick = { navController.navigate(Screen.Login.route) },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = RoyalBlue,
                                    contentColor = Color.White
                                )
                            ) {
                                Text("Sign In", fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            IconButton(onClick = { navController.navigate(Screen.Offers.route) }) {
                                Icon(Icons.Outlined.LocalOffer, "Offers", tint = GoldStar)
                            }
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Quick Rental Search Card
                    ElevatedCard(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Quick Rental Search", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Surface(shape = RoundedCornerShape(50), color = SuccessGreen.copy(alpha = 0.12f)) {
                                    Text(
                                        "LPU · Law Gate",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SuccessGreen,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))

                            // Working Vehicle Type Filter Chips
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(null to "All Rides", "BIKE" to "Bikes", "CAR" to "Cars").forEach { (typeVal, label) ->
                                    FilterChip(
                                        selected = selectedQuickType == typeVal,
                                        onClick = { viewModel.selectQuickType(typeVal) },
                                        label = { Text(label) }
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            // Clickable Date Pickers
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(modifier = Modifier.weight(1f).clickable { pickingStartDate = true }) {
                                    OutlinedTextField(
                                        value = DateUtils.formatDateShort(startDate),
                                        onValueChange = {},
                                        enabled = false,
                                        label = { Text("Pick-up") },
                                        leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(18.dp)) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            disabledLeadingIconColor = RoyalBlue
                                        ),
                                        singleLine = true
                                    )
                                }
                                Box(modifier = Modifier.weight(1f).clickable { pickingEndDate = true }) {
                                    OutlinedTextField(
                                        value = DateUtils.formatDateShort(endDate),
                                        onValueChange = {},
                                        enabled = false,
                                        label = { Text("Return") },
                                        leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(18.dp)) },
                                        colors = OutlinedTextFieldDefaults.colors(
                                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            disabledLeadingIconColor = RoyalBlue
                                        ),
                                        singleLine = true
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            // Trip Length Quick Selectors matching website
                            val tripDays = DateUtils.daysBetween(startDate, endDate)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                val presets = listOf(0L to "Same day", 1L to "1 day", 3L to "3 days", 7L to "1 week")
                                items(presets) { (d, label) ->
                                    AssistChip(
                                        onClick = { viewModel.setTripDays(d) },
                                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = if (tripDays == d) RoyalBlue.copy(alpha = 0.14f) else Color.Transparent
                                        )
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { navController.navigate(Screen.Fleet.createRoute(type = selectedQuickType)) },
                                modifier = Modifier.fillMaxWidth().height(48.dp),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Icon(Icons.Rounded.Search, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Search Available Fleet", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item { TrustPill("Zero Deposit", Icons.Outlined.VerifiedUser, EmeraldPrice) }
                        item { TrustPill("2-Min Digital KYC", Icons.Outlined.Speed, SkyAccent) }
                        item { TrustPill("Insured Fleet", Icons.Outlined.Security, GoldStar) }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Dual Category Cards (Bikes & Motorcycles vs Cars & SUVs)
            Text(
                "Choose Your Ride",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CategoryHeroCard(
                    title = "Bikes & Scooters",
                    subtitle = "10 Verified Models",
                    icon = Icons.Rounded.TwoWheeler,
                    accent = RoyalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.Fleet.createRoute(type = "BIKE")) }
                )
                CategoryHeroCard(
                    title = "Cars & SUVs",
                    subtitle = "6 Verified Models",
                    icon = Icons.Rounded.DirectionsCar,
                    accent = SuccessGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.Fleet.createRoute(type = "CAR")) }
                )
            }

            Spacer(Modifier.height(14.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val categories = listOf(
                    "CRUISER" to "BIKE",
                    "ROADSTER" to "BIKE",
                    "ADVENTURE" to "BIKE",
                    "SUV" to "CAR",
                    "COMPACT_SUV" to "CAR",
                    "HATCHBACK" to "CAR",
                    "SCOOTER" to "BIKE"
                )
                items(categories) { (cat, type) ->
                    AssistChip(
                        onClick = { navController.navigate(Screen.Fleet.createRoute(type = type, category = cat)) },
                        label = { Text(cat.replace("_", " ")) }
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // Featured Vehicles
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Featured Fleet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = { navController.navigate(Screen.Fleet.createRoute()) }) { Text("View All") }
            }
            when (val state = vehiclesState) {
                is Resource.Loading -> Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is Resource.Error -> Box(Modifier.fillMaxWidth().padding(16.dp)) {
                    ErrorScreen(state.message ?: "Could not load vehicles", onRetry = { viewModel.loadData() })
                }
                is Resource.Success -> {
                    val featured = state.data?.take(8) ?: emptyList()
                    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(featured, key = { it.id }) { vehicle ->
                            Box(modifier = Modifier.width(245.dp)) {
                                VehicleCard(
                                    vehicle = vehicle,
                                    isWishlisted = savedWishlistIds.contains(vehicle.id),
                                    onWishlistToggle = { viewModel.toggleWishlist(vehicle.id) },
                                    onClick = { navController.navigate(Screen.VehicleDetail.createRoute(vehicle.id)) },
                                    onBookClick = {
                                        if (viewModel.isLoggedIn) {
                                            navController.navigate(
                                                Screen.Booking.createRoute(
                                                    vehicleId = vehicle.id,
                                                    startDate = startDate,
                                                    endDate = endDate
                                                )
                                            )
                                        } else {
                                            navController.navigate(Screen.Login.route)
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Interactive Rental Tour Banner
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("How Rent2Ride Works", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = { navController.navigate(Screen.HowItWorks.route) }) { Text("Interactive Tour") }
            }
            Spacer(Modifier.height(8.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                val steps = listOf(
                    Triple("01", "Explore & Choose", "Browse 16+ verified bikes and cars"),
                    Triple("02", "2-Min Digital KYC", "Paperless Aadhaar & Driving License"),
                    Triple("03", "Handover & Inspection", "Law Gate hub pickup or doorstep drop"),
                    Triple("04", "24/7 Road Support", "One-click extension & roadside help")
                )
                items(steps) { (num, title, desc) ->
                    ElevatedCard(
                        onClick = { navController.navigate(Screen.HowItWorks.route) },
                        modifier = Modifier.width(185.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(num, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = RoyalBlue)
                            Spacer(Modifier.height(6.dp))
                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Rider Reviews (Live when authenticated + LPU verified community highlights)
            Text(
                "What Our Riders Say",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(Modifier.height(10.dp))
            val liveReviews = (feedbackState as? Resource.Success)?.data ?: emptyList()
            val reviewsToShow = if (liveReviews.isNotEmpty()) liveReviews.take(6).map { Triple(it.userName.ifBlank { "Verified Rider" }, it.vehicleModel, it.comment) to it.rating } else listOf(
                Triple("Arjun Verma · LPU", "Hunter 350", "Booked the Hunter 350 for a day trip — everything from KYC to key handover was smooth.") to 5.0,
                Triple("Priya Sharma · LPU", "Activa 125", "Got a scooter for 6 hours and it was super affordable. No hidden charges, helmet provided!") to 5.0,
                Triple("Vikram Nair · LPU", "Classic 350", "Smooth ride, great condition. The digital KYC made everything paperless.") to 5.0
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .basicMarquee(iterations = Int.MAX_VALUE),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                reviewsToShow.forEach { (triple, rating) ->
                    val (author, model, comment) = triple
                    ReviewCard(userName = author, vehicleModel = model, rating = rating, comment = comment)
                }
            }

            Spacer(Modifier.height(24.dp))

            // Stats
            Text("Trusted by Thousands", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 16.dp))
            Spacer(Modifier.height(12.dp))
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                item { StatCard("Vehicles", "16+", Icons.Rounded.DirectionsCar, RoyalBlue) }
                item { StatCard("Riders", "12K+", Icons.Rounded.People, SuccessGreen) }
                item { StatCard("Rating", "4.8★", Icons.Rounded.Star, GoldStar) }
                item { StatCard("Support", "24/7", Icons.Outlined.Security, DraftPurple) }
            }
            Spacer(Modifier.height(92.dp))
        }
    }

    if (pickingStartDate) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { pickingStartDate = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { ms ->
                        val picked = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate()
                        viewModel.updateDates(DateUtils.localDateToString(picked), endDate)
                    }
                    pickingStartDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pickingStartDate = false }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }

    if (pickingEndDate) {
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis() + 86400000L)
        DatePickerDialog(
            onDismissRequest = { pickingEndDate = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { ms ->
                        val picked = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate()
                        viewModel.updateDates(startDate, DateUtils.localDateToString(picked))
                    }
                    pickingEndDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pickingEndDate = false }) { Text("Cancel") } }
        ) { DatePicker(state = datePickerState) }
    }
}

@Composable
private fun CategoryHeroCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = ObsidianCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Surface(shape = RoundedCornerShape(12.dp), color = accent.copy(alpha = 0.2f), modifier = Modifier.size(40.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = accent, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(2.dp))
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
        }
    }
}

@Composable
private fun ReviewCard(userName: String, vehicleModel: String, rating: Double, comment: String) {
    ElevatedCard(modifier = Modifier.width(260.dp), shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(userName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                RatingBar(rating = rating, size = 14.dp)
            }
            Text("Rented: $vehicleModel", style = MaterialTheme.typography.labelSmall, color = RoyalBlue)
            Spacer(Modifier.height(6.dp))
            Text("“$comment”", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 3)
        }
    }
}
