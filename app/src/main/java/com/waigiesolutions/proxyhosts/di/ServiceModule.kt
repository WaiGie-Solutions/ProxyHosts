package com.waigiesolutions.proxyhosts.di

import com.waigiesolutions.proxyhosts.data.service.VpnManagerImpl
import com.waigiesolutions.proxyhosts.domain.dns.DnsResolver
import com.waigiesolutions.proxyhosts.domain.service.VpnManager
import com.waigiesolutions.proxyhosts.service.packet.DnsPacketProcessor
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.waigiesolutions.proxyhosts.util.KoverIgnore
import javax.inject.Singleton

@KoverIgnore
@Module
@InstallIn(SingletonComponent::class)
abstract class ServiceModule {

    @Binds
    @Singleton
    abstract fun bindVpnManager(impl: VpnManagerImpl): VpnManager

    companion object {
        @Provides
        @Singleton
        fun provideDnsPacketProcessor(dnsResolver: DnsResolver): DnsPacketProcessor {
            return DnsPacketProcessor(dnsResolver)
        }
    }
}
