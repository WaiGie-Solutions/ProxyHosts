package com.waigiesolutions.proxyhosts.domain.usecase

import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import com.waigiesolutions.proxyhosts.domain.repository.HostEntryRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetHostEntriesUseCaseTest {

    private lateinit var repository: HostEntryRepository
    private lateinit var useCase: GetHostEntriesUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetHostEntriesUseCase(repository)
    }

    @Test
    fun `invoke should call repository`() = runTest {
        val entries = listOf(HostEntry(1, "host", "ip", "desc", true))
        every { repository.getAllHostEntries() } returns flowOf(entries)
        
        val result = useCase().first()
        
        assertEquals(entries, result)
    }
}
