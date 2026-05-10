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
class UpdateAnswersViewModel @Inject constructor(
    private val repository: VaultRepository
) : ViewModel() {

    var uiState = mutableStateOf("")

    fun updateAnswers(
        c1: String, n1: String, conf1: String, // c = current, n = new, conf = confirm
        c2: String, n2: String, conf2: String,
        c3: String, n3: String, conf3: String
    ) {
        // 1. Check if any single field is empty
        val allFields = listOf(c1, n1, conf1, c2, n2, conf2, c3, n3, conf3)
        if (allFields.any { it.isBlank() }) {
            uiState.value = "ERROR_EMPTY"
            resetState()
            return
        }

        // 2. Check if the "New" and "Confirm" fields match for every question
        if (n1 != conf1 || n2 != conf2 || n3 != conf3) {
            uiState.value = "ERROR_MATCH"
            resetState()
            return
        }

        // 3. Check the database to make sure they know the current answers
        viewModelScope.launch {
            val settings = repository.getSettings()

            if (settings != null &&
                settings.answerOne == c1 &&
                settings.answerTwo == c2 &&
                settings.answerThree == c3) {

                // Success! Keep the same password, but update all 3 answers
                repository.saveSettings(
                    password = settings.password,
                    ans1 = n1,
                    ans2 = n2,
                    ans3 = n3
                )
                uiState.value = "SUCCESS"
            } else {
                uiState.value = "ERROR_CURRENT"
                resetState()
            }
        }
    }

    private fun resetState() {
        viewModelScope.launch {
            delay(3000) // Give them 3 seconds to read the error
            uiState.value = ""
        }
    }
}