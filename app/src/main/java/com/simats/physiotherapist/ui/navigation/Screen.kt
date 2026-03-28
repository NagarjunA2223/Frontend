package com.simats.physiotherapist.ui.navigation

sealed class Screen(val route: String) {
    // Auth Flow
    object Splash : Screen("splash")
    object Welcome : Screen("welcome")
    object Onboarding1 : Screen("onboarding1")
    object Onboarding2 : Screen("onboarding2")
    object Onboarding3 : Screen("onboarding3")
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object OTP : Screen("otp")
    object ForgotPassword : Screen("forgot_password")
    object ResetPassword : Screen("reset_password")
    object ResetSuccess : Screen("reset_success")
    object UserSelection : Screen("user_selection")

    // Patient Flow
    object Home : Screen("home")
    object SelectLocation : Screen("select_location")
    object Search : Screen("search")
    object MapView : Screen("map_view")
    object TherapistList : Screen("therapist_list")
    object TherapistProfile : Screen("therapist_profile")
    object SelectTreatment : Screen("select_treatment")
    object ChooseDate : Screen("choose_date")
    object ChooseTime : Screen("choose_time")
    object HealthForm : Screen("health_form")
    object BookingSummary : Screen("booking_summary")
    object PaymentSelection : Screen("payment_selection")
    object PaymentSuccess : Screen("payment_success")
    object LiveTracking : Screen("live_tracking/{bookingId}")
    object PatientBookingDetail : Screen("patient_booking_detail/{bookingId}")
    object Review : Screen("review/{bookingId}/{therapistId}")

    // Patient Features
    object MyAppointments : Screen("my_appointments")
    object BookingHistory : Screen("booking_history")
    object UploadReports : Screen("upload_reports")
    object HealthMetrics : Screen("health_metrics")
    object Profile : Screen("profile")
    object EditProfile : Screen("edit_profile")
    object ManageAddress : Screen("manage_address")
    object NotificationSettings : Screen("notification_settings")
    object Settings : Screen("settings")

    // Support
    object HelpCenter : Screen("help_center")
    object FAQs : Screen("faqs")
    object PrivacyPolicy : Screen("privacy_policy")
    object RefundPolicy : Screen("refund_policy")
    object SupportTicket : Screen("support_ticket")
    object TermsOfService : Screen("terms_of_service")

    // Additional Features
    object Notifications : Screen("notifications")
    object TherapistNotifications : Screen("therapist_notifications")
    object HealthRecordDetail : Screen("health_record_detail")
    object DetailedMetrics : Screen("detailed_metrics")

    // Therapist Flow
    object TherapistDashboard : Screen("therapist_dashboard")
    object BookingRequests : Screen("booking_requests")
    object PatientInfo : Screen("patient_info/{bookingId}")
    object PatientHistory : Screen("patient_history")
    object MyEarnings : Screen("my_earnings")
    object Schedule : Screen("schedule")
    object TherapistProfileSetup : Screen("therapist_profile_setup")
    object SetAvailability : Screen("set_availability")
    object WithdrawMoney : Screen("withdraw_money")
    object PayoutMethod : Screen("payout_method")
    object TherapistProfileView : Screen("therapist_profile_view")
    object TherapistSettings : Screen("therapist_settings")

    // Success States
    object ReviewSuccess : Screen("review_success")
    object RecordUploadSuccess : Screen("record_upload_success")
    object TherapistVerificationPending : Screen("therapist_verification_pending")
    object PayoutRequested : Screen("payout_requested")
    object SupportRequestSent : Screen("support_request_sent")
    object AddressSavedSuccess : Screen("address_saved_success")
    object LocationPicker : Screen("location_picker")
    object AiChat : Screen("ai_chat")

    // Admin Flow
    object AdminHome : Screen("admin_home")
    object AdminTherapists : Screen("admin_therapists")
    object AdminBookings : Screen("admin_bookings")
    object AdminSettings : Screen("admin_settings")
}
