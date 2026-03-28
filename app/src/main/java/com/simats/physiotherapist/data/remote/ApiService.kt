package com.simats.physiotherapist.data.remote

import com.simats.physiotherapist.data.models.*
import retrofit2.http.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import com.google.gson.annotations.SerializedName

interface ApiService {
    @POST("api/auth/login/")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("api/registrations/")
    suspend fun signup(@Body request: SignupRequest): RegistrationEntity

    @POST("api/auth/otp/verify/")
    suspend fun verifyOtp(@Body request: OtpRequest): AuthResponse

    @POST("api/auth/password/forgot/")
    suspend fun sendResetOtp(@Body request: ForgotPasswordRequest): GenericResponse

    @POST("api/auth/password/verify_otp/")
    suspend fun verifyResetOtp(@Body request: OtpRequest): GenericResponse

    @POST("api/auth/password/reset/")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): GenericResponse

    @GET("api/profiles/")
    suspend fun getProfile(@Header("Authorization") token: String): UserEntity

    @PUT("api/profiles/{id}/")
    suspend fun updateProfile(@Header("Authorization") token: String, @Path("id") id: String, @Body user: UserEntity): UserEntity

    @GET("api/therapists/")
    suspend fun getNearbyTherapists(
        @Query("city") city: String = "",
        @Query("area") area: String = "",
        @Query("search") search: String = ""
    ): List<TherapistEntity>

    @GET("api/therapists/{id}/")
    suspend fun getTherapistDetail(@Path("id") id: String): TherapistEntity

    // Authenticated: returns ONLY the logged-in therapist's own profile (no cross-user exposure)
    @GET("api/therapists/get-my-profile/")
    suspend fun getMyTherapistProfile(@Header("Authorization") token: String): TherapistEntity

    @PATCH("api/therapists/{id}/")
    suspend fun updateTherapist(@Header("Authorization") token: String, @Path("id") id: String, @Body therapist: Map<String, String>): TherapistEntity

    @POST("api/bookings/")
    suspend fun createBooking(@Header("Authorization") token: String, @Body request: CreateBookingRequest): BookingEntity

    @GET("api/bookings/")
    suspend fun getBookings(
        @Header("Authorization") token: String
    ): List<BookingEntity>

    // Token-based: resolves therapist/patient from auth token automatically
    @GET("api/bookings/my-bookings/")
    suspend fun getMyBookings(
        @Header("Authorization") token: String,
        @Query("status") status: String? = null
    ): List<BookingEntity>

    @GET("api/bookings/")
    suspend fun getTherapistBookings(
        @Header("Authorization") token: String,
        @Query("therapist_id") therapistId: String
    ): List<BookingEntity>

    @GET("api/bookings/")
    suspend fun getPatientBookings(
        @Header("Authorization") token: String,
        @Query("user_id") userId: String
    ): List<BookingEntity>

    @PATCH("api/bookings/{id}/accept/")
    suspend fun acceptBooking(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): BookingEntity

    @PATCH("api/bookings/{id}/cancel/")
    suspend fun cancelBooking(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): BookingEntity

    @PATCH("api/bookings/{id}/reject/")
    suspend fun rejectBooking(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body reason: Map<String, String> = emptyMap()
    ): BookingEntity

    @PATCH("api/bookings/{id}/complete/")
    suspend fun completeBooking(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): BookingEntity

    @PATCH("api/bookings/{id}/start/")
    suspend fun startTreatment(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body request: StartTreatmentRequest
    ): BookingEntity

    @POST("payment/process")
    suspend fun processPayment(@Body request: PaymentRequest): PaymentResponse

    @POST("reviews/add")
    suspend fun addReview(@Body request: AddReviewRequest): ReviewResponse


    @POST("api/health-records/")
    @Multipart
    suspend fun uploadReport(@Header("Authorization") token: String, @Part file: MultipartBody.Part, @Part("title") title: RequestBody): HealthRecordEntity

    @GET("api/faqs/")
    suspend fun getFaqs(): List<FaqResponse>

    @POST("api/support-tickets/")
    suspend fun createTicket(@Header("Authorization") token: String, @Body request: SupportTicketRequest): SupportTicketEntity

    @GET("api/addresses/")
    suspend fun getAddresses(
        @Header("Authorization") token: String,
        @Query("user_id") userId: String
    ): List<AddressEntity>

    @POST("api/addresses/")
    suspend fun saveAddress(@Header("Authorization") token: String, @Body address: AddressEntity): AddressEntity

    // Therapist specific
    @GET("api/earnings/")
    suspend fun getEarnings(
        @Header("Authorization") token: String,
        @Query("therapist_id") therapistId: String? = null
    ): List<EarningEntity>

    @PATCH("api/bookings/{id}/")
    suspend fun updateBookingStatus(@Header("Authorization") token: String, @Path("id") id: String, @Body status: BookingStatusRequest): BookingEntity

    @DELETE("api/auth/delete/")
    suspend fun deleteAccount(@Header("Authorization") token: String): GenericResponse

    @GET("api/locations/")
    suspend fun getLocations(): List<LocationEntity>

    // Admin Endpoints
    @GET("api/platform-stats/")
    suspend fun getPlatformStats(@Header("Authorization") token: String): PlatformStatsResponse


    @PATCH("api/system-settings/{id}/")
    suspend fun updateSystemSetting(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body setting: SystemSettingEntity
    ): SystemSettingEntity

    @POST("api/broadcast-notification/")
    suspend fun broadcastNotification(
        @Header("Authorization") token: String,
        @Body request: BroadcastRequest
    ): GenericResponse

    @POST("api/request-payout/")
    suspend fun requestPayout(
        @Header("Authorization") token: String,
        @Body request: PayoutRequestDto
    ): GenericResponse


    @PATCH("api/therapists/{id}/verify/")
    suspend fun updateTherapistStatus(@Header("Authorization") token: String, @Path("id") id: String, @Body request: VerifyTherapistRequest): TherapistEntity

    @GET("api/admin/bookings/")
    suspend fun getAllBookings(@Header("Authorization") token: String): List<BookingEntity>

    @GET("api/notifications/")
    suspend fun getNotifications(
        @Header("Authorization") token: String,
        @Query("user_id") userId: String
    ): List<NotificationEntity>

    @POST("api/notifications/{id}/mark-read/")
    suspend fun markNotificationAsRead(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): GenericResponse

    @POST("api/reviews/")
    suspend fun submitReview(
        @Header("Authorization") token: String,
        @Body request: ReviewRequest
    ): GenericResponse

    @GET("api/reviews/")
    suspend fun getReviews(
        @Header("Authorization") token: String,
        @Query("therapist_id") therapistId: String
    ): List<ReviewResponse>

    @GET("api/health-metrics/")
    suspend fun getHealthMetrics(
        @Header("Authorization") token: String,
        @Query("user_id") userId: String
    ): List<HealthMetricEntity>

    @GET("api/health-records/")
    suspend fun getHealthRecords(
        @Header("Authorization") token: String,
        @Query("user_id") userId: String
    ): List<HealthRecordEntity>

    @GET("api/support-tickets/")
    suspend fun getSupportTickets(
        @Header("Authorization") token: String,
        @Query("user_id") userId: String
    ): List<SupportTicketEntity>

    @GET("api/payouts/")
    suspend fun getPayouts(
        @Header("Authorization") token: String,
        @Query("therapist_id") therapistId: String? = null
    ): List<PayoutEntity>


    @GET("api/availability/")
    suspend fun getAvailability(
        @Query("therapist_id") therapistId: String
    ): List<AvailabilityEntity>

    @POST("api/availability/bulk_save/")
    suspend fun bulkSetAvailability(
        @Header("Authorization") token: String,
        @Body request: BulkAvailabilityRequest
    ): List<SetAvailabilityRequest>

    @GET("api/admin/settings/")
    suspend fun getSystemSettings(@Header("Authorization") token: String): List<SystemSettingEntity>

    // Chat Endpoints
    @GET("api/messages/")
    suspend fun getMessages(
        @Header("Authorization") token: String,
        @Query("booking_id") bookingId: String
    ): List<MessageEntity>

    @POST("api/messages/")
    suspend fun sendMessage(
        @Header("Authorization") token: String,
        @Body request: ChatMessageRequest
    ): MessageEntity

    @POST("api/chat-bot/")
    suspend fun sendAiMessage(
        @Body request: AiChatRequest
    ): AiChatResponse


    // Live Tracking
    @PATCH("api/bookings/{id}/update_location/")
    suspend fun updateLocation(
        @Header("Authorization") token: String,
        @Path("id") id: String,
        @Body location: LocationUpdate
    ): GenericResponse

    @PATCH("api/bookings/{id}/set_enroute/")
    suspend fun setEnroute(
        @Header("Authorization") token: String,
        @Path("id") id: String
    ): BookingEntity

    // Razorpay Integration
    @POST("api/bookings/create_razorpay_order/")
    suspend fun createRazorpayOrder(
        @Header("Authorization") token: String,
        @Body request: RazorpayOrderRequest
    ): RazorpayOrderResponse

    @POST("api/bookings/verify_payment/")
    suspend fun verifyPayment(
        @Header("Authorization") token: String,
        @Body request: RazorpayVerifyRequest
    ): GenericResponse

    @POST("api/auth/fcm-token/")
    suspend fun registerFcmToken(
        @Header("Authorization") token: String,
        @Body request: FcmTokenRequest
    ): GenericResponse

}

