package com.waigiesolutions.proxyhosts.presentation

import android.content.Intent
import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import com.waigiesolutions.proxyhosts.domain.repository.HostEntryRepository
import com.waigiesolutions.proxyhosts.domain.service.VpnManager
import com.waigiesolutions.proxyhosts.domain.usecase.DeleteHostEntryUseCase
import com.waigiesolutions.proxyhosts.domain.usecase.GetHostEntriesUseCase
import com.waigiesolutions.proxyhosts.domain.usecase.ImportHostsUseCase
import com.waigiesolutions.proxyhosts.domain.usecase.SaveHostEntryUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProxyHostsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getHostEntriesUseCase: GetHostEntriesUseCase
    private lateinit var saveHostEntryUseCase: SaveHostEntryUseCase
    private lateinit var deleteHostEntryUseCase: DeleteHostEntryUseCase
    private lateinit var importHostsUseCase: ImportHostsUseCase
    private lateinit var hostEntryRepository: HostEntryRepository
    private lateinit var vpnManager: VpnManager
    private lateinit var mockContext: android.content.Context
    private lateinit var viewModel: ProxyHostsViewModel
    
    private val vpnActiveFlow = MutableStateFlow(false)

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getHostEntriesUseCase = mockk()
        saveHostEntryUseCase = mockk()
        deleteHostEntryUseCase = mockk()
        importHostsUseCase = mockk()
        hostEntryRepository = mockk(relaxed = true)
        vpnManager = mockk(relaxed = true)
        mockContext = mockk(relaxed = true)
        
        every { vpnManager.isVpnActive } returns vpnActiveFlow
        every { vpnManager.getPrepareIntent() } returns null
        coEvery { getHostEntriesUseCase() } returns flowOf(emptyList())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() {
        viewModel = ProxyHostsViewModel(
            getHostEntriesUseCase,
            saveHostEntryUseCase,
            deleteHostEntryUseCase,
            importHostsUseCase,
            hostEntryRepository,
            vpnManager,
            mockContext
        )
    }

    @Test
    fun `initial state should load entries and vpn status`() = runTest {
        val entries = listOf(HostEntry(1, "host1", "ip1", "desc1", true))
        coEvery { getHostEntriesUseCase() } returns flowOf(entries)
        vpnActiveFlow.value = true
        
        createViewModel()
        advanceUntilIdle()

        assertEquals(entries, viewModel.state.value.entries)
        assertEquals(true, viewModel.state.value.isVpnEnabled)
        assertEquals(false, viewModel.state.value.isLoading)
    }

    @Test
    fun `toggleVpn should call vpnManager start when true and no permission needed`() = runTest {
        createViewModel()
        viewModel.toggleVpn(true)
        verify { vpnManager.startVpn() }
    }

    @Test
    fun `toggleVpn should update state with permissionIntent when true and permission needed`() = runTest {
        val mockIntent = mockk<Intent>()
        every { vpnManager.getPrepareIntent() } returns mockIntent
        
        createViewModel()
        viewModel.toggleVpn(true)
        
        assertEquals(mockIntent, viewModel.state.value.permissionIntent)
        verify(exactly = 0) { vpnManager.startVpn() }
    }

    @Test
    fun `toggleVpn should call vpnManager stop when false`() = runTest {
        createViewModel()
        viewModel.toggleVpn(false)
        verify { vpnManager.stopVpn() }
    }

    @Test
    fun `toggleHostEntry should call saveHostEntryUseCase`() = runTest {
        val entries = listOf(HostEntry(1, "host1", "ip1", "desc1", true))
        coEvery { getHostEntriesUseCase() } returns flowOf(entries)
        coEvery { saveHostEntryUseCase(any()) } returns Unit

        createViewModel()
        advanceUntilIdle()

        val entry = entries[0]
        viewModel.toggleHostEntry(entry)
        advanceUntilIdle()

        coVerify { saveHostEntryUseCase(entry.copy(enabled = !entry.enabled)) }
    }

    @Test
    fun `deleteHostEntry should call deleteHostEntryUseCase`() = runTest {
        val entries = listOf(HostEntry(1, "host1", "ip1", "desc1", true))
        coEvery { getHostEntriesUseCase() } returns flowOf(entries)
        coEvery { deleteHostEntryUseCase(any()) } returns Unit

        createViewModel()
        advanceUntilIdle()

        val entry = entries[0]
        viewModel.deleteHostEntry(entry)
        advanceUntilIdle()

        coVerify { deleteHostEntryUseCase(entry) }
    }

    @Test
    fun `saveHostEntry should call saveHostEntryUseCase and dismiss dialog`() = runTest {
        val entry = HostEntry(1, "host1", "ip1", "desc1", true)
        coEvery { saveHostEntryUseCase(any()) } returns Unit

        createViewModel()
        advanceUntilIdle()
        
        viewModel.showAddDialog()
        assertEquals(true, viewModel.state.value.showDialog)

        viewModel.saveHostEntry(entry)
        advanceUntilIdle()

        coVerify { saveHostEntryUseCase(entry) }
        assertEquals(false, viewModel.state.value.showDialog)
    }

    @Test
    fun `onPermissionResult with OK should start VPN`() = runTest {
        createViewModel()
        viewModel.onPermissionResult(android.app.Activity.RESULT_OK)
        
        verify { vpnManager.startVpn() }
        assertEquals(null, viewModel.state.value.permissionIntent)
    }
}
