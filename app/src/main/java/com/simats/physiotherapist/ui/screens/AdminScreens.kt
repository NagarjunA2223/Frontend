package com.simats.physiotherapist.ui.screens

import kotlinx.coroutines.launch

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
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
import com.simats.physiotherapist.ui.viewmodels.AdminViewModel
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel
import com.simats.physiotherapist.data.models.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(navController: NavController, viewModel: AdminViewModel, authViewModel: AuthViewModel) {
    val stats by viewModel.stats.collectAsState(initial = null)
    val token by authViewModel.token.collectAsState(initial = null)
    val isLoading by viewModel.isLoading.collectAsState(initial = false)

    LaunchedEffect(Unit) {
        token?.let { viewModel.refreshData(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Console", color = MedicalBlack, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { 
                        authViewModel.logout()
                        navController.navigate(Screen.UserSelection.route) { popUpTo(0) }
                    }) {
                        Icon(Icons.Default.Logout, contentDescription = "Logout", tint = Color.Red)
                    }
                }
            )
        },
        bottomBar = { AdminBottomBar(navController) }
    ) { padding ->
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MedicalBlue)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(OffWhite)
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                Text(text = "Platform Overview", style = Typography.headlineLarge.copy(fontSize = 24.sp))
                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatCard(
                        title = "Total Revenue", 
                        value = "₹${stats?.totalRevenue ?: 0}", 
                        icon = Icons.Default.Payments, 
                        color = MedicalGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Active Users", 
                        value = "${stats?.activeTherapists ?: 0}", 
                        icon = Icons.Default.People, 
                        color = MedicalBlue,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    StatCard(
                        title = "Bookings", 
                        value = "${stats?.totalBookings ?: 0}", 
                        icon = Icons.Default.EventAvailable, 
                        color = MedicalOrange,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Pending", 
                        value = "${stats?.pendingVerifications ?: 0}", 
                        icon = Icons.Default.PendingActions, 
                        color = MedicalPurple,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Text(text = "Quick Actions", style = Typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))

                AdminActionRow(
                    title = "Manage Therapists", 
                    subtitle = "Verify and approve doctor applications", 
                    icon = Icons.Default.MedicalServices,
                    onClick = { navController.navigate(Screen.AdminTherapists.route) }
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                AdminActionRow(
                    title = "Platform Bookings", 
                    subtitle = "Monitor all live and past sessions", 
                    icon = Icons.Default.History,
                    onClick = { navController.navigate(Screen.AdminBookings.route) }
                )
            }
        }
    }
}

