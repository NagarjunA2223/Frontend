package com.simats.physiotherapist.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    @SerializedName("phone_number") val phoneNumber: String,
    val role: String, // patient or therapist
    @SerializedName("profile_picture") val profilePicture: String? = null,
    @SerializedName("is_premium") val isPremium: Boolean = false
)

@Entity(tableName = "therapists")
data class TherapistEntity(
    @PrimaryKey val id: String,
    @SerializedName("registration") val registrationId: Int,
    val name: String,
    val specialty: String,
    val rating: Double,
    @SerializedName("review_count") val reviewCount: Int,
    val experience: Int,
    val price: Int,
    val bio: String? = null,
    val services: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    val city: String = "",
    val state: String = "",
    val area: String = "",
    val hospital: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    @SerializedName("is_verified") val isVerified: Boolean = false,
    @SerializedName("is_available_now") val isAvailableNow: Boolean = false,
    @SerializedName("bank_details") val bankDetails: String = ""
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey val id: String,
    @SerializedName("user") val userId: String,
    @SerializedName("user_name") val userName: String = "Patient",
    @SerializedName("therapist") val therapistId: String,
    @SerializedName("therapist_name") val therapistName: String,
    val specialty: String,
    val date: String,
    val time: String,
    val status: String, // PENDING, ACCEPTED, COMPLETED, CANCELLED
    val price: Int? = 0,
    @SerializedName("payment_method") val paymentMethod: String? = null,
    val treatment: String = "General Physiotherapy",
    val address: String? = null,
    val latitude: Double? = 0.0,
    val longitude: Double? = 0.0,
    val notes: String? = null,
    @SerializedName("start_otp") val startOtp: String? = null,
    @SerializedName("rejection_reason") val rejectionReason: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("updated_at") val updatedAt: String? = null,
    @SerializedName("therapist_latitude") val therapistLatitude: Double = 0.0,
    @SerializedName("therapist_longitude") val therapistLongitude: Double = 0.0
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: Int = 0,
    @SerializedName("booking_id") val bookingId: String,
    @SerializedName("sender_id") val senderId: String,
    @SerializedName("sender_name") val senderName: String = "",
    val text: String,
    val timestamp: String = ""
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    @SerializedName("user") val userId: String,
    val title: String,
    val message: String,
    val timestamp: String,
    @SerializedName("is_read") val isRead: Boolean = false
)

@Entity(tableName = "health_metrics")
data class HealthMetricEntity(
    @PrimaryKey val id: String,
    @SerializedName("user") val userId: String,
    val type: String, // HEART_RATE, STEPS, SLEEP, etc.
    val value: String,
    val unit: String,
    val timestamp: String
)

@Entity(tableName = "health_records")
data class HealthRecordEntity(
    @PrimaryKey val id: String,
    @SerializedName("user") val userId: String,
    val title: String,
    val date: String,
    @SerializedName("file_url") val fileUrl: String,
    val type: String // REPORT, PRESCRIPTION, etc.
)

@Entity(tableName = "support_tickets")
data class SupportTicketEntity(
    @PrimaryKey val id: String,
    @SerializedName("user") val userId: String,
    val subject: String,
    val description: String = "",
    val status: String, // OPEN, CLOSED
    @SerializedName("last_updated") val lastUpdated: String
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey val id: String,
    @SerializedName("user") val userId: String,
    val label: String, // HOME, WORK
    @SerializedName("address_line") val addressLine: String,
    val city: String,
    val state: String,
    val country: String,
    val latitude: Double,
    val longitude: Double
)

@Entity(tableName = "earnings")
data class EarningEntity(
    @PrimaryKey val id: String,
    @SerializedName("therapist") val therapistId: String,
    val amount: Int,
    val date: String,
    val status: String, // PAID, PENDING
    val description: String = ""
)

data class RegistrationEntity(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String,
    val role: String,
    @SerializedName("is_premium") val isPremium: Boolean = false,
    @SerializedName("created_at") val createdAt: String? = null
)

@Entity(tableName = "system_settings")
data class SystemSettingEntity(
    @PrimaryKey val id: Int,
    val key: String,
    val value: String,
    val description: String = ""
)

@Entity(tableName = "payouts")
data class PayoutEntity(
    @PrimaryKey val id: Int,
    @SerializedName("therapist") val therapistId: String,
    val amount: Int,
    @SerializedName("bank_details") val bankDetails: String,
    val status: String,
    @SerializedName("created_at") val createdAt: String
)

data class ChatMessage(
    val text: String,
    val isBot: Boolean,
    val timestamp: String = System.currentTimeMillis().toString()
)

@Entity(tableName = "availability")
data class AvailabilityEntity(
    @PrimaryKey val id: Int = 0,
    @SerializedName("therapist") val therapistId: String,
    @SerializedName("day_of_week") val dayOfWeek: Int,
    @SerializedName("day_name") val dayName: String? = null,
    @SerializedName("start_time") val startTime: String = "09:00",
    @SerializedName("end_time") val endTime: String = "17:00",
    @SerializedName("is_available") val isAvailable: Boolean = true
)

