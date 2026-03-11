package com.waigiesolutions.proxyhosts.domain.dns

import com.waigiesolutions.proxyhosts.domain.usecase.GetIpForHostUseCase
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DnsResolverTest {

    private lateinit var getIpForHostUseCase: GetIpForHostUseCase
    private lateinit var airGapDetector: AirGapDetector
    private lateinit var resolver: DnsResolver

    @Before
    fun setup() {
        getIpForHostUseCase = mockk()
        airGapDetector = mockk()
        resolver = DnsResolver(getIpForHostUseCase, airGapDetector)
    }

    @Test
    fun `resolve should return IP from DB when found`() = runTest {
        coEvery { getIpForHostUseCase("example.com") } returns "1.2.3.4"

        val result = resolver.resolve("example.com")

        assertEquals("1.2.3.4", result)
    }

    @Test
    fun `resolve should return null when NOT found and air-gapped`() = runTest {
        coEvery { getIpForHostUseCase("example.com") } returns null
        every { airGapDetector.isAirGapped() } returns true

        val result = resolver.resolve("example.com")

        assertEquals(null, result)
    }

    @Test
    fun `resolve should return null (fallback) when NOT found and NOT air-gapped`() = runTest {
        coEvery { getIpForHostUseCase("example.com") } returns null
        every { airGapDetector.isAirGapped() } returns false

        val result = resolver.resolve("example.com")

        assertEquals(null, result)
    }
}