@Composable
fun AdminActionRow(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(MedicalBlueLight), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MedicalBlue)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = Typography.titleMedium)
                Text(subtitle, style = Typography.bodySmall, color = MedicalGray)
            }
            Icon(Icons.Default.ChevronRight, null, tint = MedicalGray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTherapistsScreen(navController: NavController, viewModel: AdminViewModel, authViewModel: AuthViewModel) {
    val therapists by viewModel.therapists.collectAsState(initial = emptyList())
    val token by authViewModel.token.collectAsState(initial = null)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Approve Doctors") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite).padding(16.dp)) {
            items(therapists) { therapist ->
                Card(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite)
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(MedicalBlueLight), contentAlignment = Alignment.Center) {
                            Text(therapist.name.take(1), fontWeight = FontWeight.Bold, color = MedicalBlue)
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(therapist.name, style = Typography.titleMedium)
                                if (therapist.isVerified) {
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        Icons.Default.CheckCircle, 
                                        contentDescription = "Verified", 
                                        tint = MedicalBlue, 
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(therapist.specialty, style = Typography.bodySmall)
                        }
                        Switch(
                            checked = therapist.isVerified, 
                            onCheckedChange = { 
                                token?.let { t -> viewModel.verifyTherapist(t, therapist.id, it) }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = MedicalBlue, checkedTrackColor = MedicalBlueLight)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminBookingsScreen(navController: NavController, viewModel: AdminViewModel) {
    val bookings by viewModel.bookings.collectAsState(initial = emptyList())
    var searchQuery by remember { mutableStateOf("") }
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    
    val filteredBookings = bookings.filter { booking ->
        (selectedStatus == null || booking.status == selectedStatus) &&
        (booking.userName.contains(searchQuery, ignoreCase = true) || 
         booking.therapistName.contains(searchQuery, ignoreCase = true))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("System Bookings") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        },
        bottomBar = { AdminBottomBar(navController) }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite)) {
            // Search and Filter Header
            Surface(modifier = Modifier.fillMaxWidth(), color = PureWhite, shadowElevation = 2.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Search by patient or therapist...") },
                        leadingIcon = { Icon(Icons.Default.Search, null) },
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val statuses = listOf("PENDING", "ACCEPTED", "APPROVED", "IN_PROGRESS", "COMPLETED", "CANCELLED")
                        item {
                            FilterChip(
                                selected = selectedStatus == null,
                                onClick = { selectedStatus = null },
                                label = { Text("All") }
                            )
                        }
                        items(statuses) { status ->
                            FilterChip(
                                selected = selectedStatus == status,
                                onClick = { selectedStatus = status },
                                label = { Text(status) }
                            )
                        }
                    }
                }
            }

            if (filteredBookings.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No matching bookings found.", color = MedicalGray)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
                    items(filteredBookings) { booking ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = PureWhite)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StatusBadge(booking.status)
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(text = "₹${booking.price}", fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(text = "Patient: ${booking.userName}", style = Typography.titleMedium)
                                Text(text = "Therapist: ${booking.therapistName}", style = Typography.bodySmall)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Schedule, null, modifier = Modifier.size(14.dp), tint = MedicalGray)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(text = "${booking.date} at ${booking.time}", style = Typography.bodySmall, color = MedicalGray)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatCard(title: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(color.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(title, style = Typography.labelSmall, color = MedicalGray)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(value, style = Typography.headlineLarge.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MedicalBlack))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSettingsScreen(navController: NavController, viewModel: AdminViewModel, authViewModel: AuthViewModel) {
    val settings by viewModel.systemSettings.collectAsState(initial = emptyList())
    val token by authViewModel.token.collectAsState(initial = null)
    
    var broadcastTitle by remember { mutableStateOf("") }
    var broadcastMessage by remember { mutableStateOf("") }
    var isBroadcasting by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("System Settings") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        },
        bottomBar = { AdminBottomBar(navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(OffWhite)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            // Broadcast Section
            Text(text = "Broadcast Notification", style = Typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    OutlinedTextField(
                        value = broadcastTitle,
                        onValueChange = { broadcastTitle = it },
                        label = { Text("Notification Title") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = broadcastMessage,
                        onValueChange = { broadcastMessage = it },
                        label = { Text("Message Content") },
                        modifier = Modifier.fillMaxWidth().height(120.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            token?.let { t ->
                                isBroadcasting = true
                                viewModel.broadcast(t, broadcastTitle, broadcastMessage) { success, msg ->
                                    isBroadcasting = false
                                    if (success) {
                                        broadcastTitle = ""
                                        broadcastMessage = ""
                                    }
                                    scope.launch { snackbarHostState.showSnackbar(msg) }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        enabled = !isBroadcasting && broadcastTitle.isNotBlank() && broadcastMessage.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                    ) {
                        if (isBroadcasting) CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
                        else {
                            Icon(Icons.Default.Send, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Broadcast to All Users")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Platform Fees / Configurations
            Text(text = "Platform Configurations", style = Typography.titleLarge)
            Spacer(modifier = Modifier.height(16.dp))
            if (settings.isEmpty()) {
                Text("No configurations found.", color = MedicalGray)
            } else {
                settings.forEach { setting ->
                    ConfigurationItem(setting) { newValue ->
                        token?.let { t -> viewModel.updateSetting(t, setting.copy(value = newValue)) }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun ConfigurationItem(setting: SystemSettingEntity, onUpdate: (String) -> Unit) {
    var textValue by remember { mutableStateOf(setting.value) }
    
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = setting.key, style = Typography.titleMedium)
            Text(text = setting.description, style = Typography.bodySmall, color = MedicalGray)
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = textValue,
                    onValueChange = { textValue = it },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(12.dp))
                IconButton(
                    onClick = { onUpdate(textValue) },
                    modifier = Modifier.clip(CircleShape).background(MedicalBlueLight)
                ) {
                    Icon(Icons.Default.Check, null, tint = MedicalBlue)
                }
            }
        }
    }
}

@Composable
fun AdminBottomBar(navController: NavController) {
    val currentRoute = navController.currentBackStackEntry?.destination?.route
    NavigationBar(containerColor = PureWhite) {
        NavigationBarItem(
            selected = currentRoute == Screen.AdminHome.route,
            onClick = { navController.navigate(Screen.AdminHome.route) },
            icon = { Icon(Icons.Default.Dashboard, null) },
            label = { Text("Dashboard") }
        )
        NavigationBarItem(
            selected = currentRoute == Screen.AdminBookings.route,
            onClick = { navController.navigate(Screen.AdminBookings.route) },
            icon = { Icon(Icons.Default.ListAlt, null) },
            label = { Text("All Bookings") }
        )
        NavigationBarItem(
            selected = currentRoute == Screen.AdminSettings.route,
            onClick = { navController.navigate(Screen.AdminSettings.route) },
            icon = { Icon(Icons.Default.Settings, null) },
            label = { Text("Settings") }
        )
    }
}
