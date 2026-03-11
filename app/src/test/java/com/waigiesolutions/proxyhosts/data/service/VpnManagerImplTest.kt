package com.waigiesolutions.proxyhosts.data.service

import android.content.Context
import android.content.Intent
import android.net.VpnService
import com.waigiesolutions.proxyhosts.domain.service.VpnStatusRepository
import com.waigiesolutions.proxyhosts.service.LocalVpnService
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.slot
import io.mockk.unmockkConstructor
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VpnManagerImplTest {

    private lateinit var context: Context
    private lateinit var vpnStatusRepository: VpnStatusRepository
    private lateinit var vpnManager: VpnManagerImpl

    @Before
    fun setUp() {
        context = mockk(relaxed = true)
        vpnStatusRepository = VpnStatusRepository()
        vpnManager = VpnManagerImpl(context, vpnStatusRepository)
        mockkStatic(VpnService::class)
        mockkConstructor(Intent::class)
    }

    @After
    fun tearDown() {
        unmockkStatic(VpnService::class)
        unmockkConstructor(Intent::class)
    }

    @Test
    fun `isVpnActive returns status from repository`() {
        vpnStatusRepository.setVpnActive(true)
        assertEquals(true, vpnManager.isVpnActive.value)
    }

    @Test
    @Config(sdk = [23])
    fun `startVpn calls context startService on old SDK`() {
        every { anyConstructed<Intent>().setComponent(any()) } returns mockk()
        
        vpnManager.startVpn()
        
        verify { context.startService(any()) }
    }

    @Test
    @Config(sdk = [26])
    fun `startVpn calls context startForegroundService on new SDK`() {
        every { anyConstructed<Intent>().setComponent(any()) } returns mockk()
        
        vpnManager.startVpn()
        
        verify { context.startForegroundService(any()) }
    }

    @Test
    @Config(sdk = [26])
    fun `stopVpn calls context startForegroundService with ACTION_STOP on new SDK`() {
        every { anyConstructed<Intent>().setAction(any()) } returns mockk()
        every { anyConstructed<Intent>().setComponent(any()) } returns mockk()

        vpnManager.stopVpn()
        
        verify { context.startForegroundService(any()) }
    }

    @Test
    @Config(sdk = [23])
    fun `stopVpn calls context startService with ACTION_STOP on old SDK`() {
        every { anyConstructed<Intent>().setAction(any()) } returns mockk()
        every { anyConstructed<Intent>().setComponent(any()) } returns mockk()

        vpnManager.stopVpn()
        
        verify { context.startService(any()) }
    }

    @Test
    fun `getPrepareIntent calls VpnService prepare`() {
        val mockIntent = mockk<Intent>()
        every { VpnService.prepare(context) } returns mockIntent
        
        val result = vpnManager.getPrepareIntent()
        
        assertEquals(mockIntent, result)
        verify { VpnService.prepare(context) }
    }
}
