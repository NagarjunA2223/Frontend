package com.simats.physiotherapist.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.simats.physiotherapist.R
import com.simats.physiotherapist.ui.theme.*
import com.simats.physiotherapist.ui.navigation.Screen
import com.simats.physiotherapist.ui.viewmodels.AuthViewModel
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.autofill.AutofillType
import kotlinx.coroutines.delay

@OptIn(ExperimentalComposeUiApi::class, ExperimentalMaterial3Api::class)
@Composable
fun WelcomeScreen(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.onboarding_physio),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.8f)))

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(240.dp).clip(CircleShape).background(MedicalBlueLight.copy(alpha = 0.7f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Healing, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(120.dp))
        }
        
        // ... (rest of WelcomeScreen remains same but button navigation changes)
        Spacer(modifier = Modifier.height(64.dp))
        Text(text = "PhysioTrack AI", style = Typography.headlineLarge.copy(fontSize = 32.sp, color = MedicalBlue, fontWeight = FontWeight.Bold))
        Text(text = "Professional therapy at your doorstep", style = Typography.bodyLarge.copy(color = MedicalGray), textAlign = TextAlign.Center)

        Spacer(modifier = Modifier.height(80.dp))
        Button(
            onClick = { navController.navigate(Screen.Onboarding1.route) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
        ) {
            Text("Get Started", style = Typography.titleLarge.copy(color = PureWhite))
        }
    }
    } // end Box
}

