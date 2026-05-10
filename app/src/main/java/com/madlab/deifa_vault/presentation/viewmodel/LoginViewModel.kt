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
class LoginViewModel @Inject constructor(
    private val repository: VaultRepository
) : ViewModel() {

    var password = mutableStateOf("")
    var loginState = mutableStateOf("")

    // ... existing variables ...
    var isResetLocked = mutableStateOf(false)
    var lockTimeRemaining = mutableStateOf(0)

    fun startResetCooldown() {
        isResetLocked.value = true
        lockTimeRemaining.value = 60

        viewModelScope.launch {
            while (lockTimeRemaining.value > 0) {
                delay(1000)
                lockTimeRemaining.value -= 1
            }
            isResetLocked.value = false
        }
    }

    fun onUnlockClicked() {
        viewModelScope.launch {
            val settings = repository.getSettings()

            if (settings == null) {
                // FIRST TIME EVER OPENING APP: Save their password and put in dummy answers
                repository.saveSettings(
                    password = password.value,
                    ans1 = "Default 1",
                    ans2 = "Default 2",
                    ans3 = "Default 3"
                )
                loginState.value = "UNLOCKED"
            } else if (settings.password == password.value) { // <-- Updated to check settings.password
                // SUCCESS
                loginState.value = "UNLOCKED"
            } else {
                // FAILURE
                loginState.value = "ERROR"
                delay(1500)
                loginState.value = ""
                password.value = ""
            }
        }
    }
}