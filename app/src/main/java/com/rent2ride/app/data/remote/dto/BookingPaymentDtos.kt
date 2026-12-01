package com.rent2ride.app.data.remote.dto

import com.google.gson.annotations.SerializedName
import com.rent2ride.app.domain.model.Booking
import com.rent2ride.app.domain.model.Feedback
import com.rent2ride.app.domain.model.Offer
import com.rent2ride.app.domain.model.PaymentOrder
import com.rent2ride.app.domain.model.PaymentReceipt
import com.rent2ride.app.domain.model.Quote
import com.rent2ride.app.util.ImageUtils

data class BookingDto(
    @SerializedName("id") val id: String,
    @SerializedName("bookingReference") val bookingReference: String? = null,
    @SerializedName("vehicleModel") val vehicleModel: String? = null,
    @SerializedName("brandName") val brandName: String? = null,
    @SerializedName("vehicleImageUrl") val vehicleImageUrl: String? = null,
    @SerializedName("selectedColor") val selectedColor: String? = null,
    @SerializedName("pickupHub") val pickupHub: String? = null,
    @SerializedName("startDate") val startDate: String,
    @SerializedName("endDate") val endDate: String,
    @SerializedName("durationDays") val durationDays: Int = 0,
    @SerializedName("baseTariff") val baseTariff: Double = 0.0,
    @SerializedName("helmetRsaFee") val helmetRsaFee: Double = 0.0,
    @SerializedName("discountAmount") val discountAmount: Double = 0.0,
    @SerializedName("gstAmount") val gstAmount: Double = 0.0,
    @SerializedName("totalAmount") val totalAmount: Double = 0.0,
    @SerializedName("couponCode") val couponCode: String? = null,
    @SerializedName("status") val status: String = "DRAFT",
    @SerializedName("deliveryMode") val deliveryMode: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("rentalType") val rentalType: String? = null,
    @SerializedName("durationHours") val durationHours: Int = 0,
    @SerializedName("extensionHours") val extensionHours: Int = 0,
    @SerializedName("extendedAt") val extendedAt: String? = null
) {
    fun toBooking() = Booking(
        id = id,
        bookingReference = bookingReference ?: "",
        vehicleModel = vehicleModel ?: "",
        brandName = brandName ?: "",
        vehicleImageUrl = ImageUtils.resolveImageUrl(vehicleImageUrl),
        selectedColor = selectedColor ?: "",
        pickupHub = pickupHub ?: "",
        startDate = startDate,
        endDate = endDate,
        durationDays = durationDays,
        baseTariff = baseTariff,
        helmetRsaFee = helmetRsaFee,
        discountAmount = discountAmount,
        gstAmount = gstAmount,
        totalAmount = totalAmount,
        couponCode = couponCode ?: "",
        status = status,
        deliveryMode = deliveryMode ?: "",
        createdAt = createdAt ?: "",
        rentalType = rentalType ?: "",
        durationHours = durationHours,
        extensionHours = extensionHours,
        extendedAt = extendedAt
    )
}

data class CreateBookingRequest(
    val vehicleId: String,
    val selectedColor: String? = null,
    val pickupHub: String,
    val startDate: String,
    val endDate: String,
    val couponCode: String? = null,
    val deliveryMode: String = "HUB_PICKUP",
    val idempotencyKey: String? = null,
    val rentalType: String? = null,
    val durationHours: Int? = null
)

data class QuoteRequest(
    val vehicleId: String,
    val startDate: String,
    val endDate: String,
    val couponCode: String? = null,
    val deliveryMode: String = "HUB_PICKUP",
    val rentalType: String? = null,
    val durationHours: Int? = null
)

data class QuoteDto(
    @SerializedName("vehicleModel") val vehicleModel: String? = null,
    @SerializedName("brandName") val brandName: String? = null,
    @SerializedName("durationDays") val durationDays: Int = 0,
    @SerializedName("baseTariff") val baseTariff: Double = 0.0,
    @SerializedName("helmetRsaFee") val helmetRsaFee: Double = 0.0,
    @SerializedName("discountAmount") val discountAmount: Double = 0.0,
    @SerializedName("couponApplied") val couponApplied: String? = null,
    @SerializedName("gstAmount") val gstAmount: Double = 0.0,
    @SerializedName("totalAmount") val totalAmount: Double = 0.0,
    @SerializedName("breakdownNote") val breakdownNote: String? = null
) {
    fun toQuote() = Quote(
        vehicleModel = vehicleModel ?: "",
        brandName = brandName ?: "",
        durationDays = durationDays,
        baseTariff = baseTariff,
        helmetRsaFee = helmetRsaFee,
        discountAmount = discountAmount,
        couponApplied = couponApplied ?: "",
        gstAmount = gstAmount,
        totalAmount = totalAmount,
        breakdownNote = breakdownNote ?: ""
    )
}

