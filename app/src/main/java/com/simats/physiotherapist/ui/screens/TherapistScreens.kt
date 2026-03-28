package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.vector.ImageVector
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.viewmodels.TherapistViewModel
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.data.models.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.res.painterResource
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import android.content.Intent
import com.simats.physiotherapist.MainActivity
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.toArgb



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingRequestsScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel) {
    val pendingBookings by viewModel.pendingBookings.collectAsState(initial = emptyList())
    val token by authViewModel.token.collectAsState(initial = null)
    val user by authViewModel.user.collectAsState(initial = null)
    val therapist by viewModel.currentTherapist.collectAsState(initial = null)

    // Trigger refresh when entering this screen to ensure latest data
    LaunchedEffect(token, user) {
        val currentToken = token
        val currentUser = user
        if (currentToken != null && currentUser != null) {
            // Always use currentUser.id (Registration ID from token) — not therapist?.id
            viewModel.refreshDashboard(currentToken, currentUser.id, currentUser.id)
            viewModel.clearNewRequests()
        }
    }

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("New Requests", style = Typography.headlineSmall.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MedicalBlack)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = OffWhite)
            ) 
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite)) {
            if (pendingBookings.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.SearchOff, contentDescription = null, modifier = Modifier.size(64.dp), tint = MedicalGray.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No new booking requests.", color = MedicalGray, style = Typography.bodyLarge)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 32.dp)
                ) {
                    items(pendingBookings) { booking ->
                        var showRejectDialog by remember { mutableStateOf(false) }
                        var processingId by remember { mutableStateOf<String?>(null) }

                        if (showRejectDialog) {
                            RejectionReasonDialog(
                                onConfirm = { reason ->
                                    processingId = booking.id
                                    viewModel.rejectBooking(token ?: "", booking.id, reason)
                                    showRejectDialog = false
                                },
                                onDismiss = { showRejectDialog = false }
                            )
                        }

                        RequestCard(
                            booking = booking,
                            enabled = processingId != booking.id,
                            onAccept = { 
                                processingId = booking.id
                                viewModel.acceptBooking(token ?: "", booking.id) 
                            },
                            onDecline = { showRejectDialog = true },
                            onClick = { navController.navigate("patient_info/${booking.id}") }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RejectionReasonDialog(onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reject Booking", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Please provide a reason for rejecting this request (optional):", style = Typography.bodyMedium)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    placeholder = { Text("e.g. Schedule conflict, Too far...") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Reject Request", color = PureWhite)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        containerColor = PureWhite,
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun RequestCard(booking: BookingEntity, onAccept: () -> Unit, onDecline: () -> Unit, onClick: () -> Unit, enabled: Boolean = true) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(56.dp).clip(CircleShape).background(MedicalBlueLight), 
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = booking.userName, style = Typography.titleLarge.copy(fontSize = 19.sp, fontWeight = FontWeight.Bold, color = MedicalBlack))
                    Text(text = "Requested for: ${booking.date} at ${booking.time}", style = Typography.bodyLarge.copy(fontSize = 14.sp, color = MedicalGray))
                }
                Text(text = "₹${booking.price}", style = Typography.titleLarge.copy(color = MedicalGreen, fontSize = 18.sp))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = OffWhite)
            Spacer(modifier = Modifier.height(16.dp))
            
            // Details
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
                Icon(Icons.Default.Healing, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(text = booking.treatment, style = Typography.bodyMedium.copy(color = MedicalBlack))
            }
            
            if (!booking.address.isNullOrBlank()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, null, tint = MedicalGray, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = booking.address ?: "", 
                        style = Typography.bodySmall.copy(color = MedicalGray), 
                        maxLines = 1, 
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onAccept,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MedicalGreen,
                        disabledContainerColor = MedicalGreen.copy(alpha = 0.5f)
                    ),
                    enabled = enabled
                ) {
                    if (!enabled) {
                        CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text("Accept", style = Typography.titleMedium.copy(color = PureWhite))
                    }
                }
                OutlinedButton(
                    onClick = onDecline,
                    modifier = Modifier.weight(1f).height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, if (enabled) Color.Red.copy(alpha = 0.5f) else Color.Gray.copy(alpha = 0.3f)),
                    enabled = enabled
                ) {
                    Text("Reject", style = Typography.titleMedium.copy(color = if (enabled) Color.Red else Color.Gray))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyEarningsScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel) {
    val totalBalance by viewModel.totalBalance.collectAsState(initial = 0)
    val earnings by viewModel.earnings.collectAsState(initial = emptyList())
    val payouts by viewModel.payouts.collectAsState(initial = emptyList())

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("My Earnings") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            ) 
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite)) {
            // Balance Card
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MedicalBlue)
            ) {
                Column(modifier = Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Available Balance", color = PureWhite.copy(alpha = 0.8f))
                    Text("₹$totalBalance", style = Typography.headlineLarge.copy(fontSize = 36.sp, color = PureWhite))
                }
            }

            Text("Transaction History", modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), style = Typography.titleLarge.copy(fontSize = 18.sp))
            
            LazyColumn(modifier = Modifier.fillMaxWidth().background(PureWhite)) {
                items(earnings.sortedByDescending { it.date }) { earning ->
                    EarningItem(earning.amount.toDouble(), earning.date, earning.status, earning.description)
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = OffWhite)
                }
                
                items(payouts.sortedByDescending { it.createdAt }) { payout ->
                    PayoutItem(payout.amount.toDouble(), payout.createdAt, payout.status)
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), color = OffWhite)
                }
            }
        }
    }
}

