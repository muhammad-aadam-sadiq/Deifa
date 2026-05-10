package com.madlab.deifa_vault.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "vault_settings")
data class VaultSettings(
    @PrimaryKey val id: Int = 1,
    val password: String,
    val answerOne: String,
    val answerTwo: String,
    val answerThree: String
)