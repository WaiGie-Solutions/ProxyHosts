package com.waigiesolutions.proxyhosts.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test

class HostEntryTest {
    @Test
    fun `HostEntry should hold values correctly`() {
        val entry = HostEntry(
            id = 1,
            host = "example.com",
            ip = "127.0.0.1",
            description = "Test local",
            enabled = true
        )
        assertEquals(1, entry.id)
        assertEquals("example.com", entry.host)
        assertEquals("127.0.0.1", entry.ip)
        assertEquals("Test local", entry.description)
        assertEquals(true, entry.enabled)
    }
}
