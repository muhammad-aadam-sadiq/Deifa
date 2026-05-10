package com.madlab.deifa_vault.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.madlab.deifa_vault.data.local.dao.VaultDao
import com.madlab.deifa_vault.data.local.entity.VaultSettings

@Database(
    entities = [VaultSettings::class],
    version = 1,
    exportSchema = false
)
abstract class DeifaDatabase : RoomDatabase() {
    abstract val vaultDao: VaultDao
}