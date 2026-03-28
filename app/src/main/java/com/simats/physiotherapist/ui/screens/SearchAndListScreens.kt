package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.models.*
import com.simats.physiotherapist.ui.viewmodels.PatientViewModel
import com.simats.physiotherapist.ui.screens.ModernTherapistCard
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.ExperimentalMaterial3Api
import com.simats.physiotherapist.ui.viewmodels.BookingViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SearchScreen(navController: NavController, viewModel: PatientViewModel, bookingViewModel: BookingViewModel) {
    val therapists by viewModel.filteredTherapists.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedLocation by viewModel.selectedLocation.collectAsState(initial = "Current Location")
    val userLocation by viewModel.currentLocation.collectAsState()
    
    // Grouping therapists by specialty
    val groupedTherapists = therapists.groupBy { it.specialty }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    val query = searchQuery
                    OutlinedTextField(
                        value = query,
                        onValueChange = { 
                            viewModel.updateSearchQuery(it)
                        },
                        placeholder = { Text("Search therapists, specialities...") },
                        modifier = Modifier.fillMaxWidth().padding(end = 16.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = OffWhite,
                            focusedContainerColor = OffWhite,
                            unfocusedBorderColor = Color.Transparent,
                            focusedBorderColor = MedicalBlue
                        ),
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = MedicalGray) }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MedicalBlack)
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite)) {
            if (therapists.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No specialists found.", color = MedicalGray)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    item {
                        val locationName = if (searchQuery.isEmpty()) {
                            if (selectedLocation == "Current Location") "Available Doctors" else "Doctors in $selectedLocation"
                        } else "Search Results"
                        
                        Text(
                            text = locationName,
                            modifier = Modifier.padding(16.dp),
                            style = Typography.titleLarge,
                            color = MedicalBlack
                        )
                    }

                    groupedTherapists.forEach { (specialty, specialists) ->
                        stickyHeader {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = OffWhite
                            ) {
                                Text(
                                    text = specialty,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    style = Typography.titleMedium.copy(color = MedicalBlue, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                        
                        items(specialists) { entity ->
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
                                isAvailableNow = entity.isAvailableNow,
                                isVerified = entity.isVerified,
                                latitude = entity.latitude,
                                longitude = entity.longitude
                            )
                            ModernTherapistCard(therapist, simpleMode = true, userLocation = userLocation) {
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

@Composable
fun RecentItem(text: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.padding(end = 8.dp, bottom = 8.dp).clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = OffWhite
    ) {
        Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.History, contentDescription = null, tint = MedicalGray, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = text, style = Typography.bodyLarge.copy(fontSize = 14.sp, color = MedicalBlack))
        }
    }
}

@Composable
fun TrendingCard(name: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OffWhite)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(MedicalBlueLight), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.TrendingUp, contentDescription = null, tint = MedicalBlue)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = name, style = Typography.titleLarge.copy(fontSize = 16.sp))
            Spacer(modifier = Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = MedicalGray)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FlowRow(modifier: Modifier, content: @Composable () -> Unit) {
     androidx.compose.foundation.layout.FlowRow(modifier = modifier) {
         content()
     }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TherapistListScreen(navController: NavController, viewModel: PatientViewModel, bookingViewModel: BookingViewModel) {
    val therapists by viewModel.filteredTherapists.collectAsState(initial = emptyList())
    val searchQuery by viewModel.searchQuery.collectAsState()
    val userLocation by viewModel.currentLocation.collectAsState()
    
    // Grouping therapists by specialty
    val groupedTherapists = therapists.groupBy { it.specialty }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text(if (searchQuery.isNotEmpty()) "Results for \"$searchQuery\"" else "Physiotherapists", style = Typography.titleLarge, color = MedicalBlack)
                        Text("${therapists.size} Specialists Found", style = Typography.bodySmall, color = MedicalGreen)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = MedicalBlack)
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite)) {
            if (therapists.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No specialists found for your search.", color = MedicalGray)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {

                    groupedTherapists.forEach { (specialty, specialists) ->
                        stickyHeader {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = OffWhite
                            ) {
                                Text(
                                    text = specialty,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    style = Typography.titleMedium.copy(color = MedicalBlue, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                        
                        items(specialists) { entity ->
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
                                isAvailableNow = entity.isAvailableNow,
                                isVerified = entity.isVerified,
                                latitude = entity.latitude,
                                longitude = entity.longitude
                            )
                            // Use simpleMode for specialty-divided list as requested
                            ModernTherapistCard(therapist, simpleMode = true, userLocation = userLocation) {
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
