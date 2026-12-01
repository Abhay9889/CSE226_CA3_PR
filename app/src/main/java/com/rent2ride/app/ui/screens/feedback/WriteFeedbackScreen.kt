package com.rent2ride.app.ui.screens.feedback

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.rent2ride.app.domain.repository.FeedbackRepository
import com.rent2ride.app.ui.theme.GoldStar
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WriteFeedbackViewModel @Inject constructor(
    private val feedbackRepository: FeedbackRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val vehicleModel: String = savedStateHandle.get<String>("vehicleModel") ?: ""

    private val _submitState = MutableStateFlow<Resource<Boolean>?>(null)
    val submitState = _submitState.asStateFlow()

    var rating by mutableIntStateOf(0)
        private set
    var comment by mutableStateOf("")
        private set
    var rideHours by mutableStateOf("")
        private set

    fun updateRating(value: Int) { rating = value }
    fun updateComment(value: String) { comment = value }
    fun updateRideHours(value: String) {
        if (value.isEmpty() || value.all { it.isDigit() }) rideHours = value
    }

    fun submitFeedback() {
        if (rating == 0 || comment.isBlank()) return
        viewModelScope.launch {
            _submitState.value = Resource.Loading()
            val hours = rideHours.toIntOrNull()
            val result = feedbackRepository.submitFeedback(
                vehicleModel = vehicleModel,
                rating = rating.toDouble(),
                comment = comment,
                vehicleId = null,
                rideHours = hours,
                bookingReference = null
            )
            _submitState.value = when (result) {
                is Resource.Success -> Resource.Success(true)
                is Resource.Error -> Resource.Error(result.message ?: "Failed to submit")
                is Resource.Loading -> Resource.Loading()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WriteFeedbackScreen(navController: NavController, viewModel: WriteFeedbackViewModel = hiltViewModel()) {
    val submitState by viewModel.submitState.collectAsState()
    var submitted by remember { mutableStateOf(false) }

    LaunchedEffect(submitState) {
        if (submitState is Resource.Success) submitted = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Write Review") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        if (submitted) {
            // Success state
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Outlined.RateReview, null, modifier = Modifier.size(72.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.height(16.dp))
                Text("Thank You!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Your review has been submitted successfully.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(24.dp))
                Button(onClick = { navController.popBackStack() }) { Text("Go Back") }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Vehicle name
                ElevatedCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Review for", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            android.net.Uri.decode(viewModel.vehicleModel),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Rating
                Text("How was your experience?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (i in 1..5) {
                        IconButton(onClick = { viewModel.updateRating(i) }) {
                            Icon(
                                imageVector = if (i <= viewModel.rating) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                contentDescription = "Star $i",
                                modifier = Modifier.size(48.dp),
                                tint = if (i <= viewModel.rating) GoldStar else MaterialTheme.colorScheme.outlineVariant
                            )
                        }
                    }
                }
                if (viewModel.rating > 0) {
                    Text(
                        when (viewModel.rating) {
                            1 -> "Poor 😞"
                            2 -> "Fair 😐"
                            3 -> "Good 🙂"
                            4 -> "Great 😊"
                            5 -> "Excellent 🤩"
                            else -> ""
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = GoldStar
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Comment
                OutlinedTextField(
                    value = viewModel.comment,
                    onValueChange = { viewModel.updateComment(it) },
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    label = { Text("Your Review") },
                    placeholder = { Text("Tell us about your riding experience...") },
                    shape = RoundedCornerShape(16.dp),
                    maxLines = 6
                )

                Spacer(Modifier.height(16.dp))

                // Ride Hours
                OutlinedTextField(
                    value = viewModel.rideHours,
                    onValueChange = { viewModel.updateRideHours(it) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Ride Hours (optional)") },
                    placeholder = { Text("How many hours did you ride?") },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true
                )

                Spacer(Modifier.height(32.dp))

                // Submit
                Button(
                    onClick = { viewModel.submitFeedback() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = viewModel.rating > 0 && viewModel.comment.isNotBlank() && submitState !is Resource.Loading,
                    shape = RoundedCornerShape(16.dp)
                ) {
                    if (submitState is Resource.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Text("Submit Review", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                }

                if (submitState is Resource.Error) {
                    Spacer(Modifier.height(12.dp))
                    Text((submitState as Resource.Error).message ?: "Error", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}
