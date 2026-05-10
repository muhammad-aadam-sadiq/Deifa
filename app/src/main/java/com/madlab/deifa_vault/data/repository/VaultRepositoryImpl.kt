package com.madlab.deifa_vault.data.repository

import com.madlab.deifa_vault.data.local.dao.VaultDao
import com.madlab.deifa_vault.data.local.entity.VaultSettings
import com.madlab.deifa_vault.domain.repository.VaultRepository
import javax.inject.Inject

class VaultRepositoryImpl @Inject constructor(
    private val dao: VaultDao
) : VaultRepository {

    override suspend fun getSettings(): VaultSettings? {
        return dao.getVaultSettings()
    }

    override suspend fun saveSettings(password: String, ans1: String, ans2: String, ans3: String) {
        val settings = VaultSettings(
            password = password,
            answerOne = ans1,
            answerTwo = ans2,
            answerThree = ans3
        )
        dao.saveVaultSettings(settings)
    }
}