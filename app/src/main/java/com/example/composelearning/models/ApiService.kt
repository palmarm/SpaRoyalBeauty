package com.example.composelearning.models

import com.example.composelearning.components.BookingRequest
import com.example.composelearning.components.BookingResponse
import com.example.composelearning.components.GooglePayRequest
import com.example.composelearning.components.PaymentConfirmationResponse
import com.example.composelearning.components.PaymentIntentRequest


import retrofit2.http.Body
import retrofit2.http.POST

interface ApiService {
    @POST("createPaymentIntent")
    suspend fun createPaymentIntent(
        @Body request: PaymentIntentRequest
    ): PaymentIntentResponse

    @POST("confirm-google-pay")
    suspend fun confirmGooglePay(
        @Body request: GooglePayRequest
    ): PaymentConfirmationResponse

    @POST("confirm-booking")
    suspend fun confirmBooking(
        @Body request: BookingRequest
    ): BookingResponse
}