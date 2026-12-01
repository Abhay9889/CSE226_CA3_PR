package com.rent2ride.app.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rent2ride.app.domain.model.Booking
import com.rent2ride.app.ui.theme.RoyalBlue
import com.rent2ride.app.ui.theme.SuccessGreen
import com.rent2ride.app.util.DateUtils

@Composable
fun BookingCard(
    booking: Booking,
    onCancel: (() -> Unit)? = null,
    onPayNow: (() -> Unit)? = null,
    onWriteReview: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    ElevatedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                VehicleAsyncImage(
                    url = booking.vehicleImageUrl,
                    contentDescription = booking.vehicleModel,
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(12.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = booking.vehicleModel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(booking.brandName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (booking.bookingReference.isNotBlank()) {
                        Text(
                            text = booking.bookingReference,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CalendarMonth, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "${DateUtils.formatDateShort(booking.startDate)} → ${DateUtils.formatDateShort(booking.endDate)}",
                    style = MaterialTheme.typography.bodySmall
                )
                Spacer(Modifier.width(8.dp))
                val durationLabel = if (booking.rentalType.equals("HOURLY", true) && booking.durationHours > 0) {
                    "${booking.durationHours}h"
                } else {
                    "${booking.durationDays}d"
                }
                Text(durationLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
            }
            if (booking.pickupHub.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.LocationOn, null, Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    Text(booking.pickupHub, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                StatusBadge(booking.status)
                Spacer(Modifier.weight(1f))
                Text("₹${booking.totalAmount.toInt()}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = SuccessGreen)
            }
            if (onPayNow != null || onCancel != null || onWriteReview != null) {
                Spacer(Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onPayNow != null && booking.status in listOf("DRAFT", "PENDING_PAYMENT")) {
                        Button(
                            onClick = onPayNow,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = RoyalBlue)
                        ) {
                            Text("Pay Now")
                        }
                    }
                    if (onCancel != null && booking.status in listOf("DRAFT", "PENDING_PAYMENT")) {
                        OutlinedButton(
                            onClick = onCancel,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Cancel")
                        }
                    }
                    if (onWriteReview != null && booking.status in listOf("COMPLETED", "ACTIVE", "CONFIRMED")) {
                        OutlinedButton(
                            onClick = onWriteReview,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Write Review")
                        }
                    }
                }
            }
        }
    }
}
