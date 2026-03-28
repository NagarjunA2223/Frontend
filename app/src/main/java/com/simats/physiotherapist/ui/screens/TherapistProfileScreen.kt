package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.R
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.viewmodels.BookingViewModel
import com.simats.physiotherapist.ui.viewmodels.PatientViewModel
import com.simats.physiotherapist.data.models.TherapistEntity
import com.simats.physiotherapist.data.models.AvailabilityEntity
import com.simats.physiotherapist.ui.models.Therapist

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TherapistProfileScreen(navController: NavController, viewModel: BookingViewModel, patientViewModel: PatientViewModel) {
    val selectedTherapist by viewModel.selectedTherapist.collectAsState()
    val availability by viewModel.therapistAvailability.collectAsState()
    val userLocation by patientViewModel.currentLocation.collectAsState()

    val therapist = selectedTherapist
    if (therapist != null) {
        val tEntity = therapist
        // Calculate dynamic distance if user location is available
        val distanceText = userLocation?.let { (uLat, uLng) ->
            val dist = calculateDistance(uLat, uLng, tEntity.latitude, tEntity.longitude)
            if (dist < 1.0) String.format("%.0f m", dist * 1000)
            else String.format("%.1f km", dist)
        } ?: "Calculating..."

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Profile", color = MedicalBlack) },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MedicalBlack)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = OffWhite)
                )
            },
            bottomBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    tonalElevation = 8.dp,
                    color = PureWhite
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .navigationBarsPadding(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Session Price", style = Typography.labelSmall, color = MedicalGray)
                            Text("₹${tEntity.price}", style = Typography.headlineLarge.copy(fontSize = 24.sp, color = MedicalGreen))
                        }
                        Button(
                            onClick = { 
                                val selectedDate = viewModel.selectedDate.value
                                val selectedTime = viewModel.selectedTime.value
                                val selectedTreatment = viewModel.treatmentDetails.value
                                
                                if (selectedDate.isNotEmpty() && selectedTime.isNotEmpty() && selectedTreatment.isNotEmpty()) {
                                    val address = patientViewModel.selectedLocation.value
                                    val latLng = patientViewModel.currentLocation.value
                                    viewModel.setLocation(address, latLng?.first ?: 0.0, latLng?.second ?: 0.0)
                                    // Navigate to Booking Summary directly
                                    navController.navigate(Screen.BookingSummary.route) 
                                }
                            },
                            modifier = Modifier
                                .weight(2f)
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            enabled = viewModel.selectedDate.collectAsState().value.isNotEmpty() && 
                                     viewModel.selectedTime.collectAsState().value.isNotEmpty() &&
                                     viewModel.treatmentDetails.collectAsState().value.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MedicalBlue,
                                disabledContainerColor = MedicalGrayLight.copy(alpha = 0.5f)
                            )
                        ) {
                            val btnText = when {
                                viewModel.treatmentDetails.collectAsState().value.isEmpty() -> "Select Service"
                                viewModel.selectedDate.collectAsState().value.isEmpty() -> "Select Date"
                                viewModel.selectedTime.collectAsState().value.isEmpty() -> "Select Time"
                                else -> "Book Appointment"
                            }
                            Text(btnText, style = Typography.titleLarge.copy(color = PureWhite))
                        }
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .background(OffWhite)
            ) {
                // Profile Header
                Box(modifier = Modifier.fillMaxWidth().height(140.dp), contentAlignment = Alignment.BottomCenter) {
                    Image(
                        painter = painterResource(id = R.drawable.therapist_profile_bg),
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier.size(100.dp).offset(y = 50.dp).clip(CircleShape).border(4.dp, PureWhite, CircleShape).background(MedicalBlueLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(60.dp), tint = MedicalBlue)
                    }
                }

                Spacer(modifier = Modifier.height(60.dp))

                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = tEntity.name, style = Typography.headlineLarge.copy(fontSize = 26.sp, color = MedicalBlack))
                        if (tEntity.isVerified) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Verified",
                                tint = MedicalBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Text(text = "${tEntity.specialty} • ${tEntity.experience} Years Exp.", style = Typography.bodyLarge.copy(color = MedicalGray))
                    if (tEntity.hospital.isNotEmpty() || tEntity.area.isNotEmpty()) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${tEntity.area}${if(tEntity.area.isNotEmpty() && tEntity.hospital.isNotEmpty()) ", " else ""}${tEntity.hospital}",
                                style = Typography.titleMedium.copy(color = MedicalBlue, fontSize = 14.sp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Stats
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    StatItem("Ratings", tEntity.rating.toString(), Icons.Default.Star)
                    StatItem("Patients", "${tEntity.reviewCount}+", Icons.Default.Groups)
                    StatItem("Distance", distanceText, Icons.Default.LocationOn)
                }

                // Bio
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text("About", style = Typography.titleLarge, color = MedicalBlack)
                    Text(text = tEntity.bio ?: "", style = Typography.bodyLarge, color = MedicalGray, modifier = Modifier.padding(top = 8.dp))
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Availability Selection Section
                val availList by viewModel.therapistAvailability.collectAsState()
                val selectedDateISO by viewModel.selectedDateISO.collectAsState()
                val selectedTime24h by viewModel.selectedTime24h.collectAsState()
                val slots by viewModel.availableSlots.collectAsState()

                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text("Select Availability", style = Typography.titleLarge, color = MedicalBlack)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Date Selection
                    val dates = remember {
                        val list = mutableListOf<Triple<String, String, Triple<String, String, Int>>>()
                        val calendar = java.util.Calendar.getInstance()
                        val sdfDisplayDate = java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault())
                        val sdfDisplayDay = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())
                        val sdfISO = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                        
                        for (i in 0..6) {
                            val dayOfWeek = (calendar.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7
                            list.add(Triple(
                                sdfDisplayDay.format(calendar.time), 
                                sdfDisplayDate.format(calendar.time), 
                                Triple(sdfDisplayDate.format(calendar.time), sdfISO.format(calendar.time), dayOfWeek)
                            ))
                            calendar.add(java.util.Calendar.DATE, 1)
                        }
                        list
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(dates) { (day, dateStr, data) ->
                            val (display, iso, dayIdx) = data
                            val isAvailableDay = availList.any { it.dayOfWeek == dayIdx && it.isAvailable }
                            
                            DateChip(
                                day = day,
                                date = dateStr.split(" ")[0],
                                isActive = selectedDateISO == iso,
                                modifier = if (!isAvailableDay) Modifier.alpha(0.5f) else Modifier
                            ) {
                                if (isAvailableDay) {
                                    viewModel.setDate(display, iso, dayIdx)
                                    viewModel.setTime("", "") // Reset time when date changes
                                }
                            }
                        }
                    }

                    if (selectedDateISO.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Text("Available Time Slots", style = Typography.titleMedium, color = MedicalGray)
                        Spacer(modifier = Modifier.height(12.dp))

                        if (slots.isEmpty()) {
                            Text("No slots available for this day", style = Typography.bodyMedium, color = MedicalGray)
                        } else {
                            // Display slots in a grid (using FlowRow or similar, or just a custom Column/Row)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                val chunkedSlots = slots.chunked(3)
                                chunkedSlots.forEach { rowSlots ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        rowSlots.forEach { (displayTime, time24) ->
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(45.dp)
                                                    .clickable { viewModel.setTime(displayTime, time24) },
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, if (selectedTime24h == time24) MedicalBlue else MedicalBlueLight),
                                                color = if (selectedTime24h == time24) MedicalBlue else PureWhite
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = displayTime, 
                                                        style = Typography.labelMedium.copy(
                                                            color = if (selectedTime24h == time24) PureWhite else MedicalBlack,
                                                            fontSize = 12.sp
                                                        )
                                                    )
                                                }
                                            }
                                        }
                                        // Fill empty spaces if row is not full
                                        repeat(3 - rowSlots.size) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Services
                val selectedTreatment by viewModel.treatmentDetails.collectAsState()
                Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                    Text("Services Offered", style = Typography.titleLarge, color = MedicalBlack)
                    Spacer(modifier = Modifier.height(12.dp))
                    (tEntity.services ?: "").split(",").forEach { service ->
                        val serviceName = service.trim()
                        if (serviceName.isNotBlank()) {
                            ServiceItem(
                                name = serviceName, 
                                duration = "Professional Session",
                                isSelected = selectedTreatment == serviceName
                            ) {
                                viewModel.updateDetails(serviceName)
                            }
                        }
                    }
                }

            }
        }
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MedicalBlue)
        }
    }
}

@Composable
fun StatItem(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MedicalBlueLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(24.dp))
        }
        Text(text = value, style = Typography.titleLarge.copy(fontSize = 16.sp, color = MedicalBlack), modifier = Modifier.padding(top = 4.dp))
        Text(text = label, style = Typography.labelSmall, color = MedicalGray)
    }
}

@Composable
fun ServiceItem(name: String, duration: String, isSelected: Boolean = false, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) MedicalBlue.copy(alpha = 0.1f) else PureWhite)
            .border(
                width = 1.dp,
                color = if (isSelected) MedicalBlue else Color.Transparent,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = name, style = Typography.titleLarge.copy(fontSize = 15.sp, color = if (isSelected) MedicalBlue else MedicalBlack))
            Text(text = duration, style = Typography.bodyLarge.copy(fontSize = 13.sp, color = MedicalGray))
        }
        if (isSelected) {
            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MedicalBlue)
        } else {
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MedicalGray)
        }
    }
}
