package com.example.composelearning.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.example.composelearning.models.BookingViewModel

@Composable
fun TopNavigation(
    selectedCategory: String,
    categories: List<String>,
    onCategorySelected: (String) -> Unit,
    navController: NavHostController,
    bookingViewModel: BookingViewModel
) {
    val bookingState by bookingViewModel.bookingState.collectAsState()
    val selectedServices = bookingState.selectedServices.joinToString(",") { it.id.toString() }

    Row(
        modifier = Modifier
            .horizontalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        categories.forEach { category ->
            Text(
                text = category,
                fontSize = 16.sp,
                fontWeight = if (category == selectedCategory) FontWeight.Bold else FontWeight.Normal,
                color = if (category == selectedCategory) Color.Black else Color.Gray,
                modifier = Modifier
                    .padding(end = 16.dp)
                    .clickable {
                        onCategorySelected(category)
                        val route = when (category) {
                            "Massage" -> "massage"
                            "Facial" -> "facial"
                            "Nails" -> "nails"
                            "Haircut" -> "hair"
                            "Makeup" -> "makeup"
                            else -> "home"
                        }
                        navController.navigate("$route?selectedServices=$selectedServices") {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
            )
        }
    }
}