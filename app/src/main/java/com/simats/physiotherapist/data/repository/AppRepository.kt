package com.simats.physiotherapist.data.repository

import com.simats.physiotherapist.data.local.AppDao
import com.simats.physiotherapist.data.remote.*
import com.simats.physiotherapist.data.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import android.content.Context
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import android.os.Build
import android.graphics.Color
import com.simats.physiotherapist.MainActivity

class AppRepository(
    private val apiService: ApiService,
    private val appDao: AppDao,
    val settingsManager: com.simats.physiotherapist.data.local.SettingsManager,
    private val context: Context
) {
    // User profile
    val user: Flow<UserEntity?> = appDao.getUser()
    
    suspend fun saveUser(user: UserEntity) {
        appDao.clearUser()
        appDao.insertUser(user)
    }

    suspend fun refreshProfile(token: String) {
        try {
            val user = apiService.getProfile("Bearer $token")
            appDao.clearUser()
            appDao.insertUser(user)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateProfile(token: String, user: UserEntity) {
        try {
            val updatedUser = apiService.updateProfile("Bearer $token", user.id, user)
            appDao.insertUser(updatedUser)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Therapist data
    val therapists: Flow<List<TherapistEntity>> = appDao.getAllTherapists()

    // Addresses
    val addresses: Flow<List<AddressEntity>> = appDao.getAddresses()
    
    suspend fun refreshTherapists(city: String = "", area: String = "", search: String = "") {
        try {
            val entities = apiService.getNearbyTherapists(city, area, search)
            appDao.clearTherapists()
            appDao.insertTherapists(entities)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getTherapistDetail(id: String): TherapistEntity {
        return apiService.getTherapistDetail(id)
    }

    suspend fun refreshSpecificTherapist(id: String) {
        try {
            val therapist = apiService.getTherapistDetail(id)
            appDao.insertTherapists(listOf(therapist))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Fetches ONLY the logged-in therapist's own profile using the auth token.
     * This is the secure, authenticated alternative to refreshTherapists() which loads all profiles.
     * Clears the therapist table first so no stale cross-user data remains.
     */
    suspend fun refreshMyTherapistProfile(token: String) {
        try {
            val myProfile = apiService.getMyTherapistProfile("Bearer $token")
            // Clear ALL therapist rows first — prevents previous user's profile bleeding in
            appDao.clearTherapists()
            appDao.insertTherapists(listOf(myProfile))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Booking logic
    val bookings: Flow<List<BookingEntity>> = appDao.getBookings()

    suspend fun createBooking(token: String, request: CreateBookingRequest) {
        val entity = apiService.createBooking("Bearer $token", request)
        appDao.insertBookings(listOf(entity))
    }

    suspend fun refreshTherapistBookings(token: String, therapistId: String, userId: String? = null) {
        try {
            // Use the new token-based endpoint which auto-resolves therapist identity
            val newBookings = apiService.getMyBookings("Bearer $token")
            
            // Clear old local bookings before inserting fresh data from server.
            appDao.clearBookings()
            appDao.insertBookings(newBookings)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun acceptBooking(token: String, bookingId: String) {
        try {
            val updated = apiService.acceptBooking("Bearer $token", bookingId)
            appDao.insertBookings(listOf(updated))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun rejectBooking(token: String, bookingId: String, reason: String = "") {
        try {
            val updated = apiService.rejectBooking("Bearer $token", bookingId, mapOf("reason" to reason))
            appDao.insertBookings(listOf(updated))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun cancelBooking(token: String, bookingId: String) {
        try {
            val updated = apiService.cancelBooking("Bearer $token", bookingId)
            appDao.insertBookings(listOf(updated))
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to local update if API fails or for offline mode
            appDao.cancelBooking(bookingId)
        }
    }

    suspend fun completeBooking(token: String, bookingId: String) {
        try {
            val updated = apiService.completeBooking("Bearer $token", bookingId)
            appDao.insertBookings(listOf(updated))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun startTreatment(token: String, bookingId: String, otp: String) {
        try {
            val updated = apiService.startTreatment("Bearer $token", bookingId, StartTreatmentRequest(otp))
            appDao.insertBookings(listOf(updated))
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    // Health logic
    val healthMetrics: Flow<List<HealthMetricEntity>> = appDao.getHealthMetrics()
    val healthRecords: Flow<List<HealthRecordEntity>> = appDao.getHealthRecords()

    suspend fun refreshHealthData(token: String, userId: String) {
        try {
            val auth = "Bearer $token"
            val metrics = apiService.getHealthMetrics(auth, userId)
            appDao.insertHealthMetrics(metrics)
            
            val records = apiService.getHealthRecords(auth, userId)
            appDao.insertHealthRecords(records)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun uploadReport(token: String, title: String, file: okhttp3.MultipartBody.Part) {
        try {
            val titlePart = okhttp3.RequestBody.create(okhttp3.MultipartBody.FORM, title)
            val entity = apiService.uploadReport("Bearer $token", file, titlePart)
            appDao.insertHealthRecords(listOf(entity))
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    // Support logic
    val supportTickets: Flow<List<SupportTicketEntity>> = appDao.getSupportTickets()

    suspend fun createSupportTicket(token: String, subject: String, description: String) {
        try {
            val ticket = apiService.createTicket("Bearer $token", SupportTicketRequest(subject, description))
            appDao.insertSupportTickets(listOf(ticket))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getFaqs(): List<FaqResponse> {
        return try {
            apiService.getFaqs()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    suspend fun sendAiMessage(message: String, location: String? = null): String {
        return try {
            val response = apiService.sendAiMessage(com.simats.physiotherapist.data.remote.AiChatRequest(message, location))
            response.response
        } catch (e: Exception) {
            e.printStackTrace()
            "I'm sorry, I'm having trouble connecting to the server. Please check your internet connection and try again."
        }
    }

    // Therapist specific
    val earnings: Flow<List<EarningEntity>> = appDao.getEarnings()

    suspend fun refreshEarnings(token: String, therapistId: String? = null) {
        try {
            val earnings = apiService.getEarnings("Bearer $token", therapistId)
            appDao.insertEarnings(earnings)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    val payouts: Flow<List<PayoutEntity>> = appDao.getPayouts()

    suspend fun refreshPayouts(token: String, therapistId: String? = null) {
        try {
            val payouts = apiService.getPayouts("Bearer $token", therapistId)
            appDao.insertPayouts(payouts)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }


    val systemSettings: Flow<List<SystemSettingEntity>> = appDao.getSystemSettings()

    suspend fun refreshSystemSettings(token: String) {
        try {
            val settings = apiService.getSystemSettings("Bearer $token")
            appDao.insertSystemSettings(settings)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun signup(request: SignupRequest): RegistrationEntity {
        return apiService.signup(request)
    }

    suspend fun login(email: String, password: String, role: String): AuthResponse {
        return apiService.login(LoginRequest(email, password, role))
    }

    suspend fun getLocations(): List<LocationEntity> {
        return apiService.getLocations()
    }

    suspend fun resetPassword(email: String, newPassword: String) {
        try {
            apiService.resetPassword(ResetPasswordRequest(email, newPassword))
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }
    
    suspend fun sendResetOtp(email: String) {
        val response = apiService.sendResetOtp(ForgotPasswordRequest(email))
        if (!response.success) {
            throw Exception(response.message ?: "Failed to send reset OTP")
        }
    }

    suspend fun verifyResetOtp(email: String, otp: String) {
        val response = apiService.verifyResetOtp(OtpRequest(email, otp))
        if (!response.success) {
            throw Exception(response.message ?: "Invalid OTP")
        }
    }

    suspend fun verifyOtp(email: String, otp: String): AuthResponse {
        return apiService.verifyOtp(OtpRequest(email, otp))
    }

    suspend fun deleteAccount(token: String) {
        try {
            apiService.deleteAccount(token)
            clearAllData()
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    fun savePassword(email: String, password: String) {
        settingsManager.savePassword(email, password)
    }

    fun getPassword(email: String): String? {
        return settingsManager.getPassword(email)
    }

    suspend fun refreshAddresses(token: String, userId: String) {
        try {
            val addresses = apiService.getAddresses("Bearer $token", userId)
            appDao.insertAddresses(addresses)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun refreshSupportTickets(token: String, userId: String) {
        try {
            val tickets = apiService.getSupportTickets("Bearer $token", userId)
            appDao.insertSupportTickets(tickets)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun refreshPatientBookings(token: String, userId: String) {
        try {
            // Use the new token-based endpoint which auto-resolves patient identity
            val bookings = apiService.getMyBookings("Bearer $token")
            // Removed appDao.clearBookings() to prevent UI flickering.
            appDao.insertBookings(bookings)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun logout() {
        clearAllData()
    }

    suspend fun clearAllData() {
        appDao.clearUser()
        appDao.clearTherapists()  // Critical: clears cached therapist profiles on logout
        appDao.clearBookings()
        appDao.clearNotifications()
        appDao.clearHealthMetrics()
        appDao.clearHealthRecords()
        appDao.clearSupportTickets()
        appDao.clearAddresses()
        appDao.clearEarnings()
        appDao.clearPayouts()     // Critical: clears earnings/payouts so next user sees clean state
    }

    // Notifications
    val notifications: Flow<List<NotificationEntity>> = appDao.getNotifications()

    suspend fun refreshNotifications(token: String, userId: String) {
        try {
            val oldNotifications = appDao.getNotifications().first()
            val list = apiService.getNotifications("Bearer $token", userId)
            println("DEBUG NOTIF: Fetched ${list.size} notifications from server for user $userId")
            // Clear old local notifications before inserting fresh data from server.
            // This prevents stale test notifications from persisting.
            appDao.clearNotifications()
            appDao.insertNotifications(list)
            
            // Only trigger system notifications for essential events:
            // 1. Booking Accepted (contains OTP) - for patients
            // 2. New Booking Request - for the assigned therapist only
            list.forEach { notification ->
                val isNew = oldNotifications.none { it.id == notification.id }
                if (isNew && !notification.isRead && 
                    (notification.title.contains("Accepted", ignoreCase = true) || 
                     notification.title.contains("New Booking Request", ignoreCase = true))) {
                    showNotificationFromServer(notification)
                }
            }
        } catch (e: Exception) {
            println("DEBUG NOTIF: refreshNotifications FAILED: ${e.message}")
            e.printStackTrace()
        }
    }
    
    private fun showNotificationFromServer(notification: NotificationEntity) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, "booking_channel")
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle(notification.title)
                .setContentText(notification.message)
                .setStyle(NotificationCompat.BigTextStyle().bigText(notification.message))
                .setSubText("Action Required")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setColor(Color.parseColor("#2196F3"))
                .setVibrate(longArrayOf(0, 500, 200, 500))
                .setFullScreenIntent(pendingIntent, true)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setShowWhen(true)

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(notification.id.hashCode(), builder.build())
            println("DEBUG NOTIF: System notification SHOWN for: ${notification.title}")
        } catch (e: Exception) {
            android.util.Log.e("NOTIFICATION_ERROR", "Failed to show notification from server", e)
        }
    }

    suspend fun markNotificationAsRead(token: String, notificationId: String) {
        try {
            apiService.markNotificationAsRead("Bearer $token", notificationId)
            // Update local DB
            appDao.markNotificationAsRead(notificationId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun saveAddress(token: String, address: AddressEntity) {
        try {
            val savedAddress = apiService.saveAddress(token, address)
            appDao.insertAddress(savedAddress)
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }



    // Admin
    suspend fun getPlatformStats(token: String): PlatformStatsResponse? {
        return try {
            apiService.getPlatformStats("Bearer $token")
        } catch (e: Exception) {
            null
        }
    }

    suspend fun verifyTherapist(token: String, therapistId: String, isVerified: Boolean) {
        try {
            apiService.updateTherapistStatus("Bearer $token", therapistId, VerifyTherapistRequest(isVerified))
            refreshTherapists()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getAdminBookings(token: String): List<BookingEntity> {
        return try {
            apiService.getAllBookings("Bearer $token")
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getSystemSettings(token: String): List<SystemSettingEntity> {
        return try {
            apiService.getSystemSettings("Bearer $token")
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun updateSystemSetting(token: String, setting: SystemSettingEntity) {
        try {
            apiService.updateSystemSetting("Bearer $token", setting.id, setting)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun broadcastNotification(token: String, title: String, message: String) {
        try {
            apiService.broadcastNotification("Bearer $token", BroadcastRequest(title, message))
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    suspend fun registerFcmToken(token: String, fcmToken: String) {
        try {
            apiService.registerFcmToken("Bearer $token", FcmTokenRequest(fcmToken))
            println("DEBUG FCM: Token registered successfully with backend")
        } catch (e: Exception) {
            println("DEBUG FCM: Failed to register token: ${e.message}")
            e.printStackTrace()
        }
    }

    suspend fun getEarnings(token: String): List<EarningEntity> {
        return try {
            apiService.getEarnings("Bearer $token")
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getPayouts(token: String): List<PayoutEntity> {
        return try {
            apiService.getPayouts("Bearer $token")
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun requestPayout(token: String, therapistId: String, amount: Int, bankDetails: String) {
        try {
            apiService.requestPayout("Bearer $token", PayoutRequestDto(therapistId, amount, bankDetails))
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    // Reviews
    suspend fun submitReview(token: String, userId: String, therapistId: String, bookingId: String, rating: Int, comment: String): Boolean {
        return try {
            apiService.submitReview("Bearer $token", ReviewRequest(userId, therapistId, bookingId, rating, comment))
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun getReviews(token: String, therapistId: String): List<ReviewResponse> {
        return try {
            apiService.getReviews("Bearer $token", therapistId)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }


    // Refresh bookings for polling
    suspend fun refreshBookings(token: String) {
        try {
            val bookings = apiService.getBookings("Bearer $token")
            // Removed appDao.clearBookings() to prevent UI flickering.
            appDao.insertBookings(bookings)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Chat
    fun getMessages(bookingId: String): Flow<List<MessageEntity>> = appDao.getMessages(bookingId)

    fun getAvailabilityFlow(therapistId: String): Flow<List<AvailabilityEntity>> = appDao.getAvailability(therapistId)

    suspend fun refreshAvailability(therapistId: String) {
        try {
            val list = apiService.getAvailability(therapistId)
            appDao.clearAvailability(therapistId)
            appDao.insertAvailability(list)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun bulkSetAvailability(token: String, therapistId: String, slots: List<SetAvailabilityRequest>) {
        try {
            apiService.bulkSetAvailability("Bearer $token", BulkAvailabilityRequest(therapistId, slots))
            refreshAvailability(therapistId) // Refresh local db after update
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    suspend fun setAvailability(token: String, therapistId: String, request: SetAvailabilityRequest) {
        try {
            apiService.bulkSetAvailability("Bearer $token", BulkAvailabilityRequest(therapistId, listOf(request)))
            refreshAvailability(therapistId)
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    suspend fun refreshMessages(token: String, bookingId: String) {
        try {
            val list = apiService.getMessages("Bearer $token", bookingId)
            appDao.insertMessages(list)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun sendMessage(token: String, bookingId: String, text: String) {
        try {
            val sent = apiService.sendMessage("Bearer $token", ChatMessageRequest(bookingId, text))
            appDao.insertMessages(listOf(sent))
        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        }
    }

    // Live Tracking
    suspend fun updateTherapistLocation(token: String, bookingId: String, lat: Double, lng: Double) {
        try {
            apiService.updateLocation("Bearer $token", bookingId, LocationUpdate(lat, lng))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun setEnroute(token: String, bookingId: String) {
        try {
            val updated = apiService.setEnroute("Bearer $token", bookingId)
            appDao.insertBookings(listOf(updated))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun updateTherapistProfile(token: String, therapistId: String, fields: Map<String, String>) {
        try {
            val updated = apiService.updateTherapist("Bearer $token", therapistId, fields)
            appDao.insertTherapists(listOf(updated))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun createRazorpayOrder(token: String, amount: Int): RazorpayOrderResponse {
        return apiService.createRazorpayOrder("Bearer $token", RazorpayOrderRequest(amount))
    }

    suspend fun verifyPayment(token: String, orderId: String, paymentId: String, signature: String) {
        apiService.verifyPayment("Bearer $token", RazorpayVerifyRequest(orderId, paymentId, signature))
    }

    private fun showSystemNotification(booking: BookingEntity) {
        try {
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val builder = NotificationCompat.Builder(context, "booking_channel")
                .setSmallIcon(android.R.drawable.stat_notify_chat)
                .setContentTitle("New Booking Request")
                .setContentText("Booking from ${booking.userName} for ${booking.treatment}.")
                .setSubText("Action Required")
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setColor(Color.parseColor("#2196F3"))
                .setColorized(true)
                .setVibrate(longArrayOf(0, 500, 200, 500))
                .setFullScreenIntent(pendingIntent, true)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setShowWhen(true)

            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.notify(booking.id.hashCode(), builder.build())
            android.util.Log.d("NOTIFICATION_DEBUG", "System notification triggered for booking: ${booking.id}")
        } catch (e: Exception) {
            android.util.Log.e("NOTIFICATION_ERROR", "Failed to show system notification", e)
        }
    }
}
