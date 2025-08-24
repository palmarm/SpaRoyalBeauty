package com.example.composelearning.models

//data class Service(
//    val id: String = "",
//    val name: String = "",
//    val price: Double = 0.0,
//    val duration: Int = 0, // in minutes
//    val category: String = "",
//    val imageRes: Int = 0,
//    val description: String = ""
//)
//
//data class Specialist(
//    val id: String = "",
//    val name: String = "",
//    val photoResName: String? = null, // For local images
//    val photoUrl: String? = null,
//    val services: List<String> = emptyList(),
//    val schedule: Map<String, List<String>> = emptyMap(),
//    val rating: Double = 0.0
//)

data class Booking(
    val id: String = "",
    val userId: String = "",
    val specialistId: String = "",
    val services: Map<String, Boolean> = emptyMap(),
    val date: String = "",
    val time: String = "",
    val status: String = "pending", // pending/confirmed/completed/cancelled
    val createdAt: Long = System.currentTimeMillis(),
    val totalPrice: Double = 0.0,
    val paymentId: String = ""
)
{
    // Helper function to get actual drawable resource
//    fun getPhotoResId(context: Context): Int {
//        return context.resources.getIdentifier(
//            photoResName,
//            "drawable",
//            context.packageName
//        )
//    }
}
