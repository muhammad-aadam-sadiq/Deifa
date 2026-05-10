package com.madlab.deifa_vault.di

import android.app.Application
import androidx.room.Room
import com.madlab.deifa_vault.data.local.DeifaDatabase
import com.madlab.deifa_vault.data.local.dao.VaultDao
import com.madlab.deifa_vault.data.repository.VaultRepositoryImpl
import com.madlab.deifa_vault.domain.repository.VaultRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // 1. Provides the Database
    @Provides
    @Singleton
    fun provideDeifaDatabase(@dagger.hilt.android.qualifiers.ApplicationContext context: android.content.Context): DeifaDatabase {
        return Room.databaseBuilder(
            context,
            DeifaDatabase::class.java,
            "deifa_vault.db"
        ).build()
    }

    // 2. Provides the DAO
    @Provides
    @Singleton
    fun provideVaultDao(db: DeifaDatabase): VaultDao {
        return db.vaultDao
    }

    // 3. Provides the Repository (Notice how it is safely INSIDE the bracket!)
    @Provides
    @Singleton
    fun provideVaultRepository(dao: VaultDao): VaultRepository {
        return VaultRepositoryImpl(dao)
    }
}