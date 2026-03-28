package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.viewmodels.TherapistViewModel
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.data.models.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TherapistDashboardScreen(navController: NavController, viewModel: TherapistViewModel, authViewModel: AuthViewModel) {
    val pendingBookings by viewModel.pendingBookings.collectAsState(initial = emptyList())
    val acceptedBookings by viewModel.acceptedBookings.collectAsState(initial = emptyList())
    val completedBookings by viewModel.completedBookings.collectAsState(initial = emptyList())
    val totalBalance by viewModel.totalBalance.collectAsState(initial = 0)
    val averageRating by viewModel.averageRating.collectAsState(initial = 4.9f)
    val token by authViewModel.token.collectAsState(initial = null)
    val currentUser by authViewModel.user.collectAsState(initial = null)
    val therapist by viewModel.currentTherapist.collectAsState()

    LaunchedEffect(token, currentUser) {
        if (token != null && currentUser != null) {
            // Always use currentUser.id (the Registration ID encoded in the token) as therapistId.
            // Do NOT use therapist?.id here — Therapist.id is the Therapist table PK and is a
            // different sequence from Registration.id, which would load the wrong user's data.
            viewModel.refreshDashboard(token!!, currentUser!!.id, currentUser!!.id)
            viewModel.startPolling(token!!, currentUser!!.id, currentUser!!.id)
        }
    }

    Scaffold(
        bottomBar = { TherapistBottomBar(navController, viewModel) },
        containerColor = OffWhite
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Hello,",
                        style = Typography.bodyLarge.copy(color = MedicalGray, fontSize = 16.sp)
                    )
                    Text(
                        text = "${therapist?.name ?: currentUser?.name ?: "Doctor"}",
                        style = Typography.headlineLarge.copy(fontWeight = FontWeight.Bold, fontSize = 28.sp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MedicalBlueLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(32.dp))
                }
            }

            // Premium Balance Card
            PremiumBalanceCard(
                balance = totalBalance,
                onWithdraw = { navController.navigate(Screen.MyEarnings.route) }
            )

            val ongoingSession = acceptedBookings.find { it.status == "ON_THE_WAY" || it.status == "IN_PROGRESS" }
            
            if (ongoingSession != null) {
                TherapistActiveSessionCard(
                    session = ongoingSession,
                    onComplete = {
                        token?.let { t -> viewModel.completeBooking(t, ongoingSession.id) }
                    },
                    onClick = {
                        navController.navigate("patient_info/${ongoingSession.id}")
                    }
                )
            }

            if (pendingBookings.isNotEmpty()) {
                PendingRequestAlert(
                    count = pendingBookings.size,
                    onClick = { navController.navigate(Screen.BookingRequests.route) }
                )
            }

            // Dynamic Schedule Section
            SectionHeaderWithAction("Today's Schedule") {
                navController.navigate(Screen.Schedule.route)
            }
            TodayScheduleList(acceptedBookings) { booking ->
                navController.navigate("patient_info/${booking.id}")
            }

            // Quick Actions Grid
            Text(
                text = "Quick Actions",
                style = Typography.titleLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)
            )
            QuickActionGrid(navController)

            // Performance Metrics
            PerformanceMetricRow(
                completedSessions = completedBookings.size,
                rating = averageRating
            )

            // Weekly Availability Summary
            WeeklyAvailabilitySection(viewModel)

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun PremiumBalanceCard(balance: Int, onWithdraw: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .height(180.dp)
            .clickable { onWithdraw() },
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(MedicalBlue, Color(0xFF1E3A8A)),
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = "Total Earnings",
                    style = Typography.labelMedium.copy(color = PureWhite.copy(alpha = 0.7f))
                )
                Text(
                    text = "₹$balance",
                    style = Typography.headlineLarge.copy(
                        color = PureWhite,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.TrendingUp, null, tint = MedicalGreen, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+12% from last month", color = MedicalGreen, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun TodayScheduleList(bookings: List<BookingEntity>, onBookingClick: (BookingEntity) -> Unit) {
    if (bookings.isEmpty()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(100.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("No appointments today", color = MedicalGray)
            }
        }
    } else {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(bookings) { booking ->
                SchedulePreviewCard(booking, onBookingClick)
            }
        }
    }
}

