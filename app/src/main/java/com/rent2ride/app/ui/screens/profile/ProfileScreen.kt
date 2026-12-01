package com.rent2ride.app.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.DirectionsBike
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rent2ride.app.ui.components.ErrorScreen
import com.rent2ride.app.ui.components.LoadingScreen
import com.rent2ride.app.ui.components.VehicleAsyncImage
import com.rent2ride.app.ui.navigation.BottomNavBar
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.ui.theme.RoyalBlue
import com.rent2ride.app.ui.theme.SuccessGreen
import com.rent2ride.app.ui.theme.WarningAmber
import com.rent2ride.app.util.Resource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, viewModel: ProfileViewModel = hiltViewModel()) {
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (viewModel.isLoggedIn) viewModel.loadProfile()
    }

    Scaffold(bottomBar = { BottomNavBar(navController) }) { padding ->
        if (!viewModel.isLoggedIn) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(24.dp))
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(88.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Person, null, modifier = Modifier.size(44.dp), tint = RoyalBlue)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text("Sign In Required", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text(
                    "Log in to manage your Digital KYC, zero-deposit eligibility, ride passes, and payment receipts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { navController.navigate(Screen.Login.route) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Go to Sign In", fontWeight = FontWeight.SemiBold) }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { navController.navigate(Screen.Register.route) },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Create Rider Account") }

                Spacer(Modifier.height(28.dp))
                ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                    Column {
                        MenuItem(Icons.Outlined.LocalOffer, "Active Offers & Coupons") { navController.navigate(Screen.Offers.route) }
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        MenuItem(Icons.AutoMirrored.Outlined.DirectionsBike, "How Rent2Ride Works") { navController.navigate(Screen.HowItWorks.route) }
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        MenuItem(Icons.Outlined.SmartToy, "AI Help Assistant") { navController.navigate(Screen.AiChat.route) }
                        HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                        MenuItem(Icons.Outlined.Info, "About Rent2Ride") { navController.navigate(Screen.About.route) }
                    }
                }
            }
        } else {
            when (val state = profileState) {
                is Resource.Loading -> LoadingScreen(Modifier.padding(padding))
                is Resource.Error -> ErrorScreen(
                    message = state.message ?: "Could not load profile",
                    onRetry = { viewModel.loadProfile() },
                    modifier = Modifier.padding(padding)
                )
                is Resource.Success -> {
                    val user = state.data ?: return@Scaffold
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            if (!user.avatarUrl.isNullOrBlank()) {
                                VehicleAsyncImage(
                                    url = user.avatarUrl,
                                    contentDescription = "Avatar",
                                    modifier = Modifier.size(96.dp).clip(CircleShape)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(96.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        user.fullName.firstOrNull()?.uppercase() ?: "R",
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(user.fullName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text(user.email, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
                                    Text(
                                        user.roles.firstOrNull()?.removePrefix("ROLE_") ?: "RIDER",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (user.kycVerified) SuccessGreen.copy(alpha = 0.14f) else WarningAmber.copy(alpha = 0.14f)
                                ) {
                                    Text(
                                        if (user.kycVerified) "KYC Verified · Zero Deposit" else "KYC Pending",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (user.kycVerified) SuccessGreen else WarningAmber,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            if (viewModel.isOwner || user.roles.contains("ROLE_OWNER")) {
                                Text("Partner Portal", style = MaterialTheme.typography.labelLarge, color = RoyalBlue, modifier = Modifier.padding(vertical = 8.dp))
                                ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                                    MenuItem(Icons.Outlined.Storefront, "Owner Fleet Dashboard") {
                                        navController.navigate(Screen.OwnerDashboard.route)
                                    }
                                }
                                Spacer(Modifier.height(12.dp))
                            }

                            Text("Account & Verification", style = MaterialTheme.typography.labelLarge, color = RoyalBlue, modifier = Modifier.padding(vertical = 8.dp))
                            ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                                Column {
                                    MenuItem(Icons.Outlined.VerifiedUser, "2-Min Digital KYC") { navController.navigate(Screen.KycVerification.route) }
                                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                                    MenuItem(Icons.Outlined.Edit, "Edit Profile") { navController.navigate(Screen.EditProfile.route) }
                                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                                    MenuItem(Icons.Outlined.CalendarMonth, "My Bookings") { navController.navigate(Screen.MyBookings.route) }
                                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                                    MenuItem(Icons.AutoMirrored.Outlined.ReceiptLong, "Payment History") { navController.navigate(Screen.PaymentHistory.route) }
                                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                                    MenuItem(Icons.Outlined.LocalOffer, "Offers & Coupons") { navController.navigate(Screen.Offers.route) }
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            Text("Support & Info", style = MaterialTheme.typography.labelLarge, color = RoyalBlue, modifier = Modifier.padding(vertical = 8.dp))
                            ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                                Column {
                                    MenuItem(Icons.Outlined.SmartToy, "AI Help Assistant") { navController.navigate(Screen.AiChat.route) }
                                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                                    MenuItem(Icons.AutoMirrored.Outlined.DirectionsBike, "How Rent2Ride Works") { navController.navigate(Screen.HowItWorks.route) }
                                    HorizontalDivider(Modifier.padding(horizontal = 16.dp))
                                    MenuItem(Icons.Outlined.Info, "About Us") { navController.navigate(Screen.About.route) }
                                }
                            }

                            Spacer(Modifier.height(16.dp))
                            ElevatedCard(shape = RoundedCornerShape(16.dp)) {
                                MenuItem(Icons.AutoMirrored.Rounded.Logout, "Logout", isDestructive = true) { showLogoutDialog = true }
                            }
                        }

                        Spacer(Modifier.height(24.dp))
                        Text(
                            "Rent2Ride v1.0 · Cars & Bikes · One Journey",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.logout()
                    showLogoutDialog = false
                    navController.navigate(Screen.Login.route) { popUpTo(0) { inclusive = true } }
                }) { Text("Logout", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun MenuItem(icon: ImageVector, title: String, isDestructive: Boolean = false, onClick: () -> Unit) {
    Surface(onClick = onClick) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.width(16.dp))
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f),
                color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Icon(Icons.Rounded.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
