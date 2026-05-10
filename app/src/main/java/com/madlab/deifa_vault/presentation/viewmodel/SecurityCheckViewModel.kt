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
class SecurityCheckViewModel @Inject constructor(
    private val repository: VaultRepository
) : ViewModel() {

    var uiState = mutableStateOf("")

    fun verifyAndReset(ans1: String, ans2: String, ans3: String) {
        if (ans1.isBlank() || ans2.isBlank() || ans3.isBlank()) {
            uiState.value = "ERROR_EMPTY"
            resetState()
            return
        }

        viewModelScope.launch {
            val settings = repository.getSettings()

            // Check if the typed answers match the database (ignoring uppercase/lowercase!)
            if (settings != null &&
                settings.answerOne.equals(ans1, ignoreCase = true) &&
                settings.answerTwo.equals(ans2, ignoreCase = true) &&
                settings.answerThree.equals(ans3, ignoreCase = true)) {

                // SUCCESS! They proved who they are.
                // Overwrite the forgotten password with "1234", but keep their answers safe.
                repository.saveSettings(
                    password = "1234",
                    ans1 = settings.answerOne,
                    ans2 = settings.answerTwo,
                    ans3 = settings.answerThree
                )
                uiState.value = "SUCCESS"
            } else {
                uiState.value = "ERROR_INCORRECT"
                resetState()
            }
        }
    }

    private fun resetState() {
        viewModelScope.launch {
            delay(3000)
            uiState.value = ""
        }
    }
}