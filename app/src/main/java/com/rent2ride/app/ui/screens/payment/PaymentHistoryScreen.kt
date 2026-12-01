package com.rent2ride.app.ui.screens.payment

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.rent2ride.app.domain.model.PaymentHistoryItem
import com.rent2ride.app.domain.model.PaymentReceipt
import com.rent2ride.app.domain.repository.PaymentRepository
import com.rent2ride.app.ui.components.EmptyState
import com.rent2ride.app.ui.components.ErrorScreen
import com.rent2ride.app.ui.components.LoadingScreen
import com.rent2ride.app.ui.components.StatusBadge
import com.rent2ride.app.ui.theme.SuccessGreen
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PaymentHistoryViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository
) : ViewModel() {
    private val _paymentsState = MutableStateFlow<Resource<List<PaymentHistoryItem>>>(Resource.Loading())
    val paymentsState = _paymentsState.asStateFlow()

    private val _receiptState = MutableStateFlow<Resource<PaymentReceipt>?>(null)
    val receiptState = _receiptState.asStateFlow()

    init { loadPayments() }

    fun loadPayments() {
        viewModelScope.launch {
            _paymentsState.value = Resource.Loading()
            _paymentsState.value = paymentRepository.getMyPayments()
        }
    }

    fun loadReceipt(transactionRef: String) {
        viewModelScope.launch {
            _receiptState.value = Resource.Loading()
            _receiptState.value = paymentRepository.getPaymentReceipt(transactionRef)
        }
    }

    fun dismissReceipt() { _receiptState.value = null }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentHistoryScreen(navController: NavController, viewModel: PaymentHistoryViewModel = hiltViewModel()) {
    val paymentsState by viewModel.paymentsState.collectAsStateWithLifecycle()
    val receiptState by viewModel.receiptState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment History") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        when (val state = paymentsState) {
            is Resource.Loading -> LoadingScreen(Modifier.padding(padding))
            is Resource.Error -> ErrorScreen(state.message ?: "Error", { viewModel.loadPayments() }, Modifier.padding(padding))
            is Resource.Success -> {
                val items = state.data ?: emptyList()
                if (items.isEmpty()) {
                    EmptyState("No payments yet", "Completed UPI and Razorpay transactions will appear here", Icons.AutoMirrored.Outlined.ReceiptLong, Modifier.padding(padding))
                } else {
                    LazyColumn(modifier = Modifier.padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(items, key = { it.id }) { item ->
                            ElevatedCard(
                                onClick = { if (item.transactionRef.isNotBlank()) viewModel.loadReceipt(item.transactionRef) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(item.bookingReference.ifBlank { item.transactionRef }, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                                        Text("₹${String.format("%.2f", item.amount)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SuccessGreen)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(item.paymentMethod.ifBlank { "UPI" }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        StatusBadge(item.status)
                                    }
                                    if (item.createdAt.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(item.createdAt.take(16).replace("T", " "), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    receiptState?.let { rs ->
        AlertDialog(
            onDismissRequest = { viewModel.dismissReceipt() },
            title = { Text("Payment Receipt") },
            text = {
                when (rs) {
                    is Resource.Loading -> Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    is Resource.Error -> Text(rs.message ?: "Receipt unavailable")
                    is Resource.Success -> {
                        val r = rs.data!!
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Ref: ${r.transactionRef}", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
                            Text("Booking: ${r.bookingReference}", fontWeight = FontWeight.Bold)
                            Text("Vehicle: ${r.brandName} ${r.vehicleModel}")
                            Text("Amount Paid: ₹${r.amount} (GST ₹${r.gstAmount})", color = SuccessGreen, fontWeight = FontWeight.Bold)
                            Text("Method: ${r.paymentMethod}")
                            if (r.npciTxnId.isNotBlank()) Text("NPCI ID: ${r.npciTxnId}", fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall)
                            if (r.receiptNote.isNotBlank()) Text(r.receiptNote, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { viewModel.dismissReceipt() }) { Text("Close") } }
        )
    }
}
