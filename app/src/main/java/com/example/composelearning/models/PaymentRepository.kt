package com.example.composelearning.models

import com.example.composelearning.components.BookingRequest
import com.example.composelearning.components.BookingResponse
import com.example.composelearning.components.GooglePayRequest
import com.example.composelearning.components.PaymentConfirmationResponse
import com.example.composelearning.components.PaymentIntentRequest
import jakarta.inject.Inject

interface PaymentRepository {
    suspend fun createPaymentIntent(request: PaymentIntentRequest): PaymentIntentResponse
    suspend fun confirmGooglePay(request: GooglePayRequest): PaymentConfirmationResponse
    suspend fun confirmBooking(request: BookingRequest): BookingResponse
}

class PaymentRepositoryImpl @Inject constructor(
    private val apiService: ApiService
) : PaymentRepository {
    override suspend fun createPaymentIntent(request: PaymentIntentRequest): PaymentIntentResponse {
        return apiService.createPaymentIntent(request)
    }

    override suspend fun confirmGooglePay(request: GooglePayRequest): PaymentConfirmationResponse {
        return apiService.confirmGooglePay(request)
    }

    override suspend fun confirmBooking(request: BookingRequest): BookingResponse {
        return apiService.confirmBooking(request)
    }
}