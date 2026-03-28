package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.R
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.viewmodels.*

@Composable
fun SuccessStateScreen(
    navController: NavController,
    title: String,
    message: String,
    icon: ImageVector = Icons.Default.Check,
    iconColor: Color = MedicalGreen,
    buttonText: String = "Back to Home",
    onButtonClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.booking_success),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.88f)))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(iconColor.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, size = 60.dp, tint = iconColor)
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(text = title, style = Typography.headlineLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(12.dp))
        Text(text = message, color = MedicalGray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Button(
            onClick = onButtonClick,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
        ) {
            Text(buttonText)
        }
    }
    } // end Box
}

// Below are the 6 specific implementations

@Composable
fun ReviewSuccessScreen(navController: NavController, viewModel: PatientViewModel) {
    SuccessStateScreen(
        navController = navController,
        title = "Review Submitted!",
        message = "Thank you for sharing your experience. It helps the community find the best care.",
        onButtonClick = { navController.popBackStack() }
    )
}

@Composable
fun RecordUploadSuccessScreen(navController: NavController, viewModel: HealthViewModel) {
    SuccessStateScreen(
        navController = navController,
        title = "Record Uploaded",
        message = "Your medical report has been encrypted and saved successfully.",
        onButtonClick = { navController.popBackStack() }
    )
}

@Composable
fun TherapistVerificationPendingScreen(navController: NavController, viewModel: TherapistViewModel) {
    SuccessStateScreen(
        navController = navController,
        title = "Verification Pending",
        message = "Our medical board is reviewing your credentials. This usually takes 24-48 hours.",
        icon = Icons.Default.HourglassEmpty,
        iconColor = MedicalBlue,
        onButtonClick = { navController.popBackStack() }
    )
}

@Composable
fun PayoutRequestedScreen(navController: NavController, viewModel: TherapistViewModel) {
    SuccessStateScreen(
        navController = navController,
        title = "Payout Requested",
        message = "Your funds are on the way to your linked bank account.",
        onButtonClick = { navController.popBackStack() }
    )
}

@Composable
fun SupportRequestSentScreen(navController: NavController, viewModel: SupportViewModel) {
    SuccessStateScreen(
        navController = navController,
        title = "Support Ticket Created",
        message = "Our support team will get back to you within 2 hours.",
        onButtonClick = { navController.popBackStack() }
    )
}

@Composable
fun AddressSavedSuccessScreen(navController: NavController, viewModel: PatientViewModel) {
    SuccessStateScreen(
        navController = navController,
        title = "Address Saved",
        message = "Your home location has been updated for faster bookings.",
        onButtonClick = { navController.popBackStack() }
    )
}

@Composable
private fun Icon(imageVector: ImageVector, contentDescription: String?, size: androidx.compose.ui.unit.Dp, tint: Color) {
    androidx.compose.material3.Icon(
        imageVector = imageVector,
        contentDescription = contentDescription,
        modifier = Modifier.size(size),
        tint = tint
    )
}
