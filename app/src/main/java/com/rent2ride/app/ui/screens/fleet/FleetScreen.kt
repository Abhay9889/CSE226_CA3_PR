package com.rent2ride.app.ui.screens.fleet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rent2ride.app.domain.model.Brand
import com.rent2ride.app.ui.components.*
import com.rent2ride.app.ui.navigation.BottomNavBar
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.util.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FleetScreen(navController: NavController, viewModel: FleetViewModel = hiltViewModel()) {
    val vehiclesState by viewModel.vehiclesState.collectAsStateWithLifecycle()
    val brandsState by viewModel.brandsState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val selectedBrand by viewModel.selectedBrand.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val savedOnly by viewModel.savedOnly.collectAsStateWithLifecycle()
    val savedWishlistIds by viewModel.savedWishlistIds.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Explore Fleet", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.toggleSavedOnly() }) {
                        Icon(
                            imageVector = if (savedOnly) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = "Saved",
                            tint = if (savedOnly) Color(0xFFEF4444) else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (selectedBrand != null || selectedCategory != null || searchQuery.isNotBlank() || savedOnly) {
                        IconButton(onClick = { viewModel.clearFilters() }) {
                            Icon(Icons.Rounded.Clear, "Clear filters")
                        }
                    }
                    IconButton(onClick = { viewModel.loadVehicles(); viewModel.loadBrands() }) {
                        Icon(Icons.Rounded.Refresh, "Refresh")
                    }
                }
            )
        },
        bottomBar = { BottomNavBar(navController) },
        floatingActionButton = {
            FloatingAiHelpFab(onClick = { navController.navigate(Screen.AiChat.route) })
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Search
            R2RSearchBar(
                query = searchQuery,
                onQueryChange = { viewModel.updateSearch(it) },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )

            // Type tabs
            TabRow(selectedTabIndex = when (selectedType) { null -> 0; "BIKE" -> 1; "CAR" -> 2; else -> 0 }) {
                Tab(selected = selectedType == null, onClick = { viewModel.selectType(null) }) { Text("All", Modifier.padding(12.dp)) }
                Tab(selected = selectedType == "BIKE", onClick = { viewModel.selectType("BIKE") }) { Text("Bikes", Modifier.padding(12.dp)) }
                Tab(selected = selectedType == "CAR", onClick = { viewModel.selectType("CAR") }) { Text("Cars", Modifier.padding(12.dp)) }
            }

            // Brand chips (filtering out 0-vehicle brands like Hyundai unless active)
            if (brandsState is Resource.Success) {
                val brands = (brandsState as Resource.Success<List<Brand>>).data ?: emptyList()
                val filteredBrands = brands.filter { brand ->
                    (brand.vehicleCount > 0 || selectedBrand == brand.id) &&
                        (selectedType == null || brand.type == selectedType)
                }
                if (filteredBrands.isNotEmpty()) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredBrands, key = { it.id }) { b ->
                            BrandChip(
                                brand = b,
                                isSelected = selectedBrand == b.id,
                                onClick = { viewModel.selectBrand(b.id) }
                            )
                        }
                    }
                }
            }

            // Category chips
            val categories = when (selectedType) {
                "CAR" -> listOf("SUV", "COMPACT_SUV", "HATCHBACK")
                "BIKE" -> listOf("CRUISER", "ROADSTER", "CLASSIC", "ADVENTURE", "NAKED", "SCOOTER", "SCRAMBLER")
                else -> listOf("CRUISER", "ROADSTER", "SUV", "ADVENTURE", "CLASSIC", "COMPACT_SUV", "HATCHBACK", "SCOOTER")
            }
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { viewModel.selectCategory(cat) },
                        label = { Text(cat.replace("_", " ")) }
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Vehicle Grid
            when (val state = vehiclesState) {
                is Resource.Loading -> LoadingScreen(message = "Loading Rent2Ride fleet...")
                is Resource.Error -> ErrorScreen(state.message ?: "Error loading fleet", onRetry = { viewModel.loadVehicles() })
                is Resource.Success -> {
                    val rawVehicles = state.data ?: emptyList()
                    val vehicles = if (savedOnly) rawVehicles.filter { savedWishlistIds.contains(it.id) } else rawVehicles
                    if (vehicles.isEmpty()) {
                        EmptyState(
                            title = if (savedOnly) "No saved vehicles yet" else "No vehicles found",
                            subtitle = if (savedOnly) "Tap the heart icon on any vehicle to save it here" else "Try clearing filters or switching vehicle type"
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 84.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(vehicles, key = { it.id }) { vehicle ->
                                VehicleCard(
                                    vehicle = vehicle,
                                    isWishlisted = savedWishlistIds.contains(vehicle.id),
                                    onWishlistToggle = { viewModel.toggleWishlist(vehicle.id) },
                                    onClick = { navController.navigate(Screen.VehicleDetail.createRoute(vehicle.id)) },
                                    onBookClick = {
                                        if (viewModel.isLoggedIn) {
                                            navController.navigate(Screen.Booking.createRoute(vehicle.id))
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
        }
    }
}
