package com.example.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.components.LuxeButton
import com.example.components.LuxePasswordField
import com.example.components.LuxeTextField
import com.example.navigation.Screen
import com.example.presentation.LuxeViewModel
import com.example.ui.theme.*

// ==========================================
// 1. LOGIN SCREEN
// ==========================================

@Composable
fun LoginScreen(
    viewModel: LuxeViewModel,
    onNavigateNext: (String) -> Unit,
    onForgotPasswordClick: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("eleonora.vance@vanguard.com") }
    var password by remember { mutableStateOf("••••••••") }
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "✨",
                fontSize = 40.sp,
                color = LuxeGold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "AURA PRIVATE SALON",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Light,
                    letterSpacing = 2.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Please authenticate to open the vault.",
                style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(36.dp))

            if (authError != null) {
                Text(
                    text = authError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 8.dp),
                    textAlign = TextAlign.Center
                )
            }

            // Form inputs
            LuxeTextField(
                value = email,
                onValueChange = { email = it },
                label = "SECURE E-MAIL ADDRESS",
                placeholder = "yourname@luxury.com",
                leadingIcon = Icons.Default.Email,
                keyboardType = KeyboardType.Email,
                testTag = "login_email_input"
            )
            Spacer(modifier = Modifier.height(16.dp))
            LuxePasswordField(
                value = password,
                onValueChange = { password = it },
                label = "ACCESS CODE / PASSWORD",
                testTag = "login_password_input"
            )

            // Forgot Access Code
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = "Forgot Access Code?",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = LuxeGold,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .clickable { onForgotPasswordClick() }
                        .testTag("forgot_password_link")
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Primary action
            LuxeButton(
                text = "Secure Entrance",
                onClick = {
                    viewModel.authenticateConnoisseur(email, password) {
                        onNavigateNext(Screen.Main.route)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "login_submit_button"
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Create Account invitation
            Row(
                modifier = Modifier.padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "New to our Private Salon? ",
                    style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray)
                )
                Text(
                    text = "Request Invitation",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = LuxeGold,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .clickable { onRegisterClick() }
                        .testTag("register_link")
                )
            }
        }
    }
}

// ==========================================
// 2. REGISTER SCREEN
// ==========================================

@Composable
fun RegisterScreen(
    viewModel: LuxeViewModel,
    onNavigateBack: () -> Unit,
    onRegisterSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val scrollState = rememberScrollState()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "✨",
                fontSize = 40.sp,
                color = LuxeGold
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "REQUEST INVITATION",
                style = MaterialTheme.typography.displaySmall.copy(
                    fontWeight = FontWeight.Light,
                    letterSpacing = 2.sp
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Register for exclusive access to Aura collections.",
                style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(24.dp))

            if (authError != null) {
                Text(
                    text = authError ?: "",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 8.dp),
                    textAlign = TextAlign.Center
                )
            }

            // Inputs
            LuxeTextField(
                value = name,
                onValueChange = { name = it },
                label = "FULL CONNOISSEUR NAME",
                placeholder = "Eleonora Vance",
                leadingIcon = Icons.Default.Person,
                testTag = "register_name_input"
            )
            Spacer(modifier = Modifier.height(16.dp))
            LuxeTextField(
                value = email,
                onValueChange = { email = it },
                label = "SECURE E-MAIL ADDRESS",
                placeholder = "eleonora@vanguard.com",
                leadingIcon = Icons.Default.Email,
                keyboardType = KeyboardType.Email,
                testTag = "register_email_input"
            )
            Spacer(modifier = Modifier.height(16.dp))
            LuxePasswordField(
                value = password,
                onValueChange = { password = it },
                label = "CHOOSE ACCESS PASSWORD",
                testTag = "register_password_input"
            )
            Spacer(modifier = Modifier.height(16.dp))
            LuxePasswordField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "RE-ENTER PASSWORD",
                testTag = "register_confirm_password_input"
            )
            Spacer(modifier = Modifier.height(24.dp))

            // Submit request
            LuxeButton(
                text = "Submit Application",
                onClick = {
                    if (email.isNotBlank() && name.isNotBlank() && password.isNotBlank()) {
                        viewModel.registerConnoisseur(email, name, password) {
                            onRegisterSuccess()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "register_submit_button"
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Switch to Login
            Row(
                modifier = Modifier.padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Already registered? ",
                    style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray)
                )
                Text(
                    text = "AURA Login",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = LuxeGold,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .clickable { onNavigateBack() }
                        .testTag("back_to_login_link")
                )
            }
        }
    }
}

// ==========================================
// 3. FORGOT PASSWORD SCREEN
// ==========================================

@Composable
fun ForgotPasswordScreen(
    viewModel: LuxeViewModel,
    onNavigateBack: () -> Unit,
    onSubmitRecovery: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var email by remember { mutableStateOf("") }
    var recoverySent by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "✨",
                fontSize = 40.sp,
                color = LuxeGold
            )
            Spacer(modifier = Modifier.height(24.dp))
            
            if (!recoverySent) {
                Text(
                    text = "RECOVER ACCESS CODE",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Light,
                        letterSpacing = 2.sp
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Enter your registered email below. We will send private security protocols to recover your vault entrance key.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(48.dp))

                LuxeTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "REGISTERED E-MAIL ADDRESS",
                    placeholder = "connoisseur@luxury.com",
                    leadingIcon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email,
                    testTag = "forgot_email_input"
                )
                Spacer(modifier = Modifier.height(32.dp))

                LuxeButton(
                    text = "Send Secure Protocol",
                    onClick = {
                        if (email.isNotBlank()) {
                            viewModel.recoverAccessCode(email) {
                                recoverySent = true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "forgot_submit_button"
                )
            } else {
                Text(
                    text = "PROTOCOL DISPATCHED",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.Light,
                        color = LuxeGold,
                        letterSpacing = 2.sp
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "An encrypted recovery cipher has been securely dispatched to $email. Please inspect your inbox shortly.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = LuxeMediumGray),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            Text(
                text = "Back to Login",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = LuxeGold,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier
                    .clickable { onNavigateBack() }
                    .testTag("forgot_back_to_login_button")
            )
        }
    }
}