data class UpdateBookingStatusRequest(val status: String)
data class ExtendBookingRequest(val additionalHours: Int, val paymentMethod: String? = null)

data class FeedbackDto(
    @SerializedName("id") val id: String,
    @SerializedName("vehicleId") val vehicleId: String? = null,
    @SerializedName("vehicleModel") val vehicleModel: String? = null,
    @SerializedName("userName") val userName: String? = null,
    @SerializedName("rating") val rating: Double = 0.0,
    @SerializedName("comment") val comment: String? = null,
    @SerializedName("rideHours") val rideHours: Int? = null,
    @SerializedName("bookingReference") val bookingReference: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null
) {
    fun toFeedback() = Feedback(
        id = id,
        vehicleId = vehicleId,
        vehicleModel = vehicleModel ?: "",
        userName = userName ?: "",
        rating = rating,
        comment = comment ?: "",
        rideHours = rideHours,
        bookingReference = bookingReference,
        createdAt = createdAt ?: ""
    )
}

data class CreateFeedbackRequest(
    val vehicleId: String? = null,
    val vehicleModel: String,
    val userName: String? = null,
    val rating: Double,
    val comment: String,
    val rideHours: Int? = null,
    val bookingReference: String? = null
)

data class OfferDto(
    @SerializedName("id") val id: String,
    @SerializedName("code") val code: String,
    @SerializedName("discountType") val discountType: String? = null,
    @SerializedName("discountValue") val discountValue: Double = 0.0,
    @SerializedName("minDurationDays") val minDurationDays: Int = 0,
    @SerializedName("categoryRestriction") val categoryRestriction: String? = null,
    @SerializedName("validTill") val validTill: String? = null,
    @SerializedName("isActive") val isActive: Boolean = true
) {
    fun toOffer() = Offer(
        id = id,
        code = code,
        discountType = discountType ?: "",
        discountValue = discountValue,
        minDurationDays = minDurationDays,
        categoryRestriction = categoryRestriction,
        validTill = validTill ?: "",
        isActive = isActive
    )
}

data class ValidateCouponRequest(
    val couponCode: String,
    val vehicleId: String,
    val startDate: String,
    val endDate: String
)

data class ValidateCouponResponse(
    @SerializedName("valid") val valid: Boolean = false,
    @SerializedName("code") val code: String? = null,
    @SerializedName("discountType") val discountType: String? = null,
    @SerializedName("discountValue") val discountValue: Double = 0.0,
    @SerializedName("discountAmount") val discountAmount: Double = 0.0,
    @SerializedName("message") val message: String? = null
)

data class RazorpayOrderRequest(val bookingId: String, val notes: String? = null)

data class RazorpayOrderDto(
    @SerializedName("orderId") val orderId: String,
    @SerializedName("keyId") val keyId: String? = null,
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("amountInPaise") val amountInPaise: Long = 0,
    @SerializedName("currency") val currency: String = "INR",
    @SerializedName("bookingReference") val bookingReference: String? = null,
    @SerializedName("transactionRef") val transactionRef: String? = null,
    @SerializedName("customerName") val customerName: String? = null,
    @SerializedName("customerEmail") val customerEmail: String? = null,
    @SerializedName("customerPhone") val customerPhone: String? = null
) {
    fun toPaymentOrder() = PaymentOrder(
        orderId = orderId,
        keyId = keyId ?: "",
        amount = amount,
        amountInPaise = amountInPaise,
        currency = currency,
        bookingReference = bookingReference ?: "",
        transactionRef = transactionRef ?: "",
        customerName = customerName ?: "",
        customerEmail = customerEmail ?: "",
        customerPhone = customerPhone ?: ""
    )
}

data class RazorpayVerifyRequest(
    val razorpayOrderId: String,
    val razorpayPaymentId: String,
    val razorpaySignature: String,
    val transactionRef: String? = null
)

data class UpiQrRequest(
    val bookingId: String,
    val paymentMethod: String = "UPI_QR",
    val upiVpa: String? = null
)

data class UpiQrResponseDto(
    @SerializedName("transactionRef") val transactionRef: String? = null,
    @SerializedName("qrPayload") val qrPayload: String? = null,
    @SerializedName("qrImageBase64") val qrImageBase64: String? = null,
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("status") val status: String? = null,
    @SerializedName("intentLinks") val intentLinks: Map<String, String>? = null
)

data class PaymentVerifyRequest(
    val transactionRef: String,
    val npciTxnId: String? = null
)

