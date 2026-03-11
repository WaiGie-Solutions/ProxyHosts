package com.waigiesolutions.proxyhosts.di

import com.waigiesolutions.proxyhosts.data.repository.HostEntryRepositoryImpl
import com.waigiesolutions.proxyhosts.domain.repository.HostEntryRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.waigiesolutions.proxyhosts.util.KoverIgnore
import javax.inject.Singleton

@KoverIgnore
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindHostEntryRepository(
        impl: HostEntryRepositoryImpl
    ): HostEntryRepository
}
