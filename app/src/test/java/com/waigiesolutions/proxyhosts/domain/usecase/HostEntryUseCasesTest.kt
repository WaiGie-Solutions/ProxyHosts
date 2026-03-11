package com.waigiesolutions.proxyhosts.domain.usecase

import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import com.waigiesolutions.proxyhosts.domain.repository.HostEntryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class HostEntryUseCasesTest {

    private lateinit var repository: HostEntryRepository
    private lateinit var getHostEntriesUseCase: GetHostEntriesUseCase
    private lateinit var saveHostEntryUseCase: SaveHostEntryUseCase
    private lateinit var deleteHostEntryUseCase: DeleteHostEntryUseCase
    private lateinit var getIpForHostUseCase: GetIpForHostUseCase

    @Before
    fun setup() {
        repository = mockk()
        getHostEntriesUseCase = GetHostEntriesUseCase(repository)
        saveHostEntryUseCase = SaveHostEntryUseCase(repository)
        deleteHostEntryUseCase = DeleteHostEntryUseCase(repository)
        getIpForHostUseCase = GetIpForHostUseCase(repository)
    }

    @Test
    fun `GetHostEntriesUseCase should return data from repository`() = runTest {
        val entries = listOf(HostEntry(1, "host1", "ip1", "desc1", true))
        coEvery { repository.getAllHostEntries() } returns flowOf(entries)

        val result = getHostEntriesUseCase().first()

        assertEquals(entries, result)
    }

    @Test
    fun `SaveHostEntryUseCase should call repository`() = runTest {
        val entry = HostEntry(1, "host1", "ip1", "desc1", true)
        coEvery { repository.saveHostEntry(entry) } returns Unit

        saveHostEntryUseCase(entry)

        coVerify { repository.saveHostEntry(entry) }
    }

    @Test
    fun `DeleteHostEntryUseCase should call repository`() = runTest {
        val entry = HostEntry(1, "host1", "ip1", "desc1", true)
        coEvery { repository.deleteHostEntry(entry) } returns Unit

        deleteHostEntryUseCase(entry)

        coVerify { repository.deleteHostEntry(entry) }
    }

    @Test
    fun `GetIpForHostUseCase should return ip from repository`() = runTest {
        coEvery { repository.getIpForHost("host1") } returns "ip1"

        val result = getIpForHostUseCase("host1")

        assertEquals("ip1", result)
    }
}
