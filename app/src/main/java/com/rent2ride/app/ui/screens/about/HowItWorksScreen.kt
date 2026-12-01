package com.rent2ride.app.ui.screens.about

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.rent2ride.app.ui.navigation.Screen
import com.rent2ride.app.ui.theme.ObsidianNavy
import com.rent2ride.app.ui.theme.RoyalBlue
import com.rent2ride.app.ui.theme.SuccessGreen

private data class TourStep(
    val number: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val bullets: List<String>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HowItWorksScreen(navController: NavController) {
    val steps = listOf(
        TourStep(
            "01",
            "Explore & Choose Your Vehicle",
            "Select from 16+ verified motorcycles and SUVs/cars.",
            Icons.Outlined.Search,
            listOf(
                "Browse Royal Enfield, TVS, Jawa, Yezdi, Mahindra, Kia, Suzuki & Tata",
                "Compare engine cc, transmission, seating & transparent ₹/day or ₹/hr pricing",
                "Zero hidden charges or surprise security deposits"
            )
        ),
        TourStep(
            "02",
            "2-Minute Paperless Digital KYC",
            "Instant automated Aadhaar & Driving License verification.",
            Icons.Outlined.VerifiedUser,
            listOf(
                "Upload Driving License & Student/Aadhaar ID in under 120 seconds",
                "Encrypted 256-bit SSL validation without physical paperwork queues",
                "Instant eligibility unlock for Zero Security Deposit privilege"
            )
        ),
        TourStep(
            "03",
            "Doorstep Delivery or Hub Concierge",
            "Pick up at Law Gate Office or book doorstep delivery.",
            Icons.Outlined.LocalShipping,
            listOf(
                "16-point safety inspection: brakes, tires, fluids, electronics & sanitization",
                "Instant UPI QR payment (GPay, PhonePe, Paytm) or Razorpay",
                "Digital Ride Pass handover with zero hassle"
            )
        ),
        TourStep(
            "04",
            "Open Road & 24/7 Roadside Aid",
            "Ride confidently with nationwide emergency coverage.",
            Icons.Outlined.SupportAgent,
            listOf(
                "24/7 roadside assistance (+91 9161008700)",
                "One-tap ride duration extension right inside My Ride Passes",
                "Instant digital GST receipts & transparent billing"
            )
        )
    )
    var activeIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("How Rent2Ride Works") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())) {
            Box(
                modifier = Modifier.fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(ObsidianNavy, Color(0xFF172554))))
                    .padding(24.dp)
            ) {
                Column {
                    Text("Interactive Rental Tour", style = MaterialTheme.typography.labelLarge, color = RoyalBlue)
                    Spacer(Modifier.height(4.dp))
                    Text("4 Simple Steps to Hit the Road", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                steps.forEachIndexed { idx, step ->
                    val isSelected = idx == activeIndex
                    ElevatedCard(
                        onClick = { activeIndex = idx },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(step.number, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = RoyalBlue, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.width(12.dp))
                                Icon(step.icon, null, tint = if (isSelected) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(step.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(step.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (isSelected) {
                                Spacer(Modifier.height(10.dp))
                                HorizontalDivider()
                                Spacer(Modifier.height(10.dp))
                                step.bullets.forEach { bullet ->
                                    Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.Top) {
                                        Text("✓ ", color = SuccessGreen, fontWeight = FontWeight.Bold)
                                        Text(bullet, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { navController.navigate(Screen.Fleet.createRoute()) },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Explore Available Fleet Now", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
