package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.models.*
import com.simats.physiotherapist.ui.viewmodels.MainViewModel
import com.simats.physiotherapist.ui.viewmodels.BookingViewModel
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel
import com.simats.physiotherapist.ui.viewmodels.HealthViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.simats.physiotherapist.ui.screens.ModernTherapistCard
import com.simats.physiotherapist.ui.screens.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyAppointmentsScreen(navController: NavController, viewModel: MainViewModel, authViewModel: AuthViewModel) {
    val bookings by viewModel.bookings.collectAsState(initial = emptyList())
    val token by authViewModel.token.collectAsState(initial = null)
    val activeBookings = bookings.filter { it.status == "PENDING" || it.status == "UPCOMING" || it.status == "CONFIRMED" || it.status == "ACCEPTED" || it.status == "APPROVED" }
    Scaffold(
        topBar = { TopAppBar(title = { Text("My Active Bookings") }) },
        bottomBar = { BottomNavigationBar(navController) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite)) {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                items(activeBookings) { booking ->
                    AppointmentCard(
                        status = booking.status,
                        isHistory = false,
                        therapistName = booking.therapistName,
                        specialty = booking.specialty,
                        dateTime = "${booking.date} • ${booking.time}",
                        onCancel = { viewModel.cancelBooking(token ?: "", booking.id) }
                    ) {
                        navController.navigate("${Screen.PatientBookingDetail.route.replace("{bookingId}", booking.id)}")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingHistoryScreen(navController: NavController, viewModel: MainViewModel, authViewModel: AuthViewModel) {
    val bookings by viewModel.bookings.collectAsState(initial = emptyList())
    val historyBookings = bookings.filter { it.status == "COMPLETED" || it.status == "CANCELLED" || it.status == "DECLINED" || it.status == "REJECTED" }
    Scaffold(
        topBar = { TopAppBar(title = { Text("Booking History") }) },
        bottomBar = { BottomNavigationBar(navController) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite)) {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                items(historyBookings) { booking ->
                    AppointmentCard(
                        status = booking.status,
                        isHistory = true,
                        therapistName = booking.therapistName,
                        specialty = booking.specialty,
                        dateTime = "${booking.date} • ${booking.time}"
                    ) {
                        navController.navigate("${Screen.PatientBookingDetail.route.replace("{bookingId}", booking.id)}")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun AppointmentCard(
    status: String, 
    isHistory: Boolean, 
    therapistName: String,
    specialty: String,
    dateTime: String,
    onCancel: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(50.dp).clip(RoundedCornerShape(12.dp)).background(MedicalBlueLight), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.MedicalServices, null, tint = MedicalBlue)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = therapistName, style = Typography.titleLarge.copy(fontSize = 17.sp))
                    Text(text = specialty, style = Typography.bodyLarge.copy(fontSize = 13.sp, color = MedicalGray))
                }
                StatusBadge(status)
            }
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = OffWhite)
            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, null, tint = MedicalGray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(dateTime, style = Typography.labelSmall, color = MedicalGray)
                
                // Show rejection reason snippet if exists
                if (status == "REJECTED" || status == "DECLINED") {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "• Rejected", color = Color.Red, style = Typography.labelSmall)
                }
                
                if (!isHistory) {
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { onCancel?.invoke() }) {
                        Text("Cancel", color = Color.Red, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthFormScreen(navController: NavController, viewModel: BookingViewModel) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Health Questionnaire") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite).padding(24.dp).verticalScroll(rememberScrollState())) {
            Text(text = "Tell us more about your pain", style = Typography.headlineLarge.copy(fontSize = 22.sp))
            Spacer(modifier = Modifier.height(24.dp))

            Text("Where is the pain located?", style = Typography.titleLarge.copy(fontSize = 16.sp))
            OutlinedTextField(value = "", onValueChange = {}, placeholder = { Text("e.g. Lower Back, Neck") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Pain Intensity (1-10)", style = Typography.titleLarge.copy(fontSize = 16.sp))
            Slider(value = 5f, onValueChange = {}, valueRange = 1f..10f, colors = SliderDefaults.colors(thumbColor = MedicalBlue, activeTrackColor = MedicalBlue))
            
            Spacer(modifier = Modifier.height(24.dp))
            Text("Any previous injuries?", style = Typography.titleLarge.copy(fontSize = 16.sp))
            OutlinedTextField(value = "", onValueChange = {}, placeholder = { Text("Describe briefly...") }, modifier = Modifier.fillMaxWidth().height(120.dp), shape = RoundedCornerShape(12.dp))

            Spacer(modifier = Modifier.height(40.dp))
            Button(onClick = { navController.navigate(Screen.BookingSummary.route) }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(16.dp)) {
                Text("Proceed to Summary")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientBookingDetailScreen(navController: NavController, viewModel: MainViewModel, authViewModel: AuthViewModel, bookingId: String?) {
    val bookings by viewModel.bookings.collectAsState(initial = emptyList())
    val token by authViewModel.token.collectAsState(initial = null)
    val booking = bookings.find { it.id == bookingId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Details") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        booking?.let {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .background(OffWhite)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // Status Header
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite)
                ) {
                    Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(MedicalBlueLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.EventAvailable, null, tint = MedicalBlue, modifier = Modifier.size(32.dp))
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        StatusBadge(it.status)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Booking ID: #${it.id.takeLast(6).uppercase()}", style = Typography.labelSmall, color = MedicalGray)
                        
                        if ((it.status == "REJECTED" || it.status == "DECLINED") && !it.rejectionReason.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = OffWhite)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(text = "Rejection Reason", style = Typography.labelSmall, color = Color.Red)
                            Text(
                                text = it.rejectionReason,
                                style = Typography.bodyLarge.copy(color = MedicalBlack, fontWeight = FontWeight.Medium),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                        
                        // Show update time if available
                        it.updatedAt?.let { time ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Last Updated: $time",
                                style = Typography.labelSmall,
                                color = MedicalGray
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Therapist & Service
                SummarySection("Service Details") {
                    InfoRow(Icons.Default.Person, it.therapistName)
                    InfoRow(Icons.Default.Healing, it.treatment)
                    InfoRow(Icons.Default.CalendarToday, "${it.date} • ${it.time}")
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Payment
                SummarySection("Payment Summary") {
                    PriceRow("Consultation Fee", "₹${it.price}")
                    PriceRow("Total Paid", "₹${it.price}", isTotal = true)
                }

                if (it.status == "ACCEPTED" || it.status == "APPROVED" || it.status == "UPCOMING") {
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { navController.navigate(Screen.LiveTracking.route) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Track Arrival")
                    }
                }

                if (it.status == "COMPLETED") {
                    Spacer(modifier = Modifier.height(32.dp))
                    Button(
                        onClick = { 
                            navController.navigate(Screen.Review.route
                                .replace("{bookingId}", it.id)
                                .replace("{therapistId}", it.therapistId)
                            ) 
                        },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalGreen)
                    ) {
                        Icon(Icons.Default.Star, null, tint = PureWhite)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Rate Treatment", style = Typography.titleLarge.copy(color = PureWhite))
                    }
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}
