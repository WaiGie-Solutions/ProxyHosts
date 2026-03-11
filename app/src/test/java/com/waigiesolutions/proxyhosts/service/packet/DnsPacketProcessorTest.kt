package com.waigiesolutions.proxyhosts.service.packet

import android.util.Log
import com.waigiesolutions.proxyhosts.domain.dns.DnsResolver
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.net.InetAddress
import java.net.UnknownHostException
import java.nio.ByteBuffer

class DnsPacketProcessorTest {

    private lateinit var dnsResolver: DnsResolver
    private lateinit var processor: DnsPacketProcessor

    companion object {
        private const val SOURCE_IP_OFFSET = 12
        private const val DEST_IP_OFFSET = 16
        private const val IP_0A000002 = 0x0a000002
        private const val IP_0A000001 = 0x0a000001 // Mock 10.0.0.1
    }

    @Before
    fun setup() {
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0
        every { Log.e(any(), any(), any()) } returns 0
        dnsResolver = mockk()
        processor = DnsPacketProcessor(dnsResolver)
    }

    @After
    fun tearDown() {
        unmockkStatic(Log::class)
    }

    @Test
    fun `process should return null for non-IPv4 packets`() = runTest {
        val ipv6Packet = ByteArray(40)
        ipv6Packet[0] = 0x60.toByte()
        val result = processor.process(ipv6Packet)
        assertNull(result)
    }

    @Test
    fun `process should return null for non-UDP packets`() = runTest {
        val tcpPacket = buildMockPacket(protocol = 6)
        val result = processor.process(tcpPacket)
        assertNull(result)
    }

    @Test
    fun `process should return null for non-DNS port`() = runTest {
        val nonDnsPortPacket = buildMockPacket(destPort = 80)
        val result = processor.process(nonDnsPortPacket)
        assertNull(result)
    }

    @Test
    fun `process should return DNS response when domain matches local host entry`() = runTest {
        coEvery { dnsResolver.resolve("aaaa.bbbb.cccc") } returns "10.0.2.2"
        
        val dnsQueryPacket = buildMockDnsQueryPacket("aaaa.bbbb.cccc")
        
        val result = processor.process(dnsQueryPacket)
        
        assertNotNull(result)
        val resultBuffer = ByteBuffer.wrap(result!!)
        assertEquals(IP_0A000001, resultBuffer.getInt(SOURCE_IP_OFFSET))
        assertEquals(IP_0A000002, resultBuffer.getInt(DEST_IP_OFFSET))
        
        val flags1 = resultBuffer.get(30).toInt() and 0xFF
        assertEquals(0x04, flags1 and 0x04) 
    }

    @Test
    fun `process should return empty NOERROR response for AAAA query of mapped host`() = runTest {
        coEvery { dnsResolver.resolve("aaaa.bbbb.cccc") } returns "10.0.2.2"
        
        val dnsQueryPacket = buildMockDnsQueryPacket("aaaa.bbbb.cccc", type = 28) // AAAA
        
        val result = processor.process(dnsQueryPacket)
        
        assertNotNull(result)
        val resultBuffer = ByteBuffer.wrap(result!!)
        val flags2 = resultBuffer.get(31).toInt() and 0xFF
        assertEquals(0, flags2 and 0x0F) // NOERROR
    }

    @Test
    fun `process should return NXDOMAIN without AA when host not found`() = runTest {
        coEvery { dnsResolver.resolve(any()) } returns null
        
        val dnsQueryPacket = buildMockDnsQueryPacket("unknown.com")
        
        val result = processor.process(dnsQueryPacket)
        
        assertNotNull(result)
        val resultBuffer = ByteBuffer.wrap(result!!)
        val flags2 = resultBuffer.get(31).toInt() and 0xFF
        assertEquals(3, flags2 and 0x0F) // NXDOMAIN
        
        val flags1 = resultBuffer.get(30).toInt() and 0xFF
        assertEquals(0, flags1 and 0x04) // No AA
    }

    @Test
    fun `process should return null for malformed packet`() = runTest {
        val result = processor.process(byteArrayOf(0x00))
        assertNull(result)
    }

    @Test
    fun `process should return null when resolved IP is invalid`() = runTest {
        coEvery { dnsResolver.resolve(any()) } returns "not-an-ip"
        val dnsQueryPacket = buildMockDnsQueryPacket("example.com")
        val result = processor.process(dnsQueryPacket)
        assertNull(result)
    }

