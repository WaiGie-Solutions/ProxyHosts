package com.waigiesolutions.proxyhosts.presentation.settings

import android.content.Intent
import com.waigiesolutions.proxyhosts.domain.service.VpnManager
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var vpnManager: VpnManager
    private lateinit var viewModel: SettingsViewModel
    private val vpnActiveFlow = MutableStateFlow(false)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        vpnManager = mockk(relaxed = true)
        every { vpnManager.isVpnActive } returns vpnActiveFlow
        every { vpnManager.getPrepareIntent() } returns null
        viewModel = SettingsViewModel(vpnManager)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state should match vpnManager status`() = runTest {
        vpnActiveFlow.value = true
        viewModel = SettingsViewModel(vpnManager)
        advanceUntilIdle()
        assertEquals(true, viewModel.state.value.isVpnEnabled)
    }

    @Test
    fun `toggleVpn should call vpnManager start when true and no permission needed`() = runTest {
        viewModel.toggleVpn(true)
        verify { vpnManager.startVpn() }
    }

    @Test
    fun `toggleVpn should update state with permissionIntent when true and permission needed`() = runTest {
        val mockIntent = mockk<Intent>()
        every { vpnManager.getPrepareIntent() } returns mockIntent
        
        viewModel.toggleVpn(true)
        
        assertEquals(mockIntent, viewModel.state.value.permissionIntent)
        verify(exactly = 0) { vpnManager.startVpn() }
    }

    @Test
    fun `toggleVpn should call vpnManager stop when false`() = runTest {
        viewModel.toggleVpn(false)
        verify { vpnManager.stopVpn() }
    }

    @Test
    fun `onPermissionHandled should clear permissionIntent`() = runTest {
        val mockIntent = mockk<Intent>()
        every { vpnManager.getPrepareIntent() } returns mockIntent
        viewModel.toggleVpn(true)
        
        viewModel.onPermissionHandled()
        
        assertEquals(null, viewModel.state.value.permissionIntent)
    }

    @Test
    fun `onPermissionResult with OK should start VPN`() = runTest {
        viewModel.onPermissionResult(android.app.Activity.RESULT_OK)
        
        verify { vpnManager.startVpn() }
    }

    @Test
    fun `onPermissionResult should clear permissionIntent`() = runTest {
        viewModel.onPermissionResult(android.app.Activity.RESULT_CANCELED)
        
        assertEquals(null, viewModel.state.value.permissionIntent)
    }
}
