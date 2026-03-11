package com.waigiesolutions.proxyhosts.domain.usecase

import com.waigiesolutions.proxyhosts.domain.repository.HostEntryRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class GetIpForHostUseCaseTest {

    private lateinit var repository: HostEntryRepository
    private lateinit var useCase: GetIpForHostUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetIpForHostUseCase(repository)
    }

    @Test
    fun `invoke should call repository`() = runTest {
        coEvery { repository.getIpForHost("host") } returns "ip"
        
        val result = useCase("host")
        
        assertEquals("ip", result)
    }
}
