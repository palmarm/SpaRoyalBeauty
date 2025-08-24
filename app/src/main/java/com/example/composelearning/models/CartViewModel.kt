
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composelearning.models.BookingViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CartUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val currentCart: BookingViewModel.AppointmentDetails? = null,   // current session appointment
    val pastAppointments: List<BookingViewModel.AppointmentDetails> = emptyList()
)

class CartViewModel(
    private val auth: FirebaseAuth,
    private val database: DatabaseReference
) : ViewModel() {

    private val _uiState = MutableStateFlow(CartUiState())
    val uiState: StateFlow<CartUiState> = _uiState

    fun loadCart(currentAppointment: BookingViewModel.AppointmentDetails?) {
        _uiState.value = _uiState.value.copy(
            isLoading = true,
            currentCart = currentAppointment
        )

        val userId = auth.currentUser?.uid ?: return

        viewModelScope.launch {
            database.child("appointments")
                .child(userId)
                .addValueEventListener(object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val pastList = snapshot.children.mapNotNull {
                            it.getValue(BookingViewModel.AppointmentDetails::class.java)
                        }
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            pastAppointments = pastList
                        )
                    }

                    override fun onCancelled(error: DatabaseError) {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = error.message
                        )
                    }
                })
        }
    }

    fun cancelAppointment(appointmentId: String) {
        val userId = auth.currentUser?.uid ?: return
        database.child("appointments").child(userId).child(appointmentId).removeValue()
    }
}