    @Test
    fun `process should return null when DNS message has no questions`() = runTest {
        val noQuestionDns = byteArrayOf(
            0x12.toByte(), 0x34.toByte(), // ID
            0x01.toByte(), 0x00.toByte(), // Flags
            0x00.toByte(), 0x00.toByte(), // QDCOUNT = 0
            0x00.toByte(), 0x00.toByte(), // ANCOUNT
            0x00.toByte(), 0x00.toByte(), // NSCOUNT
            0x00.toByte(), 0x00.toByte()  // ARCOUNT
        )
        val packet = buildMockPacket(dnsData = noQuestionDns)
        val result = processor.process(packet)
        assertNull(result)
    }

    @Test
    fun `process should return null when DNS message is malformed`() = runTest {
        val malformedDns = byteArrayOf(0x01) // Too short
        val packet = buildMockPacket(dnsData = malformedDns)
        val result = processor.process(packet)
        assertNull(result)
    }

    @Test
    fun `process should return null when packet size is less than dnsOffset`() = runTest {
        val smallPacket = buildMockPacket()
        // Manually adjust IHL to be larger than packet size
        smallPacket[0] = 0x4F.toByte() // IHL = 15 * 4 = 60 bytes, but packet is only ~28
        val result = processor.process(smallPacket)
        assertNull(result)
    }

    @Test
    fun `process should return null when UnknownHostException occurs in resolveAndBuildPacket`() = runTest {
        coEvery { dnsResolver.resolve(any()) } returns "10.0.0.1"
        mockkStatic(InetAddress::class)
        every { InetAddress.getByName("10.0.0.1") } throws UnknownHostException()
        
        val dnsQueryPacket = buildMockDnsQueryPacket("example.com")
        val result = processor.process(dnsQueryPacket)
        
        assertNull(result)
        unmockkStatic(InetAddress::class)
    }

    @Test
    fun `process should handle checksum overflow correctly`() = runTest {
        coEvery { dnsResolver.resolve(any()) } returns "10.0.2.2"
        // Build a query with many set bits in IP header to cause checksum overflow
        val highIpPacket = buildMockDnsQueryPacket("example.com")
        for (i in 4..8) {
            highIpPacket[i] = 0xFF.toByte()
        }
        for (i in 12..19) {
            highIpPacket[i] = 0xFF.toByte()
        }
        val result = processor.process(highIpPacket)
        assertNotNull(result)
    }

    @Test
    fun `process should return null for short IHL`() = runTest {
        val packet = buildMockPacket()
        packet[0] = 0x44.toByte() // IHL = 4 * 4 = 16 bytes
        val result = processor.process(packet)
        assertNull(result)
    }

    private fun buildMockPacket(protocol: Int = 17, destPort: Int = 53, dnsData: ByteArray = byteArrayOf()): ByteArray {
        val ipHeader = byteArrayOf(
            0x45.toByte(), 0x00, 0x00, 0x00,
            0x00, 0x00, 0x40, 0x00,
            0x40, protocol.toByte(), 0x00, 0x00,
            0x0a.toByte(), 0x00, 0x00, 0x02,
            0x0a.toByte(), 0x00, 0x00, 0x01
        )
        val udpHeader = ByteArray(8)
        val udpBuffer = ByteBuffer.wrap(udpHeader)
        udpBuffer.putShort(0, 12345.toShort())
        udpBuffer.putShort(2, destPort.toShort())
        udpBuffer.putShort(4, (8 + dnsData.size).toShort())
        
        val packet = ipHeader + udpHeader + dnsData
        ByteBuffer.wrap(packet).putShort(2, packet.size.toShort())
        return packet
    }

    private fun buildMockDnsQueryPacket(hostname: String, type: Int = 1): ByteArray {
        val parts = hostname.split(".")
        val dnsPayload = mutableListOf<Byte>()
        dnsPayload.addAll(listOf(0x12.toByte(), 0x34.toByte()))
        dnsPayload.addAll(listOf(0x01.toByte(), 0x00.toByte()))
        dnsPayload.addAll(listOf(0x00.toByte(), 0x01.toByte()))
        dnsPayload.addAll(listOf(0x00.toByte(), 0x00.toByte()))
        dnsPayload.addAll(listOf(0x00.toByte(), 0x00.toByte()))
        dnsPayload.addAll(listOf(0x00.toByte(), 0x00.toByte()))
        
        for (part in parts) {
            dnsPayload.add(part.length.toByte())
            for (char in part) {
                dnsPayload.add(char.code.toByte())
            }
        }
        dnsPayload.add(0x00.toByte())
        dnsPayload.addAll(listOf(0x00.toByte(), type.toByte()))
        dnsPayload.addAll(listOf(0x00.toByte(), 0x01.toByte()))
        
        return buildMockPacket(dnsData = dnsPayload.toByteArray())
    }
}