@Composable
fun UserSelectionScreen(navController: NavController, viewModel: AuthViewModel) {
    Column(
        modifier = Modifier.fillMaxSize().background(PureWhite).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to PhysioTrack",
            style = Typography.headlineMedium.copy(fontWeight = FontWeight.Bold, color = MedicalBlack)
        )
        Text(
            text = "How would you like to use the app?",
            style = Typography.bodyLarge.copy(color = MedicalGray)
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        // Selection Cards
        UserTypeCard(
            title = "I'm a Patient",
            description = "Book home therapy and track my recovery",
            icon = Icons.Default.Person,
            color = MedicalBlue,
            onClick = {
                viewModel.setSelectedRole("patient")
                navController.navigate(Screen.Login.route)
            }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        UserTypeCard(
            title = "I'm a Therapist",
            description = "Manage bookings and provide care locally",
            icon = Icons.Default.MedicalServices,
            color = MedicalGreen,
            onClick = {
                viewModel.setSelectedRole("therapist")
                navController.navigate(Screen.Login.route)
            }
        )
    }
}

@Composable
fun UserTypeCard(title: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector, color: Color, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(120.dp),
        shape = RoundedCornerShape(24.dp),
        color = OffWhite,
        border = BorderStroke(1.dp, MedicalGrayLight.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(56.dp).clip(CircleShape).background(color.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.width(20.dp))
            Column {
                Text(text = title, style = Typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = MedicalBlack))
                Text(text = description, style = Typography.bodySmall.copy(color = MedicalGray))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun SignUpScreen(navController: NavController, viewModel: AuthViewModel) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    
    // Therapist Fields
    var specialty by remember { mutableStateOf("") }
    var experience by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    var hospital by remember { mutableStateOf("") }

    val registrationSuccess by viewModel.registrationSuccess.collectAsState(initial = false)
    val isLoading by viewModel.isLoading.collectAsState(initial = false)
    val error by viewModel.error.collectAsState(initial = null)
    val emailError by viewModel.emailError.collectAsState(initial = null)
    val phoneError by viewModel.phoneError.collectAsState(initial = null)
    val passwordError by viewModel.passwordError.collectAsState(initial = null)

    val selectedRole by viewModel.selectedRole.collectAsState()

    // Strong password check
    val hasUpper = password.any { it.isUpperCase() }
    val hasLower = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }
    val specialChars = setOf('!','@','#','$','%','^','&','*','(',')','-','_','+','=','[',']','{','}','|',';',':',',','.','<','>','/','?')
    val hasSpecial = password.any { it in specialChars }
    val isStrongPassword = password.length >= 8 && hasUpper && hasLower && hasDigit && hasSpecial

    val isFormValid = name.length >= 3 && email.isNotEmpty() && phone.length == 10 && isStrongPassword && 
                     emailError == null && phoneError == null && passwordError == null &&
                     (selectedRole == "patient" || (specialty.isNotEmpty() && city.isNotEmpty() && area.isNotEmpty()))

    LaunchedEffect(registrationSuccess) {
        if (registrationSuccess) {
            navController.navigate(Screen.Login.route)
            viewModel.resetRegistrationStatus()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = "Create Account",
            style = Typography.headlineLarge.copy(color = MedicalBlack, fontWeight = FontWeight.Bold)
        )
        Text(
            text = "Joining as ${selectedRole.replaceFirstChar { it.uppercase() }}",
            style = Typography.bodyLarge.copy(color = MedicalBlue, fontWeight = FontWeight.Medium)
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth().autofill(
                autofillTypes = listOf(AutofillType.Username),
                onFill = { name = it }
            ),
            shape = RoundedCornerShape(16.dp),
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null, tint = MedicalBlue) },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = email,
            onValueChange = { 
                email = it
                viewModel.validateEmail(it)
            },
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth().autofill(
                autofillTypes = listOf(AutofillType.EmailAddress),
                onFill = { email = it }
            ),
            shape = RoundedCornerShape(16.dp),
            isError = emailError != null,
            supportingText = { emailError?.let { Text(it) } },
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MedicalBlue) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = phone,
            onValueChange = { if (it.length <= 10) phone = it },
            label = { Text("Phone Number") },
            modifier = Modifier.fillMaxWidth().autofill(
                autofillTypes = listOf(AutofillType.PhoneNumber),
                onFill = { phone = it }
            ),
            shape = RoundedCornerShape(16.dp),
            isError = phoneError != null,
            supportingText = { phoneError?.let { Text(it) } },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null, tint = MedicalBlue) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth().autofill(
                autofillTypes = listOf(AutofillType.Password),
                onFill = { password = it }
            ),
            shape = RoundedCornerShape(16.dp),
            isError = passwordError != null,
            supportingText = { passwordError?.let { Text(it) } },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MedicalBlue) },
            trailingIcon = {
                val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = null, tint = MedicalBlue)
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = { if (isFormValid) {
                    viewModel.signup(
                        name, email, phone, password, selectedRole,
                        specialty.ifEmpty { null },
                        experience.toIntOrNull(),
                        price.toIntOrNull(),
                        city.ifEmpty { null },
                        area.ifEmpty { null },
                        hospital.ifEmpty { null }
                    )
                }}
            ),
            singleLine = true
        )

        // Password Strength Rules
        if (password.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = OffWhite
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Password Requirements",
                        style = Typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MedicalBlack),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    PasswordRuleItem("At least 8 characters", password.length >= 8)
                    PasswordRuleItem("One uppercase letter (A-Z)", hasUpper)
                    PasswordRuleItem("One lowercase letter (a-z)", hasLower)
                    PasswordRuleItem("One number (0-9)", hasDigit)
                    PasswordRuleItem("One special character (!@#\$%^&*)", hasSpecial)
                }
            }
        }

        // Therapist Additional Fields
        if (selectedRole == "therapist") {
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = specialty,
                onValueChange = { specialty = it },
                label = { Text("Specialty (e.g. Sports, Neuro)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Star, contentDescription = null, tint = MedicalBlue) },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = experience,
                    onValueChange = { experience = it },
                    label = { Text("Exp (Years)") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price (₹)") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("City") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.LocationCity, contentDescription = null, tint = MedicalBlue) },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = area,
                onValueChange = { area = it },
                label = { Text("Area / Locality") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Place, contentDescription = null, tint = MedicalBlue) },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(16.dp))
            OutlinedTextField(
                value = hospital,
                onValueChange = { hospital = it },
                label = { Text("Hospital / Clinic (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = null, tint = MedicalBlue) },
                singleLine = true
            )
        }

        error?.let {
            Text(text = it, color = Color.Red, modifier = Modifier.padding(top = 16.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { 
                viewModel.signup(
                    name, email, phone, password, selectedRole,
                    specialty.ifEmpty { null },
                    experience.toIntOrNull(),
                    price.toIntOrNull(),
                    city.ifEmpty { null },
                    area.ifEmpty { null },
                    hospital.ifEmpty { null }
                ) 
            },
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
                Text("Sign Up", style = Typography.titleLarge.copy(color = PureWhite))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row {
            Text("Already have an account? ", color = MedicalGray)
            Text(
                text = "Login",
                color = MedicalBlue,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { navController.navigate(Screen.Login.route) }
            )
        }
    }
}

@Composable
fun OTPScreen(navController: NavController, viewModel: AuthViewModel) {
    var otpValues = remember { mutableStateListOf("", "", "", "") }
    val focusRequesters = remember { List(4) { FocusRequester() } }
    val focusManager = LocalFocusManager.current
    val currentEmail by viewModel.currentEmail.collectAsState()
    val error by viewModel.error.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(MedicalBlueLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.MarkEmailRead, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(40.dp))
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = "OTP Verification", style = Typography.headlineLarge.copy(fontWeight = FontWeight.Bold))
        Text(
            text = "Code sent to $currentEmail",
            style = Typography.bodyLarge.copy(color = MedicalGray),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(48.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (i in 0..3) {
                OTPBox(
                    value = otpValues[i],
                    onValueChange = { newValue ->
                        if (newValue.length <= 1) {
                            otpValues[i] = newValue
                            if (newValue.isNotEmpty() && i < 3) {
                                focusRequesters[i + 1].requestFocus()
                            }
                        }
                    },
                    focusRequester = focusRequesters[i]
                )
            }
        }

        error?.let {
            Text(
                text = it,
                color = Color.Red,
                style = Typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { 
                viewModel.verifyResetOtp(currentEmail, otpValues.joinToString("")) {
                    navController.navigate(Screen.ResetPassword.route)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue),
            enabled = otpValues.all { it.isNotEmpty() } && !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
            } else {
                Text("Verify & Proceed", style = Typography.titleLarge.copy(color = PureWhite))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        var timeLeft by remember { mutableIntStateOf(60) }
        LaunchedEffect(key1 = timeLeft) {
            if (timeLeft > 0) {
                delay(1000L)
                timeLeft--
            }
        }

        TextButton(
            onClick = { 
                viewModel.forgotPassword(currentEmail) {} 
                timeLeft = 60
            },
            enabled = !isLoading && timeLeft == 0
        ) {
            Text(
                text = if (timeLeft > 0) "Resend Code in ${timeLeft}s" else "Resend Code",
                color = if (isLoading || timeLeft > 0) MedicalGray else MedicalBlue,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OTPBox(
    value: String,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester
) {
    Surface(
        modifier = Modifier
            .size(60.dp)
            .focusRequester(focusRequester),
        shape = RoundedCornerShape(12.dp),
        color = OffWhite,
        border = BorderStroke(1.dp, if (value.isNotEmpty()) MedicalBlue else MedicalGrayLight)
    ) {
        Box(contentAlignment = Alignment.Center) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = Typography.headlineLarge.copy(textAlign = TextAlign.Center, color = MedicalBlue),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ForgotPasswordScreen(navController: NavController, viewModel: AuthViewModel) {
    var email by remember { mutableStateOf("") }
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        Icon(Icons.Default.LockReset, contentDescription = null, tint = MedicalBlue, modifier = Modifier.size(80.dp))
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = "Forgot Password?", style = Typography.headlineLarge.copy(fontWeight = FontWeight.Bold))
        Text(
            text = "Enter your email to receive recovery instructions",
            style = Typography.bodyLarge.copy(color = MedicalGray),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(40.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email Address") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null, tint = MedicalBlue) },
            enabled = !isLoading
        )

        error?.let {
            Text(text = it, color = Color.Red, modifier = Modifier.padding(top = 16.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { 
                viewModel.forgotPassword(email) {
                    navController.navigate(Screen.OTP.route)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue),
            enabled = email.isNotEmpty() && !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
            } else {
                Text("Send Instructions", style = Typography.titleLarge.copy(color = PureWhite))
            }
        }
        
        TextButton(onClick = { navController.popBackStack() }, modifier = Modifier.padding(top = 16.dp)) {
            Text("Back to Login", color = MedicalGray)
        }
    }
}

@Composable
fun ResetPasswordScreen(navController: NavController, viewModel: AuthViewModel) {
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val currentEmail by viewModel.currentEmail.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()

    // Strong password check
    val hasUpper = password.any { it.isUpperCase() }
    val hasLower = password.any { it.isLowerCase() }
    val hasDigit = password.any { it.isDigit() }
    val specialChars = setOf('!','@','#','$','%','^','&','*','(',')','-','_','+','=','[',']','{','}','|',';',':',',','.','<','>','/','?')
    val hasSpecial = password.any { it in specialChars }
    val isStrongPassword = password.length >= 8 && hasUpper && hasLower && hasDigit && hasSpecial

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        Text(text = "Reset Password", style = Typography.headlineLarge.copy(fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(40.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("New Password") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MedicalBlue) },
            visualTransformation = PasswordVisualTransformation()
        )

        // Password Strength Rules
        if (password.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = OffWhite
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Password Requirements",
                        style = Typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = MedicalBlack),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    PasswordRuleItem("At least 8 characters", password.length >= 8)
                    PasswordRuleItem("One uppercase letter (A-Z)", hasUpper)
                    PasswordRuleItem("One lowercase letter (a-z)", hasLower)
                    PasswordRuleItem("One number (0-9)", hasDigit)
                    PasswordRuleItem("One special character (!@#\$%^&*)", hasSpecial)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Confirm New Password") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null, tint = MedicalBlue) },
            visualTransformation = PasswordVisualTransformation()
        )

        error?.let {
            Text(
                text = it,
                color = Color.Red,
                style = Typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { 
                if (password == confirmPassword && isStrongPassword) {
                    viewModel.resetPassword(currentEmail, password) {
                        navController.navigate(Screen.ResetSuccess.route)
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue),
            enabled = isStrongPassword && password == confirmPassword && !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = PureWhite, modifier = Modifier.size(24.dp))
            } else {
                Text("Update Password", style = Typography.titleLarge.copy(color = PureWhite))
            }
        }
    }
}

@Composable
fun ResetSuccessScreen(navController: NavController) {
     Column(
        modifier = Modifier.fillMaxSize().background(PureWhite).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier.size(100.dp).clip(RoundedCornerShape(30.dp)).background(MedicalGreen.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Verified, contentDescription = null, tint = MedicalGreen, modifier = Modifier.size(60.dp))
        }
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = "All Set!", style = Typography.headlineLarge.copy(fontWeight = FontWeight.Bold))
        Text(text = "Your password has been successfully updated.", style = Typography.bodyLarge.copy(color = MedicalGray), textAlign = TextAlign.Center)
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Button(
            onClick = { navController.navigate(Screen.Login.route) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
        ) {
            Text("Continue to Login", style = Typography.titleLarge.copy(color = PureWhite))
        }
    }
}

@Composable
fun PasswordRuleItem(text: String, met: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.dp)
    ) {
        Icon(
            imageVector = if (met) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = null,
            tint = if (met) MedicalGreen else Color.Red.copy(alpha = 0.5f),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = Typography.bodySmall.copy(
                color = if (met) MedicalGreen else MedicalGray,
                fontWeight = if (met) FontWeight.Medium else FontWeight.Normal
            )
        )
    }
}
