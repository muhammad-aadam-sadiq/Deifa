package com.madlab.deifa_vault.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.madlab.deifa_vault.presentation.viewmodel.SecurityCheckViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecurityCheckScreen(
    onBackClick: () -> Unit,
    viewModel: SecurityCheckViewModel = hiltViewModel() // <-- THE BRAIN
) {
    val deifaBlue = Color(0xFF0066FF)
    val timerRed = Color(0xFFCC0000)

    // Change this line inside the SecurityCheckScreen function:
    var timeLeft by remember { mutableStateOf(60) } // Exactly 60 seconds

    // Timer Logic (If it hits 0, it auto-kicks them out for security!)
    LaunchedEffect(timeLeft) {
        if (timeLeft > 0) {
            delay(1000)
            timeLeft--
        } else {
            onBackClick() // Kicks them back to login when timer hits 0
        }
    }

    var ans1 by remember { mutableStateOf("") }
    var ans2 by remember { mutableStateOf("") }
    var ans3 by remember { mutableStateOf("") }

    val uiState = viewModel.uiState.value

    // Auto-navigate back to login after showing success message
    LaunchedEffect(uiState) {
        if (uiState == "SUCCESS") {
            delay(3000) // Give them 3 seconds to read the success message
            onBackClick()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Security Check", color = Color.White, fontSize = 20.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = deifaBlue)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // The Red Timer
            Text(
                text = "${timeLeft}s",
                fontSize = 64.sp,
                fontWeight = FontWeight.Bold,
                color = timerRed
            )

            Spacer(modifier = Modifier.height(32.dp))

            SecurityQuestionField("Q1: Who is your favorite person?", ans1) { ans1 = it }
            Spacer(modifier = Modifier.height(20.dp))

            SecurityQuestionField("Q2: What is your favorite pet's name?", ans2) { ans2 = it }
            Spacer(modifier = Modifier.height(20.dp))

            SecurityQuestionField("Q3: What is your favorite place?", ans3) { ans3 = it }

            // Dynamic Messages
            val message = when (uiState) {
                "ERROR_EMPTY" -> "Please answer all questions."
                "ERROR_INCORRECT" -> "Answers do not match our records."
                "SUCCESS" -> "Verified! Password reset to: 1234"
                else -> ""
            }

            if (message.isNotEmpty()) {
                Text(
                    text = message,
                    color = if (uiState == "SUCCESS") Color(0xFF009900) else Color.Red, // Green for success, Red for error
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(32.dp))
            }

            // Verify Button (Disappears if they succeed so they can't spam it)
            if (uiState != "SUCCESS") {
                Button(
                    onClick = {
                        viewModel.verifyAndReset(ans1, ans2, ans3)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = deifaBlue),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("VERIFY & RESET PASSWORD", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
fun SecurityQuestionField(question: String, answer: String, onAnswerChange: (String) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = question, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.Black)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = answer,
            onValueChange = onAnswerChange,
            placeholder = { Text("Answer", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Gray,
                cursorColor = Color(0xFF0066FF)
            ),
            singleLine = true
        )
    }
}