package com.example.composelearning.models

data class Service(
    val id: Int, // Unique identifier for the service
    val name: String, // Name of the service (e.g., "Manicure", "Haircut")
    val price: String, // Price of the service (e.g., "$30")
    val duration: String, // Duration of the service (e.g., "1 hour")
    val description: String = "", // Description of the service
    val imageRes: Int = 0 // Resource ID for the service image
)
