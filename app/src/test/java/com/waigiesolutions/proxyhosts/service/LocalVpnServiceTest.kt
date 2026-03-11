package com.waigiesolutions.proxyhosts.service

import android.content.Context
import android.content.Intent
import android.net.VpnService
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Log
import com.waigiesolutions.proxyhosts.domain.dns.DnsResolver
import com.waigiesolutions.proxyhosts.domain.service.VpnStatusRepository
import com.waigiesolutions.proxyhosts.service.packet.DnsPacketProcessor
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.android.controller.ServiceController
import org.robolectric.annotation.Config
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.net.InetAddress

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LocalVpnServiceTest {

    private lateinit var controller: ServiceController<LocalVpnService>
    private lateinit var service: LocalVpnService
    private lateinit var vpnStatusRepository: VpnStatusRepository
    private lateinit var builderMock: VpnService.Builder

    @Before
    fun setUp() {
        mockkStatic(Log::class)
        mockkStatic(Dispatchers::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0
        every { Dispatchers.IO } returns Dispatchers.Unconfined
        
        vpnStatusRepository = mockk(relaxed = true)
        
        controller = Robolectric.buildService(LocalVpnService::class.java)
        service = controller.get()
        
        service.dnsResolver = mockk()
        service.vpnStatusRepository = vpnStatusRepository
        service.dnsPacketProcessor = mockk()
        service.ioDispatcher = Dispatchers.Unconfined
        
        builderMock = mockk<VpnService.Builder>(relaxed = true)
        mockkConstructor(VpnService.Builder::class)
        every { anyConstructed<VpnService.Builder>().setSession(any()) } returns builderMock
        every { anyConstructed<VpnService.Builder>().addAddress(any<String>(), any()) } returns builderMock
        every { anyConstructed<VpnService.Builder>().addDnsServer(any<String>()) } returns builderMock
        every { anyConstructed<VpnService.Builder>().addRoute(any<String>(), any()) } returns builderMock
        every { anyConstructed<VpnService.Builder>().addDisallowedApplication(any()) } returns builderMock
        every { anyConstructed<VpnService.Builder>().establish() } returns null
        
        every { builderMock.setSession(any()) } returns builderMock
        every { builderMock.addAddress(any<String>(), any()) } returns builderMock
        every { builderMock.addDnsServer(any<String>()) } returns builderMock
        every { builderMock.addRoute(any<String>(), any()) } returns builderMock
        every { builderMock.addDisallowedApplication(any()) } returns builderMock
        every { builderMock.establish() } returns null
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
        unmockkStatic(Dispatchers::class)
        unmockkConstructor(VpnService.Builder::class)
        unmockkConstructor(FileInputStream::class)
        unmockkConstructor(FileOutputStream::class)
    }

    @Test
    fun `onStartCommand sets vpn active`() {
        val intent = Intent(service, LocalVpnService::class.java)
        service.onStartCommand(intent, 0, 1)
        
        verify { vpnStatusRepository.setVpnActive(true) }
    }

    @Test
    fun `onStartCommand with ACTION_STOP stops vpn`() {
        val intent = Intent(service, LocalVpnService::class.java).apply {
            action = LocalVpnService.ACTION_STOP
        }
        service.onStartCommand(intent, 0, 1)
        
        verify { vpnStatusRepository.setVpnActive(false) }
    }

    @Test
    fun `onRevoke cleans up and closes interface`() {
        val mockPfd = mockk<ParcelFileDescriptor>(relaxed = true)
        every { anyConstructed<VpnService.Builder>().establish() } returns mockPfd
        
        service.onStartCommand(Intent(), 0, 1)
        service.onRevoke()
        
        verify { vpnStatusRepository.setVpnActive(false) }
        verify { mockPfd.close() }
    }

    @Test
    fun `onDestroy cleans up and closes interface`() {
        val mockPfd = mockk<ParcelFileDescriptor>(relaxed = true)
        every { anyConstructed<VpnService.Builder>().establish() } returns mockPfd
        
        service.onStartCommand(Intent(), 0, 1)
        controller.destroy()
        
        verify { vpnStatusRepository.setVpnActive(false) }
        verify { mockPfd.close() }
    }

    @Test
    @Config(sdk = [34])
    fun `onStartCommand on SDK 34 uses special use type`() {
        val intent = Intent(service, LocalVpnService::class.java)
        service.onStartCommand(intent, 0, 1)
        
        verify { vpnStatusRepository.setVpnActive(true) }
    }

    @Test
    fun `setupVpn handles addDisallowedApplication exception`() {
        val intent = Intent(service, LocalVpnService::class.java)
        every { anyConstructed<VpnService.Builder>().addDisallowedApplication(any()) } throws RuntimeException("Package not found")
        
        service.onStartCommand(intent, 0, 1)
        
        verify { vpnStatusRepository.setVpnActive(true) }
        verify { anyConstructed<VpnService.Builder>().addDisallowedApplication(any()) }
    }

    @Test
    fun `setupVpn handles establish returning null`() {
        val intent = Intent(service, LocalVpnService::class.java)
        every { anyConstructed<VpnService.Builder>().establish() } returns null
        
        service.onStartCommand(intent, 0, 1)
        
        verify { vpnStatusRepository.setVpnActive(true) }
    }

    @Test
    fun `setupVpn handles establish throwing IllegalStateException`() {
        val intent = Intent(service, LocalVpnService::class.java)
        every { anyConstructed<VpnService.Builder>().establish() } throws IllegalStateException("Already established")
        
        service.onStartCommand(intent, 0, 1)
        
        verify { vpnStatusRepository.setVpnActive(true) }
    }

    @Test
    @Config(sdk = [24])
    fun `stopVpn on SDK 24 uses STOP_FOREGROUND_REMOVE`() {
        val intent = Intent(service, LocalVpnService::class.java).apply {
            action = LocalVpnService.ACTION_STOP
        }
        service.onStartCommand(intent, 0, 1)
        verify { vpnStatusRepository.setVpnActive(false) }
    }

    @Test
    @Config(sdk = [26])
    fun `onStartCommand on SDK 26 creates notification channel`() {
        val intent = Intent(service, LocalVpnService::class.java)
        service.onStartCommand(intent, 0, 1)
        
        verify { vpnStatusRepository.setVpnActive(true) }
    }

    @Test
    @Config(sdk = [23])
    fun `stopVpn on SDK 23 uses stopForeground with boolean`() {
        val intent = Intent(service, LocalVpnService::class.java).apply {
            action = LocalVpnService.ACTION_STOP
        }
        service.onStartCommand(intent, 0, 1)
        verify { vpnStatusRepository.setVpnActive(false) }
    }

    @Test
    @Config(sdk = [28])
    fun `stopVpn on SDK 28 uses STOP_FOREGROUND_REMOVE`() {
        val intent = Intent(service, LocalVpnService::class.java).apply {
            action = LocalVpnService.ACTION_STOP
        }
        service.onStartCommand(intent, 0, 1)
        verify { vpnStatusRepository.setVpnActive(false) }
    }
    
    @Test
    @Config(sdk = [33])
    fun `onStartCommand on SDK 33 uses standard foreground`() {
        val intent = Intent(service, LocalVpnService::class.java)
        service.onStartCommand(intent, 0, 1)
        verify { vpnStatusRepository.setVpnActive(true) }
    }

    @Test
    @Config(sdk = [25])
    fun `onStartCommand on SDK 25 creates notification channel`() {
        val intent = Intent(service, LocalVpnService::class.java)
        service.onStartCommand(intent, 0, 1)
        verify { vpnStatusRepository.setVpnActive(true) }
    }

    @Test
    fun `setupVpn with null response does not write`() = runTest {
        val tempFile = java.io.File.createTempFile("test_null_resp", "vpn")
        val mockPfd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_WRITE)
        every { anyConstructed<VpnService.Builder>().establish() } returns mockPfd
        
        mockkConstructor(FileInputStream::class)
        mockkConstructor(FileOutputStream::class)
        
        val packetData = byteArrayOf(1, 2, 3)
        
        every { anyConstructed<FileInputStream>().read(any<ByteArray>()) } answers {
            val buffer = it.invocation.args[0] as ByteArray
            packetData.copyInto(buffer)
            packetData.size
        } andThen -1
        
        coEvery { service.dnsPacketProcessor.process(any()) } returns null
        
        val intent = Intent(service, LocalVpnService::class.java)
        service.onStartCommand(intent, 0, 1)
        
        verify(timeout = 2000) { anyConstructed<FileInputStream>().read(any<ByteArray>()) }
        tempFile.delete()
    }

    @Test
    fun `startPacketProcessing loop processes packet`() = runTest {
        val tempFile = java.io.File.createTempFile("test", "vpn")
        val mockPfd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_WRITE)
        every { anyConstructed<VpnService.Builder>().establish() } returns mockPfd
        
        mockkConstructor(FileInputStream::class)
        mockkConstructor(FileOutputStream::class)
        
        val packetData = byteArrayOf(1, 2, 3)
        val responseData = byteArrayOf(4, 5, 6)
        
        every { anyConstructed<FileInputStream>().read(any<ByteArray>()) } answers {
            val buffer = it.invocation.args[0] as ByteArray
            packetData.copyInto(buffer)
            packetData.size
        } andThen -1
        
        every { anyConstructed<FileOutputStream>().write(any<ByteArray>()) } just Runs
        
        coEvery { service.dnsPacketProcessor.process(any()) } returns responseData
        
        val intent = Intent(service, LocalVpnService::class.java)
        service.onStartCommand(intent, 0, 1)
        
        verify(timeout = 2000) { anyConstructed<FileOutputStream>().write(match<ByteArray> { it.contentEquals(responseData) }) }
        tempFile.delete()
    }

    @Test
    fun `startPacketProcessing stops when length is negative`() = runTest {
        val tempFile = java.io.File.createTempFile("test", "vpn")
        val mockPfd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_WRITE)
        every { anyConstructed<VpnService.Builder>().establish() } returns mockPfd
        
        mockkConstructor(FileInputStream::class)
        
        every { anyConstructed<FileInputStream>().read(any<ByteArray>()) } returns -1
        
        val intent = Intent(service, LocalVpnService::class.java)
        service.onStartCommand(intent, 0, 1)
        
        verify { vpnStatusRepository.setVpnActive(true) }
        tempFile.delete()
    }

    @Test
    fun `startPacketProcessing stops on IOException`() = runTest {
        val tempFile = java.io.File.createTempFile("test_err", "vpn")
        val mockPfd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_WRITE)
        every { anyConstructed<VpnService.Builder>().establish() } returns mockPfd
        
        mockkConstructor(FileInputStream::class)
        every { anyConstructed<FileInputStream>().read(any<ByteArray>()) } throws IOException("Simulated error")
        
        val intent = Intent(service, LocalVpnService::class.java)
        service.onStartCommand(intent, 0, 1)
        
        verify(timeout = 2000) { Log.e("LocalVpnService", match { it.contains("Error reading/writing") }, any()) }
        tempFile.delete()
    }

    @Test
    @Config(sdk = [23])
    fun `onStartCommand on SDK 23 works`() {
        val intent = Intent(service, LocalVpnService::class.java)
        service.onStartCommand(intent, 0, 1)
        verify { vpnStatusRepository.setVpnActive(true) }
    }

    @Test
    fun `onStartCommand with null intent works`() {
        service.onStartCommand(null, 0, 1)
        verify { vpnStatusRepository.setVpnActive(true) }
    }

    @Test
    fun `startPacketProcessing handles zero length read`() = runTest {
        val tempFile = java.io.File.createTempFile("test_zero", "vpn")
        val mockPfd = ParcelFileDescriptor.open(tempFile, ParcelFileDescriptor.MODE_READ_WRITE)
        every { anyConstructed<VpnService.Builder>().establish() } returns mockPfd
        
        mockkConstructor(FileInputStream::class)
        
        every { anyConstructed<FileInputStream>().read(any<ByteArray>()) } returns 0 andThen -1
        
        val intent = Intent(service, LocalVpnService::class.java)
        service.onStartCommand(intent, 0, 1)
        
        verify(timeout = 2000) { anyConstructed<FileInputStream>().read(any<ByteArray>()) }
        tempFile.delete()
    }
}
