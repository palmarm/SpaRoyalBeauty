package com.example.composelearning.models

import com.example.composelearning.components.BookingResponse
import com.example.composelearning.components.PaymentConfirmationResponse


data class PaymentResult(
    val token: String,
    val amount: String,
    val rawData: String,
    val paymentMethod: String,
    val email: String? = null,
    val currency: String = "USD",
    val timestamp: Long = System.currentTimeMillis()
)
data class PaymentResponse(
    val isSuccess: Boolean,
    val code: Int,
    val message: String?,
    val paymentIntentId: String? = null
)
data class PaymentIntentResponse(
    val id: String,
    val clientSecret: String,
    val paymentIntentId: String,
    val amount: Double,
    val currency: String
)
data class PaymentIntent(
    val id: String,
    val status: String,
    val amount: Long,
    val currency: String
    // add other fields you care about from Stripe object
)
data class PaymentConfirmationResponse(
    val success: Boolean,
    val status: String,
    val message: String?,
    val paymentIntentId: String?
)
sealed class PaymentState {
    object Idle : PaymentState()
    object Loading : PaymentState()
    data class PaymentIntentCreated(val response: PaymentIntentResponse) : PaymentState()
    data class PaymentConfirmed(val response: PaymentConfirmationResponse) : PaymentState()
    data class BookingConfirmed(val response: BookingResponse) : PaymentState()
    data class Error(val message: String) : PaymentState()
}