@Composable
fun PayoutItem(amount: Double, date: String, status: String) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(0.dp), color = PureWhite) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.Red.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = Color.Red)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Withdrawal to Bank", style = Typography.titleLarge.copy(fontSize = 15.sp))
                Text(text = "$date • $status", style = Typography.bodyLarge.copy(fontSize = 12.sp, color = MedicalGray))
            }
            Text(text = "-₹$amount", style = Typography.titleLarge.copy(color = Color.Red, fontSize = 16.sp))
        }
    }
}

@Composable
fun EarningItem(amount: Double, date: String, status: String, description: String = "") {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(0.dp), color = PureWhite) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(MedicalGreen.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = MedicalGreen)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = if (description.isNotBlank()) description else "Payment from Client", style = Typography.titleLarge.copy(fontSize = 15.sp))
                Text(text = "$date • $status", style = Typography.bodyLarge.copy(fontSize = 12.sp, color = MedicalGray))
            }
            Text(text = "+₹$amount", style = Typography.titleLarge.copy(color = MedicalGreen, fontSize = 16.sp))
        }
    }
}

@Composable
fun TherapistBottomBar(navController: NavController, viewModel: TherapistViewModel? = null) {
    val currentRoute = navController.currentBackStackEntry?.destination?.route
    val hasNewRequests by viewModel?.hasNewRequests?.collectAsState(initial = false) ?: remember { mutableStateOf(false) }

    NavigationBar(containerColor = PureWhite) {
        NavigationBarItem(
            selected = currentRoute == Screen.TherapistDashboard.route,
            onClick = { navController.navigate(Screen.TherapistDashboard.route) { popUpTo(Screen.TherapistDashboard.route) { inclusive = true } } },
            icon = { Icon(Icons.Default.Dashboard, contentDescription = null) },
            label = { Text("Home") }
        )
        NavigationBarItem(
            selected = currentRoute == Screen.BookingRequests.route,
            onClick = { navController.navigate(Screen.BookingRequests.route) },
            icon = { 
                BadgedBox(
                    badge = {
                        if (hasNewRequests) {
                            Badge(containerColor = Color.Red)
                        }
                    }
                ) {
                    Icon(Icons.Default.ListAlt, contentDescription = null)
                }
            },
            label = { Text("Requests") }
        )
        NavigationBarItem(
            selected = currentRoute == Screen.TherapistProfileView.route,
            onClick = { navController.navigate(Screen.TherapistProfileView.route) },
            icon = { Icon(Icons.Default.Person, contentDescription = null) },
            label = { Text("Profile") }
        )
        NavigationBarItem(
            selected = currentRoute == Screen.TherapistSettings.route,
            onClick = { navController.navigate(Screen.TherapistSettings.route) },
            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
            label = { Text("Settings") }
        )
    }
}

