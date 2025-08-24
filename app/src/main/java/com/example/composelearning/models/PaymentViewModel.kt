package com.example.composelearning.models

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composelearning.components.BookingEntity
import com.example.composelearning.components.BookingResponse
import com.example.composelearning.components.GooglePayRequest
import com.example.composelearning.components.PaymentConfirmationResponse
import com.example.composelearning.components.PaymentIntentRequest
import com.example.composelearning.components.PaymentMethodData
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException


class PaymentViewModel (
    private val authViewModel: AuthViewModel,
    private val bookingViewModel: BookingViewModel,
    private val savedStateHandle: SavedStateHandle,
    private val paymentRepository: PaymentRepository,
    private val databaseRepository: DatabaseRepository,
    private val auth: FirebaseAuth,
    private val database: DatabaseReference,
    private val googlePayUtil: GooglePayUtil,

) : ViewModel() {

    private val _paymentState = MutableStateFlow<PaymentState>(PaymentState.Idle)
    val paymentState: StateFlow<PaymentState> = _paymentState.asStateFlow()

    sealed class PaymentState {
        object Idle : PaymentState()
        object Processing : PaymentState()
        object Cancelled : PaymentState()
        data class Success(val paymentResult: PaymentResult) : PaymentState()
        data class Error(val message: String) : PaymentState()
        object Loading : PaymentState()
        data class PaymentConfirmed(val response: PaymentConfirmationResponse) : PaymentState()
        data class BookingConfirmed(val response: BookingResponse) : PaymentState()
    }

//    fun handlePaymentSuccess(paymentResult: PaymentResult) = viewModelScope.launch {
//        _paymentState.value = PaymentState.Processing
//        try {
//            // 1. Process payment with backend
//            val paymentResponse = processPaymentWithBackend(paymentResult)
//
//            if (!paymentResponse.isSuccess) {
//                throw Exception(paymentResponse.message ?: "Payment processing failed")
//            }
//
//            // 2. Save payment record
//            savePaymentRecord(paymentResult)
//
//            // 3. Confirm booking
//            confirmBooking(paymentResult)
//
//            _paymentState.value = PaymentState.Success(paymentResult)
//        } catch (e: Exception) {
//            _paymentState.value = PaymentState.Error(
//                e.message ?: "Payment processing failed"
//            )
//        }
//    }
fun handlePaymentSuccess(paymentResult: PaymentResult) = viewModelScope.launch {
    _paymentState.value = PaymentState.Processing

    try {
        when (paymentResult.paymentMethod) {
            "Google Pay" -> {
                // First verify with backend
                val verification = verifyGooglePayPayment(paymentResult)

                if (verification.success) {
                    // Save payment record
                    savePaymentRecord(paymentResult)

                    // Confirm booking
                    confirmBooking(paymentResult)

                    _paymentState.value = PaymentState.Success(paymentResult)
                } else {
                    throw Exception(verification.message ?: "Payment verification failed")
                }
            }
            else -> {
                // Handle other payment methods
                val paymentResponse = processPaymentWithBackend(paymentResult)

                if (paymentResponse.isSuccess) {
                    savePaymentRecord(paymentResult)
                    confirmBooking(paymentResult)
                    _paymentState.value = PaymentState.Success(paymentResult)
                } else {
                    throw Exception(paymentResponse.message ?: "Payment processing failed")
                }
            }
        }
    } catch (e: Exception) {
        _paymentState.value = PaymentState.Error(
            "Payment processing failed: ${e.message ?: "Unknown error"}"
        )
    }
}
    private suspend fun verifyGooglePayPayment(paymentResult: PaymentResult): PaymentConfirmationResponse {
        return try {
            paymentRepository.confirmGooglePay(
                GooglePayRequest(
                    paymentIntentId = createPaymentIntentFirst(paymentResult), // Create intent first
                    paymentMethodData = PaymentMethodData(token = paymentResult.token),
                    amount = paymentResult.amount.toDoubleOrNull() ?: 0.0,
                    currency = paymentResult.currency
                )
            )
        } catch (e: Exception) {
            throw Exception("Google Pay verification failed: ${e.message}")
        }
    }

    private suspend fun createPaymentIntentFirst(paymentResult: PaymentResult): String {
        val response = paymentRepository.createPaymentIntent(
            PaymentIntentRequest(
                amount = paymentResult.amount.toDouble(),
                currency = paymentResult.currency.lowercase(),
                paymentMethodType = "card" // Google Pay uses card underlying
            )
        )
        return response.id
    }


    private suspend fun processPaymentWithBackend(paymentResult: PaymentResult): PaymentResponse {
        return try {
            when (paymentResult.paymentMethod) {
                "Google Pay" -> {
                    val response = paymentRepository.confirmGooglePay(
                        GooglePayRequest(
                            paymentIntentId = "", // Should be obtained earlier
                            paymentMethodData = PaymentMethodData(token = paymentResult.token),
                            amount =  paymentResult.amount.toDoubleOrNull() ?: 0.0,
                            currency = paymentResult.currency

                        )
                    )
                    PaymentResponse(
                        isSuccess = response.success,
                        code = 200,
                        message = response.message,
                        paymentIntentId = response.paymentIntentId
                    )
                }
                else -> {
                    val response = paymentRepository.createPaymentIntent(
                        PaymentIntentRequest(
                            amount = paymentResult.amount.toDouble(),
                            currency = "usd",
                            paymentMethodType = paymentResult.paymentMethod.lowercase()
                        )
                    )
                    PaymentResponse(
                        isSuccess = true,
                        code = 200,
                        message = "Payment intent created",
                        paymentIntentId = response.id
                    )
                }
            }
        } catch (e: HttpException) {
            PaymentResponse(
                isSuccess = false,
                code = e.code(),
                message = e.message()
            )
        } catch (e: IOException) {
            PaymentResponse(
                isSuccess = false,
                code = 500,
                message = "Network error: ${e.message}"
            )
        }
    }
    suspend fun confirmGooglePay(paymentIntentId: String, token: String) {
        _paymentState.value = PaymentState.Loading
        try {
            val response = RetrofitClient.apiService.confirmGooglePay(
                GooglePayRequest(
                    paymentIntentId = paymentIntentId,
                    paymentMethodData = PaymentMethodData(token = token),
                    amount = bookingViewModel.bookingState.value.totalPrice,
                    currency = "usd"
                )
            )
            _paymentState.value = PaymentState.PaymentConfirmed(response)
        } catch (e: Exception) {
            _paymentState.value = PaymentState.Error("Google Pay confirmation failed: ${e.message}")
        }
    }

    private suspend fun confirmBooking(paymentResult: PaymentResult) {
        val userId = auth.currentUser?.uid ?: throw Exception("User not authenticated")

        // Build booking object
        val booking = BookingEntity(
            userId = userId,
            serviceIds = bookingViewModel.bookingState.value.selectedServices.map { it.id },
            specialistId = bookingViewModel.bookingState.value.selectedSpecialist?.id ?: 0,
            date = bookingViewModel.bookingState.value.selectedDate,
            time = bookingViewModel.bookingState.value.selectedTime,
            status = "pending",
            timestamp = System.currentTimeMillis(),
            totalPrice = bookingViewModel.bookingState.value.totalPrice
        )

        // Save and confirm using BookingViewModel
        databaseRepository.saveBooking(booking)
    }

    fun handlePaymentCancelled() {
        _paymentState.value = PaymentState.Cancelled
    }

    fun handlePaymentError(statusCode: Int, message: String) {
        _paymentState.value = PaymentState.Error("PaymenError $statusCode: $message")
    }

    private fun savePaymentRecord(paymentResult: PaymentResult) {
        val userId = auth.currentUser?.uid ?: return

        database.child("payments").push().setValue(
            mapOf(
                "userId" to userId,
                "amount" to paymentResult.amount,
                "currency" to "USD",
                "method" to paymentResult.paymentMethod,
                "status" to "completed",
                "timestamp" to System.currentTimeMillis()
            )
        )
    }


}