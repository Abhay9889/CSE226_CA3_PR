package com.rent2ride.app.ui.screens.offers

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.rent2ride.app.domain.model.Offer
import com.rent2ride.app.domain.repository.OfferRepository
import com.rent2ride.app.ui.components.EmptyState
import com.rent2ride.app.ui.components.ErrorScreen
import com.rent2ride.app.ui.components.LoadingScreen
import com.rent2ride.app.ui.theme.SuccessGreen
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OffersViewModel @Inject constructor(
    private val offerRepository: OfferRepository
) : ViewModel() {

    private val _offersState = MutableStateFlow<Resource<List<Offer>>>(Resource.Loading())
    val offersState = _offersState.asStateFlow()

    init { loadOffers() }

    fun loadOffers() {
        viewModelScope.launch {
            _offersState.value = Resource.Loading()
            _offersState.value = offerRepository.getOffers()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OffersScreen(navController: NavController, viewModel: OffersViewModel = hiltViewModel()) {
    val offersState by viewModel.offersState.collectAsState()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Offers & Coupons") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when (val state = offersState) {
            is Resource.Loading -> LoadingScreen(Modifier.padding(padding))
            is Resource.Error -> ErrorScreen(state.message ?: "Failed to load offers", onRetry = { viewModel.loadOffers() }, modifier = Modifier.padding(padding))
            is Resource.Success -> {
                val offers = state.data ?: emptyList()
                if (offers.isEmpty()) {
                    EmptyState(
                        title = "No offers available",
                        subtitle = "Check back later for exciting deals!",
                        icon = Icons.Outlined.LocalOffer,
                        modifier = Modifier.padding(padding)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.padding(padding),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(offers) { offer ->
                            OfferCard(offer = offer, onCopy = { code ->
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                clipboard.setPrimaryClip(ClipData.newPlainText("Coupon", code))
                                scope.launch { snackbarHostState.showSnackbar("Coupon \"$code\" copied!") }
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OfferCard(offer: Offer, onCopy: (String) -> Unit) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Discount badge
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SuccessGreen.copy(alpha = 0.1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Percent, null, modifier = Modifier.size(18.dp), tint = SuccessGreen)
                        Text(
                            text = if (offer.discountType.equals("PERCENTAGE", ignoreCase = true))
                                "${offer.discountValue.toInt()}% OFF" else "₹${offer.discountValue.toInt()} OFF",
                            fontWeight = FontWeight.Bold,
                            color = SuccessGreen,
                            fontSize = 16.sp
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                if (!offer.isActive) {
                    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.errorContainer) {
                        Text("Expired", modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Coupon code with copy
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                border = ButtonDefaults.outlinedButtonBorder(enabled = true)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = offer.code,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = 2.sp,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { onCopy(offer.code) }) {
                        Icon(Icons.Outlined.ContentCopy, "Copy", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Details
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    if (offer.minDurationDays > 0) {
                        Text("Min. ${offer.minDurationDays} day${if (offer.minDurationDays > 1) "s" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (offer.categoryRestriction != null) {
                        Text("For: ${offer.categoryRestriction.replace("_", " ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (offer.validTill.isNotBlank()) {
                    Text("Valid till: ${offer.validTill.take(10)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
