package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.simats.physiotherapist.ui.viewmodels.HealthViewModel
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadReportsScreen(navController: NavController, viewModel: HealthViewModel, authViewModel: AuthViewModel) {
    val records by viewModel.healthRecords.collectAsState(initial = emptyList())
    val token by authViewModel.token.collectAsState(initial = null)
    val user by authViewModel.user.collectAsState(initial = null)

    LaunchedEffect(token, user) {
        val t = token
        val u = user
        if (t != null && u != null) {
            viewModel.refreshHealthData(t, u.id)
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Medical Records") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite).padding(24.dp)) {
            Card(
                modifier = Modifier.fillMaxWidth().height(150.dp).clickable { /* Pick File */ },
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(2.dp, MedicalBlueLight),
                colors = CardDefaults.cardColors(containerColor = PureWhite)
            ) {
                Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Icon(Icons.Default.CloudUpload, null, tint = MedicalBlue, modifier = Modifier.size(40.dp))
                    Text("Upload PDF or Image", color = MedicalBlue, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            Text("Recent Uploads", style = Typography.titleLarge)
            
            Spacer(modifier = Modifier.height(16.dp))
            if (records.isEmpty()) {
                Text("No medical records found.", color = MedicalGray)
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth()) {
                    items(records) { record ->
                        ReportItem(record.title, record.date)
                    }
                }
            }
        }
    }
}

@Composable
fun ReportItem(name: String, date: String) {
    Surface(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(16.dp), color = PureWhite) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Description, null, tint = MedicalGray)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = Typography.bodyLarge)
                Text(text = date, style = Typography.labelSmall, color = MedicalGray)
            }
            IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, null) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthMetricsScreen(navController: NavController, viewModel: HealthViewModel, authViewModel: AuthViewModel) {
    val metrics by viewModel.healthMetrics.collectAsState(initial = emptyList())
    val token by authViewModel.token.collectAsState(initial = null)
    val user by authViewModel.user.collectAsState(initial = null)

    LaunchedEffect(token, user) {
        val t = token
        val u = user
        if (t != null && u != null) {
            viewModel.refreshHealthData(t, u.id)
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Recovery Progress") }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite).padding(16.dp)) {
             if (metrics.isEmpty()) {
                 Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                     Text("Sync with PhysioTrack to see metrics.", color = MedicalGray)
                 }
             } else {
                 LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                     items(metrics) { metric ->
                         MetricCard(
                             label = metric.type.replace("_", " "), 
                             value = "${metric.value} ${metric.unit}", 
                             color = when(metric.type) {
                                 "PAIN_LEVEL" -> Color.Red
                                 "MOBILITY" -> MedicalBlue
                                 "STEPS" -> MedicalGreen
                                 else -> MedicalBlueDark
                             }
                         )
                     }
                 }
             }
        }
    }
}

@Composable
fun MetricCard(label: String, value: String, color: Color) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = PureWhite)) {
        Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(50.dp).clip(CircleShape).background(color.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Timeline, null, tint = color)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = label, style = Typography.labelSmall, color = MedicalGray)
                Text(text = value, style = Typography.headlineLarge.copy(fontSize = 24.sp, color = MedicalBlack))
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthRecordDetailScreen(navController: NavController, viewModel: HealthViewModel) {
    Scaffold(topBar = { TopAppBar(title = { Text("Report Preview") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(PureWhite).padding(24.dp)) {
            Box(modifier = Modifier.fillMaxWidth().height(400.dp).clip(RoundedCornerShape(24.dp)).background(OffWhite), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.FilePresent, null, modifier = Modifier.size(100.dp), tint = MedicalGrayLight)
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("MRI - Lumbar Spine", style = Typography.headlineLarge.copy(fontSize = 20.sp))
            Text("Uploaded on 12 Oct 2023", color = MedicalGray)
            
            Spacer(modifier = Modifier.height(40.dp))
            Button(onClick = { }, modifier = Modifier.fillMaxWidth().height(56.dp)) {
                Text("Share with Dr. Arjun")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailedMetricsScreen(navController: NavController, viewModel: HealthViewModel) {
    Scaffold(topBar = { TopAppBar(title = { Text("Performance Analytics") }, navigationIcon = { IconButton(onClick = {navController.popBackStack()}){ Icon(Icons.Default.ArrowBack, null)} }) }) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().background(OffWhite).verticalScroll(rememberScrollState()).padding(24.dp)) {
            Text("Recovery Velocity", style = Typography.headlineLarge.copy(fontSize = 20.sp))
            Spacer(modifier = Modifier.height(24.dp))
            
            Card(modifier = Modifier.fillMaxWidth().height(200.dp), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = PureWhite)) {
                // Placeholder for Chart
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Recovery Graph - 85% progress", color = MedicalBlue)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            MetricDetailItem("Nerve Response", "Excellent (+15%)")
            MetricDetailItem("Joint Flex", "Steady (+5%)")
        }
    }
}

@Composable
fun MetricDetailItem(label: String, valStr: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = Typography.titleLarge.copy(fontSize = 16.sp))
        Text(valStr, color = MedicalGreen, fontWeight = FontWeight.Bold)
    }
}