@Composable
fun SchedulePreviewCard(booking: BookingEntity, onClick: (BookingEntity) -> Unit) {
    Card(
        modifier = Modifier
            .width(260.dp)
            .height(120.dp)
            .clickable { onClick(booking) },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MedicalBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = booking.time.split(":")[0],
                    style = Typography.titleLarge.copy(color = MedicalBlue, fontWeight = FontWeight.Bold)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = booking.userName, style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                Text(text = booking.treatment, style = Typography.bodySmall.copy(color = MedicalGray))
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AccessTime, null, tint = MedicalGray, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = booking.time, style = Typography.bodySmall.copy(color = MedicalGray))
                }
            }
            StatusBadge(booking.status)
        }
    }
}

@Composable
fun QuickActionGrid(navController: NavController) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            QuickActionButton(
                modifier = Modifier.weight(1f),
                label = "Availability",
                icon = Icons.Default.EventAvailable,
                color = Color(0xFF6366F1)
            ) { navController.navigate(Screen.SetAvailability.route) }
            QuickActionButton(
                modifier = Modifier.weight(1f),
                label = "Requests",
                icon = Icons.Default.NotificationAdd,
                color = Color(0xFFF59E0B)
            ) { navController.navigate(Screen.BookingRequests.route) }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            QuickActionButton(
                modifier = Modifier.weight(1f),
                label = "My Profile",
                icon = Icons.Default.AccountCircle,
                color = Color(0xFF10B981)
            ) { navController.navigate(Screen.TherapistProfileSetup.route) }
            Spacer(modifier = Modifier.weight(1f)) // Keeps the layout balanced
        }
    }
}

@Composable
fun QuickActionButton(modifier: Modifier, label: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = modifier.height(100.dp).clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = label, style = Typography.labelMedium.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
fun PerformanceMetricRow(completedSessions: Int, rating: Float) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MetricItem("Sessions", "$completedSessions", Icons.Default.CheckCircle, MedicalGreen)
            Divider(modifier = Modifier.height(40.dp).width(1.dp), color = OffWhite)
            MetricItem("Rating", String.format("%.1f", rating), Icons.Default.Star, Color(0xFFF59E0B))
            Divider(modifier = Modifier.height(40.dp).width(1.dp), color = OffWhite)
            MetricItem("Rank", if (rating >= 4.5) "Top 5%" else "Professional", Icons.Default.EmojiEvents, MedicalBlue)
        }
    }
}

@Composable
fun MetricItem(label: String, value: String, icon: ImageVector, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = value, style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold))
        }
        Text(text = label, style = Typography.bodySmall.copy(color = MedicalGray))
    }
}

@Composable
fun WeeklyAvailabilitySection(viewModel: TherapistViewModel) {
    val availability by viewModel.availability.collectAsState(initial = emptyList())
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = "Weekly Availability", style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold))
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                days.forEachIndexed { index, day ->
                    val isAvailable = availability.find { it.dayOfWeek == index }?.isAvailable ?: false
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = day, style = Typography.bodySmall.copy(color = MedicalGray))
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(if (isAvailable) MedicalBlue.copy(alpha = 0.1f) else OffWhite),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (isAvailable) Icons.Default.Check else Icons.Default.Close,
                                contentDescription = null,
                                tint = if (isAvailable) MedicalBlue else MedicalGray.copy(alpha = 0.5f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PendingRequestAlert(count: Int, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF7ED)) // Light orange
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFED7AA)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.NotificationAdd, null, tint = Color(0xFFEA580C))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "New Booking Request",
                    style = Typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF9A3412))
                )
                Text(
                    text = "You have $count pending request${if (count > 1) "s" else ""} waiting.",
                    style = Typography.bodySmall.copy(color = Color(0xFFC2410C))
                )
            }
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("View", fontSize = 12.sp, color = PureWhite)
            }
        }
    }
}

@Composable
fun TherapistActiveSessionCard(session: BookingEntity, onComplete: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MedicalGreen.copy(alpha = 0.05f)),
        border = BorderStroke(1.dp, MedicalGreen.copy(alpha = 0.2f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(MedicalGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Timer, null, tint = PureWhite, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Session In Progress", style = Typography.labelMedium.copy(color = MedicalGreen, fontWeight = FontWeight.Bold))
                    Text(session.userName, style = Typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold))
                }
                StatusBadge(session.status)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, null, tint = MedicalGray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(session.address ?: "No address provided", style = Typography.bodyMedium.copy(color = MedicalGray), maxLines = 1)
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Button(
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MedicalGreen)
            ) {
                Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Text("Complete Session", style = Typography.titleMedium.copy(color = PureWhite))
            }
        }
    }
}
