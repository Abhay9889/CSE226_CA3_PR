package com.rent2ride.app.ui.screens.payment

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.rent2ride.app.domain.model.Booking
import com.rent2ride.app.domain.model.PaymentOrder
import com.rent2ride.app.domain.model.PaymentVerification
import com.rent2ride.app.domain.model.UpiQrPayment
import com.rent2ride.app.domain.repository.BookingRepository
import com.rent2ride.app.domain.repository.PaymentRepository
import com.rent2ride.app.ui.components.ErrorScreen
import com.rent2ride.app.ui.components.LoadingScreen
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.ui.theme.RoyalBlue
import com.rent2ride.app.ui.theme.SuccessGreen
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val bookingRepository: BookingRepository,
    private val paymentRepository: PaymentRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    val bookingId: String = savedStateHandle.get<String>("bookingId") ?: ""

    private val _bookingState = MutableStateFlow<Resource<Booking>>(Resource.Loading())
    val bookingState = _bookingState.asStateFlow()

    private val _upiQrState = MutableStateFlow<Resource<UpiQrPayment>?>(null)
    val upiQrState = _upiQrState.asStateFlow()

    private val _razorpayState = MutableStateFlow<Resource<PaymentOrder>?>(null)
    val razorpayState = _razorpayState.asStateFlow()

    private val _verifyState = MutableStateFlow<Resource<PaymentVerification>?>(null)
    val verifyState = _verifyState.asStateFlow()

    init { loadBookingAndQr() }

    fun loadBookingAndQr() {
        viewModelScope.launch {
            _bookingState.value = Resource.Loading()
            val bookingRes = bookingRepository.getBookingById(bookingId)
            _bookingState.value = bookingRes
            if (bookingRes is Resource.Success) {
                generateUpiQr()
            }
        }
    }

    fun generateUpiQr() {
        viewModelScope.launch {
            _upiQrState.value = Resource.Loading()
            _upiQrState.value = paymentRepository.generateUpiQr(bookingId, "UPI_QR", null)
        }
    }

    fun createRazorpayOrder() {
        viewModelScope.launch {
            _razorpayState.value = Resource.Loading()
            _razorpayState.value = paymentRepository.createRazorpayOrder(bookingId, "Android App Checkout")
        }
    }

    fun verifyUpi(transactionRef: String, utr: String?) {
        viewModelScope.launch {
            _verifyState.value = Resource.Loading()
            _verifyState.value = paymentRepository.verifyUpiPayment(transactionRef, utr?.ifBlank { null })
        }
    }

    fun checkStatus(transactionRef: String) {
        viewModelScope.launch {
            _verifyState.value = Resource.Loading()
            val st = paymentRepository.getPaymentStatus(transactionRef)
            _verifyState.value = when (st) {
                is Resource.Success -> {
                    if (st.data.equals("SUCCESS", true) || st.data.equals("PAID", true) || st.data.equals("SETTLED", true)) {
                        Resource.Success(PaymentVerification(transactionRef = transactionRef, status = st.data ?: "SUCCESS"))
                    } else {
                        Resource.Error("Current status: ${st.data ?: "PENDING"}. Complete UPI payment and enter UTR or check again.")
                    }
                }
                is Resource.Error -> Resource.Error(st.message ?: "Status check failed")
                is Resource.Loading -> Resource.Loading()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(navController: NavController, viewModel: PaymentViewModel = hiltViewModel()) {
    val bookingState by viewModel.bookingState.collectAsStateWithLifecycle()
    val upiQrState by viewModel.upiQrState.collectAsStateWithLifecycle()
    val razorpayState by viewModel.razorpayState.collectAsStateWithLifecycle()
    val verifyState by viewModel.verifyState.collectAsStateWithLifecycle()

    var utrNumber by remember { mutableStateOf("") }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(verifyState) {
        when (verifyState) {
            is Resource.Success -> {
                val bookingRef = (bookingState as? Resource.Success)?.data?.bookingReference ?: viewModel.bookingId
                navController.navigate(Screen.BookingConfirmation.createRoute(bookingRef)) {
                    popUpTo(Screen.Home.route)
                }
            }
            is Resource.Error -> snackbarHostState.showSnackbar(verifyState?.message ?: "Verification failed")
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("UPI & Razorpay Checkout") },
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
            is Resource.Loading -> LoadingScreen(Modifier.padding(padding), "Preparing secure checkout...")
            is Resource.Error -> ErrorScreen(bs.message ?: "Could not load booking", { viewModel.loadBookingAndQr() }, Modifier.padding(padding))
            is Resource.Success -> {
                val booking = bs.data ?: return@Scaffold
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Booking summary
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column {
                                    Text(booking.vehicleModel, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(booking.bookingReference.ifBlank { booking.id }, style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace, color = RoyalBlue)
                                }
                                Text("₹${String.format("%.2f", booking.totalAmount)}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = SuccessGreen)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Pickup: ${booking.pickupHub}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // UPI QR Section
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.QrCode2, null, tint = RoyalBlue)
                                Text("Instant UPI Payment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(12.dp))

                            when (val qr = upiQrState) {
                                is Resource.Loading -> CircularProgressIndicator(Modifier.padding(24.dp))
                                is Resource.Error -> {
                                    Text(qr.message ?: "UPI QR unavailable", color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                                    Spacer(Modifier.height(8.dp))
                                    OutlinedButton(onClick = { viewModel.generateUpiQr() }) { Text("Retry QR") }
                                }
                                is Resource.Success -> {
                                    val qrData = qr.data ?: return@Column
                                    val bitmap = remember(qrData.qrImageBase64) {
                                        try {
                                            val clean = qrData.qrImageBase64.substringAfter("base64,")
                                            val bytes = Base64.decode(clean, Base64.DEFAULT)
                                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                        } catch (_: Exception) {
                                            null
                                        }
                                    }

                                    if (bitmap != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(210.dp)
                                                .background(Color.White, RoundedCornerShape(14.dp))
                                                .padding(10.dp)
                                        ) {
                                            Image(
                                                bitmap = bitmap.asImageBitmap(),
                                                contentDescription = "UPI QR Code",
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }

                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "Ref: ${qrData.transactionRef}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    val launchUri = qrData.intentLinks["generic"] ?: qrData.qrPayload
                                    if (launchUri.isNotBlank()) {
                                        Spacer(Modifier.height(12.dp))
                                        Button(
                                            onClick = {
                                                try {
                                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(launchUri)))
                                                } catch (_: Exception) {}
                                            },
                                            modifier = Modifier.fillMaxWidth().height(48.dp),
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Outlined.AccountBalanceWallet, null, Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Open UPI App (GPay / PhonePe / Paytm)")
                                        }
                                    }

                                    Spacer(Modifier.height(14.dp))
                                    OutlinedTextField(
                                        value = utrNumber,
                                        onValueChange = { utrNumber = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("UPI UTR / Transaction ID (12 digits)") },
                                        placeholder = { Text("Enter UTR after paying") },
                                        singleLine = true
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { viewModel.verifyUpi(qrData.transactionRef, utrNumber) },
                                            modifier = Modifier.weight(1f),
                                            enabled = verifyState !is Resource.Loading && utrNumber.isNotBlank()
                                        ) {
                                            Text("Verify UTR")
                                        }
                                        OutlinedButton(
                                            onClick = { viewModel.checkStatus(qrData.transactionRef) },
                                            modifier = Modifier.weight(1f),
                                            enabled = verifyState !is Resource.Loading
                                        ) {
                                            Text("Check Status")
                                        }
                                    }
                                }
                                null -> {}
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    // Razorpay Card/NetBanking option
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.CreditCard, null, tint = RoyalBlue)
                                Text("Razorpay Cards / NetBanking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text("Generate a Razorpay order reference for Cards, NetBanking & Wallets.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(10.dp))
                            when (val rz = razorpayState) {
                                is Resource.Success -> {
                                    val order = rz.data
                                    Surface(shape = RoundedCornerShape(10.dp), color = SuccessGreen.copy(alpha = 0.1f), modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.padding(12.dp)) {
                                            Text("Order ID: ${order?.orderId}", fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                            Text("Txn Ref: ${order?.transactionRef}", style = MaterialTheme.typography.labelSmall)
                                            Text("Amount: ₹${order?.amount}", style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                                        }
                                    }
                                }
                                is Resource.Error -> Text(rz.message ?: "Razorpay unavailable", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                else -> {}
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { viewModel.createRazorpayOrder() },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = razorpayState !is Resource.Loading
                            ) {
                                Text(if (razorpayState is Resource.Loading) "Creating Order..." else "Create Razorpay Order")
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    TextButton(onClick = {
                        navController.navigate(Screen.BookingConfirmation.createRoute(booking.bookingReference.ifBlank { booking.id })) {
                            popUpTo(Screen.Home.route)
                        }
                    }) {
                        Text("Pay Later at Law Gate Pickup Hub")
                    }
                }
            }
        }
    }
}
