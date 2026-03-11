package com.waigiesolutions.proxyhosts.di

import android.content.Context
import androidx.room.Room
import com.waigiesolutions.proxyhosts.data.local.AppDatabase
import com.waigiesolutions.proxyhosts.data.local.dao.HostEntryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import com.waigiesolutions.proxyhosts.util.KoverIgnore
import javax.inject.Singleton

@KoverIgnore
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "proxy_hosts_db"
        ).build()
    }

    @Provides
    fun provideHostEntryDao(database: AppDatabase): HostEntryDao {
        return database.hostEntryDao()
    }
}
