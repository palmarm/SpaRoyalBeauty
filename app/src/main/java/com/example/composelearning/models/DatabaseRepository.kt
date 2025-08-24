package com.example.composelearning.models

import com.example.composelearning.R
import com.example.composelearning.components.BookingEntity
import com.google.firebase.Firebase
import com.google.firebase.database.database
import kotlinx.coroutines.tasks.await

class DatabaseRepository {
    private val database = Firebase.database.reference

    // Local cache of services
    private val localServices = listOf(
        // Nail Services
        Service(101, "Manicure", "$30", "1 hour", "Basic nail care and polish.", R.drawable.manicure),
        Service(102, "Pedicure", "$40", "1.5 hours", "Foot care and polish.", R.drawable.pedicure),
        Service(103, "Gel Nails", "$50", "1.5 hours", "Long-lasting gel polish.", R.drawable.get_nails),
        Service(104, "Acrylic Nails", "$60", "2 hours", "Durable acrylic extensions.", R.drawable.acrylics),
        Service(105, "Nail Art", "$20", "30 mins", "Custom designs and patterns.", R.drawable.nail_art),

        // Makeup Services
        Service(201, "Bridal Makeup", "$120", "2 hours", "Elegant makeup for brides.", R.drawable.bridal_makeup),
        Service(202, "Party Makeup", "$80", "1.5 hours", "Glamorous makeup for parties.", R.drawable.party_makeup),
        Service(203, "Natural Makeup", "$60", "1 hour", "Light and natural look.", R.drawable.natural_makeup),
        Service(204, "Editorial Makeup", "$100", "2 hours", "Creative and bold makeup.", R.drawable.editorial_makeup),
        Service(205, "Special Effects Makeup", "$150", "3 hours", "Transformative makeup for events.", R.drawable.special_effects_makeup),

        // Facial Services
        Service(301, "Basic Facial", "$50", "1 hour", "Cleansing, exfoliation, and hydration.", R.drawable.cleansing),
        Service(302, "Anti-Aging Facial", "$80", "1.5 hours", "Reduces wrinkles and fine lines.", R.drawable.anti_aging_facial),
        Service(303, "Acne Treatment", "$70", "1 hour", "Targets acne and blemishes.", R.drawable.anti_acne_facial),
        Service(304, "Gold Facial", "$120", "2 hours", "Luxurious facial with gold particles.", R.drawable.gold_facial),
        Service(305, "Hydrating Facial", "$60", "1 hour", "Deep hydration for dry skin.", R.drawable.hydrating_facial),

        // Hair Services
        Service(401, "Woman Blunt Cut", "$50", "2 hours", "A classic blunt cut for women.", R.drawable.conroes),
        Service(402, "Lob Low Cut", "$50", "2 hours", "A classic blunt cut for women.", R.drawable.loblowcut),
        Service(403, "Stich lines", "$60", "1.5 hours", "A trendy bob or lob haircut for women.", R.drawable.stitchlines),
        Service(404, "Re-Touch", "$70", "1 hour", "Relaxing facial treatment.", R.drawable.re_touch),
        Service(405, "V-Shaped Cut", "$40", "1 hour", "Manicure and pedicure services.", R.drawable.v_shaped_cut),
        Service(406, "Short Hair", "$80", "1.5 hours", "Full body massage.", R.drawable.short_hair),

        // Massage Services
        Service(501, "Swedish Massage", "$70", "1 hour", "Relaxing full-body massage.", R.drawable.swedish_massage),
        Service(502, "Deep Tissue Massage", "$90", "1.5 hours", "Targets deep muscle tension.", R.drawable.deep_tissue),
        Service(503, "Hot Stone Massage", "$100", "1.5 hours", "Uses heated stones for relaxation.", R.drawable.hot_stone_massage),
        Service(504, "Aromatherapy Massage", "$80", "1 hour", "Combines massage with essential oils.", R.drawable.aromatherapy_massage),
        Service(505, "Sports Massage", "$85", "1 hour", "Focuses on muscle recovery.", R.drawable.sports_massage)
    )

    suspend fun getServicesByIds(ids: List<Int>): List<Service> {
        return try {
            // Try local cache first
            val localResults = localServices.filter { ids.contains(it.id) }
            if (localResults.size == ids.size) {
                return localResults
            }

            // Fallback to Firebase
            val snapshots = ids.map { id ->
                database.child("services/$id").get().await()
            }
            snapshots.mapNotNull { it.getValue(Service::class.java) }
        } catch (e: Exception) {
            // Final fallback to whatever we have locally
            localServices.filter { ids.contains(it.id) }
        }
    }

    suspend fun getSpecialistById(id: String): Result<Specialist> {
        return try {
            val snapshot = database.child("specialists/$id").get().await()
            val specialist = snapshot.getValue(Specialist::class.java)
            if (specialist != null) {
                Result.success(specialist)
            } else {
                Result.failure(Exception("Specialist not found"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun getSpecialists(): Result<List<Specialist>> {
        return try {
            val snapshot = database.child("specialists").get().await()
            val specialists = snapshot.children.mapNotNull { it.getValue(Specialist::class.java) }
            Result.success(specialists)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAllServices(): List<Service> = try {
        localServices.ifEmpty {
            val snapshot = database.child("services").get().await()
            snapshot.children.mapNotNull { it.getValue(Service::class.java) }
        }
    } catch (e: Exception) {
        localServices // fallback to local cache
    }


//    suspend fun getSpecialists(): Result<List<Specialist>> = try {
//        val snapshot = database.child("specialists").get().await()
//        Result.success(snapshot.children.mapNotNull { it.getValue(Specialist::class.java) })
//    } catch (e: Exception) {
//        Result.failure(e)
//    }
    suspend fun confirmBooking(
        userId: String,
        services: List<Service>,
        specialist: Specialist?,
        date: String?,
        time: String?,
        paymentMethod: String
    ): String {
        val bookingId = database.push().key ?: throw Exception("Could not generate booking ID")

        val booking = mapOf(
            "bookingId" to bookingId,
            "userId" to userId,
            "services" to services.map { it.name }, // adjust if you want full object
            "specialist" to specialist?.name,
            "date" to date,
            "time" to time,
            "paymentMethod" to paymentMethod,
            "status" to "confirmed",
            "createdAt" to System.currentTimeMillis()
        )

        database.child("bookings").child(bookingId).setValue(booking).await()

        return bookingId
    }

    suspend fun confirmBooking(bookingId: String): Result<Boolean> {
        return try {
            val updates = mapOf("status" to "confirmed")
            database.child("bookings").child(bookingId).updateChildren(updates).await()
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveBooking(booking: BookingEntity): Result<String> {
        return try {
            val bookingRef = database.child("bookings").push()
            bookingRef.setValue(booking).await()
            Result.success(bookingRef.key ?: "")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserBookings(userId: String): Result<List<Booking>> {
        return try {
            val snapshot = database.child("bookings")
                .orderByChild("userId")
                .equalTo(userId)
                .get()
                .await()
            Result.success(snapshot.children.mapNotNull { it.getValue(Booking::class.java) })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun updateBookingStatus(userId: String, bookingId: String, status: String): Result<Unit> {
        return TODO("Provide the return value")
    }

}