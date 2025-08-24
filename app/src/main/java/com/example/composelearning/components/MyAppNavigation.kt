package com.example.composelearning.components

import androidx.activity.ComponentActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.composelearning.models.AuthViewModel
import com.example.composelearning.models.BookingViewModel
import com.example.composelearning.models.GoogleSignInHelper
import com.example.composelearning.models.PaymentResult
import com.example.composelearning.ui.theme.screens.BookingServiceScreen
import com.example.composelearning.ui.theme.screens.CartScreen
import com.example.composelearning.ui.theme.screens.CheckoutScreen
import com.example.composelearning.ui.theme.screens.FacialScreen
import com.example.composelearning.ui.theme.screens.HairScreen
import com.example.composelearning.ui.theme.screens.HomePageScreen
import com.example.composelearning.ui.theme.screens.LoginScreen
import com.example.composelearning.ui.theme.screens.MakeupScreen
import com.example.composelearning.ui.theme.screens.MassageScreen
import com.example.composelearning.ui.theme.screens.NailsScreen
import com.example.composelearning.ui.theme.screens.PaymentConfirmationScreen
import com.example.composelearning.ui.theme.screens.SignUpScreen
import com.google.android.gms.wallet.PaymentsClient
import org.koin.androidx.compose.koinViewModel


