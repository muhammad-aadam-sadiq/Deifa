package com.madlab.deifa_vault.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.madlab.deifa_vault.presentation.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onNavigateToHome: () -> Unit,
    onNavigateToForgot: () -> Unit
) {
    val password = viewModel.password.value
    val loginState = viewModel.loginState.value

    // Grab the lockout states from your ViewModel
    val isLocked = viewModel.isResetLocked.value
    val timeLeft = viewModel.lockTimeRemaining.value

    val deifaBlue = Color(0xFF0066FF)

    // State to control the Rules Dialog
    var showRulesDialog by remember { mutableStateOf(false) }

    LaunchedEffect(loginState) {
        if (loginState == "UNLOCKED") {
            onNavigateToHome()
        }
    }

    // --- 1. THE SECURITY RULES DIALOG ---
    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            title = {
                Text("Security Reset Rules", fontWeight = FontWeight.Bold, color = deifaBlue)
            },
            text = {
                Text("To reset your password, you must answer 3 security questions. " +
                        "You will have exactly 60 seconds to complete the check. " +
                        "The reset button will be disabled for 60 seconds once you proceed.", color = Color.Black)
            },
            confirmButton = {
                TextButton(onClick = {
                    showRulesDialog = false
                    viewModel.startResetCooldown() // Start the lockout timer
                    onNavigateToForgot()           // Go to the reset screen
                }) {
                    Text("OK", color = deifaBlue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRulesDialog = false }) {
                    Text("CANCEL", color = Color.Gray)
                }
            },
            containerColor = Color.White,
            shape = RoundedCornerShape(16.dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.weight(0.8f))

        // App Icon Placeholder
        Surface(
            modifier = Modifier.size(120.dp),
            shape = RoundedCornerShape(24.dp),
            color = deifaBlue
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("D", color = Color.White, fontSize = 72.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = "Deifa", fontSize = 42.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Text(text = "Secure your Memories!", fontSize = 18.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(48.dp))

        // Password Input Field
        OutlinedTextField(
            value = password,
            onValueChange = { viewModel.password.value = it },
            label = { Text("Enter Password") }, // The color is now handled by 'colors' below
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                // 1. COLORS WHEN CLICKED (FOCUSED)
                focusedBorderColor = deifaBlue,
                focusedLabelColor = deifaBlue,
                cursorColor = deifaBlue,

                // 2. COLORS BY DEFAULT (UNFOCUSED)
                unfocusedBorderColor = Color.Black,
                unfocusedLabelColor = Color.Black,

                // Ensure the text itself stays black
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black
            ),
            singleLine = true,
            isError = loginState == "ERROR"
        )

        if (loginState == "ERROR") {
            Text(
                text = "Incorrect Password",
                color = Color.Red,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.Start).padding(start = 16.dp, top = 4.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Unlock Button
        Button(
            onClick = { viewModel.onUnlockClicked() },
            modifier = Modifier.width(160.dp).height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = deifaBlue),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("UNLOCK", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.weight(1f))

        // --- 2. DYNAMIC RESET TEXT WITH LOCKOUT LOGIC ---
        val resetText = buildAnnotatedString {
            if (isLocked) {
                // Show countdown if locked
                append("Reset unavailable for ")
                withStyle(style = SpanStyle(color = Color.Red, fontWeight = FontWeight.Bold)) {
                    append("${timeLeft}s")
                }
            } else {
                // Show normal prompt if available
                append("Forgot your Password? Click ")
                withStyle(style = SpanStyle(color = Color.Red, fontWeight = FontWeight.Bold)) {
                    append("Reset.")
                }
            }
        }

        Text(
            text = resetText,
            fontSize = 14.sp,
            color = Color.Black,
            modifier = Modifier
                .padding(bottom = 32.dp)
                .clickable(enabled = !isLocked) { // Disable the click if locked!
                    showRulesDialog = true
                }
        )
    }
}