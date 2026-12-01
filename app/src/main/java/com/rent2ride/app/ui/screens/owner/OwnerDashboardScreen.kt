package com.rent2ride.app.ui.screens.owner

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.rent2ride.app.data.remote.dto.OwnerVehicleDto
import com.rent2ride.app.domain.repository.OwnerRepository
import com.rent2ride.app.ui.components.EmptyState
import com.rent2ride.app.ui.components.ErrorScreen
import com.rent2ride.app.ui.components.LoadingScreen
import com.rent2ride.app.ui.components.VehicleAsyncImage
import com.rent2ride.app.ui.theme.SuccessGreen
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OwnerDashboardViewModel @Inject constructor(
    private val ownerRepository: OwnerRepository
) : ViewModel() {
    private val _vehiclesState = MutableStateFlow<Resource<List<OwnerVehicleDto>>>(Resource.Loading())
    val vehiclesState = _vehiclesState.asStateFlow()

    private val _bookingsState = MutableStateFlow<Resource<List<Map<String, Any?>>>>(Resource.Loading())
    val bookingsState = _bookingsState.asStateFlow()

    init { loadAll() }

    fun loadAll() {
        viewModelScope.launch {
            _vehiclesState.value = Resource.Loading()
            _vehiclesState.value = ownerRepository.getMyVehicles()
        }
        viewModelScope.launch {
            _bookingsState.value = Resource.Loading()
            _bookingsState.value = ownerRepository.getMyBookings()
        }
    }

    fun toggleAvailability(vehicle: OwnerVehicleDto) {
        viewModelScope.launch {
            ownerRepository.updateAvailability(vehicle.id, !vehicle.isAvailable, vehicle.stockCount)
            _vehiclesState.value = ownerRepository.getMyVehicles()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerDashboardScreen(navController: NavController, viewModel: OwnerDashboardViewModel = hiltViewModel()) {
    val vehiclesState by viewModel.vehiclesState.collectAsStateWithLifecycle()
    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    var tabIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Owner Partner Portal", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.loadAll() }) { Icon(Icons.Rounded.Refresh, "Refresh") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tabIndex) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }) { Text("My Fleet", Modifier.padding(14.dp)) }
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }) { Text("Fleet Bookings", Modifier.padding(14.dp)) }
            }

            if (tabIndex == 0) {
                when (val vs = vehiclesState) {
                    is Resource.Loading -> LoadingScreen()
                    is Resource.Error -> ErrorScreen(vs.message ?: "Error", { viewModel.loadAll() })
                    is Resource.Success -> {
                        val list = vs.data ?: emptyList()
                        if (list.isEmpty()) EmptyState("No vehicles assigned", "Your partner vehicles will appear here")
                        else LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(list, key = { it.id }) { v ->
                                ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        VehicleAsyncImage(v.resolvedImageUrl, v.model, Modifier.size(68.dp).clip(RoundedCornerShape(12.dp)))
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(v.model, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            Text("${v.brandName ?: ""} · Stock ${v.stockCount}", style = MaterialTheme.typography.bodySmall)
                                            Text("₹${v.pricePerDay.toInt()}/day", color = SuccessGreen, fontWeight = FontWeight.SemiBold)
                                        }
                                        Switch(checked = v.isAvailable, onCheckedChange = { viewModel.toggleAvailability(v) })
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                when (val bs = bookingsState) {
                    is Resource.Loading -> LoadingScreen()
                    is Resource.Error -> ErrorScreen(bs.message ?: "Error", { viewModel.loadAll() })
                    is Resource.Success -> {
                        val list = bs.data ?: emptyList()
                        if (list.isEmpty()) EmptyState("No partner bookings", "Incoming rider reservations will appear here")
                        else LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(list) { b ->
                                ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                                    Column(Modifier.padding(14.dp)) {
                                        Text("${b["vehicleModel"] ?: "Vehicle"}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Ref: ${b["bookingReference"] ?: b["id"] ?: "-"} · Status: ${b["status"] ?: "-"}", style = MaterialTheme.typography.bodySmall)
                                        Text("Dates: ${b["startDate"] ?: ""} → ${b["endDate"] ?: ""}", style = MaterialTheme.typography.bodySmall)
                                         Text("Rider: ${b["riderName"] ?: "-"} (${b["riderEmail"] ?: "-"})", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