@Composable
fun SectionHeaderWithAction(title: String, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(text = title, style = Typography.titleLarge.copy(fontSize = 18.sp))
        TextButton(onClick = onClick) {
            Text("See All", color = MedicalBlue)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientInfoScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel, bookingId: String?) {
    val bookings by viewModel.bookings.collectAsState(initial = emptyList())
    val token by authViewModel.token.collectAsState(initial = null)
    val booking = bookings.find { it.id == bookingId }
    var showCancelDialog by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancel Booking", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to cancel this booking? This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { 
                    booking?.id?.let { id -> viewModel.cancelBooking(token ?: "", id) }
                    showCancelDialog = false
                    navController.popBackStack()
                }) {
                    Text("Yes, Cancel", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("No, Keep", color = MedicalGray)
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { 
            TopAppBar(
                title = { Text("Patient Detail") }, 
                navigationIcon = { 
                    IconButton(onClick = { navController.popBackStack() }) { 
                        Icon(Icons.Default.ArrowBack, null) 
                    } 
                } 
            ) 
        }
    ) { padding ->
        booking?.let { b ->
            Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite).padding(24.dp)) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = PureWhite)) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(70.dp).clip(CircleShape).background(MedicalBlueLight), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Person, null, modifier = Modifier.size(40.dp), tint = MedicalBlue)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = b.userName, style = Typography.headlineLarge.copy(fontSize = 22.sp))
                                Spacer(modifier = Modifier.height(4.dp))
                                StatusBadge(b.status)
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(text = "Treatment Type", style = Typography.titleLarge.copy(fontSize = 15.sp))
                        Text(text = b.treatment, color = MedicalGray, modifier = Modifier.padding(top = 4.dp))
                        
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(text = "Notes", style = Typography.titleLarge.copy(fontSize = 15.sp))
                        Text(text = (b.notes ?: "").ifEmpty { "No additional notes provided." }, color = MedicalGray, modifier = Modifier.padding(top = 4.dp))
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        if (b.status == "COMPLETED") {
                            Button(
                                onClick = { }, 
                                modifier = Modifier.fillMaxWidth().height(56.dp),  
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MedicalGrayLight.copy(alpha = 0.3f),
                                    disabledContainerColor = MedicalGrayLight.copy(alpha = 0.3f)
                                ),
                                enabled = false
                            ) {
                                Icon(Icons.Default.CheckCircle, null, tint = MedicalGreen)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Treatment Completed", color = MedicalBlack)
                            }
                        } else {
                            Button(
                                onClick = { 
                                    // Start Navigation using Map Intent
                                    val destination = if (b.latitude != 0.0 && b.longitude != 0.0) {
                                        "${b.latitude},${b.longitude}"
                                    } else {
                                        b.address ?: ""
                                    }
                                    val gmmIntentUri = android.net.Uri.parse("google.navigation:q=$destination&mode=d")
                                    val mapIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, gmmIntentUri)
                                    mapIntent.setPackage("com.google.android.apps.maps")
                                    navController.context.startActivity(mapIntent)
                                }, 
                                modifier = Modifier.fillMaxWidth().height(56.dp), 
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                            ) {
                                Icon(Icons.Default.Navigation, null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Navigate")
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        if (b.status == "PENDING") {
                            Button(
                                onClick = { viewModel.acceptBooking(token ?: "", b.id) },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedicalGreen)
                            ) {
                                Text("Accept Booking")
                            }
                        } else if (b.status == "ACCEPTED" || b.status == "APPROVED" || b.status == "CONFIRMED" || b.status == "UPCOMING") {
                            Button(
                                onClick = { viewModel.setEnroute(token ?: "", b.id) },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                            ) {
                                Icon(Icons.Default.DirectionsRun, null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Start Heading to Patient")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { showCancelDialog = true },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.3f))
                            ) {
                                Text("Cancel Booking", color = Color.Red)
                            }
                        } else if (b.status == "ON_THE_WAY") {
                            Button(
                                onClick = { 
                                    viewModel.startTreatment(
                                        token = token ?: "",
                                        bookingId = b.id,
                                        onSuccess = {
                                            // Status will update via polling/flow
                                        },
                                        onError = { error ->
                                            scope.launch { snackbarHostState.showSnackbar(error) }
                                        }
                                    )
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedicalGreen)
                            ) {
                                Icon(Icons.Default.PlayArrow, null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Arrived (Start Treatment)")
                            }
                        } else if (b.status == "IN_PROGRESS") {
                            Button(
                                onClick = { viewModel.completeBooking(token ?: "", b.id) },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                            ) {
                                Icon(Icons.Default.Check, null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Complete session")
                            }
                        }
                    }
                }
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Booking not found.", color = MedicalGray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel) {
    val acceptedBookings by viewModel.acceptedBookings.collectAsState()
    val selectedDate by viewModel.selectedScheduledDate.collectAsState()

    Scaffold(
        topBar = { 
            TopAppBar(
                title = { Text("My Schedule") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            ) 
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite)) {
             DateStrip(selectedDate) { viewModel.setSelectedDate(it) }
             
             if (acceptedBookings.isEmpty()) {
                 Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                     Column(horizontalAlignment = Alignment.CenterHorizontally) {
                         Icon(Icons.Default.EventBusy, null, modifier = Modifier.size(64.dp), tint = MedicalGray.copy(alpha = 0.3f))
                         Spacer(modifier = Modifier.height(16.dp))
                         Text("No sessions scheduled for $selectedDate", color = MedicalGray)
                     }
                 }
             } else {
                 LazyColumn(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                     items(acceptedBookings) { booking ->
                         ScheduleLongItem(booking.time, booking.userName, booking.treatment) {
                             navController.navigate("patient_info/${booking.id}")
                         }
                     }
                 }
             }
        }
    }
}

