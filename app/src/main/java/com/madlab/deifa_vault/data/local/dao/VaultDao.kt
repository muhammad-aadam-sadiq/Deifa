package com.madlab.deifa_vault.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.madlab.deifa_vault.data.local.entity.VaultSettings

@Dao
interface VaultDao {
    // Retrieves the settings (returns null if the user hasn't set a PIN yet)
    @Query("SELECT * FROM vault_settings WHERE id = 1")
    suspend fun getVaultSettings(): VaultSettings?

    // Saves or overwrites the settings
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveVaultSettings(settings: VaultSettings)
}