package com.rent2ride.app.ui.screens.booking

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.ui.theme.SuccessGreen

@Composable
fun BookingConfirmationScreen(navController: NavController, bookingId: String = "") {
    val scale = remember { Animatable(0.5f) }
    LaunchedEffect(Unit) { scale.animateTo(1f, tween(600, easing = FastOutSlowInEasing)) }

    Column(modifier = Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(96.dp).scale(scale.value), tint = SuccessGreen)
        Spacer(Modifier.height(24.dp))
        Text("Booking Confirmed!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text("Your ride has been booked successfully", style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (bookingId.isNotBlank()) {
            Spacer(Modifier.height(16.dp))
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceVariant) {
                Text(bookingId, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = MaterialTheme.typography.bodyMedium, fontFamily = FontFamily.Monospace)
            }
        }
        Spacer(Modifier.height(32.dp))
        Button(onClick = { navController.navigate(Screen.MyBookings.route) { popUpTo(Screen.Home.route) } }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("View My Bookings") }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = { navController.navigate(Screen.Home.route) { popUpTo(Screen.Home.route) { inclusive = true } } }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Back to Home") }
    }
}
