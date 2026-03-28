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
import com.simats.physiotherapist.ui.viewmodels.PatientViewModel
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientProfileScreen(navController: NavController, viewModel: PatientViewModel, authViewModel: AuthViewModel) {
    val user by viewModel.user.collectAsState(initial = null)
    val token by authViewModel.token.collectAsState(initial = null)
    val bookingCount by viewModel.bookingCount.collectAsState(initial = 0)
    val reportCount by viewModel.reportCount.collectAsState(initial = 0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Profile", color = MedicalBlack, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Settings.route) }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = MedicalBlue)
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
                .verticalScroll(rememberScrollState())
        ) {
            // Profile Header
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PureWhite,
                shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp),
                shadowElevation = 2.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box {
                        Surface(
                            modifier = Modifier.size(100.dp),
                            shape = CircleShape,
                            color = MedicalBlueLight
                        ) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.padding(20.dp),
                                tint = MedicalBlue
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(32.dp)
                                .clickable { navController.navigate(Screen.EditProfile.route) },
                            shape = CircleShape,
                            color = MedicalBlue,
                            border = BorderStroke(2.dp, PureWhite)
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.padding(6.dp),
                                tint = PureWhite
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = user?.name ?: "User", style = Typography.headlineMedium.copy(fontWeight = FontWeight.Bold))
                        if (user?.isPremium == true) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = MedicalBlue.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, MedicalBlue)
                            ) {
                                Text(
                                    text = "PREMIUM",
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = Typography.labelSmall.copy(color = MedicalBlue, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                    Text(text = user?.email ?: "", style = Typography.bodyLarge.copy(color = MedicalGray))
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileStatItem("Bookings", bookingCount.toString())
                        ProfileStatItem("Reports", reportCount.toString().padStart(2, '0'))
                        ProfileStatItem("Health", "98%")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SettingsSectionHeader("QUICK ACCESS")
            SettingsMenuItem("My Appointments", Icons.Default.CalendarToday) { navController.navigate(Screen.MyAppointments.route) }
            SettingsMenuItem("Medical Records", Icons.Default.MedicalInformation) { navController.navigate(Screen.UploadReports.route) }
            SettingsMenuItem("Health Metrics", Icons.Default.BarChart) { navController.navigate(Screen.HealthMetrics.route) }
            SettingsMenuItem("Manage Addresses", Icons.Default.LocationOn) { navController.navigate(Screen.ManageAddress.route) }

            Spacer(modifier = Modifier.height(24.dp))
            SettingsSectionHeader("ACCOUNT ACTIONS")
            
            var showLogoutDialog by remember { mutableStateOf(false) }
            var showDeleteDialog by remember { mutableStateOf(false) }

            SettingsMenuItem("Logout", Icons.Default.Logout) { showLogoutDialog = true }
            SettingsMenuItem("Delete Account", Icons.Default.DeleteForever) { showDeleteDialog = true }

            if (showLogoutDialog) {
                AlertDialog(
                    onDismissRequest = { showLogoutDialog = false },
                    title = { Text("Logout") },
                    text = { Text("Are you sure you want to logout? You will need to login again to access your account.") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.logout {
                                authViewModel.logout()
                                navController.navigate(Screen.UserSelection.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }) { Text("Logout", color = Color.Red) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
                    }
                )
            }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete Account") },
                    text = { Text("This action is permanent and cannot be undone. All your health records and booking history will be deleted. Are you sure?") },
                    confirmButton = {
                        TextButton(onClick = {
                            val tokenValue = authViewModel.token.value ?: ""
                            viewModel.deleteAccount(tokenValue) {
                                authViewModel.logout()
                                navController.navigate(Screen.UserSelection.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }) { Text("Delete", color = Color.Red) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
                    }
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun ProfileStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = Typography.titleLarge.copy(color = MedicalBlue, fontWeight = FontWeight.ExtraBold))
        Text(text = label, style = Typography.labelSmall.copy(color = MedicalGray))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController, viewModel: PatientViewModel, authViewModel: AuthViewModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", color = MedicalBlack) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                .verticalScroll(rememberScrollState())
        ) {
            // App Configuration
            SettingsSectionHeader("APP PREFERENCES")
            SettingsMenuItem("Notifications", Icons.Default.Notifications) { navController.navigate(Screen.NotificationSettings.route) }
            SettingsMenuItem("Security & Password", Icons.Default.Security) { navController.navigate(Screen.ForgotPassword.route) }

            // About & Legal
            SettingsSectionHeader("ABOUT")
            SettingsMenuItem("Privacy Policy", Icons.Default.Policy) { navController.navigate(Screen.PrivacyPolicy.route) }
            SettingsMenuItem("Terms of Service", Icons.Default.Description) { navController.navigate(Screen.TermsOfService.route) }
            
            Spacer(modifier = Modifier.height(16.dp))
            var showDeleteDialog by remember { mutableStateOf(false) }

            SettingsMenuItem("Delete Account", Icons.Default.DeleteForever) { showDeleteDialog = true }

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    title = { Text("Delete Account") },
                    text = { Text("This action is permanent and cannot be undone. All your data will be wiped. Are you sure?") },
                    confirmButton = {
                        TextButton(onClick = {
                            val tokenValue = authViewModel.token.value ?: ""
                            viewModel.deleteAccount(tokenValue) {
                                authViewModel.logout()
                                navController.navigate(Screen.UserSelection.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }) { Text("Delete", color = Color.Red) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel") }
                    }
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                color = Color.Transparent
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "PhysioTrack AI v1.0.4", style = Typography.labelSmall.copy(color = MedicalGrayLight))
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
            
            var showLogoutDialog by remember { mutableStateOf(false) }
            
            TextButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
            ) {
                Text("Logout", color = Color.Red, fontWeight = FontWeight.Bold)
            }

            if (showLogoutDialog) {
                AlertDialog(
                    onDismissRequest = { showLogoutDialog = false },
                    title = { Text("Logout") },
                    text = { Text("Are you sure you want to logout?") },
                    confirmButton = {
                        TextButton(onClick = {
                            viewModel.logout {
                                authViewModel.logout()
                                navController.navigate(Screen.UserSelection.route) {
                                    popUpTo(0) { inclusive = true }
                                }
                            }
                        }) { Text("Logout", color = Color.Red) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutDialog = false }) { Text("Cancel") }
                    }
                )
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 8.dp),
        style = Typography.labelSmall.copy(color = MedicalGray, letterSpacing = 1.1.sp)
    )
}

@Composable
fun SettingsMenuItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        color = PureWhite
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(MedicalBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = label, style = Typography.titleLarge.copy(fontSize = 16.sp, color = MedicalBlack))
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MedicalGrayLight, modifier = Modifier.size(20.dp))
        }
    }
    HorizontalDivider(color = OffWhite, thickness = 1.dp, modifier = Modifier.padding(start = 80.dp))
}

@Composable
fun SettingsMenuItemWithValue(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        color = PureWhite
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(MedicalBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = label, style = Typography.titleLarge.copy(fontSize = 16.sp, color = MedicalBlack))
                Text(text = value, style = Typography.bodySmall.copy(color = MedicalGray))
            }
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MedicalGrayLight, modifier = Modifier.size(20.dp))
        }
    }
    HorizontalDivider(color = OffWhite, thickness = 1.dp, modifier = Modifier.padding(start = 80.dp))
}
