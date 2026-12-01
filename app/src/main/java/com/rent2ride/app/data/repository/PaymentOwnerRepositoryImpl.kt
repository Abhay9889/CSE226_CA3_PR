package com.rent2ride.app.data.repository

import com.rent2ride.app.data.remote.api.OwnerApi
import com.rent2ride.app.data.remote.api.PaymentApi
import com.rent2ride.app.data.remote.dto.*
import com.rent2ride.app.domain.model.*
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import com.google.gson.Gson
import com.rent2ride.app.domain.repository.OwnerRepository
import com.rent2ride.app.domain.repository.PaymentRepository
import com.rent2ride.app.util.ApiErrorParser
import com.rent2ride.app.util.Resource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PaymentRepositoryImpl @Inject constructor(
    private val api: PaymentApi
) : PaymentRepository {

    override suspend fun generateUpiQr(bookingId: String, paymentMethod: String, upiVpa: String?): Resource<UpiQrPayment> {
        return try {
            val res = api.generateUpiQr(UpiQrRequest(bookingId, paymentMethod, upiVpa))
            Resource.Success(
                UpiQrPayment(
                    transactionRef = res.transactionRef ?: "",
                    qrPayload = res.qrPayload ?: "",
                    qrImageBase64 = res.qrImageBase64 ?: "",
                    amount = res.amount,
                    status = res.status ?: "PENDING",
                    intentLinks = res.intentLinks ?: emptyMap()
                )
            )
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to generate UPI QR"))
        }
    }

    override suspend fun verifyUpiPayment(transactionRef: String, npciTxnId: String?): Resource<PaymentVerification> {
        return try {
            val res = api.verifyUpiPayment(PaymentVerifyRequest(transactionRef, npciTxnId))
            Resource.Success(
                PaymentVerification(
                    transactionRef = res.transactionRef ?: transactionRef,
                    status = res.status ?: "",
                    npciTxnId = res.npciTxnId ?: "",
                    bookingReference = res.bookingReference ?: "",
                    amount = res.amount,
                    settledAt = res.settledAt ?: ""
                )
            )
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Payment verification failed"))
        }
    }

    override suspend fun simulateSuccess(transactionRef: String): Resource<PaymentVerification> {
        return try {
            val res = api.simulateSuccess(transactionRef)
            Resource.Success(
                PaymentVerification(
                    transactionRef = res.transactionRef ?: transactionRef,
                    status = res.status ?: "SUCCESS",
                    npciTxnId = res.npciTxnId ?: "",
                    bookingReference = res.bookingReference ?: "",
                    amount = res.amount,
                    settledAt = res.settledAt ?: ""
                )
            )
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Payment confirmation failed"))
        }
    }

    override suspend fun createRazorpayOrder(bookingId: String, notes: String?): Resource<PaymentOrder> {
        return try {
            Resource.Success(api.createRazorpayOrder(RazorpayOrderRequest(bookingId, notes)).toPaymentOrder())
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to create Razorpay order"))
        }
    }

    override suspend fun getPaymentStatus(transactionRef: String): Resource<String> {
        return try {
            Resource.Success(api.getPaymentStatus(transactionRef).status ?: "PENDING")
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Could not fetch payment status"))
        }
    }

    override suspend fun getPaymentReceipt(transactionRef: String): Resource<PaymentReceipt> {
        return try {
            Resource.Success(api.getPaymentReceipt(transactionRef).toPaymentReceipt())
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Receipt unavailable"))
        }
    }

    override suspend fun getMyPayments(): Resource<List<PaymentHistoryItem>> {
        return try {
            val items = api.getMyPayments().map {
                PaymentHistoryItem(
                    id = it.id,
                    transactionRef = it.transactionRef ?: "",
                    bookingId = it.bookingId ?: "",
                    bookingReference = it.bookingReference ?: "",
                    paymentMethod = it.paymentMethod ?: "",
                    amount = it.amount,
                    status = it.status ?: "",
                    createdAt = it.createdAt ?: "",
                    settledAt = it.settledAt ?: ""
                )
            }
            Resource.Success(items)
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load payment history"))
        }
    }
}

@Singleton
class OwnerRepositoryImpl @Inject constructor(
    private val api: OwnerApi
) : OwnerRepository {
    override suspend fun getMyVehicles(): Resource<List<OwnerVehicleDto>> {
        return try {
            Resource.Success(api.getMyVehicles())
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load owner vehicles"))
        }
    }

    override suspend fun getMyBookings(): Resource<List<Map<String, Any?>>> {
        return try {
            Resource.Success(api.getMyBookings())
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to load owner bookings"))
        }
    }

    override suspend fun updateAvailability(vehicleId: String, isAvailable: Boolean, stockCount: Int?): Resource<OwnerVehicleDto> {
        return try {
            Resource.Success(api.updateAvailability(vehicleId, VehicleAvailabilityRequest(isAvailable, stockCount)))
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to update availability"))
        }
    }

    override suspend fun addVehicle(vehicle: com.rent2ride.app.data.remote.dto.NewVehicleRequest, imageBytes: ByteArray, imageMime: String): Resource<OwnerVehicleDto> {
        return try {
            val json = Gson().toJson(vehicle)
            val vehicleBody = json.toRequestBody("application/json".toMediaTypeOrNull())
            val imageBody = imageBytes.toRequestBody(imageMime.toMediaTypeOrNull())
            val imagePart = MultipartBody.Part.createFormData("image", "vehicle.jpg", imageBody)
            Resource.Success(api.addVehicle(vehicleBody, imagePart))
        } catch (e: Exception) {
            Resource.Error(ApiErrorParser.parse(e, "Failed to add vehicle"))
        }
    }
}
