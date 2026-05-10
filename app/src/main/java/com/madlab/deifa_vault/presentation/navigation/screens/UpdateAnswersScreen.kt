package com.madlab.deifa_vault.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.madlab.deifa_vault.presentation.viewmodel.UpdateAnswersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateAnswersScreen(
    onBackClick: () -> Unit,
    viewModel: UpdateAnswersViewModel = hiltViewModel() // <-- THE BRAIN
) {
    val deifaBlue = Color(0xFF0066FF)

    var q1Current by remember { mutableStateOf("") }
    var q1New by remember { mutableStateOf("") }
    var q1Confirm by remember { mutableStateOf("") }

    var q2Current by remember { mutableStateOf("") }
    var q2New by remember { mutableStateOf("") }
    var q2Confirm by remember { mutableStateOf("") }

    var q3Current by remember { mutableStateOf("") }
    var q3New by remember { mutableStateOf("") }
    var q3Confirm by remember { mutableStateOf("") }

    val uiState = viewModel.uiState.value

    // Auto-navigate back to vault on success
    LaunchedEffect(uiState) {
        if (uiState == "SUCCESS") {
            onBackClick()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Update Security Questions", color = Color.White, fontSize = 20.sp) },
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
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            UpdateQuestionBlock(
                question = "Q1: Who is your favorite person?",
                currentAns = q1Current, onCurrentChange = { q1Current = it },
                newAns = q1New, onNewChange = { q1New = it },
                confirmAns = q1Confirm, onConfirmChange = { q1Confirm = it }
            )

            Divider(modifier = Modifier.padding(vertical = 24.dp), color = Color.LightGray.copy(alpha = 0.5f))

            UpdateQuestionBlock(
                question = "Q2: What is your favorite pet's name?",
                currentAns = q2Current, onCurrentChange = { q2Current = it },
                newAns = q2New, onNewChange = { q2New = it },
                confirmAns = q2Confirm, onConfirmChange = { q2Confirm = it }
            )

            Divider(modifier = Modifier.padding(vertical = 24.dp), color = Color.LightGray.copy(alpha = 0.5f))

            UpdateQuestionBlock(
                question = "Q3: What is your favorite place?",
                currentAns = q3Current, onCurrentChange = { q3Current = it },
                newAns = q3New, onNewChange = { q3New = it },
                confirmAns = q3Confirm, onConfirmChange = { q3Confirm = it }
            )

            // Dynamic Error Message
            val errorMessage = when (uiState) {
                "ERROR_EMPTY" -> "Please fill out all fields."
                "ERROR_MATCH" -> "New answers do not match confirmations."
                "ERROR_CURRENT" -> "Incorrect current answers."
                else -> ""
            }

            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = Color.Red,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Save Button
            Button(
                onClick = {
                    // Send all 9 fields to the ViewModel!
                    viewModel.updateAnswers(
                        q1Current, q1New, q1Confirm,
                        q2Current, q2New, q2Confirm,
                        q3Current, q3New, q3Confirm
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = deifaBlue),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("SAVE SECURITY QUESTIONS", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun UpdateQuestionBlock(
    question: String,
    currentAns: String, onCurrentChange: (String) -> Unit,
    newAns: String, onNewChange: (String) -> Unit,
    confirmAns: String, onConfirmChange: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = question, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.Black)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = currentAns, onValueChange = onCurrentChange,
            placeholder = { Text("Current Answer", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Black, unfocusedBorderColor = Color.Gray),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = newAns, onValueChange = onNewChange,
            placeholder = { Text("New Answer", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Black, unfocusedBorderColor = Color.Gray),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = confirmAns, onValueChange = onConfirmChange,
            placeholder = { Text("Confirm New Answer", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color.Black, unfocusedBorderColor = Color.Gray),
            singleLine = true
        )
    }
}