package com.waigiesolutions.proxyhosts.service.packet

import android.util.Log
import com.waigiesolutions.proxyhosts.domain.dns.DnsResolver
import org.minidns.dnsmessage.DnsMessage
import org.minidns.record.A
import org.minidns.dnsmessage.DnsMessage.RESPONSE_CODE
import org.minidns.record.Record
import java.nio.ByteBuffer
import java.net.InetAddress
import java.net.UnknownHostException
import java.io.IOException

class DnsPacketProcessor(
    private val dnsResolver: DnsResolver
) {

    companion object {
        private const val MIN_IP_UDP_LENGTH = 28
        private const val IPV4_VERSION = 4
        private const val UDP_PROTOCOL = 17
        private const val DNS_PORT = 53
        private const val IHL_MASK = 0x0F
        private const val VERSION_SHIFT = 4
        private const val UDP_HEADER_LENGTH = 8
        private const val IP_TOTAL_LENGTH_OFFSET = 2
        private const val IP_PROTOCOL_OFFSET = 9
        private const val IP_SOURCE_OFFSET = 12
        private const val IP_DEST_OFFSET = 16
        private const val IP_CHECKSUM_OFFSET = 10
        private const val UDP_DEST_PORT_OFFSET = 2
        private const val UDP_LENGTH_OFFSET = 4
        private const val UDP_CHECKSUM_OFFSET = 6
        private const val TTL_VALUE = 3600L
        private const val BYTE_MASK = 0xFF
        private const val WORD_SHIFT = 8
        private const val WORD_MASK = 0xFFFF
        private const val CHECKSUM_SHIFT = 16
        private const val IP_IHL_MULTIPLIER = 4
        private const val TAG = "DnsPacketProcessor"
    }

    private data class PacketHeader(val ihl: Int, val dnsOffset: Int, val destPort: Int)

    suspend fun process(packet: ByteArray): ByteArray? {
        val buffer = ByteBuffer.wrap(packet)
        val header = parseHeader(packet, buffer) ?: return null

        return if (header.destPort == DNS_PORT) {
            handleDnsQuery(packet, buffer, header.ihl, header.dnsOffset)
        } else {
            null
        }
    }

    private fun parseHeader(packet: ByteArray, buffer: ByteBuffer): PacketHeader? {
        if (packet.size < MIN_IP_UDP_LENGTH) return null
        
        val versionAndIhl = buffer.get(0).toInt() and BYTE_MASK
        val isIpv4 = versionAndIhl shr VERSION_SHIFT == IPV4_VERSION
        val isUdp = buffer.get(IP_PROTOCOL_OFFSET).toInt() and BYTE_MASK == UDP_PROTOCOL
        
        if (!isIpv4 || !isUdp) return null
        
        val ihl = (versionAndIhl and IHL_MASK) * IP_IHL_MULTIPLIER
        val dnsOffset = ihl + UDP_HEADER_LENGTH
        
        return if (packet.size >= dnsOffset) {
            val destPort = buffer.getShort(ihl + UDP_DEST_PORT_OFFSET).toInt() and WORD_MASK
            PacketHeader(ihl, dnsOffset, destPort)
        } else {
            null
        }
    }

    private suspend fun handleDnsQuery(packet: ByteArray, buffer: ByteBuffer, ihl: Int, dnsOffset: Int): ByteArray? {
        val query = parseDnsMessage(packet, dnsOffset) ?: return null
        val question = query.questions.firstOrNull() ?: return null
        val resolvedIp = dnsResolver.resolve(question.name.toString())
        
        Log.d(TAG, "Query for: ${question.name} (type: ${question.type}), Resolved to: $resolvedIp")
        
        return when {
            resolvedIp == null -> buildResponse(query, buffer, ihl, RESPONSE_CODE.NX_DOMAIN, false)
            question.type != Record.TYPE.A -> buildResponse(query, buffer, ihl, RESPONSE_CODE.NO_ERROR, true)
            else -> resolveAndBuildPacket(query, question, resolvedIp, buffer, ihl)
        }
    }

    private fun parseDnsMessage(packet: ByteArray, dnsOffset: Int): DnsMessage? {
        return try {
            DnsMessage(packet.copyOfRange(dnsOffset, packet.size))
        } catch (e: IOException) {
            Log.e(TAG, "Failed to parse DNS message", e)
            null
        }
    }

    private fun resolveAndBuildPacket(
        query: DnsMessage,
        question: org.minidns.dnsmessage.Question,
        resolvedIp: String,
        buffer: ByteBuffer,
        ihl: Int
    ): ByteArray? {
        return try {
            val inetAddress = InetAddress.getByName(resolvedIp)
            val response = query.asBuilder()
                .setResponseCode(RESPONSE_CODE.NO_ERROR)
                .setQrFlag(true)
                .setAuthoritativeAnswer(true)
                .setRecursionAvailable(true)
                .addAnswer(Record(
                    question.name,
                    Record.TYPE.A,
                    Record.CLASS.IN.value,
                    TTL_VALUE,
                    A(inetAddress.address)
                ))
                .build()
            finalizePacket(response, buffer, ihl)
        } catch (e: UnknownHostException) {
            Log.e(TAG, "Failed to resolve IP for DNS response", e)
            null
        }
    }

    private fun buildResponse(
        query: DnsMessage,
        buffer: ByteBuffer,
        ihl: Int,
        code: RESPONSE_CODE,
        authoritative: Boolean
    ): ByteArray {
        val response = query.asBuilder()
            .setResponseCode(code)
            .setQrFlag(true)
            .setAuthoritativeAnswer(authoritative)
            .setRecursionAvailable(true)
            .build()
        return finalizePacket(response, buffer, ihl)
    }

    private fun finalizePacket(response: DnsMessage, buffer: ByteBuffer, ihl: Int): ByteArray {
        val responseDnsData = response.toArray()
        val responsePacket = ByteArray(ihl + UDP_HEADER_LENGTH + responseDnsData.size)
        val responseBuffer = ByteBuffer.wrap(responsePacket)
        
        System.arraycopy(buffer.array(), 0, responsePacket, 0, ihl)
        responseBuffer.putShort(IP_TOTAL_LENGTH_OFFSET, responsePacket.size.toShort())
        responseBuffer.putInt(IP_SOURCE_OFFSET, buffer.getInt(IP_DEST_OFFSET))
        responseBuffer.putInt(IP_DEST_OFFSET, buffer.getInt(IP_SOURCE_OFFSET))
        
        responseBuffer.putShort(ihl, buffer.getShort(ihl + UDP_DEST_PORT_OFFSET))
        responseBuffer.putShort(ihl + UDP_DEST_PORT_OFFSET, buffer.getShort(ihl))
        responseBuffer.putShort(ihl + UDP_LENGTH_OFFSET, (UDP_HEADER_LENGTH + responseDnsData.size).toShort())
        responseBuffer.putShort(ihl + UDP_CHECKSUM_OFFSET, 0)
        
        System.arraycopy(responseDnsData, 0, responsePacket, ihl + UDP_HEADER_LENGTH, responseDnsData.size)
        
        responseBuffer.putShort(IP_CHECKSUM_OFFSET, 0)
        responseBuffer.putShort(IP_CHECKSUM_OFFSET, calculateChecksum(responsePacket, ihl))
        
        return responsePacket
    }

    private fun calculateChecksum(data: ByteArray, length: Int): Short {
        var sum = 0
        var i = 0
        while (i < length) {
            val word = (data[i].toInt() and BYTE_MASK shl WORD_SHIFT) or (data[i + 1].toInt() and BYTE_MASK)
            sum += word
            i += 2
        }
        while (sum shr CHECKSUM_SHIFT != 0) {
            sum = (sum and WORD_MASK) + (sum shr CHECKSUM_SHIFT)
        }
        return (sum.inv() and WORD_MASK).toShort()
    }
}
