package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.R
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.theme.*
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions

import com.simats.physiotherapist.ui.viewmodels.AuthViewModel
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.autofill.AutofillType
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var showSavedAccounts by remember { mutableStateOf(false) }
    
    val context = androidx.compose.ui.platform.LocalContext.current


    val isLoggedIn by viewModel.isLoggedIn.collectAsState(initial = false)
    val isLoading by viewModel.isLoading.collectAsState(initial = false)
    val error by viewModel.error.collectAsState(initial = null)
    val emailError by viewModel.emailError.collectAsState(initial = null)

    val userRole by viewModel.userRole.collectAsState(initial = null)
    val selectedRole by viewModel.selectedRole.collectAsState()

    val isFormValid = email.isNotEmpty() && password.isNotEmpty() && emailError == null

    val sheetState = rememberModalBottomSheetState()

    LaunchedEffect(isLoggedIn, userRole) {
        if (isLoggedIn && userRole != null) {
            val destination = when (userRole?.lowercase()) {
                "therapist" -> Screen.TherapistDashboard.route
                "admin" -> Screen.AdminHome.route
                else -> Screen.Home.route
            }
            navController.navigate(destination) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Background image
        Image(
            painter = painterResource(id = R.drawable.login_background),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.85f)))



        if (showSavedAccounts) {
            ModalBottomSheet(
                onDismissRequest = { showSavedAccounts = false },
                sheetState = sheetState,
                containerColor = PureWhite,
                dragHandle = {
                    Box(
                        modifier = Modifier
                            .padding(vertical = 12.dp)
                            .size(width = 32.dp, height = 4.dp)
                            .background(MedicalGrayLight, CircleShape)
                    )
                }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Google-like branding
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = MedicalBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "PhysioTrack Manager",
                        style = Typography.bodySmall.copy(color = MedicalGray, fontWeight = FontWeight.Medium)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Use your saved\npassword for PhysioTrack?",
                        style = Typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 28.sp
                        )
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    val savedAccounts = when (selectedRole) {
                        "therapist" -> listOf(
                            "dr.arjun.chennai@physio.com", "ganjinagarjuna872@gmail.com", "dr.sita.chennai@physio.com",
                            "dr.rohit.chennai@physio.com", "dr.priya.chennai@physio.com", "dr.karan.chennai@physio.com",
                            "dr.ananya.chennai@physio.com", "dr.sandeep.chennai@physio.com",
                            "dr.ram.hyderabad@physio.com", "dr.meera.hyderabad@physio.com", "dr.vijay.hyderabad@physio.com",
                            "dr.sneha.hyderabad@physio.com", "dr.aditya.hyderabad@physio.com",
                            "dr.lakshmi.hyderabad@physio.com", "dr.rajesh.hyderabad@physio.com",
                            "dr.mohan.bengaluru@physio.com", "dr.kavya.bengaluru@physio.com", "dr.rahul.bengaluru@physio.com",
                            "dr.pooja.bengaluru@physio.com", "dr.karthik.bengaluru@physio.com",
                            "dr.nikhil.bengaluru@physio.com", "dr.shweta.bengaluru@physio.com",
                            "dr.amit.mumbai@physio.com", "dr.neha.mumbai@physio.com", "dr.varun.mumbai@physio.com",
                            "dr.riya.mumbai@physio.com", "dr.yash.mumbai@physio.com",
                            "dr.manish.mumbai@physio.com", "dr.sunita.mumbai@physio.com",
                            "dr.vikas.delhi@physio.com", "dr.anjali.delhi@physio.com", "dr.rohan.delhi@physio.com",
                            "dr.tanya.delhi@physio.com", "dr.kabir.delhi@physio.com",
                            "dr.parth.delhi@physio.com", "dr.rashmi.delhi@physio.com"
                        )
                        else -> listOf(
                            "nagarjunan1487.sse@saveetha.com",
                            "sai872@gmail.com",
                            "ganjinagarjuna8@gmail.com"
                        )
                    }
                    
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(bottom = 16.dp)
                    ) {
                        Text(
                            text = "Quick Select (${selectedRole.replaceFirstChar { it.uppercase() }})",
                            style = Typography.bodySmall.copy(color = MedicalBlue, fontWeight = FontWeight.Bold),
                            modifier = Modifier.padding(bottom = 12.dp).align(Alignment.Start)
                        )
                        savedAccounts.forEach { acc ->
                            Surface(
                                onClick = {
                                    email = acc
                                    val savedPassword = viewModel.getSavedPassword(acc)
                                    password = savedPassword ?: when {
                                        selectedRole == "therapist" -> "doctor123"
                                        acc == "dr.arjun@physio.com" -> "12345"
                                        else -> "123" // default for patients and initial accounts
                                    }
                                    viewModel.validateEmail(acc)
                                    showSavedAccounts = false
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = OffWhite
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(MedicalBlue.copy(alpha = 0.1f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = MedicalBlue,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column {
                                        Text(
                                            text = acc,
                                            style = Typography.bodyLarge.copy(fontWeight = FontWeight.Medium, fontSize = 14.sp)
                                        )
                                        Text(
                                            text = "••••••",
                                            style = Typography.bodySmall.copy(color = MedicalGray)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    
                    TextButton(
                        onClick = { showSavedAccounts = false },
                        modifier = Modifier.align(Alignment.Start).padding(top = 8.dp, bottom = 16.dp)
                    ) {
                        Text("Cancel", color = MedicalGray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }



    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        
        Text(
            text = "Welcome Back",
            style = Typography.headlineLarge.copy(
                color = MedicalBlack,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp
            )
        )
        Text(
            text = "Sign in as ${selectedRole.replaceFirstChar { it.uppercase() }}",
            style = Typography.bodyLarge.copy(color = MedicalBlue, fontWeight = FontWeight.Medium)
        )

        Spacer(modifier = Modifier.height(48.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { 
                email = it
                viewModel.validateEmail(it)
            },
            label = { Text("Email Address") },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MedicalBlue) },
            interactionSource = remember { MutableInteractionSource() }.also { 
                LaunchedEffect(it) {
                    it.interactions.collect { interaction ->
                        if (interaction is FocusInteraction.Focus) {
                            showSavedAccounts = true
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().autofill(
                autofillTypes = listOf(AutofillType.EmailAddress),
                onFill = { email = it }
            ),
            shape = RoundedCornerShape(16.dp),
            isError = emailError != null,
            supportingText = { emailError?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MedicalBlue,
                unfocusedBorderColor = MedicalGrayLight,
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MedicalBlue) },
            trailingIcon = {
                val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = null, tint = MedicalBlue)
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth().autofill(
                autofillTypes = listOf(AutofillType.Password),
                onFill = { password = it }
            ),
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { if (isFormValid) viewModel.login(email, password) }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MedicalBlue,
                unfocusedBorderColor = MedicalGrayLight,
                focusedContainerColor = PureWhite,
                unfocusedContainerColor = PureWhite
            )
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(onClick = { navController.navigate(Screen.ForgotPassword.route) }) {
                Text("Forgot Password?", color = MedicalBlue, fontWeight = FontWeight.Bold)
            }
        }

        error?.let {
            Text(
                text = it,
                color = Color.Red,
                style = Typography.bodySmall,
                modifier = Modifier.padding(vertical = 4.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { viewModel.login(email, password) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MedicalBlue,
                disabledContainerColor = MedicalBlue.copy(alpha = 0.5f)
            ),
            enabled = !isLoading && isFormValid
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
            } else {
                Text("Login", style = Typography.titleLarge.copy(color = PureWhite))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Don't have an account?", color = MedicalGray)
            TextButton(onClick = { navController.navigate(Screen.SignUp.route) }) {
                Text("Sign Up", color = MedicalBlue, fontWeight = FontWeight.Bold)
            }
        }
    }
    } // end Box
}
