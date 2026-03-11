package com.waigiesolutions.proxyhosts.di

import com.waigiesolutions.proxyhosts.data.dns.ConnectivityAirGapDetector
import com.waigiesolutions.proxyhosts.data.dns.SystemExternalResolver
import com.waigiesolutions.proxyhosts.domain.dns.AirGapDetector
import com.waigiesolutions.proxyhosts.domain.dns.ExternalResolver
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.waigiesolutions.proxyhosts.util.KoverIgnore
import javax.inject.Singleton

@KoverIgnore
@Module
@InstallIn(SingletonComponent::class)
abstract class DnsModule {

    @Binds
    @Singleton
    abstract fun bindAirGapDetector(
        impl: ConnectivityAirGapDetector
    ): AirGapDetector

    @Binds
    @Singleton
    abstract fun bindExternalResolver(
        impl: SystemExternalResolver
    ): ExternalResolver
}
