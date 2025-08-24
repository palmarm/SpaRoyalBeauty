package com.example.composelearning.models

import com.google.firebase.crashlytics.buildtools.reloc.javax.annotation.concurrent.Immutable

@Immutable
data class BookingState(
    val selectedServices: List<Service> = emptyList(),
    val totalPrice: Double = 0.0,
    val selectedCount: Int = 0,
    val selectedSpecialist: Specialist? = null,
    val selectedDate: String = "",
    val selectedTime: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)