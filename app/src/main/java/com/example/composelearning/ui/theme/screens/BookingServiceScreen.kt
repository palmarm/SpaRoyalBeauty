package com.example.composelearning.ui.theme.screens

import DateSelector
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.example.composelearning.R
import com.example.composelearning.models.AuthViewModel
import com.example.composelearning.models.BookingViewModel
import com.example.composelearning.models.Service
import com.example.composelearning.models.Specialist
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun BookingServiceScreen(
    navController: NavHostController,
    bookingViewModel: BookingViewModel = koinViewModel(),
    authViewModel: AuthViewModel = koinViewModel(),
    serviceIds: String = ""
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
    val authState by authViewModel.authState.observeAsState()
    val userId = (authState as? AuthViewModel.AuthState.Authenticated)?.user?.uid ?: ""
    val bookingState by bookingViewModel.bookingState.collectAsState()
    val selectedSpecialist = bookingState.selectedSpecialist
    val selectedDate = bookingState.selectedDate
    val selectedTime = bookingState.selectedTime


    val selectedServices = bookingState.selectedServices

    // Load user bookings when screen appears
    LaunchedEffect(userId) {
        if (userId.isNotEmpty()) {
            bookingViewModel.loadUserBookings(userId)
        }
    }

    // Initialize with passed service IDs
    LaunchedEffect(serviceIds) {
        if (serviceIds.isNotEmpty()) {
            val ids = serviceIds.split(",").mapNotNull { it.toIntOrNull() }
            bookingViewModel.initializeWithServiceIds(ids)
        }
    }
    val context = LocalContext.current
    var showSpecialistError by remember { mutableStateOf(false) }
    var showBookingError by remember { mutableStateOf(false) }
    var bookingError by remember { mutableStateOf("") }

// Handle Toast messages
    LaunchedEffect(showSpecialistError, showBookingError) {
        if (showSpecialistError) {
            Toast.makeText(context, "Please select a specialist", Toast.LENGTH_SHORT).show()
            showSpecialistError = false
        }
        if (showBookingError) {
            Toast.makeText(context, "Booking failed: $bookingError", Toast.LENGTH_SHORT).show()
            showBookingError = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Book Service",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = "Your Services Order",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            items(bookingState.selectedServices) { service ->
                ServiceItem(
                    service = service,
                    onRemove = { bookingViewModel.removeService(service) }
                )
            }

            item {
                OutlinedButton(
                    onClick = {
                        val currentServices = bookingState.selectedServices.joinToString(",") { it.id.toString() }
                        navController.navigate("home?selectedServices=$currentServices") {
                            launchSingleTop = true
                            restoreState = true
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add more")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Add more services")
                }

                Text(
                    text = "Specialist",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            item {
                val specialists = listOf(
                    Specialist(1, "Ronald", R.drawable.specialist1),
                    Specialist(2, "Merry", R.drawable.specialist2),
                    Specialist(3, "Bella", R.drawable.specialist3),
                    Specialist(4, "Joseph", R.drawable.specialist4)
                )

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    specialists.forEach { specialist ->
                        SpecialistItem(
                            specialist = specialist,
                            isSelected = specialist == selectedSpecialist,
                            onClick = { bookingViewModel.setSpecialist(specialist) }
                        )
                    }
                }
            }

            item {
                Text(
                    text = "Date",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            item {
                var selectedDate by remember { mutableStateOf(bookingState.selectedDate) }
                Text(
                    text = "Select Date",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                DateSelector(
                    selectedDate = selectedDate,
                    onDateSelected = { date ->
                        selectedDate = date
                        bookingViewModel.updateDate(date) // update your booking state
                    }
                )
            }

            item {
                Text(
                    text = "Time",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }

            item {
                val times = listOf("08:00 AM", "10:00 AM", "11:00 AM", "01:00 PM")
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    times.forEach { time ->
                        TimeItem(
                            time = time,
                            isSelected = time == selectedTime,
                            onClick = { bookingViewModel.setTime(time) }
                        )
                    }
                }
            }
        }

        Button(
            onClick = {
                if (selectedSpecialist == null) {
                    showSpecialistError = true
                    return@Button
                }

                // Also set in ViewModel for consistency
                bookingViewModel.setAppointmentDetails(
                    serviceIds = bookingState.selectedServices.map { it.id },
                    amount = bookingState.totalPrice,
                    specialistId = selectedSpecialist.id,
                    date = selectedDate,
                    time = selectedTime
                )

                // Pass data through navigation arguments
                val serviceIdsString = bookingState.selectedServices.joinToString(",") { it.id.toString() }

                navController.navigate(
                    "checkout?serviceIds=$serviceIdsString" +
                            "&amount=${bookingState.totalPrice}" +
                            "&specialistId=${selectedSpecialist.id}" +
                            "&date=$selectedDate" +
                            "&time=$selectedTime"
                ) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        saveState = true
                    }
                    launchSingleTop = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = selectedSpecialist != null,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                contentColor = Color.White,
                disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 4.dp,
                pressedElevation = 8.dp
            )
        ) {
            Text("Proceed to Checkout - $${bookingState.totalPrice}")
        }
    }
}

@Composable
fun ServiceItem(service: Service, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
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
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove service",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}


@Composable
fun SpecialistItem(
    specialist: Specialist,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(120.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        border = if (isSelected)
            BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
        else
            null
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = specialist.photoRes),
                contentDescription = "Specialist photo",
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = specialist.name,
                style = MaterialTheme.typography.labelLarge,
                color = if (isSelected)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.onSurface
            )
        }
    }
}


@Composable
fun DateItem(date: String, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(80.dp)
            .height(60.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = date,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else Color.Black
            )
        }
    }
}

@Composable
fun TimeItem(time: String, isSelected: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(100.dp)
            .height(60.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.LightGray
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = time,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else Color.Black
            )
        }
    }
}

