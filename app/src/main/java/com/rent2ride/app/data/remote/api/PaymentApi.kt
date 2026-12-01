package com.rent2ride.app.data.remote.api

import com.rent2ride.app.data.remote.dto.*
import retrofit2.http.*

interface PaymentApi {
    @POST("api/v1/payments/upi/generate-qr")
    suspend fun generateUpiQr(@Body request: UpiQrRequest): UpiQrResponseDto

    @POST("api/v1/payments/upi/verify")
    suspend fun verifyUpiPayment(@Body request: PaymentVerifyRequest): PaymentVerifyResponseDto

    @POST("api/v1/payments/simulate-success/{transactionRef}")
    suspend fun simulateSuccess(@Path("transactionRef") transactionRef: String): PaymentVerifyResponseDto

    @POST("api/v1/payments/razorpay/create-order")
    suspend fun createRazorpayOrder(@Body request: RazorpayOrderRequest): RazorpayOrderDto

    @POST("api/v1/payments/razorpay/verify")
    suspend fun verifyRazorpayPayment(@Body request: RazorpayVerifyRequest): PaymentVerifyResponseDto

    @GET("api/v1/payments/status/{transactionRef}")
    suspend fun getPaymentStatus(@Path("transactionRef") ref: String): PaymentStatusDto

    @GET("api/v1/payments/receipt/{transactionRef}")
    suspend fun getPaymentReceipt(@Path("transactionRef") ref: String): PaymentReceiptDto

    @GET("api/v1/payments/my-payments")
    suspend fun getMyPayments(): List<PaymentHistoryDto>

    @GET("api/v1/payments/config")
    suspend fun getPaymentsConfig(): Map<String, Any>
}
