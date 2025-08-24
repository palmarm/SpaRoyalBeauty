package com.example.composelearning.ui.theme.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.composelearning.models.AuthViewModel
import com.example.composelearning.models.BookingViewModel
import com.example.composelearning.models.GooglePayUtil
import com.example.composelearning.models.PaymentResult
import com.example.composelearning.models.PaymentViewModel
import com.example.composelearning.models.Screen
import com.example.composelearning.models.Service
import com.google.android.gms.wallet.AutoResolveHelper
import com.google.android.gms.wallet.PaymentDataRequest
import com.google.android.gms.wallet.PaymentsClient
import org.koin.androidx.compose.koinViewModel

private const val LOAD_PAYMENT_DATA_REQUEST_CODE = 991

@Composable
fun CheckoutScreen(
    navController: NavHostController,
    paymentsClient: PaymentsClient,
    onPaymentSuccess: (PaymentResult) -> Unit,
    activity: ComponentActivity,
    bookingViewModel: BookingViewModel,
    paymentViewModel: PaymentViewModel,
    serviceIds: String,
    amount: Double,
    specialistId: String,
    date: String,
    time: String,
    onGooglePayResult: (Intent?) -> Unit
) {
    val actualAmount = amount
    val authViewModel: AuthViewModel = koinViewModel()
    val bookingState by bookingViewModel.bookingState.collectAsState()  // full booking state
    val paymentState by paymentViewModel.paymentState.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    val bookingAmount = bookingState.totalPrice.toString()


    val authState by authViewModel.authState.observeAsState()
    val userId = (authState as? AuthViewModel.AuthState.Authenticated)?.user?.uid ?: ""
    val context = LocalContext.current
    val appointmentDetails = remember(serviceIds, amount, specialistId, date, time) {
        BookingViewModel.AppointmentDetails(
            serviceIds = serviceIds.split(",").mapNotNull { it.toIntOrNull() },
            amount = amount.toInt(),
            specialistId = specialistId,
            date = date,
            time = time
        )
    }
    val hasIncompleteDetails = remember(appointmentDetails) {
        appointmentDetails.specialistId.isBlank() ||
                appointmentDetails.date == "Not selected" ||
                appointmentDetails.time == "Not selected"
    }
    LaunchedEffect(serviceIds) {
        if (serviceIds.isNotEmpty()) {
            val ids = serviceIds.split(",").mapNotNull { it.toIntOrNull() }
            try {
                val services = bookingViewModel.getServicesByIds(ids)
                // You might want to update the booking state with these services
                bookingViewModel.updateState(selectedServices = services)
            } catch (e: Exception) {
                Toast.makeText(context, "Failed to load services", Toast.LENGTH_SHORT).show()
            }
        }
    }
    LaunchedEffect(paymentState) {
        when (paymentState) {
            is PaymentViewModel.PaymentState.Success -> {
                // Navigate to confirmation screen
                navController.navigate("confirmation") {
                    popUpTo("checkout") { inclusive = true }
                }
            }
            is PaymentViewModel.PaymentState.Error -> {
                // Show error message
                val errorState = paymentState as PaymentViewModel.PaymentState.Error
                Toast.makeText(context, errorState.message, Toast.LENGTH_LONG).show()
            }
            else -> {}
        }
    }
    // Display appointment details using the passed parameters
//    Column {
//        Text("Date: $date")
//        Text("Time: $time")
//        Text("Amount: $$amount")
//        Text("Specialist ID: $specialistId")
//        // You might want to fetch and display specialist name
//    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            ){
                // Header with back button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                    Text(
                        text = "Booking Confirmation",
                        style = MaterialTheme.typography.headlineMedium,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
        // Warning message if details are incomplete
        if (hasIncompleteDetails) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Booking Incomplete",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Please complete specialist selection, date, and time to proceed with payment",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            // Navigate back to complete booking
                            val serviceIdsString = bookingState.selectedServices.joinToString(",") { it.id.toString() }
                            navController.navigate("bookingService/$serviceIdsString") {
                                popUpTo("checkout") { inclusive = true }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Complete Booking Details")
                    }
                }
            }
        }

        // Appointment Details Section
                Text(
                    text = "Appointment Details",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        DetailRow("Date", appointmentDetails.date)
                        DetailRow("Time", appointmentDetails.time)
                        DetailRow("Specialist",
                            if (appointmentDetails.specialistId.isNotBlank())
                                "Specialist #${appointmentDetails.specialistId}"
                            else
                                "Not selected"
                        ) // Or map ID → Specialist name if needed
                        DetailRow("Amount", "$${appointmentDetails.amount}")
                        DetailRow("Duration", calculateTotalDuration(bookingState.selectedServices))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Services Section
                Text(
                    text = "Services (${bookingState.selectedServices.size})",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(bookingState.selectedServices) { service ->
                        ServiceCard(service = service)
                    }
                }

                // Payment Summary
                Text(
                    text = "Payment Summary",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        PriceRow("Subtotal", "$${bookingState.totalPrice}")
                        PriceRow("Discount", "$0.00")
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        PriceRow("Total", "$${bookingState.totalPrice}", isTotal = true)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Payment Buttons
        PaymentButtons(
            navController = navController,
            bookingViewModel = bookingViewModel,
            paymentViewModel = paymentViewModel,
            paymentsClient = paymentsClient,
            amount = actualAmount,
            activity = activity,
            onPaymentSuccess = { paymentResult ->
                paymentViewModel.handlePaymentSuccess(paymentResult)
                onPaymentSuccess(paymentResult)
            },
            paymentState = paymentState

        )
    }


}
@Composable
private fun PaymentButtons(
    amount: Double,
    navController: NavHostController,
    bookingViewModel: BookingViewModel,
    paymentViewModel: PaymentViewModel,
    paymentsClient: PaymentsClient,
    activity: ComponentActivity,
    onPaymentSuccess: (PaymentResult) -> Unit,
    paymentState: PaymentViewModel.PaymentState // Add this parameter
) {
    val bookingState by bookingViewModel.bookingState.collectAsState()
    val isGooglePayAvailable = remember { mutableStateOf(false) }
    val context = LocalContext.current
    var showCardOptions by remember { mutableStateOf(false) }
    val totalAmount = amount.toString()

    // Test cards data
    val testCards = listOf(
        TestCard("Visa", "4242 4242 4242 4242", "02/30", "123"),
        TestCard("Mastercard", "5555 5555 5555 4444", "02/30", "123"),
        TestCard("Amex", "3782 822463 10005", "02/30", "1234")
    )

    val isLoading = paymentState is PaymentViewModel.PaymentState.Processing

    // Handle payment state changes
    LaunchedEffect(paymentState) {
        when (paymentState) {
            is PaymentViewModel.PaymentState.Success -> {
                val successState = paymentState as PaymentViewModel.PaymentState.Success
                navController.navigate(Screen.Confirmation.route)
            }
            is PaymentViewModel.PaymentState.Error -> {
                val errorState = paymentState as PaymentViewModel.PaymentState.Error
                Toast.makeText(context, errorState.message, Toast.LENGTH_LONG).show()
            }
            PaymentViewModel.PaymentState.Cancelled -> {
                Toast.makeText(context, "Payment cancelled", Toast.LENGTH_SHORT).show()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Loading state
        if (isLoading) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Text("Processing payment...")
            }
        }

        // Error message
        if (paymentState is PaymentViewModel.PaymentState.Error) {
            Text(
                text = (paymentState as PaymentViewModel.PaymentState.Error).message,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(8.dp)
            )
        }

        // Google Pay button
        Button(
            onClick = {
                try {
//                    val paymentDataRequest = GooglePayUtil.getPaymentDataRequest(bookingState.totalPrice.toString())
                    val paymentDataRequest = GooglePayUtil.getPaymentDataRequest(totalAmount)
                    val request = PaymentDataRequest.fromJson(paymentDataRequest.toString())

                    AutoResolveHelper.resolveTask(
                        paymentsClient.loadPaymentData(request),
                        activity,
                        LOAD_PAYMENT_DATA_REQUEST_CODE
                    )
                } catch (e: Exception) {
                    paymentViewModel.handlePaymentError(-1, "Google Pay launch failed: ${e.message}")
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4285F4),
                contentColor = Color.White
            ),
            enabled = !isLoading
        ) {
            Text("Pay with Google Pay")
        }

        // Card payment button
        Button(
            onClick = {
                if (bookingState.selectedServices.isEmpty()) {
                    Toast.makeText(context, "Please select at least one service", Toast.LENGTH_SHORT).show()
                    return@Button
                }
                showCardOptions = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ),
            enabled = !isLoading
        ) {
            Text("Pay with Card - $${bookingState.totalPrice}")
        }

        // Test card options dialog
        if (showCardOptions) {
            AlertDialog(
                onDismissRequest = { showCardOptions = false },
                title = { Text("Select Test Card") },
                text = {
                    Column {
                        testCards.forEach { card ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        val mockPaymentResult = PaymentResult(
                                            token = "card_${card.number.takeLast(4)}",
                                            amount = bookingState.totalPrice.toString(),
                                            rawData = "",
                                            paymentMethod = card.type
                                        )
                                        onPaymentSuccess(mockPaymentResult)
                                        showCardOptions = false
                                    },
                                elevation = CardDefaults.cardElevation(4.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(text = card.type, fontWeight = FontWeight.Bold)
                                    Text(text = "Number: ${card.number}")
                                    Text(text = "Exp: ${card.expiry}  CVV: ${card.cvv}")
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(onClick = { showCardOptions = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}
//@Composable
//private fun PaymentButtons(
//    navController: NavHostController,
//    bookingViewModel:BookingViewModel, // Pass the existing instance
//    paymentViewModel: PaymentViewModel,
//    paymentsClient: PaymentsClient,
//    activity: ComponentActivity,
//    onPaymentSuccess: (PaymentResult) -> Unit,
//    isEnabled: Boolean = true,
//    paymentState: PaymentViewModel.PaymentState
//
//) {
//    val paymentState by paymentViewModel.paymentState.collectAsState()
//    val authViewModel: AuthViewModel = koinViewModel()
//    val bookingState by bookingViewModel.bookingState.collectAsState()
//    val isGooglePayAvailable = remember { mutableStateOf(false) }
//    val context = LocalContext.current
//    var showCardOptions by remember { mutableStateOf(false) }
//
//    // Test cards data
//    val testCards = listOf(
//        TestCard("Visa", "4242 4242 4242 4242", "02/30", "123"),
//        TestCard("Mastercard", "5555 5555 5555 4444", "02/30", "123"),
//        TestCard("Amex", "3782 822463 10005", "02/30", "1234")
//    )
//    val isLoading = paymentState is PaymentViewModel.PaymentState.Processing
//
//    LaunchedEffect(paymentState) {
//        when (paymentState) {
//            is PaymentViewModel.PaymentState.Success -> {
//                val successState = paymentState as PaymentViewModel.PaymentState.Success
//                // Navigate to confirmation screen
//                navController.navigate(Screen.Confirmation.route)
//            }
//            is PaymentViewModel.PaymentState.Error -> {
//                val errorState = paymentState as PaymentViewModel.PaymentState.Error
//                // Show error message
//                Toast.makeText(activity, errorState.message, Toast.LENGTH_LONG).show()
//            }
//            PaymentViewModel.PaymentState.Cancelled -> {
//                Toast.makeText(activity, "Payment cancelled", Toast.LENGTH_SHORT).show()
//            }
//            else -> {}
//        }
//    }
//
//    Column(
//        modifier = Modifier.fillMaxWidth(),
//        verticalArrangement = Arrangement.spacedBy(8.dp)
//    ) {
//        if (isGooglePayAvailable.value) {
//            Button(
//                onClick = {
//                    try {
//                        val paymentDataRequestJson = GooglePayUtil.getPaymentDataRequest(bookingState.totalPrice.toString())
//                        val request = PaymentDataRequest.fromJson(paymentDataRequestJson.toString())
//
//                        AutoResolveHelper.resolveTask(
//                            paymentsClient.loadPaymentData(request),
//                            activity,
//                            LOAD_PAYMENT_DATA_REQUEST_CODE
//                        )
//                    } catch (e: Exception) {
//                        Toast.makeText(context, "Error launching Google Pay: ${e.message}", Toast.LENGTH_SHORT).show()
//                        Log.e("GooglePay", "Error launching Google Pay", e)
//                    }
//                },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(56.dp),
//                shape = RoundedCornerShape(8.dp),
//                colors = ButtonDefaults.buttonColors(
//                    containerColor = Color(0xFF4285F4),
//                    contentColor = Color.White
//                )
//            ) {
//                Text("Pay with Google Pay")
//            }
//        }
//
//        if (showCardOptions) {
//            AlertDialog(
//                onDismissRequest = { showCardOptions = false },
//                title = { Text("Select Test Card") },
//                text = {
//                    Column {
//                        testCards.forEach { card ->
//                            Card(
//                                modifier = Modifier
//                                    .fillMaxWidth()
//                                    .padding(vertical = 4.dp)
//                                    .clickable {
//                                        val mockPaymentResult = PaymentResult(
//                                            token = "card_${card.number.takeLast(4)}",
//                                            amount = bookingState.totalPrice.toString(),
//                                            rawData = "",
//                                            paymentMethod = card.type
//                                        )
//                                        onPaymentSuccess(mockPaymentResult)
//                                        showCardOptions = false
//                                    },
//                                elevation = CardDefaults.cardElevation(4.dp)
//                            ) {
//                                Column(modifier = Modifier.padding(16.dp)) {
//                                    Text(text = card.type, fontWeight = FontWeight.Bold)
//                                    Text(text = "Number: ${card.number}")
//                                    Text(text = "Exp: ${card.expiry}  CVV: ${card.cvv}")
//                                }
//                            }
//                        }
//                    }
//                },
//                confirmButton = {
//                    Button(onClick = { showCardOptions = false }) {
//                        Text("Cancel")
//                    }
//                }
//            )
//        }
//
//        Button(
//            onClick = {
//                if (bookingState.selectedServices.isEmpty()) {
//                    Toast.makeText(context, "Please select at least one service", Toast.LENGTH_SHORT).show()
//                    return@Button
//                }
//                showCardOptions = true
//            },
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(56.dp),
//            shape = RoundedCornerShape(8.dp),
//            colors = ButtonDefaults.buttonColors(
//                containerColor = MaterialTheme.colorScheme.primary,
//                contentColor = Color.White
//            )
//        ) {
//            Text("Pay with Card - $${bookingState.totalPrice}")
//        }
//    }
//
//}

data class TestCard(
    val type: String,
    val number: String,
    val expiry: String,
    val cvv: String
)


@Composable
fun ServiceCard(service: Service) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = service.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${service.price} • ${service.duration}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = service.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Text(
                text = service.price,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String, isTotal: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (isTotal) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.bodyMedium,
            color = if (isTotal) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            style = if (isTotal) MaterialTheme.typography.titleMedium
            else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal
        )
    }
}
private fun calculateTotalDuration(services: List<Service>): String {
    val totalMinutes = services.sumOf { service ->
        val parts = service.duration.split(" ")
        parts[0].toIntOrNull() ?: 0
    }
    return when {
        totalMinutes >= 60 -> "${totalMinutes / 60} hours ${totalMinutes % 60} min"
        else -> "$totalMinutes min"
    }
}

