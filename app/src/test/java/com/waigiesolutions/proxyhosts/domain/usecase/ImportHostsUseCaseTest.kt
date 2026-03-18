package com.waigiesolutions.proxyhosts.domain.usecase

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportHostsUseCaseTest {

    private val importHostsUseCase = ImportHostsUseCase()

    @Test
    fun `should parse valid hosts file with IPv4`() {
        val content = """
            # This is a comment
            127.0.0.1 localhost
            
            192.168.1.1 router.local router
        """.trimIndent()

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Success)
        val entries = (result as ImportHostsUseCase.ImportResult.Success).entries
        assertEquals(2, entries.size)
        assertEquals("localhost", entries[0].host)
        assertEquals("127.0.0.1", entries[0].ip)
        assertEquals(true, entries[0].enabled)
        assertEquals("router.local", entries[1].host)
        assertEquals("192.168.1.1", entries[1].ip)
        assertEquals("router", entries[1].description)
    }

    @Test
    fun `should parse valid hosts file with IPv6`() {
        val content = """
            ::1 localhost
            2001:db8::1 example.com
        """.trimIndent()

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Success)
        val entries = (result as ImportHostsUseCase.ImportResult.Success).entries
        assertEquals(2, entries.size)
        assertEquals("localhost", entries[0].host)
        assertEquals("::1", entries[0].ip)
        assertEquals("example.com", entries[1].host)
        assertEquals("2001:db8::1", entries[1].ip)
    }

    @Test
    fun `should return error for empty file`() {
        val content = ""

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Error)
        assertEquals("File is empty", (result as ImportHostsUseCase.ImportResult.Error).message)
    }

    @Test
    fun `should return error for file with only comments`() {
        val content = """
            # This is a comment
            # Another comment
        """.trimIndent()

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Error)
        assertEquals("No valid host entries found in file", (result as ImportHostsUseCase.ImportResult.Error).message)
    }

    @Test
    fun `should return error for file with only empty lines`() {
        val content = """
            
            
        """.trimIndent()

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Error)
        assertEquals("File is empty", (result as ImportHostsUseCase.ImportResult.Error).message)
    }

    @Test
    fun `should skip lines with invalid IP`() {
        val content = """
            127.0.0.1 localhost
            invalid_ip hostname
            192.168.1.1 router
        """.trimIndent()

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Success)
        val entries = (result as ImportHostsUseCase.ImportResult.Success).entries
        assertEquals(2, entries.size)
    }

    @Test
    fun `should handle entries with tabs`() {
        val content = "127.0.0.1\tlocalhost"

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Success)
        val entries = (result as ImportHostsUseCase.ImportResult.Success).entries
        assertEquals(1, entries.size)
        assertEquals("localhost", entries[0].host)
        assertEquals("127.0.0.1", entries[0].ip)
    }

    @Test
    fun `should handle entries with multiple aliases`() {
        val content = "192.168.1.1 router router.local gateway"

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Success)
        val entries = (result as ImportHostsUseCase.ImportResult.Success).entries
        assertEquals(1, entries.size)
        assertEquals("router", entries[0].host)
        assertEquals("192.168.1.1", entries[0].ip)
        assertEquals("router.local, gateway", entries[0].description)
    }

    @Test
    fun `should handle compressed IPv6`() {
        val content = "::1 localhost"

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Success)
        val entries = (result as ImportHostsUseCase.ImportResult.Success).entries
        assertEquals(1, entries.size)
        assertEquals("::1", entries[0].ip)
    }

    @Test
    fun `should skip entries with invalid hostname`() {
        val content = """
            127.0.0.1 localhost
            192.168.1.1 -invalid-hostname
            10.0.0.1 valid.example.com
        """.trimIndent()

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Success)
        val entries = (result as ImportHostsUseCase.ImportResult.Success).entries
        assertEquals(2, entries.size)
        assertEquals("localhost", entries[0].host)
        assertEquals("valid.example.com", entries[1].host)
    }

    @Test
    fun `should skip entries with both invalid IP and hostname`() {
        val content = """
            invalid_ip -invalid-hostname
            192.168.1.1 valid.example.com
        """.trimIndent()

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Success)
        val entries = (result as ImportHostsUseCase.ImportResult.Success).entries
        assertEquals(1, entries.size)
    }

    @Test
    fun `should return error when all entries have invalid hostnames`() {
        val content = """
            127.0.0.1 -invalid1
            192.168.1.1 -invalid2
        """.trimIndent()

        val result = importHostsUseCase(content)

        assertTrue(result is ImportHostsUseCase.ImportResult.Error)
        assertEquals("No valid host entries found in file", (result as ImportHostsUseCase.ImportResult.Error).message)
    }
}
