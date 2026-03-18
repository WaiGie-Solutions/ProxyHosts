package com.waigiesolutions.proxyhosts.domain.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationUtilsTest {

    @Test
    fun `valid IPv4 addresses are accepted`() {
        assertTrue(ValidationUtils.isValidIpv4("192.168.1.1"))
        assertTrue(ValidationUtils.isValidIpv4("127.0.0.1"))
        assertTrue(ValidationUtils.isValidIpv4("0.0.0.0"))
        assertTrue(ValidationUtils.isValidIpv4("255.255.255.255"))
        assertTrue(ValidationUtils.isValidIpv4("10.0.0.1"))
    }

    @Test
    fun `invalid IPv4 addresses are rejected`() {
        assertFalse(ValidationUtils.isValidIpv4("256.1.1.1"))
        assertFalse(ValidationUtils.isValidIpv4("192.168.1"))
        assertFalse(ValidationUtils.isValidIpv4("192.168.1.1.1"))
        assertFalse(ValidationUtils.isValidIpv4("abc.def.ghi.jkl"))
        assertFalse(ValidationUtils.isValidIpv4(""))
        assertFalse(ValidationUtils.isValidIpv4("192.168.1.1.1.1"))
    }

    @Test
    fun `valid IPv6 addresses are accepted`() {
        assertTrue(ValidationUtils.isValidIpv6("::1"))
        assertTrue(ValidationUtils.isValidIpv6("2001:db8::1"))
        assertTrue(ValidationUtils.isValidIpv6("fe80::1"))
        assertTrue(ValidationUtils.isValidIpv6("2001:0db8:85a3:0000:0000:8a2e:0370:7334"))
    }

    @Test
    fun `invalid IPv6 addresses are rejected`() {
        assertFalse(ValidationUtils.isValidIpv6("192.168.1.1"))
        assertFalse(ValidationUtils.isValidIpv6("::gggg"))
        assertFalse(ValidationUtils.isValidIpv6(""))
    }

    @Test
    fun `valid hostnames are accepted`() {
        assertTrue(ValidationUtils.isValidHostname("example.com"))
        assertTrue(ValidationUtils.isValidHostname("localhost"))
        assertTrue(ValidationUtils.isValidHostname("sub.domain.example.com"))
        assertTrue(ValidationUtils.isValidHostname("my-host.example.com"))
        assertTrue(ValidationUtils.isValidHostname("a.com"))
    }

    @Test
    fun `invalid hostnames are rejected`() {
        assertFalse(ValidationUtils.isValidHostname(""))
        assertFalse(ValidationUtils.isValidHostname(" "))
        assertFalse(ValidationUtils.isValidHostname("-invalid.com"))
        assertFalse(ValidationUtils.isValidHostname("invalid-.com"))
        assertFalse(ValidationUtils.isValidHostname("invalid..com"))
        assertFalse(ValidationUtils.isValidHostname(".example.com"))
        assertFalse(ValidationUtils.isValidHostname("example.com."))
    }

    @Test
    fun `validateHostname returns Valid for valid hostnames`() {
        val result = ValidationUtils.validateHostname("example.com")
        assertTrue(result is ValidationResult.Valid)
    }

    @Test
    fun `validateHostname returns Error for blank hostname`() {
        val result = ValidationUtils.validateHostname("")
        assertTrue(result is ValidationResult.Error)
        assertTrue((result as ValidationResult.Error).message.contains("required"))
    }

    @Test
    fun `validateHostname returns Error for invalid format`() {
        val result = ValidationUtils.validateHostname("-invalid")
        assertTrue(result is ValidationResult.Error)
        assertTrue((result as ValidationResult.Error).message.contains("Invalid"))
    }

    @Test
    fun `validateIp returns Valid for valid IPs`() {
        assertTrue(ValidationUtils.validateIp("192.168.1.1") is ValidationResult.Valid)
        assertTrue(ValidationUtils.validateIp("::1") is ValidationResult.Valid)
    }

    @Test
    fun `validateIp returns Error for invalid IPs`() {
        val result = ValidationUtils.validateIp("invalid")
        assertTrue(result is ValidationResult.Error)
    }

    @Test
    fun `validateIp returns Error for blank IP`() {
        val result = ValidationUtils.validateIp("")
        assertTrue(result is ValidationResult.Error)
    }
}
