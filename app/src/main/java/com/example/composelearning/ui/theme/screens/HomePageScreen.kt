package com.example.composelearning.ui.theme.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.composelearning.R
import com.example.composelearning.models.AuthViewModel
import com.example.composelearning.models.BookingViewModel
import com.example.composelearning.models.Screen
import com.example.composelearning.models.Service

@Composable
fun HomePageScreen(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    bookingViewModel: BookingViewModel,
    selectedServices: String = "",
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val allServices = listOf(
        // Nail Services
        Service(101, "Manicure", "$30", "1 hour", "Basic nail care and polish.", R.drawable.manicure),
        Service(102, "Pedicure", "$40", "1.5 hours", "Foot care and polish.", R.drawable.pedicure),
        Service(103, "Gel Nails", "$50", "1.5 hours", "Long-lasting gel polish.", R.drawable.get_nails),
        Service(104, "Acrylic Nails", "$60", "2 hours", "Durable acrylic extensions.", R.drawable.acrylics),
        Service(105, "Nail Art", "$20", "30 mins", "Custom designs and patterns.", R.drawable.nail_art),

        // Makeup Services
        Service(201, "Bridal Makeup", "$120", "2 hours", "Elegant makeup for brides.", R.drawable.bridal_makeup),
        Service(202, "Party Makeup", "$80", "1.5 hours", "Glamorous makeup for parties.", R.drawable.party_makeup),
        Service(203, "Natural Makeup", "$60", "1 hour", "Light and natural look.", R.drawable.natural_makeup),
        Service(204, "Editorial Makeup", "$100", "2 hours", "Creative and bold makeup.", R.drawable.editorial_makeup),
        Service(205, "Special Effects Makeup", "$150", "3 hours", "Transformative makeup for events.", R.drawable.special_effects_makeup),

        // Facial Services
        Service(301, "Basic Facial", "$50", "1 hour", "Cleansing, exfoliation, and hydration.", R.drawable.cleansing),
        Service(302, "Anti-Aging Facial", "$80", "1.5 hours", "Reduces wrinkles and fine lines.", R.drawable.anti_aging_facial),
        Service(303, "Acne Treatment", "$70", "1 hour", "Targets acne and blemishes.", R.drawable.anti_acne_facial),
        Service(304, "Gold Facial", "$120", "2 hours", "Luxurious facial with gold particles.", R.drawable.gold_facial),
        Service(305, "Hydrating Facial", "$60", "1 hour", "Deep hydration for dry skin.", R.drawable.hydrating_facial),

        // Hair Services
        Service(401, "Woman Blunt Cut", "$50", "2 hours", "A classic blunt cut for women.", R.drawable.conroes),
        Service(402, "Lob Low Cut", "$50", "2 hours", "A classic blunt cut for women.", R.drawable.loblowcut),
        Service(403, "Stich lines", "$60", "1.5 hours", "A trendy bob or lob haircut for women.", R.drawable.stitchlines),
        Service(404, "Re-Touch", "$70", "1 hour", "Relaxing facial treatment.", R.drawable.re_touch),
        Service(405, "V-Shaped Cut", "$40", "1 hour", "Manicure and pedicure services.", R.drawable.v_shaped_cut),
        Service(406, "Short Hair", "$80", "1.5 hours", "Full body massage.", R.drawable.short_hair),

        // Massage Services
        Service(501, "Swedish Massage", "$70", "1 hour", "Relaxing full-body massage.", R.drawable.swedish_massage),
        Service(502, "Deep Tissue Massage", "$90", "1.5 hours", "Targets deep muscle tension.", R.drawable.deep_tissue),
        Service(503, "Hot Stone Massage", "$100", "1.5 hours", "Uses heated stones for relaxation.", R.drawable.hot_stone_massage),
        Service(504, "Aromatherapy Massage", "$80", "1 hour", "Combines massage with essential oils.", R.drawable.aromatherapy_massage),
        Service(505, "Sports Massage", "$85", "1 hour", "Focuses on muscle recovery.", R.drawable.sports_massage)
    )
    val services = listOf("Haircut", "Nails", "Facial", "Makeup", "Massage")
    val authState by authViewModel.authState.observeAsState()
    val previouslySelectedIds = remember(selectedServices) {
        selectedServices.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }
    val selectedServiceIds = remember { mutableStateOf(previouslySelectedIds.toMutableSet()) }

    // Parse selectedServices and add them to bookingViewModel
    LaunchedEffect(selectedServices) {
        if (selectedServices.isNotEmpty()) {
            val ids = selectedServices.split(",").mapNotNull { it.toIntOrNull() }
            val servicesToAdd = ids.mapNotNull { id ->
                allServices.firstOrNull { it.id == id }
            }
            bookingViewModel.clearServices()
            servicesToAdd.forEach { bookingViewModel.addService(it) }
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Greeting and Description
        Text(
            text = "Find the service you want, and treat yourself",
            fontSize = 16.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Search Bar
        OutlinedTextField(
            value = "",
            onValueChange = { },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
            placeholder = { Text("Search for services") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp)
        )

        // Service Grid Title
        Text(
            text = "What do you want to do?",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Service Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(services) { service ->
                ServiceButton(
                    service = service,
                    onClick = {
                        // Navigate to the corresponding screen based on the service
                        when (service) {
                            "Haircut" -> navController.navigate(Screen.Hair.route)
                            "Nails" -> navController.navigate(Screen.Nails.route)
                            "Facial" -> navController.navigate(Screen.Facial.route)
                            "Makeup" -> navController.navigate(Screen.Makeup.route)
                            "Massage" -> navController.navigate(Screen.Massage.route)

                        }
                    }
                )
            }
        }


        // Add a Booking/Checkout Card
        Spacer(modifier = Modifier.height(16.dp))
        CartCard(
            navController = navController,
            bookingViewModel = bookingViewModel,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
fun ServiceButton(service: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
    ) {
        Text(
            text = service,
            fontSize = 18.sp,
            color = Color.Black
        )
    }
}
@Composable
fun CartCard(
    navController: NavHostController,
    bookingViewModel: BookingViewModel,
    modifier: Modifier = Modifier
) {
    val bookingState by bookingViewModel.bookingState.collectAsState()
    val appointmentDetails by bookingViewModel.appointmentDetails.collectAsState()

    Button(
        onClick = {
            if (bookingState.selectedServices.isNotEmpty()) {
                // Prepare navigation parameters - handle missing values gracefully
                val serviceIdsString = bookingState.selectedServices.joinToString(",") { it.id.toString() }

                // Use current values or empty strings if not set
                val specialistId = bookingState.selectedSpecialist?.id?.toString() ?: ""
                val date = bookingState.selectedDate.ifEmpty { "Not selected" }
                val time = bookingState.selectedTime.ifEmpty { "Not selected" }

                // Navigate to checkout with parameters
                navController.navigate(
                    "checkout?serviceIds=$serviceIdsString" +
                            "&amount=${bookingState.totalPrice}" +
                            "&specialistId=$specialistId" +
                            "&date=$date" +
                            "&time=$time"
                ) {
                    launchSingleTop = true
                }
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE)),
        enabled = bookingState.selectedServices.isNotEmpty()
    ) {
        Text(
            text = if (bookingState.selectedServices.isEmpty()) {
                "Cart is empty"
            } else {
                "Checkout - $${bookingState.totalPrice} (${bookingState.selectedCount} items)"
            },
            fontSize = 18.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}
//@Composable
//fun CartCard(
//    navController: NavHostController,
//    bookingViewModel: BookingViewModel,
//    modifier: Modifier = Modifier
//) {
//    val bookingState by bookingViewModel.bookingState.collectAsState()
//
//    Button(
//        onClick = {
//            if (bookingState.selectedServices.isNotEmpty()) {
//                // Set appointment details in ViewModel
//                bookingViewModel.setAppointmentDetails(
//                    serviceIds = bookingState.selectedServices.map { it.id },
//                    amount = bookingState.totalPrice,
//                    specialistId = bookingState.selectedSpecialist?.id ?: 0,
//                    date = bookingState.selectedDate,
//                    time = bookingState.selectedTime
//                )
//
//                // Prepare navigation parameters
//                val serviceIdsString = bookingState.selectedServices.joinToString(",") { it.id.toString() }
//
//                // Navigate to checkout with parameters
//                navController.navigate(
//                    "checkout?serviceIds=$serviceIdsString" +
//                            "&amount=${bookingState.totalPrice}" +
//                            "&specialistId=${bookingState.selectedSpecialist?.id ?: ""}" +
//                            "&date=${bookingState.selectedDate}" +
//                            "&time=${bookingState.selectedTime}"
//                ) {
//                    // Optional: configure navigation behavior
//                    launchSingleTop = true
//                }
//            }
//        },
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(100.dp),
//        shape = RoundedCornerShape(16.dp),
//        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6200EE)),
//        enabled = bookingState.selectedServices.isNotEmpty()
//    ) {
//        Text(
//            text = if (bookingState.selectedServices.isEmpty()) {
//                "Cart is empty"
//            } else {
//                "Checkout - $${bookingState.totalPrice} (${bookingState.selectedCount} items)"
//            },
//            fontSize = 18.sp,
//            color = Color.White,
//            fontWeight = FontWeight.Bold
//        )
//    }
//}
