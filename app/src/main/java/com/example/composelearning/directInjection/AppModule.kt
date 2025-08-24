// di/KoinModule.kt
import com.example.composelearning.models.ApiService
import com.example.composelearning.models.PaymentRepository
import com.example.composelearning.models.PaymentRepositoryImpl
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

val appModule = module {
    // Retrofit (single instance)
    single<ApiService> {
        Retrofit.Builder()
            .baseUrl("http://localhost:4242")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    // Repository
    single<PaymentRepository> { PaymentRepositoryImpl(get()) }

    // Firebase
    single { FirebaseAuth.getInstance() }
    single { FirebaseDatabase.getInstance().reference }
}