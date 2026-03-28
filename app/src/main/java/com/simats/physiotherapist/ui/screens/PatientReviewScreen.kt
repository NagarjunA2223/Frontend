package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.viewmodels.MainViewModel
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel
import com.simats.physiotherapist.ui.navigation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientReviewScreen(
    navController: NavController,
    mainViewModel: MainViewModel,
    authViewModel: AuthViewModel,
    bookingId: String?,
    therapistId: String?
) {
    var rating by remember { mutableStateOf(0) }
    var comment by remember { mutableStateOf("") }
    val user by authViewModel.user.collectAsState(initial = null)
    val token by authViewModel.token.collectAsState(initial = null)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rate your Experience") },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(PureWhite)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))
            
            Text(
                text = "How was your session?",
                style = Typography.headlineMedium.copy(fontWeight = FontWeight.Bold, fontSize = 24.sp)
            )
            Text(
                text = "Your feedback helps us maintain high quality standards.",
                color = MedicalGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Star Rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                for (i in 1..5) {
                    Icon(
                        imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                        contentDescription = null,
                        tint = if (i <= rating) Color(0xFFFFB800) else MedicalGrayLight,
                        modifier = Modifier
                            .size(56.dp)
                            .clickable { rating = i }
                            .padding(4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(48.dp))

            // Comment field
            OutlinedTextField(
                value = comment,
                onValueChange = { comment = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                placeholder = { Text("Write your feedback here (optional)") },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MedicalBlue,
                    unfocusedBorderColor = OffWhite,
                    focusedContainerColor = PureWhite,
                    unfocusedContainerColor = PureWhite
                )
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    if (rating > 0 && bookingId != null && therapistId != null && user != null && token != null) {
                        mainViewModel.submitReview(
                            token!!,
                            user!!.id,
                            therapistId,
                            bookingId,
                            rating,
                            comment
                        ) {
                            navController.navigate(Screen.ReviewSuccess.route) {
                                popUpTo(Screen.Home.route) { inclusive = false }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = rating > 0,
                colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
            ) {
                Text("Submit Review", style = Typography.titleLarge.copy(color = PureWhite))
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
