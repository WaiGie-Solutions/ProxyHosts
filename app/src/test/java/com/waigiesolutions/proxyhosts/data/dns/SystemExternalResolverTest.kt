package com.waigiesolutions.proxyhosts.data.dns

import android.util.Log
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.net.InetAddress
import java.net.UnknownHostException

class SystemExternalResolverTest {

    private lateinit var resolver: SystemExternalResolver

    @Before
    fun setUp() {
        resolver = SystemExternalResolver()
        mockkStatic(InetAddress::class)
        mockkStatic(Log::class)
        every { Log.e(any(), any(), any()) } returns 0
    }

    @After
    fun tearDown() {
        unmockkStatic(InetAddress::class)
        unmockkStatic(Log::class)
    }

    @Test
    fun `resolve returns first IP address for given host`() = runTest {
        val host = "example.com"
        val ipAddress = "192.168.1.1"
        val mockAddress = mockk<InetAddress>()
        every { mockAddress.hostAddress } returns ipAddress
        every { InetAddress.getAllByName(host) } returns arrayOf(mockAddress)
        
        val result = resolver.resolve(host)
        
        assertEquals(ipAddress, result)
    }

    @Test
    fun `resolve returns null on UnknownHostException`() = runTest {
        val host = "nonexistent.host"
        every { InetAddress.getAllByName(host) } throws UnknownHostException()
        
        val result = resolver.resolve(host)
        
        assertNull(result)
    }

    @Test
    fun `resolve returns null when no addresses returned`() = runTest {
        val host = "empty.host"
        every { InetAddress.getAllByName(host) } returns emptyArray()
        
        val result = resolver.resolve(host)
        
        assertNull(result)
    }
}
