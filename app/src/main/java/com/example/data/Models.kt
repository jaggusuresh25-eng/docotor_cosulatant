package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Entity(tableName = "users")
@Serializable
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val email: String,
    val password: String,
    val role: String, // "Patient" or "Admin"
    val phoneNumber: String = "",
    val age: String = "",
    val bloodGroup: String = ""
)

@Entity(tableName = "doctors")
@Serializable
data class Doctor(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val specialty: String, // Cardiology, Neurology, Orthopedics, Pediatrics, Derma, Ophthalmology, etc.
    val rating: Float,
    val experience: String,
    val fee: Double,
    val availabilityDays: String, // e.g., "Mon, Wed, Fri"
    val availabilityHours: String, // e.g., "09:00 AM - 02:00 PM"
    val clinicAddress: String = "Cura Clinic, Central Avenue",
    val acceptsOnline: Boolean = true,
    val description: String = ""
)

@Entity(tableName = "appointments")
@Serializable
data class Appointment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val doctorId: Int,
    val doctorName: String,
    val specialty: String,
    val patientName: String,
    val slotDate: String, // YYYY-MM-DD
    val slotTime: String, // HH:MM AM/PM
    val consultingType: String, // "Online Consultation" or "Clinic Visit"
    val fee: Double,
    val symptomDescription: String = "",
    val status: String = "Confirmed", // "Confirmed", "Completed", "Cancelled"
    val paymentStatus: String = "Paid",
    val bookingTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "cart_items")
@Serializable
data class CartItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val itemType: String, // "Medicine" or "LabTest" or "DoctorFee"
    val price: Double,
    val quantity: Int = 1,
    val doctorId: Int? = null, // linked to doctor booking if type is DoctorFee
    val description: String = ""
)

@Entity(tableName = "medical_records")
@Serializable
data class MedicalRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val doctorName: String,
    val diagnosis: String,
    val symptoms: String,
    val prescription: String, // List of medicines
    val recordDate: String,
    val labResultNotes: String = ""
)

@Entity(tableName = "chat_messages")
@Serializable
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderName: String, // e.g. "Patient", "Admin", Doctor Name
    val messageText: String,
    val timestamp: Long = System.currentTimeMillis(),
    val doctorId: Int? = null // associated conversations
)

@Entity(tableName = "complaints")
@Serializable
data class Complaint(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val userName: String,
    val title: String,
    val message: String,
    val date: String,
    val status: String = "Pending" // "Pending" or "Resolved"
)
