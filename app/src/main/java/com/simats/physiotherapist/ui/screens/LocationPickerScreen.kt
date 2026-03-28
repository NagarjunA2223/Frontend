package com.simats.physiotherapist.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.google.android.gms.location.LocationServices
import android.location.Location
import com.simats.physiotherapist.data.remote.LocationEntity
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.viewmodels.PatientViewModel
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("MissingPermission")
@Composable
fun LocationPickerScreen(navController: NavController, viewModel: PatientViewModel, authViewModel: AuthViewModel) {
    val token by authViewModel.token.collectAsState(initial = null)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val fusedLocationClient = remember { LocationServices.getFusedLocationProviderClient(context) }

    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted -> hasLocationPermission = isGranted }
    )

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // locateMe moved below state vars

    // Camera & map state
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(20.5937, 78.9629), 5f)
    }

    // Search state
    var searchQuery by remember { mutableStateOf("") }
    var showSearchResults by remember { mutableStateOf(false) }

    // Selected location from search results
    var selectedLocationEntity by remember { mutableStateOf<LocationEntity?>(null) }
    var selectedDisplayName by remember { mutableStateOf("") }
    var selectedSubtitle by remember { mutableStateOf("Tap search or pin a location on the map") }

    // Marker position (tracks camera center by default, or selected location)
    var markerPosition by remember { mutableStateOf(LatLng(20.5937, 78.9629)) }

    val locateMe: () -> Unit = {
        if (hasLocationPermission) {
            try {
                fusedLocationClient.lastLocation.addOnSuccessListener { loc: Location? ->
                    if (loc != null) {
                        val closest = viewModel.getClosestLocation(loc.latitude, loc.longitude)
                        if (closest != null) {
                            selectedLocationEntity = closest
                            selectedDisplayName = "${closest.area}, ${closest.city}"
                            selectedSubtitle = "${closest.city}, ${closest.state}, India"
                            searchQuery = selectedDisplayName
                            showSearchResults = false
                            
                            val target = LatLng(closest.latitude, closest.longitude)
                            markerPosition = target
                            scope.launch {
                                cameraPositionState.animate(
                                    CameraUpdateFactory.newLatLngZoom(target, 14f),
                                    durationMs = 600
                                )
                            }
                        }
                    }
                }
            } catch (e: SecurityException) {
                e.printStackTrace()
            }
        } else {
            launcher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    val filteredLocations by viewModel.filteredLocations.collectAsState(initial = emptyList())

    LaunchedEffect(Unit) {
        viewModel.fetchLocations()
    }

    // Update marker as user pans the map (only if no specific selection)
    LaunchedEffect(cameraPositionState.isMoving) {
        if (!cameraPositionState.isMoving && selectedLocationEntity == null) {
            markerPosition = cameraPositionState.position.target
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Set Your Location") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {

            // ── Google Map ───────────────────────────────────────────────────
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                uiSettings = MapUiSettings(myLocationButtonEnabled = true),
                properties = MapProperties(isMyLocationEnabled = hasLocationPermission)
            ) {
                Marker(
                    state = rememberMarkerState(key = markerPosition.toString(), position = markerPosition),
                    title = selectedDisplayName.ifEmpty { "Selected Location" },
                    draggable = true
                )
            }

            // ── Search Bar Overlay ───────────────────────────────────────────
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        viewModel.updateLocationSearchQuery(it)
                        showSearchResults = it.isNotEmpty()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PureWhite, RoundedCornerShape(12.dp)),
                    placeholder = { Text("Search for area, city...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = {
                                searchQuery = ""
                                showSearchResults = false
                                viewModel.updateLocationSearchQuery("")
                            }) { Icon(Icons.Default.Close, null) }
                        }
                    } else null,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MedicalBlue,
                        unfocusedBorderColor = Color.Transparent
                    )
                )

                if (showSearchResults) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite)
                    ) {
                        if (filteredLocations.isEmpty()) {
                            ListItem(headlineContent = { Text("No results found", color = MedicalGray) })
                        } else {
                            LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                                items(filteredLocations) { location ->
                                    ListItem(
                                        headlineContent = { Text(location.area, fontWeight = FontWeight.Medium) },
                                        supportingContent = { Text("${location.city}, ${location.state}", color = MedicalGray) },
                                        leadingContent = {
                                            Icon(Icons.Default.LocationOn, null, tint = MedicalBlue, modifier = Modifier.size(20.dp))
                                        },
                                        modifier = Modifier.clickable {
                                            // 1. Update display
                                            selectedLocationEntity = location
                                            selectedDisplayName = "${location.area}, ${location.city}"
                                            selectedSubtitle = "${location.city}, ${location.state}, India"
                                            searchQuery = selectedDisplayName
                                            showSearchResults = false

                                            // 2. Move camera to selected location
                                            val target = LatLng(location.latitude, location.longitude)
                                            markerPosition = target
                                            scope.launch {
                                                cameraPositionState.animate(
                                                    CameraUpdateFactory.newLatLngZoom(target, 14f),
                                                    durationMs = 600
                                                )
                                            }
                                        }
                                    )
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                                }
                            }
                        }
                    }
                } else if (searchQuery.isEmpty() && selectedLocationEntity == null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clickable { locateMe() },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.MyLocation, contentDescription = null, tint = MedicalBlue)
                            Spacer(modifier = Modifier.width(16.dp))
                            Text("Use My Current Location", color = MedicalBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // ── Bottom Confirmation Sheet ────────────────────────────────────
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {

                    // Show selected location info
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedDisplayName.ifEmpty { "No location selected" },
                                style = Typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selectedDisplayName.isNotEmpty()) MedicalBlack else MedicalGray
                            )
                            Text(
                                text = selectedSubtitle,
                                color = MedicalGray,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Confirm button
                    Button(
                        onClick = {
                            val loc = selectedLocationEntity
                            if (loc != null) {
                                // 1. Update ViewModel immediately
                                viewModel.updateLocation("${loc.area}, ${loc.city}")
                                viewModel.updateCurrentLocation(loc.latitude, loc.longitude)

                                // 2. Try saving address in background (don't block navigation)
                                val newAddress = com.simats.physiotherapist.data.models.AddressEntity(
                                    id = java.util.UUID.randomUUID().toString(),
                                    userId = "",
                                    label = "HOME",
                                    addressLine = loc.area,
                                    city = loc.city,
                                    state = loc.state,
                                    country = "India",
                                    latitude = loc.latitude,
                                    longitude = loc.longitude
                                )
                                val tokenValue = token ?: ""
                                viewModel.saveAddress(tokenValue, newAddress) {}

                                // 3. Navigate back immediately
                                navController.popBackStack()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        enabled = selectedLocationEntity != null,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MedicalBlue,
                            disabledContainerColor = MedicalGrayLight
                        )
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (selectedLocationEntity != null) "Confirm Location" else "Search & Select a Location",
                            color = PureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
