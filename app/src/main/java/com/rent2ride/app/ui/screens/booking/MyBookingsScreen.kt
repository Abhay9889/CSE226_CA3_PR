package com.rent2ride.app.ui.screens.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.rent2ride.app.domain.model.Booking
import com.rent2ride.app.domain.repository.AuthRepository
import com.rent2ride.app.domain.repository.BookingRepository
import com.rent2ride.app.ui.components.*
import com.rent2ride.app.ui.navigation.BottomNavBar
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyBookingsViewModel @Inject constructor(
    private val bookingRepository: BookingRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _bookingsState = MutableStateFlow<Resource<List<Booking>>>(Resource.Loading())
    val bookingsState = _bookingsState.asStateFlow()

    val selectedTab = MutableStateFlow(0)
    private val tabs = listOf("All", "DRAFT", "PENDING_PAYMENT", "CONFIRMED", "ACTIVE", "COMPLETED", "CANCELLED")
    val isLoggedIn: Boolean get() = authRepository.isLoggedIn()

    fun getTabLabel(idx: Int) = tabs[idx].replace("_", " ")

    init { loadBookings() }

    fun loadBookings() {
        if (!isLoggedIn) return
        viewModelScope.launch {
            _bookingsState.value = Resource.Loading()
            _bookingsState.value = bookingRepository.getMyBookings()
        }
    }

    fun cancelBooking(id: String) {
        viewModelScope.launch {
            bookingRepository.cancelBooking(id)
            loadBookings()
        }
    }

    fun selectTab(idx: Int) { selectedTab.value = idx }

    fun filteredBookings(all: List<Booking>): List<Booking> {
        val tab = selectedTab.value
        return if (tab == 0) all else all.filter { it.status == tabs[tab] }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyBookingsScreen(navController: NavController, viewModel: MyBookingsViewModel = hiltViewModel()) {
    val bookingsState by viewModel.bookingsState.collectAsStateWithLifecycle()
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    var showCancelDialog by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Ride Passes", fontWeight = FontWeight.Bold) },
                actions = {
                    if (viewModel.isLoggedIn) {
                        IconButton(onClick = { viewModel.loadBookings() }) {
                            Icon(Icons.Rounded.Refresh, "Refresh")
                        }
                    }
                }
            )
        },
        bottomBar = { BottomNavBar(navController) }
    ) { padding ->
        if (!viewModel.isLoggedIn) {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Outlined.CalendarMonth, null, Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(16.dp))
                Text("Your ride passes live here", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(8.dp))
                Text("Sign in to view your bookings, UPI payment status, and ride receipts.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = { navController.navigate(Screen.Login.route) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Log In") }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { navController.navigate(Screen.Fleet.createRoute()) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Browse Our Rides First") }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                ScrollableTabRow(selectedTabIndex = selectedTab) {
                    (0..6).forEach { idx ->
                        Tab(selected = selectedTab == idx, onClick = { viewModel.selectTab(idx) }) {
                            Text(viewModel.getTabLabel(idx), modifier = Modifier.padding(12.dp))
                        }
                    }
                }
                when (val state = bookingsState) {
                    is Resource.Loading -> LoadingScreen()
                    is Resource.Error -> ErrorScreen(state.message ?: "Error", { viewModel.loadBookings() })
                    is Resource.Success -> {
                        val filtered = viewModel.filteredBookings(state.data ?: emptyList())
                        if (filtered.isEmpty()) {
                            EmptyState(
                                "No ${viewModel.getTabLabel(selectedTab).lowercase()} bookings",
                                "Book a bike or car from the Fleet tab to get started"
                            )
                        } else {
                            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(filtered, key = { it.id }) { booking ->
                                    BookingCard(
                                        booking = booking,
                                        onPayNow = if (booking.status in listOf("DRAFT", "PENDING_PAYMENT")) {
                                            { navController.navigate(Screen.Payment.createRoute(booking.id)) }
                                        } else null,
                                        onCancel = if (booking.status in listOf("DRAFT", "PENDING_PAYMENT")) {
                                            { showCancelDialog = booking.id }
                                        } else null,
                                        onWriteReview = if (booking.status in listOf("COMPLETED", "ACTIVE", "CONFIRMED")) {
                                            { navController.navigate(Screen.WriteFeedback.createRoute(booking.vehicleModel)) }
                                        } else null,
                                        onClick = { navController.navigate(Screen.BookingDetail.createRoute(booking.id)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    showCancelDialog?.let { id ->
        AlertDialog(
            onDismissRequest = { showCancelDialog = null },
            title = { Text("Cancel Booking?") },
            text = { Text("Are you sure you want to cancel this booking?") },
            confirmButton = {
                TextButton(onClick = { viewModel.cancelBooking(id); showCancelDialog = null }) {
                    Text("Yes, Cancel", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { showCancelDialog = null }) { Text("No") } }
        )
    }
}
