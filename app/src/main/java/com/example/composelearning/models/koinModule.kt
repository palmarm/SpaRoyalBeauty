package com.example.composelearning.models

import CartViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.database
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

val appModule = module {
    // Firebase
    single { FirebaseAuth.getInstance() }
    single { Firebase.database.reference }
    single { GooglePayUtil }

    // Retrofit and API service
    single {
        OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    single {
        Retrofit.Builder()
            .baseUrl("http://192.168.100.14:4242/") // replace with your backend server
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // Repositories
    single { DatabaseRepository() }
    single<PaymentRepository> { PaymentRepositoryImpl(get()) }

    // ViewModels
    viewModel {
        AuthViewModel(
            auth = get(),
            databaseRepository = get(), // now provided
            database = get()
        )
    }

    viewModel {
        BookingViewModel(
            repository = get(),
            googlePayUtil = get(),
            database = get(),
            apiService = get()
        )
    }
    viewModel {
        CartViewModel(
            auth = get(),
            database = get()
        )
    }

    viewModel { (savedStateHandle: androidx.lifecycle.SavedStateHandle) ->
        PaymentViewModel(
            authViewModel = get(),
            bookingViewModel = get(),
            savedStateHandle = savedStateHandle, // Koin will provide this
            databaseRepository = get(),
            paymentRepository = get(),
            auth = get(),
            database = get(),
            googlePayUtil = get()
        )
    }
}
