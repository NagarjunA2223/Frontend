package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.viewmodels.BookingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectTreatmentScreen(navController: NavController, viewModel: BookingViewModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Treatment", color = MedicalBlack) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MedicalBlack)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OffWhite)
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
            Text(
                text = "What kind of treatment do you need?",
                style = Typography.headlineLarge.copy(fontSize = 24.sp, color = MedicalBlack)
            )
            Spacer(modifier = Modifier.height(24.dp))

            val treatments = listOf(
                "Initial Assessment" to "₹1200",
                "Follow-up Session" to "₹850",
                "Deep Tissue Massage" to "₹1500",
                "Stroke Rehabilitation" to "₹2000"
            )

            treatments.forEach { (name, price) ->
                TreatmentCard(name, price) {
                    viewModel.updateDetails(name)
                    navController.navigate(Screen.ChooseDate.route)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun TreatmentCard(name: String, price: String, onClick: () -> Unit) {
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
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MedicalBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Healing, contentDescription = null, tint = MedicalBlue)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = Typography.titleLarge.copy(fontSize = 17.sp, color = MedicalBlack))
                Text(text = "Professional home care service", style = Typography.bodyLarge.copy(fontSize = 13.sp, color = MedicalGray))
            }
            Text(text = price, style = Typography.titleLarge.copy(color = MedicalGreen, fontSize = 18.sp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseDateScreen(navController: NavController, viewModel: BookingViewModel) {
    val availability by viewModel.therapistAvailability.collectAsState()
    val calendar = java.util.Calendar.getInstance()
    val dates = remember {
        val list = mutableListOf<Triple<String, String, Triple<String, String, Int>>>()
        val sdfDisplayDate = java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault())
        val sdfDisplayDay = java.text.SimpleDateFormat("EEE", java.util.Locale.getDefault())
        val sdfISO = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        
        for (i in 0..6) {
            val dayOfWeek = (calendar.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7 // Convert to 0=Mon, 6=Sun
            list.add(Triple(
                sdfDisplayDay.format(calendar.time), 
                sdfDisplayDate.format(calendar.time), 
                Triple(sdfDisplayDate.format(calendar.time), sdfISO.format(calendar.time), dayOfWeek)
            ))
            calendar.add(java.util.Calendar.DATE, 1)
        }
        list
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Choose Date", color = MedicalBlack) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MedicalBlack)
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite).padding(24.dp)) {
            Text(text = "Select preferred date", style = Typography.headlineLarge.copy(fontSize = 22.sp))
            Spacer(modifier = Modifier.height(24.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                items(dates) { (day, dateStr, data) ->
                    val (display, iso, dayIdx) = data
                    val availData = availability.find { it.dayOfWeek == dayIdx }
                    val isAvailable = availData?.isAvailable ?: false
                    
                    // Format working hours for subtext (e.g. "9 AM - 5 PM")
                    val workingHoursText = if (isAvailable && availData != null) {
                        fun fmtTime2(t: String): String {
                            val h = t.split(":")[0].toIntOrNull() ?: return ""
                            return if (h < 12) "${if(h==0) 12 else h} AM" else "${if(h==12) 12 else h-12} PM"
                        }
                        "${fmtTime2(availData.startTime)} - ${fmtTime2(availData.endTime)}"
                    } else null

                    DateChip(
                        day = day,
                        date = dateStr.split(" ")[0],
                        isActive = false, // Simplified for now
                        subText = workingHoursText,
                        modifier = if (!isAvailable) Modifier.alpha(0.5f) else Modifier
                    ) {
                        if (isAvailable) {
                            viewModel.setDate(display, iso, dayIdx)
                            navController.navigate(Screen.ChooseTime.route)
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChooseTimeScreen(navController: NavController, viewModel: BookingViewModel) {
    val slots by viewModel.availableSlots.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Time Slot", color = MedicalBlack) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MedicalBlack)
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite).padding(24.dp)) {
            if (slots.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No available slots for this day.", color = MedicalGray)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(slots) { (displayTime, time24h) ->
                        Surface(
                            modifier = Modifier
                                .height(50.dp)
                                .clickable { 
                                    viewModel.setTime(displayTime, time24h)
                                    navController.navigate(Screen.BookingSummary.route) 
                                },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MedicalBlueLight),
                            color = PureWhite
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = displayTime, style = Typography.titleLarge.copy(fontSize = 13.sp, color = MedicalBlack))
                            }
                        }
                    }
                }
            }
        }
    }
}
