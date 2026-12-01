package com.rent2ride.app.domain.repository

import com.rent2ride.app.data.remote.dto.OwnerVehicleDto
import com.rent2ride.app.domain.model.PaymentHistoryItem
import com.rent2ride.app.domain.model.PaymentOrder
import com.rent2ride.app.domain.model.PaymentReceipt
import com.rent2ride.app.domain.model.PaymentVerification
import com.rent2ride.app.domain.model.UpiQrPayment
import com.rent2ride.app.util.Resource

interface PaymentRepository {
    suspend fun generateUpiQr(bookingId: String, paymentMethod: String = "UPI_QR", upiVpa: String? = null): Resource<UpiQrPayment>
    suspend fun verifyUpiPayment(transactionRef: String, npciTxnId: String? = null): Resource<PaymentVerification>
    suspend fun simulateSuccess(transactionRef: String): Resource<PaymentVerification>
    suspend fun createRazorpayOrder(bookingId: String, notes: String? = null): Resource<PaymentOrder>
    suspend fun getPaymentStatus(transactionRef: String): Resource<String>
    suspend fun getPaymentReceipt(transactionRef: String): Resource<PaymentReceipt>
    suspend fun getMyPayments(): Resource<List<PaymentHistoryItem>>
}

interface OwnerRepository {
    suspend fun getMyVehicles(): Resource<List<OwnerVehicleDto>>
    suspend fun getMyBookings(): Resource<List<Map<String, Any?>>>
    suspend fun updateAvailability(vehicleId: String, isAvailable: Boolean, stockCount: Int? = null): Resource<OwnerVehicleDto>
    suspend fun addVehicle(vehicle: com.rent2ride.app.data.remote.dto.NewVehicleRequest, imageBytes: ByteArray, imageMime: String): Resource<OwnerVehicleDto>
}
