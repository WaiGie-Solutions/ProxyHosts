package com.waigiesolutions.proxyhosts.presentation.hostlist

import android.content.Context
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
class HostListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var getHostEntriesUseCase: GetHostEntriesUseCase
    private lateinit var saveHostEntryUseCase: SaveHostEntryUseCase
    private lateinit var deleteHostEntryUseCase: DeleteHostEntryUseCase
    private lateinit var importHostsUseCase: ImportHostsUseCase
    private lateinit var hostEntryRepository: HostEntryRepository
    private lateinit var vpnManager: VpnManager
    private lateinit var context: Context
    private lateinit var viewModel: HostListViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        getHostEntriesUseCase = mockk()
        saveHostEntryUseCase = mockk()
        deleteHostEntryUseCase = mockk()
        importHostsUseCase = mockk()
        hostEntryRepository = mockk()
        vpnManager = mockk()
        context = mockk()

        every { vpnManager.isVpnActive } returns MutableStateFlow(false)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel() {
        viewModel = HostListViewModel(
            getHostEntriesUseCase = getHostEntriesUseCase,
            saveHostEntryUseCase = saveHostEntryUseCase,
            deleteHostEntryUseCase = deleteHostEntryUseCase,
            importHostsUseCase = importHostsUseCase,
            hostEntryRepository = hostEntryRepository,
            vpnManager = vpnManager,
            context = context
        )
    }

    @Test
    fun `initial state should load entries`() = runTest {
        val entries = listOf(HostEntry(1, "host1", "ip1", "desc1", true))
        val flow = kotlinx.coroutines.flow.MutableSharedFlow<List<HostEntry>>()
        coEvery { getHostEntriesUseCase() } returns flow

        createViewModel()
        runCurrent()
        
        flow.emit(entries)
        advanceUntilIdle()

        assertEquals(entries, viewModel.state.value.entries)
        assertEquals(false, viewModel.state.value.isLoading)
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
    fun `saveHostEntry should call saveHostEntryUseCase`() = runTest {
        val entry = HostEntry(1, "host1", "ip1", "desc1", true)
        coEvery { getHostEntriesUseCase() } returns flowOf(emptyList())
        coEvery { saveHostEntryUseCase(any()) } returns Unit

        createViewModel()
        advanceUntilIdle()

        viewModel.saveHostEntry(entry)
        advanceUntilIdle()

        coVerify { saveHostEntryUseCase(entry) }
    }

    @Test
    fun `toggleVpn should start VPN when enabled`() = runTest {
        coEvery { getHostEntriesUseCase() } returns flowOf(emptyList())
        every { vpnManager.getPrepareIntent() } returns null
        every { vpnManager.startVpn() } returns Unit

        createViewModel()
        advanceUntilIdle()

        viewModel.toggleVpn(true)
        advanceUntilIdle()

        coVerify { vpnManager.startVpn() }
    }

    @Test
    fun `toggleVpn should stop VPN when disabled`() = runTest {
        coEvery { getHostEntriesUseCase() } returns flowOf(emptyList())
        every { vpnManager.stopVpn() } returns Unit

        createViewModel()
        advanceUntilIdle()

        viewModel.toggleVpn(false)
        advanceUntilIdle()

        coVerify { vpnManager.stopVpn() }
    }
}