data class PaymentVerifyResponseDto(
    @SerializedName("transactionRef") val transactionRef: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("npciTxnId") val npciTxnId: String? = null,
    @SerializedName("bookingReference") val bookingReference: String? = null,
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("settledAt") val settledAt: String? = null
)

data class PaymentStatusDto(
    @SerializedName("transactionRef") val transactionRef: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("npciTxnId") val npciTxnId: String? = null,
    @SerializedName("settledAt") val settledAt: String? = null,
    @SerializedName("bookingId") val bookingId: String? = null,
    @SerializedName("bookingReference") val bookingReference: String? = null,
    @SerializedName("bookingStatus") val bookingStatus: String? = null
)

data class PaymentHistoryDto(
    @SerializedName("id") val id: String,
    @SerializedName("transactionRef") val transactionRef: String? = null,
    @SerializedName("bookingId") val bookingId: String? = null,
    @SerializedName("bookingReference") val bookingReference: String? = null,
    @SerializedName("paymentMethod") val paymentMethod: String? = null,
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("status") val status: String? = null,
    @SerializedName("createdAt") val createdAt: String? = null,
    @SerializedName("settledAt") val settledAt: String? = null
)

data class PaymentReceiptDto(
    @SerializedName("transactionRef") val transactionRef: String? = null,
    @SerializedName("bookingReference") val bookingReference: String? = null,
    @SerializedName("riderName") val riderName: String? = null,
    @SerializedName("riderEmail") val riderEmail: String? = null,
    @SerializedName("vehicleModel") val vehicleModel: String? = null,
    @SerializedName("brandName") val brandName: String? = null,
    @SerializedName("amount") val amount: Double = 0.0,
    @SerializedName("gstAmount") val gstAmount: Double = 0.0,
    @SerializedName("paymentMethod") val paymentMethod: String? = null,
    @SerializedName("npciTxnId") val npciTxnId: String? = null,
    @SerializedName("status") val status: String? = null,
    @SerializedName("paidAt") val paidAt: String? = null,
    @SerializedName("receiptNote") val receiptNote: String? = null
) {
    fun toPaymentReceipt() = PaymentReceipt(
        transactionRef = transactionRef ?: "",
        bookingReference = bookingReference ?: "",
        riderName = riderName ?: "",
        riderEmail = riderEmail ?: "",
        vehicleModel = vehicleModel ?: "",
        brandName = brandName ?: "",
        amount = amount,
        gstAmount = gstAmount,
        paymentMethod = paymentMethod ?: "",
        npciTxnId = npciTxnId ?: "",
        status = status ?: "",
        paidAt = paidAt ?: "",
        receiptNote = receiptNote ?: ""
    )
}

data class OwnerVehicleDto(
    @SerializedName("id") val id: String,
    @SerializedName("model") val model: String,
    @SerializedName("brandName") val brandName: String? = null,
    @SerializedName("type") val type: String? = null,
    @SerializedName("category") val category: String? = null,
    @SerializedName("imageUrl") val imageUrl: String? = null,
    @SerializedName("pricePerDay") val pricePerDay: Double = 0.0,
    @SerializedName("pricePerHour") val pricePerHour: Double = 0.0,
    @SerializedName("isAvailable") val isAvailable: Boolean = true,
    @SerializedName("stockCount") val stockCount: Int = 0,
    @SerializedName("location") val location: String? = null,
    @SerializedName("ownerEmail") val ownerEmail: String? = null
) {
    val resolvedImageUrl: String get() = ImageUtils.resolveImageUrl(imageUrl)
}

data class VehicleAvailabilityRequest(
    val isAvailable: Boolean,
    val stockCount: Int? = null
)

data class SpecsDto(
    val engineCc: String? = null,
    val mileage: String? = null,
    val fuelType: String? = null,
    val transmission: String? = null,
    val seats: String? = null
)

data class NewVehicleRequest(
    val model: String,
    val brandName: String,
    val type: String,
    val category: String,
    val pricePerDay: Double,
    val pricePerHour: Double? = null,
    val stockCount: Int = 1,
    val location: String,
    val description: String? = null,
    val specs: SpecsDto? = null
)

data class AiChatRequest(
    val message: String,
    val history: List<AiChatMessage> = emptyList(),
    val apiKey: String? = null,
    val model: String? = null
)

data class AiChatMessage(val role: String, val content: String)

data class AiChatResponse(
    @SerializedName("reply") val reply: String,
    @SerializedName("model") val model: String? = null,
    @SerializedName("provider") val provider: String? = null,
    @SerializedName("configuredOnServer") val configuredOnServer: Boolean = false,
    @SerializedName("timestamp") val timestamp: String? = null
)
