package com.rent2ride.app.domain.model

data class PaymentOrder(
    val orderId: String = "",
    val keyId: String = "",
    val amount: Double = 0.0,
    val amountInPaise: Long = 0,
    val currency: String = "INR",
    val bookingReference: String = "",
    val transactionRef: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val customerPhone: String = ""
)

data class UpiQrPayment(
    val transactionRef: String = "",
    val qrPayload: String = "",
    val qrImageBase64: String = "",
    val amount: Double = 0.0,
    val status: String = "",
    val intentLinks: Map<String, String> = emptyMap()
)

data class PaymentVerification(
    val transactionRef: String = "",
    val status: String = "",
    val npciTxnId: String = "",
    val bookingReference: String = "",
    val amount: Double = 0.0,
    val settledAt: String = ""
)

data class PaymentHistoryItem(
    val id: String = "",
    val transactionRef: String = "",
    val bookingId: String = "",
    val bookingReference: String = "",
    val paymentMethod: String = "",
    val amount: Double = 0.0,
    val status: String = "",
    val createdAt: String = "",
    val settledAt: String = ""
)

data class PaymentReceipt(
    val transactionRef: String = "",
    val bookingReference: String = "",
    val riderName: String = "",
    val riderEmail: String = "",
    val vehicleModel: String = "",
    val brandName: String = "",
    val amount: Double = 0.0,
    val gstAmount: Double = 0.0,
    val paymentMethod: String = "",
    val npciTxnId: String = "",
    val status: String = "",
    val paidAt: String = "",
    val receiptNote: String = ""
)
