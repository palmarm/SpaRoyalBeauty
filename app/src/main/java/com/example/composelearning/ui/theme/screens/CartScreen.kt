package com.example.composelearning.ui.theme.screens

import CartViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.composelearning.models.BookingViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun CartScreen(
    navController: NavHostController,
    bookingViewModel: BookingViewModel,
    currentAppointment: BookingViewModel.AppointmentDetails? = null,
    cartViewModel: CartViewModel = koinViewModel()   // ✅ Inject with Koin
) {
    val bookingState by bookingViewModel.bookingState.collectAsState()
    val uiState by cartViewModel.uiState.collectAsState()

    LaunchedEffect(currentAppointment) {
        cartViewModel.loadCart(currentAppointment)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Your Cart", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))

        if (bookingState.selectedServices.isEmpty()) {
            Text("Your cart is empty.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(bookingState.selectedServices) { service ->
                    ServiceCard(service = service)
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = {
                    val appointmentDetails = BookingViewModel.AppointmentDetails(
                        serviceIds = bookingState.selectedServices.map { it.id },
                        amount = bookingState.totalPrice.toInt(),
                        specialistId = bookingState.selectedSpecialist?.id.toString(),
                        date = bookingState.selectedDate,
                        time = bookingState.selectedTime
                    )
                    navController.currentBackStackEntry
                        ?.savedStateHandle
                        ?.set("appointment", appointmentDetails)

                    navController.navigate("checkout")
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE))
            ) {
                Text("Proceed to Checkout - $${bookingState.totalPrice}")
            }
        }
    }
}
