package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import com.simats.physiotherapist.ui.viewmodels.BookingViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingSummaryScreen(navController: NavController, viewModel: BookingViewModel) {
    val therapist by viewModel.selectedTherapist.collectAsState()
    val date by viewModel.selectedDate.collectAsState()
    val time by viewModel.selectedTime.collectAsState()
    val treatment by viewModel.treatmentDetails.collectAsState()
    val address by viewModel.selectedAddress.collectAsState()

    val basePrice = therapist?.price ?: 850
    val visitCharges = 150
    val taxes = (basePrice * 0.05).toInt()
    val total = basePrice + visitCharges + taxes

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking Summary", color = MedicalBlack) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MedicalBlack)
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                tonalElevation = 8.dp,
                color = PureWhite
            ) {
                Button(
                    onClick = { navController.navigate(Screen.PaymentSelection.route) },
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .height(56.dp)
                        .navigationBarsPadding(),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                ) {
                    Text("Proceed to Payment", style = Typography.titleLarge.copy(color = PureWhite))
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(OffWhite)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Therapist Info
            SummarySection("Therapist") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(50.dp).clip(RoundedCornerShape(12.dp)).background(MedicalBlueLight), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = MedicalBlue)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(text = therapist?.name ?: "Dr. Arjun Kumar", style = Typography.titleLarge.copy(fontSize = 17.sp))
                        Text(text = therapist?.specialty ?: "Senior Physiotherapist", style = Typography.bodyLarge.copy(fontSize = 13.sp, color = MedicalGray))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Appointment Info
            SummarySection("Appointment Details") {
                InfoRow(Icons.Default.Healing, treatment.ifBlank { "General Physiotherapy" })
                InfoRow(Icons.Default.CalendarMonth, date.ifBlank { "Today" })
                InfoRow(Icons.Default.AccessTime, time.ifBlank { "Not selected" })
                val displayAddress = if (address.isNotBlank()) address else "Home • ${therapist?.area ?: "Chennai"}"
                InfoRow(Icons.Default.LocationOn, displayAddress)
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Price Breakdown
            SummarySection("Payment Summary") {
                PriceRow("Consultation Fee", "₹$basePrice")
                PriceRow("Home Visit Charges", "₹$visitCharges")
                PriceRow("Taxes & Fees", "₹$taxes")
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = OffWhite)
                PriceRow("Total Amount", "₹$total", isTotal = true)
            }
        }
    }
}

@Composable
fun SummarySection(title: String, content: @Composable () -> Unit) {
    Column {
        Text(text = title, style = Typography.titleLarge.copy(fontSize = 15.sp, color = MedicalGray))
        Spacer(modifier = Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                content()
            }
        }
    }
}

@Composable
fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
        Icon(icon, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = text, style = Typography.bodyLarge.copy(color = MedicalBlack))
    }
}

@Composable
fun PriceRow(label: String, value: String, isTotal: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(
            text = label,
            style = if (isTotal) Typography.titleLarge.copy(fontSize = 18.sp) else Typography.bodyLarge.copy(color = MedicalGray)
        )
        Text(
            text = value,
            style = if (isTotal) Typography.titleLarge.copy(fontSize = 18.sp, color = MedicalBlue) else Typography.bodyLarge.copy(color = MedicalBlack, fontWeight = FontWeight.Bold)
        )
    }
}
