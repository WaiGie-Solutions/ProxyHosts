package com.waigiesolutions.proxyhosts.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import com.waigiesolutions.proxyhosts.util.KoverIgnore
import javax.inject.Qualifier

@KoverIgnore
@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class IoDispatcher

@KoverIgnore
@Module
@InstallIn(SingletonComponent::class)
object DispatcherModule {
    @Provides
    @IoDispatcher
    fun provideIoDispatcher(): CoroutineDispatcher = Dispatchers.IO
}
