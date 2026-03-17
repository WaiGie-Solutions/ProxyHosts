package com.waigiesolutions.proxyhosts.domain.usecase

import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import java.net.InetAddress
import javax.inject.Inject

class ImportHostsUseCase @Inject constructor() {

    sealed class ImportResult {
        data class Success(val entries: List<HostEntry>) : ImportResult()
        data class Error(val message: String) : ImportResult()
    }

    operator fun invoke(content: String): ImportResult {
        if (content.isBlank()) {
            return ImportResult.Error("File is empty")
        }

        val entries = mutableListOf<HostEntry>()
        val lines = content.lines()

        for (line in lines) {
            val trimmedLine = line.trim()

            if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                continue
            }

            val parts = trimmedLine.split(Regex("\\s+"))
            if (parts.size < 2) {
                continue
            }

            val ip = parts[0]
            if (!isValidIp(ip)) {
                continue
            }

            val host = parts[1]
            val aliases = if (parts.size > 2) parts.drop(2).joinToString(", ") else ""

            entries.add(
                HostEntry(
                    host = host,
                    ip = ip,
                    description = aliases,
                    enabled = true
                )
            )
        }

        if (entries.isEmpty()) {
            return ImportResult.Error("No valid host entries found in file")
        }

        return ImportResult.Success(entries)
    }

    private fun isValidIp(ip: String): Boolean {
        return try {
            InetAddress.getByName(ip) != null
        } catch (e: Exception) {
            false
        }
    }
}
