package com.simats.physiotherapist.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel
import com.simats.physiotherapist.ui.viewmodels.TherapistViewModel
import kotlinx.coroutines.launch
import com.simats.physiotherapist.data.remote.SetAvailabilityRequest

// Premium color palette
private val DeepTeal = Color(0xFF00695C)
private val SoftTeal = Color(0xFF26A69A)
private val LightMint = Color(0xFFE0F2F1)
private val AccentOrange = Color(0xFFFF6D00)
private val CardDark = Color(0xFF1E1E2E)
private val SurfaceDark = Color(0xFF121218)
private val TextWhite = Color(0xFFF5F5F5)
private val TextGray = Color(0xFFB0B0B0)
private val ErrorRed = Color(0xFFEF5350)

data class DaySlot(
    val dayIndex: Int,
    val dayName: String,
    var isAvailable: Boolean = true,
    var startTime: String = "09:00",
    var endTime: String = "17:00"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetAvailabilityScreen(
    navController: NavController,
    therapistViewModel: TherapistViewModel,
    authViewModel: AuthViewModel
) {
    val token by authViewModel.token.collectAsState()
    val user by authViewModel.user.collectAsState(initial = null)
    val currentTherapist by therapistViewModel.currentTherapist.collectAsState()
    val savedAvailability by therapistViewModel.availability.collectAsState()
    val availabilitySaved by therapistViewModel.availabilitySaved.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // CRITICAL: Refresh therapist list on screen entry so currentTherapist is populated
    LaunchedEffect(Unit) {
        android.util.Log.d("SET_AVAIL", "Screen opened. Token: ${token != null}, User: ${user?.id}")
        therapistViewModel.loadAllTherapists()
    }

    val dayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val days = remember {
        mutableStateListOf(
            *dayNames.mapIndexed { index, name ->
                DaySlot(dayIndex = index, dayName = name)
            }.toTypedArray()
        )
    }

    // Pre-fill from server data
    LaunchedEffect(savedAvailability) {
        savedAvailability.forEach { avail ->
            val idx = avail.dayOfWeek
            if (idx in 0..6) {
                days[idx] = days[idx].copy(
                    isAvailable = avail.isAvailable,
                    startTime = avail.startTime,
                    endTime = avail.endTime
                )
            }
        }
    }

    // Show success snackbar
    LaunchedEffect(availabilitySaved) {
        if (availabilitySaved) {
            snackbarHostState.showSnackbar("Availability saved successfully!")
            therapistViewModel.resetAvailabilitySaved()
        }
    }

    // Refresh on screen entry
    LaunchedEffect(currentTherapist) {
        currentTherapist?.let { 
            therapistViewModel.refreshAvailability(it.id)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Set Availability",
                        fontWeight = FontWeight.Bold,
                        color = TextWhite
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TextWhite)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceDark
                )
            )
        },
        containerColor = SurfaceDark
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.linearGradient(listOf(DeepTeal, SoftTeal))
                    )
                    .padding(20.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            "Weekly Schedule",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Set the days and times you're available for appointments. Patients will only see your open slots.",
                        fontSize = 14.sp,
                        color = Color.White.copy(alpha = 0.85f),
                        lineHeight = 20.sp
                    )
                }
            }

            // Day slots list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(days) { index, day ->
                    DayAvailabilityCard(
                        day = day,
                        onToggleAvailability = {
                            days[index] = day.copy(isAvailable = !day.isAvailable)
                        },
                        onStartTimeChange = { newTime ->
                            days[index] = day.copy(startTime = newTime)
                        },
                        onEndTimeChange = { newTime ->
                            days[index] = day.copy(endTime = newTime)
                        }
                    )
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }

            // Save button
            Button(
                onClick = {
                    val currentToken = token
                    val currentTherapistId = currentTherapist?.id
                    android.util.Log.d("SET_AVAIL", "Save clicked. Token: ${currentToken != null}, TherapistId: $currentTherapistId, Therapist: ${currentTherapist?.name}")
                    if (currentToken != null && currentTherapistId != null) {
                        val slots = days.map { day ->
                            SetAvailabilityRequest(
                                dayOfWeek = day.dayIndex,
                                startTime = day.startTime,
                                endTime = day.endTime,
                                isAvailable = day.isAvailable
                            )
                        }
                        android.util.Log.d("SET_AVAIL", "Sending ${slots.size} slots to backend...")
                        therapistViewModel.saveAllAvailability(
                            token = currentToken,
                            therapistId = currentTherapistId,
                            slots = slots
                        )
                    } else {
                        android.util.Log.e("SET_AVAIL", "SAVE FAILED: token=$currentToken, therapistId=$currentTherapistId")
                        scope.launch {
                            if (currentToken == null) {
                                snackbarHostState.showSnackbar("Error: Not logged in. Please re-login.")
                            } else {
                                snackbarHostState.showSnackbar("Error: Therapist profile not found. Please go to Dashboard first.")
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentOrange
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Save Schedule",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun DayAvailabilityCard(
    day: DaySlot,
    onToggleAvailability: () -> Unit,
    onStartTimeChange: (String) -> Unit,
    onEndTimeChange: (String) -> Unit
) {
    val dayEmojis = listOf("📅", "📅", "📅", "📅", "📅", "🌟", "🌟")
    val emoji = dayEmojis.getOrElse(day.dayIndex) { "📅" }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (day.isAvailable) CardDark else CardDark.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Day header with toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, fontSize = 20.sp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        day.dayName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (day.isAvailable) TextWhite else TextGray
                    )
                }
                Switch(
                    checked = day.isAvailable,
                    onCheckedChange = { onToggleAvailability() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = SoftTeal,
                        uncheckedThumbColor = TextGray,
                        uncheckedTrackColor = CardDark
                    )
                )
            }

            // Time slots (animated visibility)
            AnimatedVisibility(
                visible = day.isAvailable,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    Divider(color = TextGray.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Start time
                        TimePickerField(
                            label = "Start Time",
                            value = day.startTime,
                            onValueChange = onStartTimeChange,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        // End time
                        TimePickerField(
                            label = "End Time",
                            value = day.endTime,
                            onValueChange = onEndTimeChange,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Unavailable indicator
            if (!day.isAvailable) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.EventBusy,
                        contentDescription = null,
                        tint = ErrorRed.copy(alpha = 0.7f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Not accepting appointments",
                        fontSize = 13.sp,
                        color = ErrorRed.copy(alpha = 0.7f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val timeSlots = listOf(
        "06:00", "07:00", "08:00", "09:00", "10:00", "11:00",
        "12:00", "13:00", "14:00", "15:00", "16:00", "17:00",
        "18:00", "19:00", "20:00", "21:00", "22:00"
    )
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        Text(label, fontSize = 12.sp, color = TextGray, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(4.dp))
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
            OutlinedTextField(
                value = value,
                onValueChange = {},
                readOnly = true,
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SoftTeal,
                    unfocusedBorderColor = TextGray.copy(alpha = 0.3f),
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    cursorColor = SoftTeal
                ),
                shape = RoundedCornerShape(12.dp),
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp)
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                timeSlots.forEach { time ->
                    DropdownMenuItem(
                        text = { Text(time) },
                        onClick = {
                            onValueChange(time)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
