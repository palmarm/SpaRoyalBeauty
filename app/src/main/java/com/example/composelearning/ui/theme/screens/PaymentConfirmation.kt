package com.example.composelearning.ui.theme.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.composelearning.models.BookingViewModel
import com.example.composelearning.models.PaymentViewModel
import com.example.composelearning.models.Screen
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PaymentConfirmationScreen(
    navController: NavHostController,
    bookingViewModel: BookingViewModel,
    paymentViewModel: PaymentViewModel = koinViewModel()
) {
    val bookingState by bookingViewModel.bookingState.collectAsState()
    val paymentState by paymentViewModel.paymentState.collectAsState()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Confirmation header
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "Booking Confirmed!",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Thank you for your booking",
                style = MaterialTheme.typography.bodyLarge
            )
        }

        // Booking details card
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Appointment Details",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                DetailRow("Booking ID", bookingState.bookingId ?: "N/A")
                DetailRow("Date", bookingState.selectedDate)
                DetailRow("Time", bookingState.selectedTime)
                DetailRow("Specialist", bookingState.selectedSpecialist?.name ?: "Not specified")

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Payment Details",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                DetailRow("Payment Method", bookingState.paymentMethod ?: "Credit Card")
                DetailRow("Amount", "$${bookingState.totalPrice}")
            }
        }

        // Action button
        Button(
            onClick = {
                bookingViewModel.clearBooking()
                navController.navigate(Screen.Home.route) {
                    popUpTo(0)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Back to Home")
        }
    }
}

@Composable
fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
        )
    }
}