package com.example.composelearning.models

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composelearning.components.BookingEntity
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class BookingViewModel (
    private val repository: DatabaseRepository,
    private val googlePayUtil: GooglePayUtil,
    private val database: DatabaseReference,
    private val apiService: ApiService

) : ViewModel(){

    data class BookingState(
        val selectedServices: List<Service> = emptyList(),
        val totalPrice: Double = 0.0,
        val selectedCount: Int = 0,
        val selectedSpecialist: Specialist? = null,
        val selectedDate: String = "",
        val selectedTime: String = "",
        val isLoading: Boolean = false,
        val error: String? = null,
        val successMessage: String? = null,
        val bookingId: String? = null,
        val paymentMethod: String? = null,
        val status: String? = null
    )
    private val _bookingState = MutableStateFlow(BookingState())
    val bookingState: StateFlow<BookingState> = _bookingState.asStateFlow()

    private val _appointmentDetails = MutableStateFlow(
        AppointmentDetails( // default empty object
            serviceIds = emptyList(),
            amount = 0,
            specialistId = "",
            date = "",
            time = ""
        )
    )
    val appointmentDetails: StateFlow<AppointmentDetails?> = _appointmentDetails

    private val _selectedCategory = mutableStateOf("")
    val selectedCategory: State<String> = _selectedCategory

//    fun loadServicesForCategory(category: String) {
//        viewModelScope.launch {
//            updateState(isLoading = true)
//            try {
//                val result = repository.getAllServices()
//                if (result.isSuccess) {
//                    val allServices = result.getOrThrow()
//                    val categoryServices = allServices.filter {
//                        it.name.contains(category, ignoreCase = true)
//                    }
//                    updateState(
//                        selectedServices = categoryServices,
//                        totalPrice = calculateTotalPrice(categoryServices),
//                        isLoading = false
//                    )
//                } else {
//                    updateState(
//                        error = "Failed to load services: ${result.exceptionOrNull()?.message}",
//                        isLoading = false
//                    )
//                }
//            } catch (e: Exception) {
//                updateState(
//                    error = "Failed to load services: ${e.message}",
//                    isLoading = false
//                )
//            }
//        }
//    }

    fun loadSpecialists() {
        viewModelScope.launch {
            try {
                val result = repository.getSpecialists()
                if (result.isSuccess) {
                    // Update UI state with specialists if needed
                } else {
                    updateState(error = "Failed to load specialists: ${result.exceptionOrNull()?.message}")
                }
            } catch (e: Exception) {
                updateState(error = "Failed to load specialists: ${e.message}")
            }
        }
    }

    fun loadUserBookings(userId: String) {
        viewModelScope.launch {
            updateState(isLoading = true)
            try {
                val result = repository.getUserBookings(userId)
                if (result.isSuccess) {
                    // Process bookings and update state if needed
                    updateState(isLoading = false)
                } else {
                    updateState(
                        error = "Failed to load bookings: ${result.exceptionOrNull()?.message}",
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                updateState(
                    error = "Failed to load bookings: ${e.message}",
                    isLoading = false
                )
            }
        }
    }

    fun addService(service: Service) {
        val updatedList = _bookingState.value.selectedServices.toMutableList()
        if (!updatedList.any { it.id == service.id }) {
            updatedList.add(service)
            updateState(
                selectedServices = updatedList,
                totalPrice = calculateTotalPrice(updatedList)
            )
        }
    }

    fun removeService(service: Service) {
        val updatedServices = _bookingState.value.selectedServices.filterNot { it.id == service.id }
        updateState(
            selectedServices = updatedServices,
            totalPrice = calculateTotalPrice(updatedServices)
        )
    }
    suspend fun getServicesByIds(ids: List<Int>): List<Service> {
        return repository.getServicesByIds(ids)
    }

    suspend fun getSpecialistById(id: String): Specialist? {
        return repository.getSpecialistById(id).getOrNull()
    }
    fun initializeWithServiceIds(ids: List<Int>) {
        viewModelScope.launch {
            try {
                val services = getServicesByIds(ids) // Use the fixed method
                updateState(
                    selectedServices = services,
                    totalPrice = calculateTotalPrice(services)
                )
            } catch (e: Exception) {
                updateState(error = "Failed to load services: ${e.message}")
            }
        }
    }

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSpecialist(specialist: Specialist) {
        _bookingState.value = _bookingState.value.copy(selectedSpecialist = specialist)
    }

    fun updateDate(date: String) {
        _bookingState.value = _bookingState.value.copy(selectedDate = date)
    }


    fun setTime(time: String) {
        _bookingState.value = _bookingState.value.copy(selectedTime = time)
    }

     fun updateState(
        selectedServices: List<Service> = _bookingState.value.selectedServices,
        totalPrice: Double = _bookingState.value.totalPrice,
        isLoading: Boolean = _bookingState.value.isLoading,
        error: String? = _bookingState.value.error,
        successMessage: String? = _bookingState.value.successMessage,
        bookingId: String? = _bookingState.value.bookingId,
        paymentMethod: String? = _bookingState.value.paymentMethod,
        status: String? = _bookingState.value.status
    ) {
        _bookingState.value = BookingState(
            selectedServices = selectedServices,
            totalPrice = totalPrice,
            selectedCount = selectedServices.size,
            selectedSpecialist = _bookingState.value.selectedSpecialist,
            selectedDate = _bookingState.value.selectedDate,
            selectedTime = _bookingState.value.selectedTime,
            isLoading = isLoading,
            error = error,
            successMessage = successMessage,
            bookingId = bookingId,
            paymentMethod = paymentMethod,
            status = status
        )
    }
    private fun calculateTotalPrice(services: List<Service>): Double {
        return services.sumOf { service ->
            service.price.removePrefix("$").toDoubleOrNull() ?: 0.0
        }
    }


    fun clearServices() {
        updateState(
            selectedServices = emptyList(),
            totalPrice = 0.0
        )
    }

    fun clearBooking() {
        _bookingState.value = BookingState()
        _selectedCategory.value = ""
    }

    //TO RESTORE
    fun confirmBooking(
        userId: String,
        paymentMethod: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val booking = BookingEntity(
                    userId = userId,
                    serviceIds = _bookingState.value.selectedServices.map { it.id },
                    specialistId = _bookingState.value.selectedSpecialist?.id ?: 0,
                    date = _bookingState.value.selectedDate,
                    time = _bookingState.value.selectedTime,
                    status = "confirmed",
                    timestamp = System.currentTimeMillis(),
                    totalPrice = _bookingState.value.totalPrice,
                    services = _bookingState.value.selectedServices.map { it.name }, // names of services
                    paymentMethod = paymentMethod,
                    amount = _bookingState.value.totalPrice // same as total price
                )

                val bookingId = repository.saveBooking(booking).getOrThrow()

                updateState(
                    bookingId = bookingId,
                    paymentMethod = paymentMethod,
                    status = "confirmed",
                    successMessage = "Booking confirmed successfully"
                )

                onSuccess(bookingId)
            } catch (e: Exception) {
                updateState(
                    status = "failed",
                    error = e.message
                )
                onError(e.message ?: "Booking failed")
            }
        }
    }
    fun setAppointmentDetails(
        serviceIds: List<Int>,
        amount: Double,
        specialistId: Int,
        date: String,
        time: String
    ) {
        _appointmentDetails.value = AppointmentDetails(
            serviceIds = serviceIds,
            amount = amount.toInt(),
            specialistId = specialistId.toString(),
            date = date,
            time = time
        )
    }
    data class AppointmentDetails(
        val serviceIds: List<Int>,
        val amount: Int,
        val specialistId: String,
        val date: String,
        val time: String
    )
}