package com.madlab.deifa_vault.presentation.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.madlab.deifa_vault.domain.repository.VaultRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val repository: VaultRepository
) : ViewModel() {

    // Tracks the current state to show the user messages
    var uiState = mutableStateOf("")

    fun updatePassword(current: String, newPass: String, confirmPass: String) {
        if (current.isBlank() || newPass.isBlank() || confirmPass.isBlank()) {
            uiState.value = "ERROR_EMPTY"
            resetState()
            return
        }

        if (newPass != confirmPass) {
            uiState.value = "ERROR_MATCH"
            resetState()
            return
        }

        viewModelScope.launch {
            val settings = repository.getSettings()

            // Check if the current password they typed matches the database
            if (settings != null && settings.password == current) {
                // Success! Save the new password but keep their existing security answers
                repository.saveSettings(
                    password = newPass,
                    ans1 = settings.answerOne,
                    ans2 = settings.answerTwo,
                    ans3 = settings.answerThree
                )
                uiState.value = "SUCCESS"
            } else {
                uiState.value = "ERROR_CURRENT"
                resetState()
            }
        }
    }

    // Clears the error messages after 2 seconds
    private fun resetState() {
        viewModelScope.launch {
            delay(2000)
            uiState.value = ""
        }
    }
}