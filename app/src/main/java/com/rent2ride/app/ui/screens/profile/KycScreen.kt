package com.rent2ride.app.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.navigation.NavController
import com.rent2ride.app.domain.model.User
import com.rent2ride.app.domain.repository.AuthRepository
import com.rent2ride.app.ui.components.LoadingScreen
import com.rent2ride.app.ui.components.StatusBadge
import com.rent2ride.app.ui.theme.RoyalBlue
import com.rent2ride.app.ui.theme.SuccessGreen
import com.rent2ride.app.util.Resource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class KycViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _userState = MutableStateFlow<Resource<User>>(Resource.Loading())
    val userState = _userState.asStateFlow()

    private val _statusMsg = MutableStateFlow<Resource<String>?>(null)
    val statusMsg = _statusMsg.asStateFlow()

    init { loadUser() }

    fun loadUser() {
        viewModelScope.launch {
            _userState.value = Resource.Loading()
            _userState.value = authRepository.getProfile()
        }
    }

    fun saveKycNumbers(licenseNumber: String, aadhaarLast4: String) {
        viewModelScope.launch {
            _statusMsg.value = Resource.Loading()
            val masked = if (aadhaarLast4.length == 4) "XXXX-XXXX-$aadhaarLast4" else aadhaarLast4.ifBlank { null }
            val res = authRepository.updateProfile(null, null, null, null, null, null, licenseNumber.ifBlank { null }, masked)
            _statusMsg.value = when (res) {
                is Resource.Success -> {
                    _userState.value = res
                    Resource.Success("KYC details updated!")
                }
                is Resource.Error -> Resource.Error(res.message ?: "Update failed")
                is Resource.Loading -> Resource.Loading()
            }
        }
    }

    fun uploadDocuments(collegeBytes: ByteArray?, collegeMime: String?, dlBytes: ByteArray?, dlMime: String?) {
        viewModelScope.launch {
            _statusMsg.value = Resource.Loading()
            val res = authRepository.uploadKycDocuments(collegeBytes, collegeMime, dlBytes, dlMime)
            _statusMsg.value = res
            if (res is Resource.Success) loadUser()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KycScreen(navController: NavController, viewModel: KycViewModel = hiltViewModel()) {
    val userState by viewModel.userState.collectAsStateWithLifecycle()
    val statusMsg by viewModel.statusMsg.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    var collegeUri by remember { mutableStateOf<Uri?>(null) }
    var dlUri by remember { mutableStateOf<Uri?>(null) }

    val collegePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { collegeUri = it }
    val dlPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { dlUri = it }

    LaunchedEffect(statusMsg) {
        when (statusMsg) {
            is Resource.Success -> snackbarHostState.showSnackbar((statusMsg as Resource.Success).data ?: "Saved")
            is Resource.Error -> snackbarHostState.showSnackbar(statusMsg?.message ?: "Failed")
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("2-Min Digital KYC") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when (val us = userState) {
            is Resource.Loading -> LoadingScreen(Modifier.padding(padding))
            is Resource.Error -> Column(Modifier.padding(padding).padding(16.dp)) {
                Text(us.message ?: "Error loading KYC")
            }
            is Resource.Success -> {
                val user = us.data ?: return@Scaffold
                var license by remember(user) { mutableStateOf(user.licenseNumber ?: "") }
                var aadhaar by remember(user) { mutableStateOf(user.aadhaarMasked ?: "") }

                Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
                    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Verification Status", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                StatusBadge(if (user.kycVerified) "VERIFIED" else "PENDING")
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                if (user.zeroDepositEligible) "You qualify for Zero Security Deposit pickup at Law Gate Office."
                                else "Submit your Indian Driving License & Student/Aadhaar ID to unlock Zero Security Deposit.",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (user.zeroDepositEligible) SuccessGreen else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    OutlinedTextField(
                        value = license,
                        onValueChange = { license = it.uppercase() },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Indian Driving License Number") },
                        leadingIcon = { Icon(Icons.Outlined.Badge, null) },
                        placeholder = { Text("e.g. PB09 20220012345") },
                        singleLine = true
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = aadhaar,
                        onValueChange = { aadhaar = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Aadhaar Last 4 Digits / Masked") },
                        leadingIcon = { Icon(Icons.Outlined.CreditCard, null) },
                        placeholder = { Text("e.g. XXXX-XXXX-1234") },
                        singleLine = true
                    )
                    Spacer(Modifier.height(14.dp))
                    Button(
                        onClick = { viewModel.saveKycNumbers(license, aadhaar) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        enabled = statusMsg !is Resource.Loading
                    ) { Text("Save License & Aadhaar Details") }

                    Spacer(Modifier.height(24.dp))
                    Text("Upload Verification Photos", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))

                    OutlinedButton(onClick = { dlPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.UploadFile, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (dlUri != null) "Driving License Photo Selected ✓" else "Select Driving License Photo")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = { collegePicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.School, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(if (collegeUri != null) "College / Student ID Selected ✓" else "Select College / Govt ID Photo")
                    }
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val cr = context.contentResolver
                            val dlBytes = dlUri?.let { cr.openInputStream(it)?.use { s -> s.readBytes() } }
                            val dlMime = dlUri?.let { cr.getType(it) }
                            val colBytes = collegeUri?.let { cr.openInputStream(it)?.use { s -> s.readBytes() } }
                            val colMime = collegeUri?.let { cr.getType(it) }
                            viewModel.uploadDocuments(colBytes, colMime, dlBytes, dlMime)
                        },
                        enabled = (dlUri != null || collegeUri != null) && statusMsg !is Resource.Loading,
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                    ) {
                        if (statusMsg is Resource.Loading) CircularProgressIndicator(Modifier.size(22.dp))
                        else Text("Upload KYC Documents")
                    }
                }
            }
        }
    }
}
