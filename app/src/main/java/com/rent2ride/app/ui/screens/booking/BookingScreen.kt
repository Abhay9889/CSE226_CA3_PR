package com.rent2ride.app.ui.screens.booking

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
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.rent2ride.app.domain.model.Booking
import com.rent2ride.app.domain.model.Quote
import com.rent2ride.app.domain.model.Vehicle
import com.rent2ride.app.domain.repository.BookingRepository
import com.rent2ride.app.domain.repository.OfferRepository
import com.rent2ride.app.domain.repository.VehicleRepository
import com.rent2ride.app.ui.components.*
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.ui.theme.RoyalBlue
import com.rent2ride.app.ui.theme.SuccessGreen
import com.rent2ride.app.util.Constants
import com.rent2ride.app.util.DateUtils
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

@HiltViewModel
class BookingViewModel @Inject constructor(
    private val bookingRepository: BookingRepository,
    private val vehicleRepository: VehicleRepository,
    private val offerRepository: OfferRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val vehicleId: String = savedStateHandle.get<String>("vehicleId") ?: ""
    private val initialColor = savedStateHandle.get<String>("color")?.takeIf { it.isNotBlank() }
    private val initialStart = savedStateHandle.get<String>("startDate")?.takeIf { it.isNotBlank() } ?: DateUtils.todayString()
    private val initialEnd = savedStateHandle.get<String>("endDate")?.takeIf { it.isNotBlank() } ?: DateUtils.tomorrowString()

    private val _vehicleState = MutableStateFlow<Resource<Vehicle>>(Resource.Loading())
    val vehicleState = _vehicleState.asStateFlow()

    private val _quoteState = MutableStateFlow<Resource<Quote>?>(null)
    val quoteState = _quoteState.asStateFlow()

    private val _bookingState = MutableStateFlow<Resource<Booking>?>(null)
    val bookingState = _bookingState.asStateFlow()

    private val _couponMessage = MutableStateFlow<Pair<Boolean, String>?>(null)
    val couponMessage = _couponMessage.asStateFlow()

    val startDate = MutableStateFlow(initialStart)
    val endDate = MutableStateFlow(initialEnd)
    val rentalType = MutableStateFlow("DAILY")
    val durationHours = MutableStateFlow(6)
    val selectedColor = MutableStateFlow(initialColor)
    val couponCode = MutableStateFlow("")
    val appliedCoupon = MutableStateFlow<String?>(null)
    val deliveryMode = MutableStateFlow("HUB_PICKUP")

    init { loadVehicle() }

    fun loadVehicle() {
        viewModelScope.launch {
            val res = vehicleRepository.getVehicleById(vehicleId)
            _vehicleState.value = res
            val v = (res as? Resource.Success)?.data
            if (v != null && selectedColor.value == null && v.colors.isNotEmpty()) {
                selectedColor.value = v.colors.first().colorName
            }
        }
    }

    fun updateStartDate(newStart: String) {
        startDate.value = newStart
        if (endDate.value < newStart) endDate.value = newStart
        calculateQuote()
    }

    fun updateEndDate(newEnd: String) {
        endDate.value = if (newEnd < startDate.value) startDate.value else newEnd
        calculateQuote()
    }

    fun applyCoupon() {
        val code = couponCode.value.trim()
        if (code.isBlank()) {
            appliedCoupon.value = null
            _couponMessage.value = null
            calculateQuote()
            return
        }
        viewModelScope.launch {
            when (val res = offerRepository.validateCoupon(code, vehicleId, startDate.value, endDate.value)) {
                is Resource.Success -> {
                    appliedCoupon.value = res.data?.code ?: code
                    _couponMessage.value = true to (res.data?.message ?: "Coupon applied!")
                    calculateQuote()
                }
                is Resource.Error -> {
                    appliedCoupon.value = null
                    _couponMessage.value = false to (res.message ?: "Invalid coupon")
                    calculateQuote()
                }
                else -> {}
            }
        }
    }

    fun calculateQuote() {
        viewModelScope.launch {
            _quoteState.value = Resource.Loading()
            val isHourly = rentalType.value == "HOURLY"
            val effectiveEnd = if (isHourly) startDate.value else endDate.value
            _quoteState.value = bookingRepository.calculateQuote(
                vehicleId = vehicleId,
                startDate = startDate.value,
                endDate = effectiveEnd,
                deliveryMode = deliveryMode.value,
                couponCode = appliedCoupon.value,
                rentalType = rentalType.value,
                durationHours = if (isHourly) durationHours.value else null
            )
        }
    }

    fun confirmBooking() {
        viewModelScope.launch {
            _bookingState.value = Resource.Loading()
            val isHourly = rentalType.value == "HOURLY"
            val effectiveEnd = if (isHourly) startDate.value else endDate.value
            _bookingState.value = bookingRepository.createBooking(
                vehicleId = vehicleId,
                pickupHub = "Law Gate Office",
                startDate = startDate.value,
                endDate = effectiveEnd,
                deliveryMode = deliveryMode.value,
                selectedColor = selectedColor.value,
                couponCode = appliedCoupon.value,
                rentalType = rentalType.value,
                durationHours = if (isHourly) durationHours.value else null
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(navController: NavController, viewModel: BookingViewModel = hiltViewModel()) {
    val vehicleState by viewModel.vehicleState.collectAsStateWithLifecycle()
    val quoteState by viewModel.quoteState.collectAsStateWithLifecycle()
    val bookingState by viewModel.bookingState.collectAsStateWithLifecycle()
    val startDate by viewModel.startDate.collectAsStateWithLifecycle()
    val endDate by viewModel.endDate.collectAsStateWithLifecycle()
    val rentalType by viewModel.rentalType.collectAsStateWithLifecycle()
    val durationHours by viewModel.durationHours.collectAsStateWithLifecycle()
    val selectedColor by viewModel.selectedColor.collectAsStateWithLifecycle()
    val couponCode by viewModel.couponCode.collectAsStateWithLifecycle()
    val couponMessage by viewModel.couponMessage.collectAsStateWithLifecycle()
    val deliveryMode by viewModel.deliveryMode.collectAsStateWithLifecycle()

    var pickingStartDate by remember { mutableStateOf(false) }
    var pickingEndDate by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(bookingState) {
        if (bookingState is Resource.Success) {
            val id = (bookingState as Resource.Success<Booking>).data?.id ?: ""
            navController.navigate(Screen.Payment.createRoute(id)) {
                popUpTo(Screen.Booking.route) { inclusive = true }
            }
        }
        if (bookingState is Resource.Error) {
            snackbarHostState.showSnackbar(bookingState?.message ?: "Booking failed")
        }
    }

    LaunchedEffect(startDate, endDate, deliveryMode, rentalType, durationHours) {
        viewModel.calculateQuote()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Configure Booking") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when (val vs = vehicleState) {
            is Resource.Loading -> LoadingScreen(Modifier.padding(padding))
            is Resource.Error -> ErrorScreen(vs.message ?: "Error", { viewModel.loadVehicle() }, Modifier.padding(padding))
            is Resource.Success -> {
                val vehicle = vs.data ?: return@Scaffold
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    // Vehicle summary
                    ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            VehicleAsyncImage(
                                url = vehicle.imageUrl,
                                contentDescription = vehicle.model,
                                modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(vehicle.model, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(vehicle.brandName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                PriceTag(vehicle.pricePerDay)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Rental Type (Daily vs Hourly)
                    Text("Rental Plan", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = rentalType == "DAILY",
                            onClick = { viewModel.rentalType.value = "DAILY" },
                            shape = SegmentedButtonDefaults.itemShape(0, 2)
                        ) { Text("Daily (₹${vehicle.pricePerDay.toInt()}/d)") }
                        SegmentedButton(
                            selected = rentalType == "HOURLY",
                            onClick = { viewModel.rentalType.value = "HOURLY" },
                            enabled = vehicle.pricePerHour > 0,
                            shape = SegmentedButtonDefaults.itemShape(1, 2)
                        ) { Text("Hourly (₹${vehicle.pricePerHour.toInt()}/hr)") }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Dates or Hours
                    Text(if (rentalType == "HOURLY") "Ride Date & Package" else "Ride Dates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    if (rentalType == "HOURLY") {
                        Box(modifier = Modifier.fillMaxWidth().clickable { pickingStartDate = true }) {
                            OutlinedTextField(
                                value = DateUtils.formatDate(startDate),
                                onValueChange = {},
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("Ride Date") },
                                enabled = false,
                                leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledLeadingIconColor = RoyalBlue
                                )
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(Constants.HOURLY_PACKAGES) { hrs ->
                                FilterChip(
                                    selected = durationHours == hrs,
                                    onClick = { viewModel.durationHours.value = hrs },
                                    label = { Text("$hrs Hours") }
                                )
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(modifier = Modifier.weight(1f).clickable { pickingStartDate = true }) {
                                OutlinedTextField(
                                    value = DateUtils.formatDate(startDate),
                                    onValueChange = {},
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Start Date") },
                                    enabled = false,
                                    leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        disabledLeadingIconColor = RoyalBlue
                                    )
                                )
                            }
                            Box(modifier = Modifier.weight(1f).clickable { pickingEndDate = true }) {
                                OutlinedTextField(
                                    value = DateUtils.formatDate(endDate),
                                    onValueChange = {},
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("End Date") },
                                    enabled = false,
                                    leadingIcon = { Icon(Icons.Rounded.CalendarMonth, null) },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        disabledLeadingIconColor = RoyalBlue
                                    )
                                )
                            }
                        }
                    }

                    // Color selection removed per request

                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = "Law Gate Office · LPU Phagwara",
                        onValueChange = {},
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Pickup Hub") },
                        readOnly = true,
                        leadingIcon = { Icon(Icons.Rounded.LocationOn, null) }
                    )

                    Spacer(Modifier.height(16.dp))
                    Text("Handover Mode", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("HUB_PICKUP" to "Hub Pickup", "DOORSTEP" to "Doorstep Delivery").forEach { (mode, label) ->
                            FilterChip(
                                selected = deliveryMode == mode,
                                onClick = { viewModel.deliveryMode.value = mode },
                                label = { Text(label) }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = couponCode,
                            onValueChange = { viewModel.couponCode.value = it.uppercase() },
                            modifier = Modifier.weight(1f),
                            label = { Text("Promo / Coupon Code") },
                            leadingIcon = { Icon(Icons.Rounded.LocalOffer, null) },
                            singleLine = true
                        )
                        FilledTonalButton(
                            onClick = { viewModel.applyCoupon() },
                            modifier = Modifier.height(54.dp)
                        ) { Text("Apply") }
                    }
                    couponMessage?.let { (ok, msg) ->
                        Spacer(Modifier.height(4.dp))
                        Text(msg, style = MaterialTheme.typography.bodySmall, color = if (ok) SuccessGreen else MaterialTheme.colorScheme.error)
                    }

                    Spacer(Modifier.height(16.dp))

                    // Price breakdown
                    when (val qs = quoteState) {
                        is Resource.Success -> {
                            val q = qs.data ?: return@Column
                            ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text("Fare Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(8.dp))
                                    PriceRow("Package", q.breakdownNote.ifBlank { "${q.durationDays} days" })
                                    PriceRow("Base Tariff", "₹${q.baseTariff.toInt()}")
                                    PriceRow("Helmet & RSA Fee", "₹${q.helmetRsaFee.toInt()}")
                                    if (q.discountAmount > 0) PriceRow("Discount", "-₹${q.discountAmount.toInt()}")
                                    PriceRow("GST (18%)", "₹${String.format("%.2f", q.gstAmount)}")
                                    HorizontalDivider(Modifier.padding(vertical = 8.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("Total Payable", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("₹${String.format("%.2f", q.totalAmount)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = SuccessGreen)
                                    }
                                }
                            }
                        }
                        is Resource.Loading -> Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                        is Resource.Error -> Text(qs.message ?: "Quote error", color = MaterialTheme.colorScheme.error)
                        null -> {}
                    }

                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = { viewModel.confirmBooking() },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        enabled = bookingState !is Resource.Loading,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (bookingState is Resource.Loading) {
                            CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text("Proceed to Payment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }

    if (pickingStartDate) {
        val dp = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
        DatePickerDialog(
            onDismissRequest = { pickingStartDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dp.selectedDateMillis?.let { ms ->
                        val d = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate()
                        viewModel.updateStartDate(DateUtils.localDateToString(d))
                    }
                    pickingStartDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pickingStartDate = false }) { Text("Cancel") } }
        ) { DatePicker(state = dp) }
    }

    if (pickingEndDate) {
        val dp = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis() + 86400000L)
        DatePickerDialog(
            onDismissRequest = { pickingEndDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dp.selectedDateMillis?.let { ms ->
                        val d = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate()
                        viewModel.updateEndDate(DateUtils.localDateToString(d))
                    }
                    pickingEndDate = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { pickingEndDate = false }) { Text("Cancel") } }
        ) { DatePicker(state = dp) }
    }
}

@Composable
private fun PriceRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}
