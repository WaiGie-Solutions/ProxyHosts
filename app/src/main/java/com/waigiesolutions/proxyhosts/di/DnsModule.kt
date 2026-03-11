package com.waigiesolutions.proxyhosts.di

import com.waigiesolutions.proxyhosts.data.dns.ConnectivityAirGapDetector
import com.waigiesolutions.proxyhosts.domain.dns.AirGapDetector
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DnsModule {

    @Binds
    @Singleton
    abstract fun bindAirGapDetector(
        impl: ConnectivityAirGapDetector
    ): AirGapDetector
}