// Data Transfer Objects (DTOs)
data class LoginRequest(val email: String, val password: String, val role: String)
data class SignupRequest(
    val name: String, 
    val email: String, 
    val phone: String, 
    val password: String, 
    val role: String,
    val specialty: String? = null,
    val experience: Int? = null,
    val price: Int? = null,
    val city: String? = null,
    val area: String? = null,
    val hospital: String? = null
)
data class OtpRequest(val email: String, val otp: String)
data class ForgotPasswordRequest(val email: String)
data class ResetPasswordRequest(val email: String, val newPassword: String)
data class AuthResponse(val token: String, val user: UserEntity)
data class TherapistResponse(val id: String, val name: String, val specialty: String, val rating: Double, val price: Int, val imageUrl: String?)
data class CreateBookingRequest(@SerializedName("therapist") val therapistId: String, val date: String, val time: String, val treatment: String, val notes: String, val address: String, val latitude: Double, val longitude: Double)
data class BookingResponse(val id: String, val status: String, val date: String, val time: String)
data class PaymentRequest(val bookingId: String, val method: String, val amount: Int)
data class PaymentResponse(val transactionId: String, val status: String)
data class AddReviewRequest(val therapistId: String, val rating: Int, val comment: String)
data class FaqResponse(val question: String, val answer: String)
data class SupportTicketRequest(val subject: String, val description: String)
data class BookingStatusRequest(val status: String)
data class GenericResponse(val success: Boolean, val message: String? = null)
data class StartTreatmentRequest(val otp: String)
data class LocationEntity(val id: Int, val city: String, val state: String, val area: String, val latitude: Double, val longitude: Double, val is_major_city: Boolean)
data class PlatformStatsResponse(val totalBookings: Int, val totalRevenue: Int, val activeTherapists: Int, val pendingVerifications: Int)
data class VerifyTherapistRequest(val isVerified: Boolean)
data class BroadcastRequest(val title: String, val message: String)
data class PayoutRequestDto(
    @SerializedName("therapist_id") val therapistId: String,
    val amount: Int,
    @SerializedName("bank_details") val bankDetails: String
)
data class ReviewRequest(
    @SerializedName("user") val userId: String,
    @SerializedName("therapist") val therapistId: String,
    @SerializedName("booking") val bookingId: String,
    val rating: Int,
    val comment: String
)

