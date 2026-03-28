package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Timeline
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.R
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.theme.*

@Composable
fun OnboardingScreen(navController: NavController, page: Int) {
    val data = when (page) {
        1 -> OnboardingData(
            title = "Find Top Therapists",
            description = "Discover certified physiotherapists near your location with years of experience.",
            icon = Icons.Default.MedicalServices,
            nextRoute = Screen.Onboarding2.route,
            imageRes = R.drawable.onboarding_therapist
        )
        2 -> OnboardingData(
            title = "Home Treatment",
            description = "Book a session and get professional treatment in the comfort of your own home.",
            icon = Icons.Default.LocationOn,
            nextRoute = Screen.Onboarding3.route,
            imageRes = R.drawable.onboarding_home_care
        )
        else -> OnboardingData(
            title = "Track in Real-Time",
            description = "Stay updated with real-time tracking of your therapist's arrival and session progress.",
            icon = Icons.Default.Timeline,
            nextRoute = Screen.UserSelection.route,
            imageRes = R.drawable.onboarding_tracking
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Real illustration image instead of icon placeholder
        Box(
            modifier = Modifier
                .size(300.dp)
                .clip(RoundedCornerShape(40.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = data.imageRes),
                contentDescription = data.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = data.title,
            style = Typography.headlineLarge.copy(
                color = MedicalBlack,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp
            ),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = data.description,
            style = Typography.bodyLarge.copy(
                color = MedicalGray,
                fontSize = 16.sp,
                lineHeight = 24.sp
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Spacer(modifier = Modifier.height(64.dp))

        // Progress Indicators
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { index ->
                val isActive = index + 1 == page
                Box(
                    modifier = Modifier
                        .size(if (isActive) 24.dp else 8.dp, 8.dp)
                        .clip(CircleShape)
                        .background(if (isActive) MedicalBlue else MedicalGrayLight)
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { navController.navigate(data.nextRoute) },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
        ) {
            Text(
                text = if (page == 3) "Get Started" else "Next",
                style = Typography.titleLarge.copy(color = PureWhite, fontSize = 18.sp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.ArrowForward, contentDescription = null)
        }

        if (page < 3) {
            TextButton(
                onClick = { navController.navigate(Screen.UserSelection.route) },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text(
                    text = "Skip",
                    style = Typography.bodyLarge.copy(color = MedicalGray, fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}

data class OnboardingData(
    val title: String,
    val description: String,
    val icon: ImageVector,
    val nextRoute: String,
    val imageRes: Int
)
