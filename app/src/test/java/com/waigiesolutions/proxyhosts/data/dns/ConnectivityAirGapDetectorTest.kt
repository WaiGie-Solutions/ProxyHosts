package com.waigiesolutions.proxyhosts.data.dns

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class ConnectivityAirGapDetectorTest {

    private lateinit var context: Context
    private lateinit var connectivityManager: ConnectivityManager
    private lateinit var airGapDetector: ConnectivityAirGapDetector

    @Before
    fun setUp() {
        context = mockk()
        connectivityManager = mockk()
        every { context.getSystemService(Context.CONNECTIVITY_SERVICE) } returns connectivityManager
        airGapDetector = ConnectivityAirGapDetector(context)
    }

    @Test
    fun `isAirGapped returns true when network is null`() {
        every { connectivityManager.activeNetwork } returns null
        
        assertTrue(airGapDetector.isAirGapped())
    }

    @Test
    fun `isAirGapped returns true when capabilities are null`() {
        val network = mockk<android.net.Network>()
        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns null
        
        assertTrue(airGapDetector.isAirGapped())
    }

    @Test
    fun `isAirGapped returns true when missing INTERNET capability`() {
        val network = mockk<android.net.Network>()
        val capabilities = mockk<NetworkCapabilities>()
        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns capabilities
        every { capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) } returns false
        every { capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) } returns true
        
        assertTrue(airGapDetector.isAirGapped())
    }

    @Test
    fun `isAirGapped returns true when missing VALIDATED capability`() {
        val network = mockk<android.net.Network>()
        val capabilities = mockk<NetworkCapabilities>()
        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns capabilities
        every { capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) } returns true
        every { capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) } returns false
        
        assertTrue(airGapDetector.isAirGapped())
    }

    @Test
    fun `isAirGapped returns false when network is fully capable`() {
        val network = mockk<android.net.Network>()
        val capabilities = mockk<NetworkCapabilities>()
        every { connectivityManager.activeNetwork } returns network
        every { connectivityManager.getNetworkCapabilities(network) } returns capabilities
        every { capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) } returns true
        every { capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED) } returns true
        
        assertFalse(airGapDetector.isAirGapped())
    }
}
