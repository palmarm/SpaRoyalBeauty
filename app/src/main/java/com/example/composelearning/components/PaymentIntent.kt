package com.example.composelearning.components

//import android.os.Parcelable
//import kotlinx.parcelize.Parcelize
import CartViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.composelearning.models.Service
import com.example.composelearning.models.Specialist
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference

data class PaymentIntentRequest(
    val amount: Double,
    val currency: String = "usd",
    val paymentMethodType: String = "card"
)

// GooglePay.kt
data class GooglePayRequest(
    val paymentIntentId: String,
    val paymentMethodData: PaymentMethodData,
    val amount: Double,
    val currency: String = "usd"
)

data class PaymentMethodData(
    val token: String
)

data class PaymentConfirmationResponse(
    val success: Boolean,
    val status: String,
    val message: String?,
    val paymentIntentId: String?
)

// Booking.kt
data class BookingRequest(
    val userId: String,
    val serviceIds: List<Int>,
    val specialistId: Int,
    val date: String,
    val time: String,
    val status: String,
    val timestamp: Long,
    val totalPrice: Double,
    val services: List<String>,
    val paymentMethod: String,
    val amount: Double
)

data class BookingResponse(
    val success: Boolean,
    val booking: Booking
)

data class Booking(
    val id: String,
    val userId: String,
    val serviceIds: List<Int> = emptyList(),
    val services: List<Service>,
    val specialist: Specialist,
    val date: String = "",
    val time: String = "",
    val paymentId: String,
    val status: String,
    val timestamp: String
)
data class BookingEntity(
    val userId: String = "",
    val serviceIds: List<Int> = emptyList(),
    val specialistId: Int = 0,
    val date: String = "",
    val time: String = "",
    val status: String = "pending",
    val timestamp: Long = 0,
    val totalPrice: Double = 0.0,
    val services: List<String> = emptyList(),
    val paymentMethod: String = "",
    val amount: Double = 0.0
){
}
class CartViewModelFactory(
    private val auth: FirebaseAuth,
    private val database: DatabaseReference
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CartViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CartViewModel(auth, database) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
