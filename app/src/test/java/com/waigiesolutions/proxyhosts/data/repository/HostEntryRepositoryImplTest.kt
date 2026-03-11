package com.waigiesolutions.proxyhosts.data.repository

import com.waigiesolutions.proxyhosts.data.local.dao.HostEntryDao
import com.waigiesolutions.proxyhosts.data.local.entity.HostEntryEntity
import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class HostEntryRepositoryImplTest {

    private lateinit var dao: HostEntryDao
    private lateinit var repository: HostEntryRepositoryImpl

    @Before
    fun setup() {
        dao = mockk()
        repository = HostEntryRepositoryImpl(dao)
    }

    @Test
    fun `getAllHostEntries should return domain models`() = runTest {
        val entities = listOf(
            HostEntryEntity(1, "host1", "ip1", "desc1", true)
        )
        coEvery { dao.getAllHostEntries() } returns flowOf(entities)

        val result = repository.getAllHostEntries().first()

        assertEquals(1, result.size)
        assertEquals("host1", result[0].host)
    }

    @Test
    fun `saveHostEntry should call dao`() = runTest {
        val entry = HostEntry(1, "host1", "ip1", "desc1", true)
        coEvery { dao.insertHostEntry(any()) } returns Unit

        repository.saveHostEntry(entry)

        coVerify { dao.insertHostEntry(any()) }
    }

    @Test
    fun `deleteHostEntry should call dao`() = runTest {
        val entry = HostEntry(1, "host1", "ip1", "desc1", true)
        coEvery { dao.deleteHostEntry(any()) } returns Unit

        repository.deleteHostEntry(entry)

        coVerify { dao.deleteHostEntry(any()) }
    }

    @Test
    fun `getIpForHost should return ip when found and enabled`() = runTest {
        val entity = HostEntryEntity(1, "host1", "ip1", "desc1", true)
        coEvery { dao.getHostEntryByHost("host1") } returns entity

        val result = repository.getIpForHost("host1")

        assertEquals("ip1", result)
    }

    @Test
    fun `getIpForHost should return null when not found`() = runTest {
        coEvery { dao.getHostEntryByHost("host1") } returns null

        val result = repository.getIpForHost("host1")

        assertEquals(null, result)
    }

    @Test
    fun `getIpForHost should return null when found but disabled`() = runTest {
        val entity = HostEntryEntity(1, "host1", "ip1", "desc1", false)
        coEvery { dao.getHostEntryByHost("host1") } returns entity

        val result = repository.getIpForHost("host1")

        assertEquals(null, result)
    }
}
