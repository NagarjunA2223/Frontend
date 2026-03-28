package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.viewmodels.BookingViewModel
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel

@Composable
fun LiveTrackingScreen(navController: NavController, viewModel: BookingViewModel, authViewModel: AuthViewModel, bookingId: String? = null) {
    val bookings by viewModel.bookings.collectAsState(initial = emptyList())
    val enrouteBooking by viewModel.enrouteBooking.collectAsState(initial = null)
    val therapistLocation by viewModel.therapistLocation.collectAsState(initial = null)
    val sessionToken by authViewModel.token.collectAsState()
    
    val activeBooking = if (bookingId != null) {
        bookings.find { it.id == bookingId }
    } else {
        enrouteBooking ?: bookings.find { it.status == "ACCEPTED" || it.status == "APPROVED" || it.status == "UPCOMING" || it.status == "ON_THE_WAY" }
    }
    
    // Start faster polling when on tracking screen
    LaunchedEffect(sessionToken) {
        sessionToken?.let { token ->
            viewModel.startLiveTrackingPolling(token)
        }
    }
    
    DisposableEffect(Unit) {
        onDispose {
            viewModel.stopPolling()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(OffWhite)) {
        // Map Placeholder
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MedicalBlueLight),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(150.dp), tint = MedicalBlue.copy(alpha = 0.2f))
                therapistLocation?.let { (lat, lng) ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Therapist Coordinates:\nLat: ${"%.5f".format(lat)}\nLng: ${"%.5f".format(lng)}",
                        style = Typography.bodyMedium.copy(color = MedicalBlue, textAlign = TextAlign.Center),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Top Navigation
        IconButton(
            onClick = { navController.popBackStack() },
            modifier = Modifier
                .padding(16.dp)
                .statusBarsPadding()
                .clip(CircleShape)
                .background(PureWhite)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MedicalBlack)
        }

        // Tracking Info Card (Bottom)
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(32.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Arriving in", style = Typography.labelSmall, color = MedicalGray)
                        Text(text = "8 Mins", style = Typography.headlineLarge.copy(color = MedicalBlue, fontSize = 28.sp))
                    }
                    Surface(
                        color = if (enrouteBooking != null) MedicalGreen.copy(alpha = 0.1f) else MedicalBlue.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (enrouteBooking != null) "On the way" 
                                   else if (activeBooking?.status == "PENDING") "Waiting for Therapist Approval"
                                   else activeBooking?.status ?: "Confirmed",
                            color = if (enrouteBooking != null) MedicalGreenDark 
                                    else if (activeBooking?.status == "PENDING") MedicalGray 
                                    else MedicalBlue,
                            style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
                HorizontalDivider(color = OffWhite)
                Spacer(modifier = Modifier.height(24.dp))

                // OTP Section Removed per user request
                /*
                activeBooking?.startOtp?.let { otp ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(MedicalBlueLight)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Treatment Start OTP", style = Typography.labelSmall, color = MedicalBlue)
                        Text(
                            text = otp,
                            style = Typography.headlineLarge.copy(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 8.sp,
                                color = MedicalBlue
                            )
                        )
                        Text(text = "Share this with your therapist when they arrive", style = Typography.bodySmall, color = MedicalGray, textAlign = TextAlign.Center)
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    HorizontalDivider(color = OffWhite)
                    Spacer(modifier = Modifier.height(24.dp))
                }
                */

                // Therapist Detail
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .clip(CircleShape)
                            .background(MedicalBlueLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = activeBooking?.therapistName ?: "Dr. Arjun Kumar", style = Typography.titleLarge.copy(fontSize = 18.sp, color = MedicalBlack))
                        Text(text = activeBooking?.specialty ?: "Specialist Physiotherapist", style = Typography.bodyLarge.copy(color = MedicalGray, fontSize = 14.sp))
                    }
                    Row {
                        IconButton(
                            onClick = { /* Call */ },
                            modifier = Modifier.clip(CircleShape).background(OffWhite)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = "Call", tint = MedicalBlue)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = { /* Contact Support */ },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = OffWhite)
                ) {
                    Icon(Icons.Default.Help, contentDescription = null, tint = MedicalBlue)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Safety & Help Center", color = MedicalBlue, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

