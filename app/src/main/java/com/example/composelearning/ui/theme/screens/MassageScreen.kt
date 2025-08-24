package com.example.composelearning.ui.theme.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.example.composelearning.R
import com.example.composelearning.components.BottomBookingBar
import com.example.composelearning.components.TopNavigation
import com.example.composelearning.models.AuthViewModel
import com.example.composelearning.models.BookingViewModel
import com.example.composelearning.models.Service


@Composable
@Suppress("UNUSED_PARAMETER") // Suppress the warning
fun MassageScreen(navController: NavHostController,
                  authViewModel: AuthViewModel,
                  bookingViewModel: BookingViewModel,
                  selectedServices: String = ""
) {
    val services = listOf(
        Service(501, "Swedish Massage", "$70", "1 hour", "Relaxing full-body massage.", R.drawable.swedish_massage),
        Service(502, "Deep Tissue Massage", "$90", "1.5 hours", "Targets deep muscle tension.", R.drawable.deep_tissue),
        Service(503, "Hot Stone Massage", "$100", "1.5 hours", "Uses heated stones for relaxation.", R.drawable.hot_stone_massage),
        Service(504, "Aromatherapy Massage", "$80", "1 hour", "Combines massage with essential oils.", R.drawable.aromatherapy_massage),
        Service(505, "Sports Massage", "$85", "1 hour", "Focuses on muscle recovery.", R.drawable.sports_massage)
    )

    val bookingState by bookingViewModel.bookingState.collectAsState()
    val selectedServicesList = bookingState.selectedServices

    LaunchedEffect(selectedServices) {
        if (selectedServices.isNotEmpty()) {
            val ids = selectedServices.split(",").mapNotNull { it.toIntOrNull() }
            bookingViewModel.initializeWithServiceIds(ids)
        }
    }

    val selectedServiceIds = remember(selectedServices) {
        selectedServices.split(",").mapNotNull { it.toIntOrNull() }.toMutableSet()
    }

    val selectedService = remember {
        mutableStateListOf<Service>().apply {
            services.filter { selectedServiceIds.contains(it.id) }.forEach { add(it) }
        }
    }
    val categories = listOf("Haircut", "Facial", "Nails", "Massage", "Makeup")
    val selectedServices = remember { mutableStateListOf<Service>() }
    val selectedCategory = remember { mutableStateOf("Massage") }
    val searchQuery = remember { mutableStateOf("") }
    val totalPrice = selectedServices.sumOf { service ->
        service.price.removePrefix("$").toDoubleOrNull() ?: 0.0
    }.let { "%.2f".format(it) }


    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // Reusable Top Navigation Menu
        TopNavigation(
            selectedCategory = selectedCategory.value,
            categories = categories,
            onCategorySelected = { category ->
                selectedCategory.value = category
                val serviceIds = bookingState.selectedServices.joinToString(",") { it.id.toString() }
                when (category) {
                    "Haircut" -> navController.navigate("Hair?selectedServices=$serviceIds") {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                    "Facial" -> navController.navigate("Facial?selectedServices=$serviceIds") {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                    "Massage" -> navController.navigate("Massage?selectedServices=$serviceIds") {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                    "Makeup" -> navController.navigate("Makeup?selectedServices=$serviceIds") {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                    "Nails" -> navController.navigate("Nails?selectedServices=$serviceIds") {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            navController = navController,
            bookingViewModel = bookingViewModel
        )

        // Massage Service List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(16.dp)
        ) {
            items(services) { service ->
                val isSelected = selectedServicesList.any { it.id == service.id }
                MassageServiceCard(
                    service = service,
                    isSelected =isSelected,
                    onAdd = { bookingViewModel.addService(service) },
                    onRemove = { bookingViewModel.removeService(service) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Reusable Bottom Booking Bar
        BottomBookingBar(
            selectedCount = bookingState.selectedCount,
            totalPrice = "$${bookingState.totalPrice}",
            navController = navController,
            selectedServices = bookingState.selectedServices,
            onBookNowClicked = {
                if (bookingState.selectedServices.isNotEmpty()) {
                    val serviceIds = bookingState.selectedServices.joinToString(",") { it.id.toString() }
                    navController.navigate("bookingService/$serviceIds") {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                    }
                }
            }
        )
    }
}

@Composable
fun MassageServiceCard(
    service: Service,
    isSelected: Boolean,
    onAdd: () -> Unit,
    onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp)
        ) {
            Image(
                painter = painterResource(id = service.imageRes),
                contentDescription = service.name,
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = service.name,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "${service.price} - ${service.duration}",
                    fontSize = 16.sp,
                    color = Color.Gray
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = service.description,
                    fontSize = 14.sp,
                    color = Color.DarkGray
                )
            }
            IconButton(
                onClick = { if (isSelected) onRemove() else onAdd() },
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                Icon(
                    imageVector = if (isSelected) Icons.Default.Close else Icons.Default.Add,
                    contentDescription = if (isSelected) "Remove" else "Add",
                    tint = if (isSelected) Color.Red else Color.Green
                )
            }
        }
    }
}
