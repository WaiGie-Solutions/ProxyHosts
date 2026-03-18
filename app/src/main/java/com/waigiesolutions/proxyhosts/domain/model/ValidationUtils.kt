package com.waigiesolutions.proxyhosts.domain.model

import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress

object ValidationUtils {
    private val IPV4_REGEX = Regex(
        "^((25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$"
    )

    private val HOSTNAME_REGEX = Regex(
        "^(([a-zA-Z0-9]|[a-zA-Z0-9][a-zA-Z0-9\\-]*[a-zA-Z0-9])\\.)*([A-Za-z0-9]|[A-Za-z0-9][A-Za-z0-9\\-]*[A-Za-z0-9])$"
    )

    fun isValidIpv4(ip: String): Boolean {
        return IPV4_REGEX.matches(ip)
    }

    fun isValidIpv6(ip: String): Boolean {
        return try {
            val address = InetAddress.getByName(ip)
            address is Inet6Address
        } catch (e: Exception) {
            false
        }
    }

    fun isValidIp(ip: String): Boolean {
        if (ip.isBlank()) return false
        return isValidIpv4(ip) || isValidIpv6(ip)
    }

    fun isValidHostname(hostname: String): Boolean {
        if (hostname.isBlank()) return false
        if (hostname.length > 253) return false
        return HOSTNAME_REGEX.matches(hostname)
    }

    fun validateIp(ip: String): ValidationResult {
        if (ip.isBlank()) {
            return ValidationResult.Error("IP address is required")
        }
        if (!isValidIpv4(ip) && !isValidIpv6(ip)) {
            return ValidationResult.Error("Invalid IP address format")
        }
        return ValidationResult.Valid
    }

    fun validateHostname(hostname: String): ValidationResult {
        if (hostname.isBlank()) {
            return ValidationResult.Error("Hostname is required")
        }
        if (hostname.length > 253) {
            return ValidationResult.Error("Hostname exceeds maximum length of 253 characters")
        }
        if (!isValidHostname(hostname)) {
            return ValidationResult.Error("Invalid hostname format (FQDN required)")
        }
        return ValidationResult.Valid
    }

    fun validateHostEntry(hostname: String, ip: String): Pair<ValidationResult, ValidationResult> {
        return Pair(validateHostname(hostname), validateIp(ip))
    }
}

sealed class ValidationResult {
    data object Valid : ValidationResult()
    data class Error(val message: String) : ValidationResult()
}
