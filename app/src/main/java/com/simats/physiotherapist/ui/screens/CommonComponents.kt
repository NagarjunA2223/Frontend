package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.models.Therapist
import androidx.compose.ui.autofill.AutofillNode
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.platform.LocalAutofill
import androidx.compose.ui.platform.LocalAutofillTree
import androidx.compose.ui.composed
import kotlin.math.*

fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371.0 // Radius of the earth in km
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
    val c = 2 * atan2(sqrt(a), sqrt(1 - a))
    return r * c
}

@OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)
fun Modifier.autofill(
    autofillTypes: List<AutofillType>,
    onFill: ((String) -> Unit),
): Modifier = composed {
    val autofill = LocalAutofill.current
    val autofillNode = remember {
        AutofillNode(onFill = onFill, autofillTypes = autofillTypes)
    }
    LocalAutofillTree.current += autofillNode

    this.onGloballyPositioned {
        autofillNode.boundingBox = it.boundsInWindow()
    }.onFocusChanged { focusState ->
        autofill?.run {
            if (focusState.isFocused) {
                requestAutofillForNode(autofillNode)
            } else {
                cancelAutofillForNode(autofillNode)
            }
        }
    }
}

@Composable
fun ModernTherapistCard(therapist: Therapist, simpleMode: Boolean = false, userLocation: Pair<Double, Double>? = null, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = PureWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .height(if (simpleMode) 80.dp else 100.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (simpleMode) 80.dp else 100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MedicalBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.size(if (simpleMode) 36.dp else 48.dp),
                    tint = MedicalBlue
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Text(
                                text = therapist.name,
                                style = Typography.titleLarge.copy(fontSize = 17.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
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
                        
                        // Distance display
                        userLocation?.let { (uLat, uLng) ->
                            val dist = calculateDistance(uLat, uLng, therapist.latitude, therapist.longitude)
                            val distText = if (dist < 1.0) String.format("%.0f m", dist * 1000)
                                          else String.format("%.1f km", dist)
                            
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Place, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = distText,
                                    style = Typography.bodySmall.copy(color = MedicalBlue, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                )
                            }
                        }

                        if (!simpleMode && userLocation == null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = MedicalGreen, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(text = "${therapist.rating}", style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, fontSize = 14.sp))
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = therapist.specialty,
                            style = Typography.bodyLarge.copy(color = MedicalGray, fontSize = 13.sp)
                        )
                        val isTrending = therapist.specialty.contains("Sports", ignoreCase = true) || 
                                       therapist.specialty.contains("Neuro", ignoreCase = true)
                        if (isTrending && !simpleMode) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                color = MedicalBlue.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(4.dp)
                            ) {
                                Text(
                                    text = "Trending",
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    style = Typography.labelSmall.copy(color = MedicalBlue, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                    if (!simpleMode && (therapist.hospital.isNotEmpty() || therapist.area.isNotEmpty())) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${therapist.area}${if(therapist.area.isNotEmpty() && therapist.hospital.isNotEmpty()) ", " else ""}${therapist.hospital}",
                                style = Typography.bodySmall.copy(color = MedicalBlue, fontSize = 11.sp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (!simpleMode) {
                    Row(
                       verticalAlignment = Alignment.CenterVertically
                    ) {
                       if (therapist.isAvailableNow) {
                           Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(MedicalGreen))
                           Spacer(modifier = Modifier.width(6.dp))
                           Text(text = "Available Now", style = Typography.bodyLarge.copy(color = MedicalGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold))
                       } else {
                           Row(verticalAlignment = Alignment.CenterVertically) {
                               Icon(Icons.Default.Star, contentDescription = null, tint = MedicalGreen, modifier = Modifier.size(14.dp))
                               Spacer(modifier = Modifier.width(4.dp))
                               Text(text = "${therapist.rating}", style = Typography.bodyLarge.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp))
                               Spacer(modifier = Modifier.width(12.dp))
                               Icon(Icons.Default.AccessTime, contentDescription = null, tint = MedicalGray, modifier = Modifier.size(14.dp))
                               Spacer(modifier = Modifier.width(4.dp))
                               Text(text = "${therapist.time} min", style = Typography.bodyLarge.copy(color = MedicalGray, fontSize = 12.sp))
                           }
                       }
                       Spacer(modifier = Modifier.weight(1f))
                       Text(text = "₹${therapist.price}", style = Typography.titleLarge.copy(color = MedicalBlack, fontSize = 14.sp))
                    }
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String, onViewAll: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = Typography.titleLarge.copy(fontSize = 18.sp, color = MedicalBlack)
        )
        TextButton(onClick = onViewAll) {
            Text("See All", color = MedicalBlue)
        }
    }
}

@Composable
fun BottomNavigationBar(navController: NavController) {
    NavigationBar(
        containerColor = PureWhite,
        tonalElevation = 8.dp
    ) {
        val currentRoute = navController.currentDestination?.route
        
        NavigationBarItem(
            selected = currentRoute == Screen.Home.route,
            onClick = { navController.navigate(Screen.Home.route) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = MedicalBlue, selectedTextColor = MedicalBlue)
        )
        NavigationBarItem(
            selected = currentRoute == Screen.MyAppointments.route,
            onClick = { navController.navigate(Screen.MyAppointments.route) },
            icon = { Icon(Icons.Default.CalendarMonth, contentDescription = "Upcoming") },
            label = { Text("Active") }
        )
        NavigationBarItem(
            selected = currentRoute == Screen.BookingHistory.route,
            onClick = { navController.navigate(Screen.BookingHistory.route) },
            icon = { Icon(Icons.Default.History, contentDescription = "History") },
            label = { Text("History") }
        )
        NavigationBarItem(
            selected = currentRoute == Screen.Settings.route,
            onClick = { navController.navigate(Screen.Settings.route) },
            icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
            label = { Text("Settings") }
        )
    }
}
@Composable
fun DateChip(day: String, date: String, isActive: Boolean, subText: String? = null, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .width(if (subText != null) 90.dp else 70.dp) // Auto-width if range shown
            .height(90.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        color = if (isActive) MedicalBlue else PureWhite,
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val textColor = if (isActive) PureWhite else MedicalGray
            val primaryTextColor = if (isActive) PureWhite else MedicalBlack
            
            Text(text = day, color = textColor, fontSize = 12.sp)
            Text(text = date, color = primaryTextColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (subText != null) {
                Text(text = subText, color = if (isActive) PureWhite.copy(alpha = 0.8f) else MedicalBlue, fontSize = 10.sp, fontWeight = FontWeight.Medium)
            }
        }
    }
}
@Composable
fun StatusBadge(status: String) {
    val (color, text) = when (status.uppercase()) {
        "ACCEPTED", "CONFIRMED", "APPROVED", "BOOKED", "UPCOMING" -> MedicalGreen to "Accepted"
        "ON_THE_WAY" -> Color(0xFFF59E0B) to "On the way"
        "IN_PROGRESS", "ONGOING" -> MedicalBlue to "In Treatment"
        "PENDING", "PENDING_APPROVAL" -> Color(0xFFF59E0B) to "Pending Approval"
        "COMPLETED" -> MedicalBlueDark to "Completed"
        "CANCELLED" -> Color.Red to "Cancelled"
        "REJECTED", "DECLINED" -> Color.Red to "Rejected"
        else -> MedicalGray to status
    }
    
    Surface(
        color = color.copy(alpha = 0.1f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = Typography.labelSmall.copy(color = color, fontWeight = FontWeight.Bold)
        )
    }
}