@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = koinViewModel(),
    bookingViewModel: BookingViewModel = koinViewModel(),
    googleSignInHelper: GoogleSignInHelper,
    paymentsClient: PaymentsClient,
    activity: ComponentActivity,
    onPaymentSuccess: (PaymentResult) -> Unit
) {
    val navController = rememberNavController()
    val authState by authViewModel.authState.observeAsState()
    val context = LocalContext.current

    var initialNavigationHandled by remember { mutableStateOf(false) }

    LaunchedEffect(authState) {
        when (authState) {
            is AuthViewModel.AuthState.Authenticated -> {
                // Navigate to home only after user logs in manually
                navController.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
            }

            AuthViewModel.AuthState.Unauthenticated -> {
                // Always stay on login screen until they login/signup
                if (navController.currentDestination?.route != "login") {
                    navController.navigate("login") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            }

            else -> {}
        }
    }


    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = modifier
    ) {
        // Authentication Screens
        composable("login") {
            LoginScreen(
                onLoginClicked = { email, password ->
                    authViewModel.login(email, password)
                },
                onForgotPasswordClicked = {
                    navController.navigate("forgot_password")
                },
                onSignInWithGoogleClicked = {
                    googleSignInHelper.signIn()
                },
                modifier = modifier,
                navController = navController,
                authViewModel = koinViewModel()
            )
        }

        composable("signup") {
            SignUpScreen(
                onJoinNowClicked = { email, password ->
                    authViewModel.signup(email, password)
                },
                onJoinWithGoogleClicked = {
                    googleSignInHelper.signIn()
                },
                onSignInClicked = {
                    navController.navigate("login") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                },
                modifier = modifier,
                navController = navController,
                authViewModel = koinViewModel()
            )
        }

        // Main Screens
        composable(
            route = "home?selectedServices={selectedServices}",
            arguments = listOf(
                navArgument("selectedServices") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val selectedServices = backStackEntry.arguments?.getString("selectedServices") ?: ""
            HomePageScreen(
                navController = navController,
                authViewModel = koinViewModel(),
                selectedServices = selectedServices,
                bookingViewModel = koinViewModel(),
                onSignOut = {
                    authViewModel.signOut()
                    navController.navigate("login") {
                        popUpTo(navController.graph.startDestinationId) { inclusive = true }
                    }
                }
            )
        }

        // Service Screens
        composable(
            route = "hair?selectedServices={selectedServices}",
            arguments = listOf(
                navArgument("selectedServices") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val selectedServices = backStackEntry.arguments?.getString("selectedServices") ?: ""
            HairScreen(navController, authViewModel = koinViewModel(), bookingViewModel = koinViewModel(), selectedServices)
        }

        composable(
            route = "nails?selectedServices={selectedServices}",
            arguments = listOf(
                navArgument("selectedServices") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val selectedServices = backStackEntry.arguments?.getString("selectedServices") ?: ""
            NailsScreen(navController, authViewModel = koinViewModel(), bookingViewModel = koinViewModel(), selectedServices)
        }

        composable(
            route = "facial?selectedServices={selectedServices}",
            arguments = listOf(
                navArgument("selectedServices") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val selectedServices = backStackEntry.arguments?.getString("selectedServices") ?: ""
            FacialScreen(navController, authViewModel = koinViewModel(), bookingViewModel = koinViewModel(), selectedServices)
        }

        composable(
            route = "massage?selectedServices={selectedServices}",
            arguments = listOf(
                navArgument("selectedServices") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val selectedServices = backStackEntry.arguments?.getString("selectedServices") ?: ""
            MassageScreen(navController, authViewModel = koinViewModel(), bookingViewModel = koinViewModel(), selectedServices)
        }

        composable(
            route = "makeup?selectedServices={selectedServices}",
            arguments = listOf(
                navArgument("selectedServices") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val selectedServices = backStackEntry.arguments?.getString("selectedServices") ?: ""
            MakeupScreen(navController, authViewModel = koinViewModel(), bookingViewModel = koinViewModel(), selectedServices)
        }

        // Booking and Payment Screens
        composable(
            route = "bookingService/{serviceIds}",
            arguments = listOf(
                navArgument("serviceIds") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val serviceIds = backStackEntry.arguments?.getString("serviceIds") ?: ""
            BookingServiceScreen(
                navController = navController,
                bookingViewModel = koinViewModel(),
                authViewModel = koinViewModel(),
                serviceIds = serviceIds
            )
        }
        // In your NavHost setup for cart:
        composable(
            route = "cart?serviceIds={serviceIds}&amount={amount}&specialistId={specialistId}&date={date}&time={time}",
            arguments = listOf(
                navArgument("serviceIds") { type = NavType.StringType; defaultValue = "" },
                navArgument("amount") { type = NavType.StringType; defaultValue = "0" },
                navArgument("specialistId") { type = NavType.StringType; defaultValue = "" },
                navArgument("date") { type = NavType.StringType; defaultValue = "" },
                navArgument("time") { type = NavType.StringType; defaultValue = "" }
            )
        ) { backStackEntry ->
            val serviceIds = backStackEntry.arguments?.getString("serviceIds") ?: ""
            val amount = backStackEntry.arguments?.getString("amount") ?: "0"
            val specialistId = backStackEntry.arguments?.getString("specialistId") ?: ""
            val date = backStackEntry.arguments?.getString("date") ?: ""
            val time = backStackEntry.arguments?.getString("time") ?: ""

            val appointmentDetails = if (serviceIds.isNotEmpty()) {
                BookingViewModel.AppointmentDetails(
                    serviceIds = serviceIds.split(",").mapNotNull { it.toIntOrNull() },
                    amount = amount.toInt(),
                    specialistId = specialistId,
                    date = date,
                    time = time
                )
            } else {
                null
            }

            CartScreen(
                navController = navController,
                bookingViewModel = koinViewModel(),
                currentAppointment = appointmentDetails,
                cartViewModel = koinViewModel()
            )
        }


        // Replace your current checkout composable with this:
        composable(
            route = "checkout?serviceIds={serviceIds}&amount={amount}&specialistId={specialistId}&date={date}&time={time}",
            arguments = listOf(
                navArgument("serviceIds") { type = NavType.StringType },
                navArgument("amount") { type = NavType.FloatType },
                navArgument("specialistId") { type = NavType.StringType },
                navArgument("date") { type = NavType.StringType },
                navArgument("time") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val serviceIds = backStackEntry.arguments?.getString("serviceIds") ?: ""
            val amount = backStackEntry.arguments?.getString("amount") ?: "0"
            val specialistId = backStackEntry.arguments?.getString("specialistId") ?: ""
            val date = backStackEntry.arguments?.getString("date") ?: ""
            val time = backStackEntry.arguments?.getString("time") ?: ""

            CheckoutScreen(
                navController = navController,
                paymentsClient = paymentsClient,
                onPaymentSuccess = onPaymentSuccess,
                activity = activity,
                bookingViewModel = koinViewModel(),
                paymentViewModel = koinViewModel(),
                serviceIds = serviceIds,
                amount = amount.toDouble(),
                specialistId = specialistId,
                date = date,
                time = time,
                onGooglePayResult = {
                    // Handle Google Pay result
                }

            )
        }

        composable("confirmation") {
            PaymentConfirmationScreen(
                navController = navController,
                bookingViewModel = koinViewModel()
                )
        }

        composable("forgot_password") {
            // ForgotPasswordScreen implementation
        }
    }
}







