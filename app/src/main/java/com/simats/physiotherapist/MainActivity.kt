package com.simats.physiotherapist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.simats.physiotherapist.ui.theme.PhysioTheme
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.simats.physiotherapist.ui.screens.*
import com.simats.physiotherapist.ui.navigation.Screen
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

import androidx.lifecycle.viewmodel.compose.viewModel
import com.simats.physiotherapist.data.local.AppDatabase
import com.simats.physiotherapist.data.repository.AppRepository
import com.simats.physiotherapist.data.remote.ApiService
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.simats.physiotherapist.ui.viewmodels.*
import androidx.room.Room
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import okhttp3.Interceptor
import okhttp3.Response

class ViewModelFactory(private val repository: AppRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repository, repository.settingsManager) as T
            modelClass.isAssignableFrom(PatientViewModel::class.java) -> PatientViewModel(repository) as T
            modelClass.isAssignableFrom(BookingViewModel::class.java) -> BookingViewModel(repository) as T
            modelClass.isAssignableFrom(HealthViewModel::class.java) -> HealthViewModel(repository) as T
            modelClass.isAssignableFrom(SupportViewModel::class.java) -> SupportViewModel(repository) as T
            modelClass.isAssignableFrom(TherapistViewModel::class.java) -> TherapistViewModel(repository) as T
            modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repository) as T
            modelClass.isAssignableFrom(AdminViewModel::class.java) -> AdminViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase
    private lateinit var repository: AppRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Manual Firebase Initialization (No google-services.json needed)
        try {
            if (FirebaseApp.getApps(this).isEmpty()) {
                val options = FirebaseOptions.Builder()
                    .setApiKey("REPLACE_WITH_YOUR_FIREBASE_API_KEY")
                    .setApplicationId("REPLACE_WITH_YOUR_FIREBASE_APP_ID")
                    .setProjectId("REPLACE_WITH_YOUR_PROJECT_ID")
                    .setGcmSenderId("REPLACE_WITH_YOUR_SENDER_ID")
                    .build()
                FirebaseApp.initializeApp(this, options)
                android.util.Log.d("FCM_INIT", "Firebase manually initialized successfully")
            }
        } catch (e: Exception) {
            android.util.Log.e("FCM_INIT", "Failed to initialize Firebase manually: ${e.message}")
        }

        createNotificationChannel()
        
        // Add global exception handler to catch startup crashes
        val oldHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            android.util.Log.e("STARTUP_CRASH", "CRITICAL ERROR: ${throwable.message}", throwable)
            oldHandler?.uncaughtException(thread, throwable)
        }

        try {
            // Manual DI for simplicity in this full-stack delivery
            database = Room.databaseBuilder(applicationContext, AppDatabase::class.java, "physio_db")
                .fallbackToDestructiveMigration()
                .build()
                
            // Initialize ServerConfigManager
            val serverConfig = com.simats.physiotherapist.data.ServerConfigManager(applicationContext)
                
            // Add interceptor to skip ngrok browser warning
            val okHttpClient = OkHttpClient.Builder()
                .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .addHeader("ngrok-skip-browser-warning", "true")
                        .build()
                    chain.proceed(request)
                }
                .build()
                
            val retrofit = Retrofit.Builder()
                .baseUrl(serverConfig.baseUrl)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            val apiService = retrofit.create(ApiService::class.java)
            
            val settingsManager = com.simats.physiotherapist.data.local.SettingsManager(applicationContext)
            repository = AppRepository(apiService, database.dao(), settingsManager, applicationContext)
        } catch (e: Exception) {
            android.util.Log.e("STARTUP_CRASH", "Initialization failed: ${e.message}", e)
            // Show a simple toast or just let it crash after logging
        }

        enableEdgeToEdge()
        setContent {
            // Read theme preference and apply it
            val settingsManager = repository.settingsManager
            val themePreference by settingsManager.appTheme.collectAsState()
            val languagePreference by settingsManager.appLanguage.collectAsState()

            // Apply locale based on language preference
            val context = this@MainActivity
            androidx.compose.runtime.LaunchedEffect(languagePreference) {
                val locale = when (languagePreference) {
                    "Hindi" -> java.util.Locale("hi")
                    "Tamil" -> java.util.Locale("ta")
                    else -> java.util.Locale("en")
                }
                val config = context.resources.configuration
                config.setLocale(locale)
                context.createConfigurationContext(config)
                context.resources.updateConfiguration(config, context.resources.displayMetrics)
            }

            val isDarkTheme = when (themePreference) {
                "Dark" -> true
                "Light" -> false
                else -> androidx.compose.foundation.isSystemInDarkTheme() // "System Default"
            }

            PhysioTheme(darkTheme = isDarkTheme) {
                val navController = rememberNavController()
                
                // Instantiate all specialized ViewModels
                val authViewModel: AuthViewModel = viewModel(factory = ViewModelFactory(repository))
                val patientViewModel: PatientViewModel = viewModel(factory = ViewModelFactory(repository))
                val bookingViewModel: BookingViewModel = viewModel(factory = ViewModelFactory(repository))
                val healthViewModel: HealthViewModel = viewModel(factory = ViewModelFactory(repository))
                val supportViewModel: SupportViewModel = viewModel(factory = ViewModelFactory(repository))
                val therapistViewModel: TherapistViewModel = viewModel(factory = ViewModelFactory(repository))
                val mainViewModel: MainViewModel = viewModel(factory = ViewModelFactory(repository))
                val adminViewModel: AdminViewModel = viewModel(factory = ViewModelFactory(repository))

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Splash.route
                    ) {
                        composable(Screen.Splash.route) { SplashScreen(navController, authViewModel) }
                        composable(Screen.Welcome.route) { WelcomeScreen(navController) }
                        composable(Screen.UserSelection.route) { UserSelectionScreen(navController, authViewModel) }
                        composable(Screen.Onboarding1.route) { OnboardingScreen(navController, 1) }
                        composable(Screen.Onboarding2.route) { OnboardingScreen(navController, 2) }
                        composable(Screen.Onboarding3.route) { OnboardingScreen(navController, 3) }
                        composable(Screen.Login.route) { LoginScreen(navController, authViewModel) }
                        composable(Screen.SignUp.route) { SignUpScreen(navController, authViewModel) }
                        composable(Screen.OTP.route) { OTPScreen(navController, authViewModel) }
                        composable(Screen.ForgotPassword.route) { ForgotPasswordScreen(navController, authViewModel) }
                        composable(Screen.ResetPassword.route) { ResetPasswordScreen(navController, authViewModel) }
                        composable(Screen.ResetSuccess.route) { ResetSuccessScreen(navController) }
                        composable(Screen.SelectTreatment.route) { SelectTreatmentScreen(navController, bookingViewModel) }
                        composable(Screen.ChooseDate.route) { ChooseDateScreen(navController, bookingViewModel) }
                        composable(Screen.ChooseTime.route) { ChooseTimeScreen(navController, bookingViewModel) }
                        composable(Screen.HealthForm.route) { HealthFormScreen(navController, bookingViewModel) }
                        composable(Screen.BookingSummary.route) { BookingSummaryScreen(navController, bookingViewModel) }
                        composable(Screen.TherapistProfile.route) { TherapistProfileScreen(navController, bookingViewModel, patientViewModel) }
                        composable(Screen.Search.route) { SearchScreen(navController, patientViewModel, bookingViewModel) }
                        composable(Screen.TherapistList.route) { TherapistListScreen(navController, patientViewModel, bookingViewModel) }
                        composable(Screen.MapView.route) { MapViewScreen(navController, patientViewModel) }
                        composable(Screen.TherapistDashboard.route) { TherapistDashboardScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.BookingRequests.route) { BookingRequestsScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.PatientInfo.route) { backStackEntry ->
                            val bookingId = backStackEntry.arguments?.getString("bookingId")
                            PatientInfoScreen(navController, therapistViewModel, authViewModel, bookingId)
                        }
                        composable(Screen.MyEarnings.route) { MyEarningsScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.Schedule.route) { ScheduleScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.TherapistProfileSetup.route) { TherapistProfileSetupScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.SetAvailability.route) { SetAvailabilityScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.WithdrawMoney.route) { WithdrawMoneyScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.LiveTracking.route) { backStackEntry ->
                            val bookingId = backStackEntry.arguments?.getString("bookingId")
                            LiveTrackingScreen(navController, bookingViewModel, authViewModel, bookingId)
                        }
                        composable(Screen.PaymentSelection.route) { PaymentSelectionScreen(navController, bookingViewModel) }
                        composable(Screen.PaymentSuccess.route) { PaymentSuccessScreen(navController, bookingViewModel, authViewModel) }
                        composable(Screen.MyAppointments.route) { MyAppointmentsScreen(navController, mainViewModel, authViewModel) }
                        composable(Screen.BookingHistory.route) { BookingHistoryScreen(navController, mainViewModel, authViewModel) }
                        composable(Screen.Profile.route) { PatientProfileScreen(navController, patientViewModel, authViewModel) }
                        composable(Screen.Settings.route) { SettingsScreen(navController, patientViewModel, authViewModel) }
                        composable(Screen.EditProfile.route) { EditProfileScreen(navController, patientViewModel, authViewModel) }
                        composable(Screen.ManageAddress.route) { ManageAddressScreen(navController, patientViewModel) }
                        composable(Screen.NotificationSettings.route) { NotificationSettingsScreen(navController, patientViewModel) }
                        composable(Screen.HelpCenter.route) { HelpCenterScreen(navController, supportViewModel) }
                        composable(Screen.FAQs.route) { FAQsScreen(navController, supportViewModel) }
                        composable(Screen.PrivacyPolicy.route) { PrivacyPolicyScreen(navController) }
                        composable(Screen.UploadReports.route) { UploadReportsScreen(navController, healthViewModel, authViewModel) }
                        composable(Screen.HealthMetrics.route) { HealthMetricsScreen(navController, healthViewModel, authViewModel) }
                        composable(Screen.Home.route) { HomeScreen(navController, patientViewModel, authViewModel, bookingViewModel) }
                        composable(Screen.SelectLocation.route) { SelectLocationScreen(navController, patientViewModel, authViewModel) }
                        composable(Screen.RefundPolicy.route) { RefundPolicyScreen(navController) }
                        composable(Screen.TermsOfService.route) { TermsOfServiceScreen(navController) }
                        composable(Screen.SupportTicket.route) { SupportTicketScreen(navController, supportViewModel, authViewModel) }
                        composable(Screen.Notifications.route) { NotificationsScreen(navController, patientViewModel, authViewModel) }
                        composable(Screen.TherapistNotifications.route) { TherapistNotificationsScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.HealthRecordDetail.route) { HealthRecordDetailScreen(navController, healthViewModel) }
                        composable(Screen.DetailedMetrics.route) { DetailedMetricsScreen(navController, healthViewModel) }
                        composable(Screen.PayoutMethod.route) { PayoutMethodScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.TherapistProfileView.route) { TherapistProfileViewScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.TherapistSettings.route) { TherapistSettingsScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.ReviewSuccess.route) { ReviewSuccessScreen(navController, patientViewModel) }
                        composable(Screen.RecordUploadSuccess.route) { RecordUploadSuccessScreen(navController, healthViewModel) }
                        composable(Screen.TherapistVerificationPending.route) { TherapistVerificationPendingScreen(navController, therapistViewModel) }
                        composable(Screen.PayoutRequested.route) { PayoutRequestedScreen(navController, therapistViewModel, authViewModel) }
                        composable(Screen.SupportRequestSent.route) { SupportRequestSentScreen(navController, supportViewModel) }
                        composable(Screen.AddressSavedSuccess.route) { AddressSavedSuccessScreen(navController, patientViewModel) }
                        composable(Screen.LocationPicker.route) { LocationPickerScreen(navController, patientViewModel, authViewModel) }
                        composable(Screen.AiChat.route) { AiChatScreen(navController, patientViewModel, authViewModel) }
                        
                        // Admin Routes
                        composable(Screen.AdminHome.route) { AdminHomeScreen(navController, adminViewModel, authViewModel) }
                        composable(Screen.AdminTherapists.route) { ManageTherapistsScreen(navController, adminViewModel, authViewModel) }
                        composable(Screen.AdminBookings.route) { AdminBookingsScreen(navController, adminViewModel) }
                        composable(Screen.AdminSettings.route) { AdminSettingsScreen(navController, adminViewModel, authViewModel) }
                        
                        // Patient Detail Route
                        composable(Screen.PatientBookingDetail.route) { backStackEntry ->
                            val bookingId = backStackEntry.arguments?.getString("bookingId")
                            PatientBookingDetailScreen(navController, mainViewModel, authViewModel, bookingId)
                        }
                        composable(Screen.Review.route) { backStackEntry ->
                            val bookingId = backStackEntry.arguments?.getString("bookingId")
                            val therapistId = backStackEntry.arguments?.getString("therapistId")
                            PatientReviewScreen(navController, mainViewModel, authViewModel, bookingId, therapistId)
                        }
                    }
                }
            }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = "Booking Notifications"
            val descriptionText = "Notifications for new booking requests"
            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel("booking_channel", name, importance).apply {
                description = descriptionText
            }
            val notificationManager: NotificationManager =
                getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}