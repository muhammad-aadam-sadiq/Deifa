package com.madlab.deifa_vault.domain.repository

import com.madlab.deifa_vault.data.local.entity.VaultSettings

interface VaultRepository {
    suspend fun getSettings(): VaultSettings?
    // Updated to accept the password and 3 answers
    suspend fun saveSettings(password: String, ans1: String, ans2: String, ans3: String)
}