package com.rent2ride.app.ui.screens.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rent2ride.app.ui.components.ErrorScreen
import com.rent2ride.app.ui.components.LoadingScreen
import com.rent2ride.app.util.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController, viewModel: ProfileViewModel = hiltViewModel()) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(updateState) {
        when (updateState) {
            is Resource.Success -> {
                viewModel.resetUpdateState()
                navController.popBackStack()
            }
            is Resource.Error -> {
                snackbarHostState.showSnackbar(updateState?.message ?: "Update failed")
                viewModel.resetUpdateState()
            }
            else -> {}
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Edit Profile") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        when (val state = profileState) {
            is Resource.Loading -> LoadingScreen(Modifier.padding(padding))
            is Resource.Error -> ErrorScreen(state.message ?: "Error", { viewModel.loadProfile() }, Modifier.padding(padding))
            is Resource.Success -> {
                val user = state.data ?: return@Scaffold
                var fullName by remember(user) { mutableStateOf(user.fullName) }
                var phone by remember(user) { mutableStateOf(user.phone) }
                var cityHub by remember(user) { mutableStateOf(user.cityHub ?: "Law Gate Office") }
                var address by remember(user) { mutableStateOf(user.address ?: "") }
                var emergencyContact by remember(user) { mutableStateOf(user.emergencyContact ?: "") }
                var licenseNumber by remember(user) { mutableStateOf(user.licenseNumber ?: "") }

                Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Full Name") }, leadingIcon = { Icon(Icons.Outlined.Person, null) }, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next))
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = user.email, onValueChange = {}, modifier = Modifier.fillMaxWidth(), label = { Text("Email") }, readOnly = true, enabled = false, leadingIcon = { Icon(Icons.Outlined.Email, null) })
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = phone, onValueChange = { phone = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Phone") }, leadingIcon = { Icon(Icons.Outlined.Phone, null) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next))
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = cityHub, onValueChange = { cityHub = it }, modifier = Modifier.fillMaxWidth(), label = { Text("City Hub") }, leadingIcon = { Icon(Icons.Outlined.LocationCity, null) })
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = address, onValueChange = { address = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Address") }, leadingIcon = { Icon(Icons.Outlined.Home, null) }, minLines = 2)
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = emergencyContact, onValueChange = { emergencyContact = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Emergency Contact") }, leadingIcon = { Icon(Icons.Outlined.Phone, null) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(value = licenseNumber, onValueChange = { licenseNumber = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Driving License Number") }, leadingIcon = { Icon(Icons.Outlined.Badge, null) })
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            viewModel.updateProfile(
                                fullName.ifBlank { null },
                                phone.ifBlank { null },
                                null,
                                cityHub.ifBlank { null },
                                address.ifBlank { null },
                                emergencyContact.ifBlank { null },
                                licenseNumber.ifBlank { null }
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        enabled = updateState !is Resource.Loading
                    ) {
                        if (updateState is Resource.Loading) CircularProgressIndicator(Modifier.size(24.dp), color = MaterialTheme.colorScheme.onPrimary)
                        else Text("Save Changes")
                    }
                }
            }
        }
    }
}
