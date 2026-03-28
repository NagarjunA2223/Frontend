package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.viewmodels.SupportViewModel
import com.simats.physiotherapist.ui.viewmodels.PatientViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(navController: NavController, viewModel: PatientViewModel, authViewModel: com.simats.physiotherapist.ui.viewmodels.AuthViewModel) {
    val user by viewModel.user.collectAsState(initial = null)
    val token by authViewModel.token.collectAsState(initial = null)
    val isLoading by viewModel.isLoading.collectAsState(initial = false)
    
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }

    LaunchedEffect(user) {
        user?.let {
            name = it.name
            email = it.email
            phone = it.phoneNumber
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { 
            TopAppBar(
                title = { Text("Edit Profile") }, 
                navigationIcon = { 
                    IconButton(onClick = { navController.popBackStack() }) { 
                        Icon(Icons.Default.ArrowBack, null) 
                    } 
                } 
            ) 
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(PureWhite)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                enabled = false // Usually email isn't editable for security
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.CenterHorizontally))
            } else {
                Button(
                    onClick = {
                        token?.let { t ->
                            user?.let { u ->
                                val updatedUser = u.copy(name = name, phoneNumber = phone)
                                viewModel.updateProfile(t, updatedUser) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Profile updated successfully")
                                        navController.popBackStack()
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                ) {
                    Text("Save Changes", color = PureWhite, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageAddressScreen(navController: NavController, viewModel: PatientViewModel) {
    val addresses by viewModel.addresses.collectAsState(initial = emptyList<com.simats.physiotherapist.data.models.AddressEntity>())

    Scaffold(
        topBar = { TopAppBar(title = { Text("Manage Addresses") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) },
        floatingActionButton = { 
            FloatingActionButton(onClick = { navController.navigate(Screen.LocationPicker.route) }, containerColor = MedicalBlue, contentColor = PureWhite) { 
                Icon(Icons.Default.Add, null) 
            } 
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite).padding(16.dp)) {
            if (addresses.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No addresses saved", color = MedicalGray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(addresses) { address ->
                        AddressCard(address.label, address.addressLine)
                    }
                }
            }
        }
    }
}

@Composable
fun AddressCard(type: String, address: String) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = PureWhite)) {
        Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Home, null, tint = MedicalBlue)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = type, style = Typography.titleLarge.copy(fontSize = 17.sp))
                Text(text = address, style = Typography.bodyLarge.copy(fontSize = 13.sp, color = MedicalGray))
            }
            IconButton(onClick = {}) { Icon(Icons.Default.Edit, null, tint = MedicalGrayLight) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(navController: NavController, viewModel: PatientViewModel) {
    val appointmentReminders by viewModel.appointmentReminders.collectAsState()
    val massageTechniques by viewModel.massageTechniques.collectAsState()
    val offersDiscounts by viewModel.offersDiscounts.collectAsState()

    Scaffold(topBar = { TopAppBar(title = { Text("Notifications") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite)) {
            SwitchItem("Appointment Reminders", appointmentReminders) { viewModel.updateAppointmentReminders(it) }
            SwitchItem("New Massage Techniques", massageTechniques) { viewModel.updateMassageTechniques(it) }
            SwitchItem("Offers & Discounts", offersDiscounts) { viewModel.updateOffersDiscounts(it) }
        }
    }
}

@Composable
fun SwitchItem(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text = label, modifier = Modifier.weight(1f), style = Typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange, colors = SwitchDefaults.colors(checkedThumbColor = MedicalBlue))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpCenterScreen(navController: NavController, viewModel: SupportViewModel) {
    Scaffold(topBar = { TopAppBar(title = { Text("Help & Support") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite)) {
            Surface(modifier = Modifier.fillMaxWidth().clickable { navController.navigate(Screen.FAQs.route) }) {
                 Row(modifier = Modifier.padding(24.dp)) {
                      Icon(Icons.Default.QuestionAnswer, null, tint = MedicalBlue)
                      Spacer(modifier = Modifier.width(16.dp))
                      Text("Frequently Asked Questions")
                 }
            }

            Surface(modifier = Modifier.fillMaxWidth().clickable { navController.navigate(Screen.PrivacyPolicy.route) }) {
                 Row(modifier = Modifier.padding(24.dp)) {
                      Icon(Icons.Default.Policy, null, tint = MedicalBlue)
                      Spacer(modifier = Modifier.width(16.dp))
                      Text("Privacy Policy")
                 }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FAQsScreen(navController: NavController, viewModel: SupportViewModel) {
    val faqs by viewModel.faqs.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.refreshFaqs()
    }

    Scaffold(topBar = { TopAppBar(title = { Text("FAQs") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite).verticalScroll(rememberScrollState()).padding(24.dp)) {
            Text("General Questions", style = Typography.headlineLarge.copy(fontSize = 20.sp))
            Spacer(modifier = Modifier.height(16.dp))
            
            if (faqs.isEmpty()) {
                FAQItem("How do I book a therapist?", "You can book by choosing a category from the home screen.")
                FAQItem("Can I cancel my booking?", "Yes, you can cancel up to 2 hours before the appointment.")
            } else {
                faqs.forEach { faq ->
                    FAQItem(faq.question, faq.answer)
                }
            }
        }
    }
}

@Composable
fun FAQItem(q: String, a: String) {
    Column(modifier = Modifier.padding(vertical = 12.dp)) {
        Text(text = q, style = Typography.titleLarge.copy(fontSize = 16.sp, color = MedicalBlack))
        Text(text = a, style = Typography.bodyLarge.copy(color = MedicalGray, fontSize = 14.sp), modifier = Modifier.padding(top = 4.dp))
    }
}


@Composable
fun MapViewScreen(navController: NavController, viewModel: PatientViewModel) {
    Box(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.fillMaxSize().background(MedicalBlueLight.copy(alpha = 0.3f))) {
            Icon(Icons.Default.Map, null, modifier = Modifier.fillMaxSize().padding(100.dp), tint = MedicalBlue.copy(alpha = 0.2f))
        }
        
        IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.padding(24.dp).clip(CircleShape).background(PureWhite)) {
            Icon(Icons.Default.ArrowBack, null)
        }
        
        Card(
            modifier = Modifier.align(Alignment.BottomCenter).padding(24.dp).fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Search near your location", style = Typography.titleLarge)
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { navController.navigate(Screen.TherapistList.route) }, modifier = Modifier.fillMaxWidth()) {
                    Text("View 4 Therapists nearby")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyPolicyScreen(navController: NavController) {
    Scaffold(topBar = { TopAppBar(title = { Text("Privacy Policy") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite).verticalScroll(rememberScrollState()).padding(24.dp)) {
            Text("Data Security", style = Typography.headlineLarge.copy(fontSize = 20.sp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "We take your health data seriously and use industry-standard encryption to protect your medical records and personal information...", style = Typography.bodyLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Your content is stored securely and never shared with third parties without your explicit consent.", style = Typography.bodyLarge)
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RefundPolicyScreen(navController: NavController) {
    Scaffold(topBar = { TopAppBar(title = { Text("Refund Policy") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite).verticalScroll(rememberScrollState()).padding(24.dp)) {
            Text("Cancellation & Refunds", style = Typography.headlineLarge.copy(fontSize = 20.sp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "1. Full refund if cancelled 4 hours before session.\n2. 50% refund if cancelled within 2-4 hours.\n3. No refund for last-minute cancellations.", style = Typography.bodyLarge)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportTicketScreen(navController: NavController, viewModel: SupportViewModel, authViewModel: AuthViewModel) {
    val tickets by viewModel.tickets.collectAsState(initial = emptyList())
    val token by authViewModel.token.collectAsState(initial = null)
    val user by authViewModel.user.collectAsState(initial = null)

    LaunchedEffect(token, user) {
        val t = token
        val u = user
        if (t != null && u != null) {
            viewModel.refreshTickets(t, u.id)
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Support Tickets") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) },

    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite).padding(16.dp)) {
            if (tickets.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No tickets found", color = MedicalGray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    items(tickets) { ticket ->
                        Card(modifier = Modifier.fillMaxWidth().clickable { /* Handle detail view */ }, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = PureWhite)) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(color = if (ticket.status == "RESOLVED") MedicalGreen.copy(alpha = 0.1f) else MedicalBlue.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                                        Text(ticket.status, color = if (ticket.status == "RESOLVED") MedicalGreen else MedicalBlue, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.weight(1f))
                                    // Use part of string or format date
                                    Text(ticket.lastUpdated.toString(), color = MedicalGray, fontSize = 12.sp)
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(ticket.subject, style = Typography.titleLarge)
                                Text(ticket.description, color = MedicalGray, modifier = Modifier.padding(top = 8.dp), maxLines = 2, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(navController: NavController, viewModel: PatientViewModel, authViewModel: AuthViewModel) {
    val notifications by viewModel.notifications.collectAsState(initial = emptyList())
    val token by authViewModel.token.collectAsState(initial = null)
    var selectedTab by remember { mutableStateOf(0) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    // Filter notifications based on tab
    val filteredNotifications = if (selectedTab == 0) notifications else notifications.filter { !it.isRead }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = { 
            Column(modifier = Modifier.background(PureWhite)) {
                TopAppBar(
                    title = { Text("Notifications", fontWeight = FontWeight.Bold, fontSize = 24.sp) }, 
                    navigationIcon = { 
                        IconButton(onClick = { navController.popBackStack() }) { 
                            Icon(Icons.Default.ArrowBack, null) 
                        } 
                    },
                    actions = {
                        IconButton(onClick = { /* Settings */ }) { Icon(Icons.Default.Settings, null, tint = MedicalGray) }
                        IconButton(onClick = { /* Search */ }) { Icon(Icons.Default.Search, null, tint = MedicalGray) }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = PureWhite)
                )
                
                // Tabs
                Surface(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = OffWhite
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        TabHeaderItem("All", selectedTab == 0, modifier = Modifier.weight(1f)) { selectedTab = 0 }
                        TabHeaderItem("Unread", selectedTab == 1, modifier = Modifier.weight(1f)) { selectedTab = 1 }
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite)) {
            if (filteredNotifications.isEmpty()) {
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
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(filteredNotifications) { notification ->
                        NotificationListItem(
                            title = notification.title, 
                            message = notification.message,
                            isRead = notification.isRead,
                            onClick = {
                                viewModel.markNotificationAsRead(token ?: "", notification.id)
                            }
                        )
                        HorizontalDivider(color = OffWhite, modifier = Modifier.padding(horizontal = 24.dp))
                    }
                }
            }
            
            // Error Snackbar demonstration (auto-triggered if error occurs in real app)
            // For now, we'll just implement the host.
        }
    }
    
    // Simulate the 404 error snackbar if notifications are empty for demo purposes (as in the image)
    LaunchedEffect(filteredNotifications) {
        if (filteredNotifications.isEmpty()) {
            // scope.launch { snackbarHostState.showSnackbar("Failed to fetch notifications: 404") }
        }
    }
}

@Composable
fun TabHeaderItem(label: String, isSelected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = if (isSelected) PureWhite else Color.Transparent,
        shadowElevation = if (isSelected) 2.dp else 0.dp
    ) {
        Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Text(
                label, 
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) MedicalBlack else MedicalGray
            )
        }
    }
}

@Composable
fun NotificationListItem(title: String, message: String, isRead: Boolean = true, onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(24.dp), 
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (isRead) MedicalBlueLight else MedicalBlue.copy(alpha = 0.1f)), 
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isRead) Icons.Default.NotificationsNone else Icons.Default.NotificationsActive, 
                null, 
                tint = MedicalBlue
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                title, 
                style = Typography.titleLarge.copy(
                    fontSize = 15.sp,
                    fontWeight = if (isRead) FontWeight.Normal else FontWeight.Bold
                )
            )
            Text(
                message, 
                color = if (isRead) MedicalGray else MedicalBlack, 
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!isRead) {
            Box(modifier = Modifier.size(8.dp).background(MedicalBlue, CircleShape))
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectLocationScreen(navController: NavController, viewModel: PatientViewModel, authViewModel: AuthViewModel) {
    val searchQuery by viewModel.locationSearchQuery.collectAsState(initial = "")
    val locations by viewModel.filteredLocations.collectAsState(initial = emptyList())

    LaunchedEffect(Unit) {
        viewModel.fetchLocations()
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Select Location", color = MedicalBlack) },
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
                .background(PureWhite)
        ) {
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.updateLocationSearchQuery(it) },
                placeholder = { Text("Search area, street, or city (Delhi, Mumbai...)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MedicalGray) },
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = OffWhite,
                    focusedContainerColor = OffWhite,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = MedicalBlue
                )
            )

            // Current Location Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { 
                        // Simulate location selection
                        navController.popBackStack() 
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MyLocation, contentDescription = null, tint = MedicalBlue)
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Use Current Location", style = Typography.titleLarge.copy(fontSize = 16.sp, color = MedicalBlue))
                    Text("Sector 4, Main Road, Chennai", style = Typography.bodyLarge.copy(fontSize = 12.sp, color = MedicalGray))
                }
            }

            HorizontalDivider(color = OffWhite, thickness = 8.dp)

            Text(
                text = if (searchQuery.isEmpty()) "MAJOR CITIES & AREAS" else "SEARCH RESULTS",
                modifier = Modifier.padding(16.dp),
                style = Typography.labelSmall.copy(color = MedicalGray, letterSpacing = 1.sp)
            )

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(locations) { location ->
                    AddressItem(
                        title = location.area,
                        address = "${location.city}, ${location.state}",
                        icon = if (location.is_major_city) Icons.Default.LocationCity else Icons.Default.LocationOn
                    ) {
                        viewModel.updateLocation("${location.area}, ${location.city}")
                        navController.popBackStack()
                    }
                    HorizontalDivider(color = OffWhite, modifier = Modifier.padding(horizontal = 56.dp))
                }
                
                if (locations.isEmpty() && searchQuery.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("No locations found", color = MedicalGray)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddressItem(title: String, address: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MedicalGray)
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(title, style = Typography.titleLarge.copy(fontSize = 16.sp, color = MedicalBlack))
            Text(address, style = Typography.bodyLarge.copy(fontSize = 13.sp, color = MedicalGray))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermsOfServiceScreen(navController: NavController) {
    Scaffold(topBar = { TopAppBar(title = { Text("Terms of Service") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite).verticalScroll(rememberScrollState()).padding(24.dp)) {
            Text("User Agreement", style = Typography.headlineLarge.copy(fontSize = 20.sp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "By using PhysioTrack AI, you agree to our terms and conditions. We provide a platform connecting patients with professional therapists. Please use our services responsibly and follow all health guidelines.", style = Typography.bodyLarge)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Our AI symptoms checker is for informational purposes only and not a substitute for professional medical advice.", style = Typography.bodyLarge)
        }
    }
}