data class ReviewResponse(
    val id: Int,
    @SerializedName("user_name") val userName: String,
    val rating: Int,
    val comment: String,
    @SerializedName("created_at") val createdAt: String
)

data class SetAvailabilityRequest(
    @SerializedName("day_of_week") val dayOfWeek: Int,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("end_time") val endTime: String,
    @SerializedName("is_available") val isAvailable: Boolean
)

data class BulkAvailabilityRequest(
    val therapist: String,
    val slots: List<SetAvailabilityRequest>
)



data class ChatMessageRequest(
    val booking: String,
    val text: String,
    val sender: String? = null // Optional if server uses auth user
)

data class AiChatRequest(val message: String, val location: String? = null)
data class AiChatResponse(val response: String, val status: String? = null, val error: String? = null)

data class LocationUpdate(
    val lat: Double,
    val lng: Double
)

data class RazorpayOrderRequest(
    val amount: Int // in paise
)

data class RazorpayOrderResponse(
    val id: String,
    val amount: Int,
    val currency: String,
    @SerializedName("amount_due") val amountDue: Int,
    @SerializedName("amount_paid") val amountPaid: Int,
    val status: String
)

data class RazorpayVerifyRequest(
    @SerializedName("razorpay_order_id") val orderId: String,
    @SerializedName("razorpay_payment_id") val paymentId: String,
    @SerializedName("razorpay_signature") val signature: String
)

data class FcmTokenRequest(
    @SerializedName("fcm_token") val fcmToken: String
)
