package com.simats.physiotherapist.ui.screens

import kotlinx.coroutines.delay

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentSelectionScreen(navController: NavController, viewModel: BookingViewModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Payment Method", color = MedicalBlack) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MedicalBlack)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(OffWhite)
                .padding(24.dp)
        ) {
            Text(text = "Choose how to pay", style = Typography.headlineLarge.copy(fontSize = 24.sp))
            Spacer(modifier = Modifier.height(24.dp))

            PaymentOption("Cash on Delivery", "Pay in person after treatment", Icons.Default.Payments) {
                navController.navigate(Screen.PaymentSuccess.route)
            }
        }
    }
}

@Composable
fun PaymentOption(name: String, desc: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = Typography.titleLarge.copy(fontSize = 17.sp))
                Text(text = desc, style = Typography.bodyLarge.copy(fontSize = 13.sp, color = MedicalGray))
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MedicalGray)
        }
    }
}

@Composable
fun PaymentSuccessScreen(navController: NavController, viewModel: BookingViewModel, authViewModel: com.simats.physiotherapist.ui.viewmodels.AuthViewModel) {
    val token by authViewModel.token.collectAsState(initial = null)
    val isBooking by viewModel.isBooking.collectAsState(initial = false)
    val bookingSuccess by viewModel.bookingSuccess.collectAsState(initial = false)
    val errorMessage by viewModel.errorMessage.collectAsState(initial = null)
    val therapist by viewModel.selectedTherapist.collectAsState()
    
    val basePrice = therapist?.price ?: 850
    val visitCharges = 150
    val taxes = (basePrice * 0.05).toInt()
    val totalAmount = basePrice + visitCharges + taxes

    // Razorpay Integration: Since we can't easily add external dependencies/Activities here,
    // we simulate the callback which would normally happen via an Intent or Listener.
    
    LaunchedEffect(token) {
        token?.let { 
            // Simulate payment verification delay
            delay(2000) 
            // In a real Razorpay integration, this would use data from the Checkout activity
            viewModel.confirmBooking(it, "pay_dummy_123", "sig_dummy_456") 
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isBooking) {
            CircularProgressIndicator(color = MedicalBlue)
            Spacer(modifier = Modifier.height(16.dp))
            Text("Submitting your request...", color = MedicalGray)
        } else {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(if (bookingSuccess) MedicalGreen.copy(alpha = 0.1f) else Color.Red.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (bookingSuccess) Icons.Default.CheckCircle else Icons.Default.Error, 
                    contentDescription = null, 
                    tint = if (bookingSuccess) MedicalGreen else Color.Red, 
                    modifier = Modifier.size(64.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = if (bookingSuccess) "Booking Requested!" else "Request Failed",
                style = Typography.headlineLarge.copy(color = MedicalBlack, fontWeight = FontWeight.Bold)
            )
            Text(
                text = if (bookingSuccess) "Your request with ${therapist?.name ?: "Dr. Arjun Kumar"} has been sent and is pending therapist approval." else errorMessage ?: "Something went wrong. Please try again or contact support.",
                style = Typography.bodyLarge.copy(color = if (bookingSuccess) MedicalGray else Color.Red),
                modifier = Modifier.padding(top = 8.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            if (bookingSuccess) {
                Spacer(modifier = Modifier.height(48.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = OffWhite)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(text = "Booking Status: PENDING THERAPIST APPROVAL", style = Typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = MedicalBlue)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(text = "Total Paid", style = Typography.bodyLarge)
                            Text(text = "₹$totalAmount", style = Typography.titleLarge.copy(color = MedicalGreen))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(64.dp))

                Button(
                    onClick = { 
                        viewModel.resetBookingStatus()
                        navController.navigate(Screen.LiveTracking.route) 
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                ) {
                    Text("Track Therapist Arrival", style = Typography.titleLarge.copy(color = PureWhite))
                }
            } else {
                Spacer(modifier = Modifier.height(64.dp))
                Button(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                ) {
                    Text("Try Again", style = Typography.titleLarge.copy(color = PureWhite))
                }
            }

            TextButton(
                onClick = { 
                    viewModel.resetBookingStatus()
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                },
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text("Go to Dashboard", color = MedicalBlue, fontWeight = FontWeight.Bold)
            }
        }
    }
}
