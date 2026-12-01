package com.rent2ride.app.ui.screens.booking

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.rent2ride.app.domain.model.Booking
import com.rent2ride.app.domain.repository.BookingRepository
import com.rent2ride.app.ui.components.*
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.ui.theme.RoyalBlue
import com.rent2ride.app.ui.theme.SuccessGreen
import com.rent2ride.app.util.DateUtils
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookingDetailViewModel @Inject constructor(
    private val bookingRepository: BookingRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val bookingId: String = savedStateHandle.get<String>("bookingId") ?: ""

    private val _bookingState = MutableStateFlow<Resource<Booking>>(Resource.Loading())
    val bookingState = _bookingState.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage = _actionMessage.asStateFlow()

    init { loadBooking() }

    fun loadBooking() {
        viewModelScope.launch {
            _bookingState.value = Resource.Loading()
            _bookingState.value = bookingRepository.getBookingById(bookingId)
        }
    }

    fun extendRide(hours: Int) {
        viewModelScope.launch {
            when (val res = bookingRepository.extendBooking(bookingId, hours)) {
                is Resource.Success -> {
                    _bookingState.value = res
                    _actionMessage.value = "Ride extended by $hours hours!"
                }
                is Resource.Error -> _actionMessage.value = res.message ?: "Could not extend ride"
                else -> {}
            }
        }
    }

    fun cancelBooking() {
        viewModelScope.launch {
            when (val res = bookingRepository.cancelBooking(bookingId)) {
                is Resource.Success -> {
                    _bookingState.value = res
                    _actionMessage.value = "Booking cancelled"
                }
                is Resource.Error -> _actionMessage.value = res.message ?: "Could not cancel"
                else -> {}
            }
        }
    }

    fun clearMessage() { _actionMessage.value = null }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailScreen(navController: NavController, viewModel: BookingDetailViewModel = hiltViewModel()) {
    val bookingState by viewModel.bookingState.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()
    var showExtendDialog by remember { mutableStateOf(false) }
    var selectedExtendHours by remember { mutableIntStateOf(3) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(actionMessage) {
        actionMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ride Pass Details") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when (val bs = bookingState) {
            is Resource.Loading -> LoadingScreen(Modifier.padding(padding))
            is Resource.Error -> ErrorScreen(bs.message ?: "Error", { viewModel.loadBooking() }, Modifier.padding(padding))
            is Resource.Success -> {
                val b = bs.data ?: return@Scaffold
                Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                VehicleAsyncImage(b.vehicleImageUrl, b.vehicleModel, Modifier.size(84.dp).clip(RoundedCornerShape(14.dp)))
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(b.vehicleModel, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                    Text(b.brandName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(Modifier.height(6.dp))
                                    StatusBadge(b.status)
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Surface(shape = RoundedCornerShape(10.dp), color = RoyalBlue.copy(alpha = 0.08f), modifier = Modifier.fillMaxWidth()) {
                                Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Pass Reference", style = MaterialTheme.typography.labelMedium)
                                    Text(b.bookingReference.ifBlank { b.id }, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = RoyalBlue)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Trip Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            DetailRow("Pickup Hub", b.pickupHub.ifBlank { "Law Gate Office" })
                            DetailRow("Schedule", "${DateUtils.formatDate(b.startDate)} → ${DateUtils.formatDate(b.endDate)}")
                            DetailRow("Delivery Mode", b.deliveryMode.replace("_", " "))
                            if (b.selectedColor.isNotBlank()) DetailRow("Color", b.selectedColor)
                            if (b.extensionHours > 0) DetailRow("Extended By", "+${b.extensionHours} hours")
                            HorizontalDivider(Modifier.padding(vertical = 6.dp))
                            DetailRow("Base Tariff", "₹${b.baseTariff.toInt()}")
                            DetailRow("Helmet & RSA", "₹${b.helmetRsaFee.toInt()}")
                            if (b.discountAmount > 0) DetailRow("Discount", "-₹${b.discountAmount.toInt()}")
                            DetailRow("GST", "₹${String.format("%.2f", b.gstAmount)}")
                            HorizontalDivider(Modifier.padding(vertical = 6.dp))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Amount", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("₹${String.format("%.2f", b.totalAmount)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = SuccessGreen)
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))
                    if (b.status in listOf("DRAFT", "PENDING_PAYMENT")) {
                        Button(
                            onClick = { navController.navigate(Screen.Payment.createRoute(b.id)) },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Complete Payment Now", fontWeight = FontWeight.Bold) }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { viewModel.cancelBooking() },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) { Text("Cancel Booking") }
                    }
                    if (b.status in listOf("CONFIRMED", "ACTIVE")) {
                        Button(
                            onClick = { showExtendDialog = true },
                            modifier = Modifier.fillMaxWidth().height(50.dp),
                            shape = RoundedCornerShape(14.dp)
                        ) { Text("Extend Ride Duration") }
                        Spacer(Modifier.height(10.dp))
                    }
                    if (b.status in listOf("COMPLETED", "ACTIVE", "CONFIRMED") && b.vehicleModel.isNotBlank()) {
                        OutlinedButton(
                            onClick = { navController.navigate(Screen.WriteFeedback.createRoute(b.vehicleModel)) },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) { Text("Write a Rider Review") }
                    }
                }
            }
        }
    }

    if (showExtendDialog) {
        AlertDialog(
            onDismissRequest = { showExtendDialog = false },
            title = { Text("Extend Ride") },
            text = {
                Column {
                    Text("Select additional hours:")
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2, 4, 6, 12).forEach { hrs ->
                            FilterChip(
                                selected = selectedExtendHours == hrs,
                                onClick = { selectedExtendHours = hrs },
                                label = { Text("+${hrs}h") }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.extendRide(selectedExtendHours)
                    showExtendDialog = false
                }) { Text("Confirm Extension") }
            },
            dismissButton = { TextButton(onClick = { showExtendDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
    }
}
