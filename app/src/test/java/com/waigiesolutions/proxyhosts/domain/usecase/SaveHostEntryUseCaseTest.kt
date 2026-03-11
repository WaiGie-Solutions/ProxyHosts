package com.waigiesolutions.proxyhosts.domain.usecase

import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import com.waigiesolutions.proxyhosts.domain.repository.HostEntryRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test

class SaveHostEntryUseCaseTest {

    private lateinit var repository: HostEntryRepository
    private lateinit var useCase: SaveHostEntryUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = SaveHostEntryUseCase(repository)
    }

    @Test
    fun `invoke should call repository`() = runTest {
        val entry = HostEntry(1, "host", "ip", "desc", true)
        coEvery { repository.saveHostEntry(entry) } returns Unit
        
        useCase(entry)
        
        coVerify { repository.saveHostEntry(entry) }
    }
}