@Composable
fun DateStrip(selectedDate: String, onDateSelected: (String) -> Unit) {
    val today = java.time.LocalDate.now()
    LazyRow(contentPadding = PaddingValues(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(14) { index ->
            val date = today.plusDays(index.toLong())
            val formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")
            val dateStr = date.format(formatter)
            val dayName = date.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
            val dayOfMonth = date.dayOfMonth.toString()
            
            DateChip(
                day = dayName, 
                date = dayOfMonth, 
                isActive = dateStr == selectedDate
            ) {
                onDateSelected(dateStr)
            }
        }
    }
}


@Composable
fun ScheduleLongItem(time: String, patient: String, treatment: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OffWhite)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text(text = time, style = Typography.titleLarge.copy(fontSize = 14.sp, color = MedicalBlue))
                Text(text = "60 min", style = Typography.labelSmall, color = MedicalGray)
            }
            Spacer(modifier = Modifier.width(20.dp))
            Divider(modifier = Modifier.height(40.dp).width(1.dp), color = MedicalGrayLight)
            Spacer(modifier = Modifier.width(20.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = patient, style = Typography.titleLarge.copy(fontSize = 16.sp))
                Text(text = treatment, style = Typography.bodyLarge.copy(fontSize = 13.sp, color = MedicalGray))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TherapistProfileSetupScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel) {
    var license by remember { mutableStateOf("") }
    var specialization by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var hospital by remember { mutableStateOf("") }
    var prefilled by remember { mutableStateOf(false) }
    
    val token by authViewModel.token.collectAsState(initial = null)
    val user by authViewModel.user.collectAsState(initial = null)
    val currentTherapist by viewModel.currentTherapist.collectAsState(initial = null)

    // Trigger refresh using secure token-based endpoint so only this therapist's profile loads
    LaunchedEffect(token, user) {
        if (token != null && user != null) {
            viewModel.loadMyProfile(token!!)
        }
    }

    // Pre-fill fields once therapist data loads
    LaunchedEffect(currentTherapist) {
        if (currentTherapist != null && !prefilled) {
            val t = currentTherapist!!
            if (specialization.isBlank()) specialization = t.specialty
            if (experience.isBlank()) experience = t.experience.toString()
            if (city.isBlank()) city = t.city
            if (area.isBlank()) area = t.area
            if (hospital.isBlank()) hospital = t.hospital
            prefilled = true
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Complete Profile") }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite).padding(24.dp).verticalScroll(rememberScrollState())) {

            // Show Personal Details from logged-in user
            user?.let { u ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MedicalBlueLight)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(50.dp).clip(CircleShape).background(MedicalBlue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Person, null, tint = PureWhite, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(text = u.name, style = Typography.titleLarge.copy(fontSize = 17.sp, color = MedicalBlack))
                            Text(text = u.email, style = Typography.bodyLarge.copy(fontSize = 13.sp, color = MedicalBlue))
                            if (u.phoneNumber.isNotBlank()) {
                                Text(text = u.phoneNumber, style = Typography.bodyMedium.copy(fontSize = 12.sp, color = MedicalGray))
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            Text(text = "Medical Credentials", style = Typography.headlineLarge.copy(fontSize = 20.sp))
            Spacer(modifier = Modifier.height(24.dp))
            
            OutlinedTextField(value = license, onValueChange = { license = it }, label = { Text("License Number") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = specialization, onValueChange = { specialization = it }, label = { Text("Specialization (e.g. Orthopedic)") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = experience, onValueChange = { experience = it }, label = { Text("Years of Experience") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
            
            Spacer(modifier = Modifier.height(32.dp))
            Text(text = "Location Details", style = Typography.headlineLarge.copy(fontSize = 20.sp))
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = area, onValueChange = { area = it }, label = { Text("Area") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = hospital, onValueChange = { hospital = it }, label = { Text("Hospital/Clinic Name") }, modifier = Modifier.fillMaxWidth())

            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { 
                    viewModel.saveProfile(
                        token ?: "", 
                        user?.id ?: "",
                        license, 
                        specialization, 
                        experience,
                        city,
                        area,
                        hospital
                    )
                    navController.navigate(Screen.TherapistVerificationPending.route) 
                }, 
                modifier = Modifier.fillMaxWidth().height(56.dp), 
                shape = RoundedCornerShape(16.dp),
                enabled = specialization.isNotBlank() && city.isNotBlank()
            ) {
                Text("Save and Continue")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawMoneyScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel) {
    val totalBalance by viewModel.totalBalance.collectAsState(initial = 0)
    val token by authViewModel.token.collectAsState(initial = null)
    val therapist by viewModel.currentTherapist.collectAsState()
    var amount by remember { mutableStateOf("") }
    var bankDetails by remember { mutableStateOf("") }

    // Pre-fill bank details from profile
    LaunchedEffect(therapist) {
        if (therapist != null && bankDetails.isEmpty() && therapist!!.bankDetails.isNotEmpty()) {
            bankDetails = therapist!!.bankDetails
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { TopAppBar(title = { Text("Withdraw Funds") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Available: ₹$totalBalance", style = Typography.titleLarge, color = MedicalBlue)
            Spacer(modifier = Modifier.height(32.dp))
            
            OutlinedTextField(
                value = amount, 
                onValueChange = { amount = it }, 
                label = { Text("Enter Amount") }, 
                modifier = Modifier.fillMaxWidth(),
                prefix = { Text("₹ ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            OutlinedTextField(
                value = bankDetails, 
                onValueChange = { bankDetails = it }, 
                label = { Text("Bank Details / UPI ID") }, 
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("e.g. Account No, IFSC or UPI ID") },
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { 
                    viewModel.requestWithdrawal(
                        token = token ?: "",
                        amount = amount.toIntOrNull() ?: 0,
                        bankDetails = bankDetails.ifBlank { "Primary Bank Account" },
                        onComplete = { success, msg ->
                            if (success) {
                                navController.navigate(Screen.PayoutRequested.route)
                            } else {
                                scope.launch { snackbarHostState.showSnackbar(msg) }
                            }
                        }
                    )
                }, 
                modifier = Modifier.fillMaxWidth().height(56.dp), 
                colors = ButtonDefaults.buttonColors(containerColor = MedicalGreen),
                enabled = (amount.toIntOrNull() ?: 0) > 0 && (amount.toIntOrNull() ?: 0) <= totalBalance && bankDetails.isNotEmpty(),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Confirm Withdrawal")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayoutMethodScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel) {
    var accountName by remember { mutableStateOf("") }
    var accountNumber by remember { mutableStateOf("") }
    var ifsc by remember { mutableStateOf("") }
    val token by authViewModel.token.collectAsState(initial = null)
    val user by authViewModel.user.collectAsState(initial = null)

    Scaffold(topBar = { TopAppBar(title = { Text("Payout Settings") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite).padding(24.dp)) {
            Text("Link Bank Account", style = Typography.headlineLarge.copy(fontSize = 18.sp))
            Spacer(modifier = Modifier.height(24.dp))
            OutlinedTextField(value = accountName, onValueChange = { accountName = it }, label = { Text("Account Holder Name") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = accountNumber, onValueChange = { accountNumber = it }, label = { Text("Bank Account Number") }, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(value = ifsc, onValueChange = { ifsc = it }, label = { Text("IFSC Code") }, modifier = Modifier.fillMaxWidth())
            
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { 
                    viewModel.savePayoutMethod(token ?: "", user?.id ?: "", accountName, accountNumber, ifsc)
                    navController.popBackStack() 
                }, 
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text("Save Bank Details")
            }
        }
    }
}

@Composable
fun PayoutRequestedScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().background(PureWhite).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(MedicalGreen.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(60.dp), tint = MedicalGreen)
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Request Submitted!", style = Typography.headlineLarge)
        Text(
            "Your withdrawal request is being processed. Funds will be credited to your linked bank account within 2-3 business days.",
            textAlign = TextAlign.Center,
            color = MedicalGray,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = { navController.navigate(Screen.TherapistDashboard.route) { popUpTo(Screen.TherapistDashboard.route) { inclusive = true } } },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
        ) {
            Text("Back to Dashboard")
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TherapistProfileViewScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel) {
    val user by authViewModel.user.collectAsState(initial = null)
    val therapist by viewModel.currentTherapist.collectAsState()
    
    Scaffold(
        topBar = { TopAppBar(title = { Text("My Profile") }) },
        bottomBar = { TherapistBottomBar(navController, viewModel) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite).padding(24.dp).verticalScroll(rememberScrollState())) {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(MedicalBlueLight), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Person, null, modifier = Modifier.size(60.dp), tint = MedicalBlue)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = therapist?.name ?: user?.name ?: "Dr. Specialist", style = Typography.headlineLarge)
                        if (therapist?.isVerified == true) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                Icons.Default.CheckCircle,
                                contentDescription = "Verified",
                                tint = MedicalBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Text(text = therapist?.specialty ?: "Physiotherapist", color = MedicalBlue, style = Typography.titleMedium)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            SectionHeader(title = "Professional Info")
            ProfileInfoRow(label = "Experience", value = "${therapist?.experience ?: 0}+ Years")
            ProfileInfoRow(label = "License", value = "PT-882910")
            ProfileInfoRow(label = "Specialty", value = therapist?.specialty ?: "General")
            
            Spacer(modifier = Modifier.height(24.dp))
            SectionHeader(title = "Location")
            ProfileInfoRow(label = "City", value = therapist?.city ?: "Not Set")
            ProfileInfoRow(label = "Area", value = therapist?.area ?: "Not Set")
            ProfileInfoRow(label = "Hospital", value = therapist?.hospital ?: "Not Set")
            
            Spacer(modifier = Modifier.height(32.dp))
            Button(
                onClick = { navController.navigate(Screen.TherapistProfileSetup.route) },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Edit Profile Details")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TherapistSettingsScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel) {
    val scope = rememberCoroutineScope()
    var notificationsEnabled by remember { mutableStateOf(true) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Settings") }) },
        bottomBar = { TherapistBottomBar(navController, viewModel) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite).padding(24.dp).verticalScroll(rememberScrollState())) {
            Text("PROFILE", style = Typography.labelSmall.copy(color = MedicalGray, letterSpacing = 1.1.sp), modifier = Modifier.padding(bottom = 8.dp))
            SettingsItem(icon = Icons.Default.Edit, title = "Update Profile") { navController.navigate(Screen.TherapistProfileSetup.route) }
            SettingsItem(icon = Icons.Default.Payments, title = "Payout Settings") { navController.navigate(Screen.PayoutMethod.route) }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("APP PREFERENCES", style = Typography.labelSmall.copy(color = MedicalGray, letterSpacing = 1.1.sp), modifier = Modifier.padding(bottom = 8.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Notifications, null, tint = MedicalBlue)
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = "Push Notifications", style = Typography.bodyLarge)
                Spacer(modifier = Modifier.weight(1f))
                Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
            }

            SettingsItem(icon = Icons.Default.Security, title = "Security & Password") { navController.navigate(Screen.ForgotPassword.route) }
            
            Spacer(modifier = Modifier.height(16.dp))
            Text("ABOUT", style = Typography.labelSmall.copy(color = MedicalGray, letterSpacing = 1.1.sp), modifier = Modifier.padding(bottom = 8.dp))
            SettingsItem(icon = Icons.Default.Policy, title = "Privacy Policy") { navController.navigate(Screen.PrivacyPolicy.route) }
            SettingsItem(icon = Icons.Default.Description, title = "Terms & Conditions") { navController.navigate(Screen.TermsOfService.route) }
            
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color.Transparent
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "PhysioTrack AI v1.0.4", style = Typography.labelSmall.copy(color = MedicalGrayLight))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = { 
                    scope.launch { 
                        authViewModel.logout()
                        navController.navigate(Screen.UserSelection.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Logout", color = Color.Red)
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(text = title, style = Typography.titleLarge.copy(fontSize = 18.sp), modifier = Modifier.padding(vertical = 12.dp))
}

@Composable
fun ProfileInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = MedicalGray)
        Text(text = value, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun SettingsItem(icon: ImageVector, title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = MedicalBlue)
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, style = Typography.bodyLarge)
        Spacer(modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, null, tint = MedicalGrayLight)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TherapistNotificationsScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel? = null) {
    val notifications by viewModel.notifications.collectAsState(initial = emptyList())
    val pendingBookings by viewModel.pendingBookings.collectAsState(initial = emptyList())
    val acceptedBookings by viewModel.acceptedBookings.collectAsState(initial = emptyList())
    
    val token by authViewModel?.token?.collectAsState(initial = null) ?: remember { mutableStateOf(null) }
    val currentUser by authViewModel?.user?.collectAsState(initial = null) ?: remember { mutableStateOf(null) }
    val therapist by viewModel.currentTherapist.collectAsState()
    
    var selectedTab by remember { mutableStateOf(0) } // 0: All, 1: Unread
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Start polling if not already active to ensure fresh notifications
    LaunchedEffect(token, currentUser) {
        if (token != null && currentUser != null) {
            // Always use currentUser.id (Registration ID from token) — not therapist?.id
            viewModel.startPolling(token!!, currentUser!!.id, currentUser!!.id)
            // Auto-clear notification badge when viewing this screen
            viewModel.clearNewRequests()
        }
    }

    // Filter logic
    val filteredNotifications = if (selectedTab == 0) notifications else notifications.filter { !it.isRead }
    val filteredPending = if (selectedTab == 0) pendingBookings else pendingBookings // Pending requests are always important

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { 
            Column(modifier = Modifier.background(PureWhite)) {
                TopAppBar(
                    title = { Text("New Requests", fontWeight = FontWeight.Bold, fontSize = 20.sp) }, 
                    navigationIcon = { 
                        IconButton(onClick = { navController.popBackStack() }) { 
                            Icon(Icons.Default.ArrowBack, null) 
                        } 
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
                )
            }
        }
    ) { padding ->
        // CRITICAL BUG FIX: Check both bookings AND notifications for content
        val hasContent = pendingBookings.isNotEmpty() || notifications.isNotEmpty()
        
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite)) {
            if (!hasContent) {
                // Modern Empty State
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .background(MedicalBlue.copy(alpha = 0.05f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .background(MedicalBlue.copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                modifier = Modifier.size(50.dp),
                                shape = CircleShape,
                                color = MedicalBlue
                            ) {
                                Icon(
                                    Icons.Default.Check, 
                                    null, 
                                    tint = PureWhite, 
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        "No notifications yet", 
                        style = Typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontSize = 28.sp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Booking requests will appear here",
                        style = Typography.bodyLarge.copy(color = MedicalGray, textAlign = TextAlign.Center),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    // Section 1: Pending Requests (Always prioritize in notifications)
                    if (pendingBookings.isNotEmpty()) {
                        item {
                            Text(
                                "Pending Requests",
                                style = Typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        items(pendingBookings) { booking ->
                            RequestCardNotification(
                                booking = booking,
                                onAccept = { viewModel.acceptBooking(token ?: "", booking.id) },
                                onDecline = { viewModel.rejectBooking(token ?: "", booking.id) },
                                onClick = { navController.navigate("patient_info/${booking.id}") }
                            )
                        }
                    }

                    // Section 2: General Notifications (Recent Updates)
                    // Filter: Hide notifications that look like they are for patients
                    val therapistNotifications = notifications.filter { 
                        !it.title.contains("Your booking with", ignoreCase = true) &&
                        !it.title.contains("Therapist is En Route", ignoreCase = true) &&
                        !it.message.contains("Your booking", ignoreCase = true)
                    }

                    if (therapistNotifications.isNotEmpty()) {
                        item {
                            Text(
                                "Recent Updates",
                                style = Typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        items(therapistNotifications) { notification ->
                            NotificationItem(
                                notification = notification,
                                onClick = { 
                                    if (!notification.isRead) {
                                        viewModel.markNotificationAsRead(token ?: "", notification.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RequestCardNotification(booking: BookingEntity, onAccept: () -> Unit, onDecline: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            // Header Section
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE3F2FD)), 
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Person, 
                        null, 
                        tint = Color(0xFF2196F3),
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        booking.userName, 
                        style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    )
                    Text(
                        "${booking.date}, ${booking.time} • ₹${booking.price}", 
                        style = Typography.bodyMedium.copy(color = MedicalGray)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Treatment Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Healing, null, tint = MedicalGray, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    booking.treatment, 
                    style = Typography.bodyMedium.copy(color = MedicalGray, fontWeight = FontWeight.Medium)
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Action Buttons
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onAccept,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                ) {
                    Text("Accept", style = Typography.titleMedium.copy(color = PureWhite, fontWeight = FontWeight.Bold))
                }
                OutlinedButton(
                    onClick = onDecline,
                    modifier = Modifier.weight(1f).height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, MedicalGrayLight)
                ) {
                    Text("Reject", style = Typography.titleMedium.copy(color = Color(0xFFE74C3C), fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}

@Composable
fun NotificationItem(notification: NotificationEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (notification.isRead) PureWhite else Color(0xFFF0F7FF)
        ),
        border = if (notification.isRead) BorderStroke(1.dp, MedicalGrayLight.copy(alpha = 0.5f)) else null
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (notification.isRead) MedicalGrayLight.copy(alpha = 0.3f) else MedicalBlue.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (notification.title.contains("Booking", ignoreCase = true)) Icons.Default.CalendarToday else Icons.Default.Notifications,
                    contentDescription = null,
                    tint = if (notification.isRead) MedicalGray else MedicalBlue,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notification.title,
                    style = Typography.titleMedium.copy(
                        fontWeight = if (notification.isRead) FontWeight.Medium else FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = notification.message,
                    style = Typography.bodyMedium.copy(color = MedicalGray, fontSize = 14.sp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Just now", // In a real app, format the timestamp
                    style = Typography.labelSmall.copy(color = MedicalGray.copy(alpha = 0.7f))
                )
            }
            if (!notification.isRead) {
                Box(
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(MedicalBlue)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestCardCompact(booking: BookingEntity, onAccept: () -> Unit, onDecline: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(MedicalBlueLight), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Person, null, tint = MedicalBlue, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = booking.userName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(text = "${booking.time} • ${booking.treatment}", color = MedicalGray, fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onDecline,
                        modifier = Modifier.size(32.dp).background(Color.Red.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, null, tint = Color.Red, modifier = Modifier.size(16.dp))
                    }
                    IconButton(
                        onClick = onAccept,
                        modifier = Modifier.size(32.dp).background(MedicalGreen.copy(alpha = 0.1f), CircleShape)
                    ) {
                        Icon(Icons.Default.Check, null, tint = MedicalGreen, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

