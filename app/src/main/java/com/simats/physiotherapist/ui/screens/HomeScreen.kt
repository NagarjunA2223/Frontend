package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.R
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.models.*
import com.simats.physiotherapist.ui.viewmodels.PatientViewModel
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.simats.physiotherapist.ui.viewmodels.BookingViewModel
import com.simats.physiotherapist.data.models.TherapistEntity
import com.simats.physiotherapist.data.models.BookingEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: PatientViewModel, authViewModel: AuthViewModel, bookingViewModel: BookingViewModel) {
    val user by authViewModel.user.collectAsState(initial = null)
    val token by authViewModel.token.collectAsState(initial = null)
    val selectedLocation by viewModel.selectedLocation.collectAsState(initial = "Current Location")
    val therapists by viewModel.filteredTherapists.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsState()
    val userLocation by viewModel.currentLocation.collectAsState()
    val addresses by viewModel.addresses.collectAsState(initial = emptyList<com.simats.physiotherapist.data.models.AddressEntity>())
    val primaryAddress = addresses.firstOrNull()
    
    // Refresh profile data and start real-time polling on load
    LaunchedEffect(token) {
        token?.let {
            viewModel.refreshProfileData(it)
            val userId = user?.id ?: return@let
            viewModel.startPolling(it, userId)
        }
    }

    val bookings by viewModel.bookings.collectAsState(initial = emptyList())
    val activeSession = remember(bookings) {
        bookings.find { it.status.uppercase() in listOf("ACCEPTED", "ON_THE_WAY", "IN_PROGRESS", "CONFIRMED", "APPROVED") }
    }
    
    Scaffold(
        bottomBar = {
            BottomNavigationBar(navController)
        },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().clickable { navController.navigate(Screen.LocationPicker.route) }
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location",
                        tint = MedicalBlue,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = when {
                                primaryAddress != null -> "Home • ${primaryAddress.city}"
                                selectedLocation != "Current Location" -> selectedLocation
                                else -> "Select My Location"
                            },
                            style = Typography.titleLarge.copy(fontSize = 16.sp),
                            color = if (primaryAddress != null || selectedLocation != "Current Location") MedicalBlack else MedicalBlue
                        )
                        Text(
                            text = when {
                                primaryAddress != null -> "${primaryAddress.addressLine}, ${primaryAddress.city}"
                                selectedLocation != "Current Location" -> "$selectedLocation, India"
                                else -> "Tap to select your location"
                            },
                            style = Typography.bodyLarge.copy(fontSize = 12.sp, color = MedicalGray)
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Change Location",
                        tint = MedicalBlack
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = { navController.navigate(Screen.Profile.route) }) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Profile",
                            tint = MedicalBlue,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    placeholder = { Text("Search therapists, specialities...") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search", tint = MedicalGray)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear", tint = MedicalGray)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = OffWhite,
                        focusedContainerColor = OffWhite,
                        unfocusedBorderColor = Color.Transparent,
                        focusedBorderColor = MedicalBlue
                    )
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Screen.AiChat.route) },
                containerColor = MedicalBlue,
                contentColor = PureWhite,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 16.dp).size(64.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.SmartToy,
                    contentDescription = "AI Assistant",
                    modifier = Modifier.size(32.dp)
                )
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(OffWhite)
        ) {
            item {
                Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                    Text(
                        text = "Welcome back,",
                        style = Typography.bodyLarge,
                        color = MedicalGray
                    )
                    Text(
                        text = user?.name ?: "Guest",
                        style = Typography.headlineLarge.copy(fontSize = 28.sp),
                        color = MedicalBlack
                    )
                }
            }

            activeSession?.let { session ->
                item {
                    ActiveSessionCard(
                        session = session,
                        onCancel = {
                            token?.let { t -> 
                                viewModel.cancelBooking(t, session.id)
                            }
                        },
                        onTrack = {
                            if (session.status.uppercase() == "ON_THE_WAY" || session.status.uppercase() == "IN_PROGRESS") {
                                navController.navigate("live_tracking/${session.id}")
                            } else {
                                navController.navigate("patient_info/${session.id}")
                            }
                        }
                    )
                }
            }
                
            item {
                HeroBanner(navController)
            }

            item {
                if (selectedLocation == "Current Location") {
                    LocationPromptCard { navController.navigate(Screen.LocationPicker.route) }
                }
            }

            item {
                TrendingSpecialtiesSection(navController, viewModel)
            }

            item {
                TrendingSpecialistsSection(navController, therapists, bookingViewModel, viewModel)
            }

            if (selectedLocation != "Current Location") {
                item {
                    SectionHeader("Specialists near $selectedLocation")
                }

                if (therapists.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text("No therapists found in this location.", color = MedicalGray)
                        }
                    }
                }


                items(therapists) { entity ->
                    val therapist = Therapist(
                        id = entity.id,
                        name = entity.name,
                        specialty = entity.specialty,
                        rating = entity.rating,
                        reviewCount = entity.reviewCount,
                        experience = entity.experience,
                        price = entity.price,
                        time = 15,
                        bio = entity.bio ?: "",
                        services = (entity.services ?: "").split(","),
                        hospital = entity.hospital,
                        area = entity.area,
                        city = entity.city,
                        isVerified = entity.isVerified,
                        latitude = entity.latitude,
                        longitude = entity.longitude
                    )
                    ModernTherapistCard(therapist, userLocation = userLocation) {
                        bookingViewModel.selectTherapist(entity)
                        val address = viewModel.selectedLocation.value
                        val latLng = viewModel.currentLocation.value
                        bookingViewModel.setLocation(address, latLng?.first ?: 0.0, latLng?.second ?: 0.0)
                        navController.navigate(Screen.TherapistProfile.route)
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

@Composable
fun HeroBanner(navController: NavController) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .height(160.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MedicalBlue)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .padding(20.dp)
            ) {
                Text(
                    text = "Professional\nPhysio at Home",
                    style = Typography.titleLarge.copy(
                        color = PureWhite,
                        fontSize = 20.sp,
                        lineHeight = 26.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = { navController.navigate(Screen.Search.route) },
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Book Now", color = MedicalBlue, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.hero_banner),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
    }
}

@Composable
fun TrendingSpecialtiesSection(navController: NavController, viewModel: PatientViewModel) {
    val specialties = listOf(
        "Orthopedic" to Icons.Default.Handyman,
        "Neurological" to Icons.Default.Psychology,
        "Pediatric" to Icons.Default.ChildCare,
        "Geriatric" to Icons.Default.Elderly,
        "Sports" to Icons.Default.DirectionsRun
    )

    Column(modifier = Modifier.padding(vertical = 16.dp)) {
        Text(
            text = "Trending Specialities",
            style = Typography.titleLarge.copy(fontSize = 18.sp),
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(specialties) { (name, icon) ->
                SpecialtyCard(name, icon) {
                    viewModel.updateSearchQuery(name)
                    navController.navigate(Screen.TherapistList.route)
                }
            }
        }
    }
}

@Composable
fun SpecialtyCard(name: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(130.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(MedicalBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MedicalBlue)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = name, style = Typography.labelLarge.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
fun TrendingSpecialistsSection(navController: NavController, therapists: List<TherapistEntity>, bookingViewModel: BookingViewModel, viewModel: PatientViewModel) {
    // Group specialists by city to show them separately as requested
    val groupedByCity = therapists.groupBy { it.city }
    val userLocation by viewModel.currentLocation.collectAsState()
    
    Column {
        groupedByCity.forEach { (city, cityTherapists) ->
            // Filter for top rated therapists in this city
            val topRated = cityTherapists.filter { it.rating >= 4.5 }.take(5)
            
            if (topRated.isNotEmpty()) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = if (city.isNotEmpty()) "Trending in $city" else "Top Specialists",
                        style = Typography.titleLarge.copy(fontSize = 18.sp),
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                        items(topRated) { entity ->
                            Box(modifier = Modifier.width(320.dp)) {
                                val therapist = Therapist(
                                    id = entity.id,
                                    name = entity.name,
                                    specialty = entity.specialty,
                                    rating = entity.rating,
                                    reviewCount = entity.reviewCount,
                                    experience = entity.experience,
                                    price = entity.price,
                                    time = 15,
                                    bio = entity.bio ?: "",
                                    services = (entity.services ?: "").split(","),
                                    hospital = entity.hospital,
                                    area = entity.area,
                                    city = entity.city,
                                    isVerified = entity.isVerified,
                                    latitude = entity.latitude,
                                    longitude = entity.longitude
                                )
                                ModernTherapistCard(therapist, userLocation = userLocation) {
                                    bookingViewModel.selectTherapist(entity)
                                    val address = viewModel.selectedLocation.value
                                    val latLng = viewModel.currentLocation.value
                                    bookingViewModel.setLocation(address, latLng?.first ?: 0.0, latLng?.second ?: 0.0)
                                    navController.navigate(Screen.TherapistProfile.route)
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
fun LocationPromptCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.LocationOff,
                contentDescription = null,
                tint = MedicalGrayLight,
                modifier = Modifier.size(60.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Personalize Your Search",
                style = Typography.titleLarge,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                text = "Select your location to find the best physiotherapists nearby.",
                style = Typography.bodyLarge.copy(color = MedicalGray),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.padding(vertical = 12.dp)
            )
            Button(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
            ) {
                Text("Select Location")
            }
        }
    }
}
@Composable
fun ActiveSessionCard(session: BookingEntity, onCancel: () -> Unit, onTrack: () -> Unit) {
    var showCancelDialog by remember { mutableStateOf(false) }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text("Cancel Appointment", fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to cancel your appointment with ${session.therapistName}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCancel()
                        showCancelDialog = false
                    }
                ) {
                    Text("Cancel Booking", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text("Keep Booking", color = MedicalGray)
                }
            }
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onTrack() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MedicalBlueLight.copy(alpha = 0.5f)),
        border = BorderStroke(1.dp, MedicalBlue.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(MedicalBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.MedicalServices, null, tint = PureWhite, modifier = Modifier.size(24.dp))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Ongoing Session", style = Typography.labelMedium.copy(color = MedicalBlue, fontWeight = FontWeight.Bold))
                    Text(session.therapistName, style = Typography.titleLarge.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold))
                }
                StatusBadge(session.status)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AccessTime, null, tint = MedicalGray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("${session.date} • ${session.time}", style = Typography.bodyMedium.copy(color = MedicalGray))
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onTrack,
                    modifier = Modifier.weight(1.5f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                ) {
                    Icon(Icons.Default.Map, null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Track Status", style = Typography.titleMedium.copy(color = PureWhite))
                }
                
                OutlinedButton(
                    onClick = { showCancelDialog = true },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.3f))
                ) {
                    Text("Cancel", color = Color.Red, style = Typography.titleMedium)
                }
            }
        }
    }
}

