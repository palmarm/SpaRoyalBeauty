package com.example.composelearning

//import kotlinx.coroutines.launch
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.composelearning.components.AppNavigation
import com.example.composelearning.models.AuthViewModel
import com.example.composelearning.models.GooglePayUtil
import com.example.composelearning.models.GoogleSignInHelper
import com.example.composelearning.models.PaymentResult
import com.example.composelearning.models.PaymentViewModel
import com.example.composelearning.ui.theme.ComposeLearningTheme
import com.google.android.gms.wallet.AutoResolveHelper
import com.google.android.gms.wallet.PaymentData
import com.google.android.gms.wallet.PaymentsClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import org.koin.androidx.viewmodel.ext.android.viewModel


class MainActivity : ComponentActivity() {
    private lateinit var navController: NavHostController
    private val authViewModel: AuthViewModel by viewModel()
    private val paymentViewModel: PaymentViewModel by viewModel()
    private lateinit var googleSignInHelper: GoogleSignInHelper
    private lateinit var paymentsClient: PaymentsClient

    // Request codes
    companion object {
        const val RC_GOOGLE_SIGN_IN = 9001
        const val LOAD_PAYMENT_DATA_REQUEST_CODE = 991
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        paymentsClient = GooglePayUtil.createPaymentsClient(this)

        // Initialize Google Sign-In helper
        googleSignInHelper = GoogleSignInHelper(
            activity = this,
            onSignSuccess = { token ->
                authViewModel.signInWithGoogle(token)
            },
            onSignFailure = { exception ->
                authViewModel.handleAuthError(exception)
            }
        )


        setContent {
            ComposeLearningTheme {
                val navController = rememberNavController()
                val coroutineScope = rememberCoroutineScope()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation(
                        authViewModel = authViewModel,
                        googleSignInHelper = googleSignInHelper,
                        paymentsClient = paymentsClient,
                        activity = this,
                        onPaymentSuccess = { paymentResult ->
                            // This should trigger the ViewModel processing
                            coroutineScope.launch {
                                paymentViewModel.handlePaymentSuccess(paymentResult)
                            }
                        }
                    )
                }
            }
        }
    }
    private fun handlePaymentSuccess(paymentResult: PaymentResult) {
        paymentViewModel.handlePaymentSuccess(paymentResult)
        Toast.makeText(this, "Payment successful!", Toast.LENGTH_SHORT).show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        when (requestCode) {
            RC_GOOGLE_SIGN_IN -> {
                googleSignInHelper.handleSignInResult(data)
            }
            LOAD_PAYMENT_DATA_REQUEST_CODE -> {
                handleGooglePayResult(resultCode, data)
            }
        }
    }

    private fun handleGooglePayResult(resultCode: Int, data: Intent?) {
        when (resultCode) {
            RESULT_OK -> {
                data?.let { intent ->
                    try {
                        val paymentData = PaymentData.getFromIntent(intent)
                        val bookingAmount = getBookingAmountFromAppState()
                        debugPaymentData(paymentData)
                        // Use the GooglePayUtil version instead
                        val paymentResult = GooglePayUtil.parsePaymentData(paymentData, bookingAmount)

                        paymentResult?.let {
                            CoroutineScope(Dispatchers.Main).launch {
                                paymentViewModel.handlePaymentSuccess(it)
                            }
                        }
                    } catch (e: Exception) {
                        paymentViewModel.handlePaymentError(-2, "Payment processing error: ${e.message}")
                    }
                }
            }
            RESULT_CANCELED -> {
                paymentViewModel.handlePaymentCancelled()
            }
            AutoResolveHelper.RESULT_ERROR -> {
                val status = AutoResolveHelper.getStatusFromIntent(data)
                paymentViewModel.handlePaymentError(
                    status?.statusCode ?: -1,
                    status?.statusMessage ?: "Unknown error"
                )
            }
        }
    }
    private fun debugPaymentData(paymentData: PaymentData?) {
        if (paymentData == null) {
            Log.d("GooglePayDebug", "Payment data is null")
            return
        }

        try {
            val paymentInfo = paymentData.toJson()
            Log.d("GooglePayDebug", "Full payment data JSON: $paymentInfo")

            // Print all keys to see what's available
            val json = JSONObject(paymentInfo)
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                Log.d("GooglePayDebug", "Key: $key, Value: ${json.opt(key)}")
            }

        } catch (e: Exception) {
            Log.e("GooglePayDebug", "Debug failed", e)
        }
    }
    private fun getBookingAmountFromAppState(): String {
        // TODO: Implement this to get the actual amount from your ViewModel/State
        // For example, if you have access to bookingViewModel:
        // return bookingViewModel.bookingState.value.totalPrice.toString()

        // Or if you stored it somewhere else:
        // return "25.00" // Replace with actual logic

        // For now, return a placeholder - you MUST fix this!
        return intent.getDoubleExtra("booking_amount", 0.0).toString()
    }


//    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
//        super.onActivityResult(requestCode, resultCode, data)
//
//        when (requestCode) {
//            RC_GOOGLE_SIGN_IN -> {
//                googleSignInHelper.handleSignInResult(data)
//            }
//            LOAD_PAYMENT_DATA_REQUEST_CODE -> {
//                when (resultCode) {
//                    RESULT_OK -> data?.let { handlePaymentData(it) }
//                    RESULT_CANCELED -> paymentViewModel.handlePaymentCancelled()
//                    AutoResolveHelper.RESULT_ERROR -> {
//                        val status = AutoResolveHelper.getStatusFromIntent(data)
//                        paymentViewModel.handlePaymentError(
//                            status?.statusCode ?: -1,
//                            status?.statusMessage ?: "Unknown error"
//                        )
//                    }
//                }
//            }
//        }
//    }
}