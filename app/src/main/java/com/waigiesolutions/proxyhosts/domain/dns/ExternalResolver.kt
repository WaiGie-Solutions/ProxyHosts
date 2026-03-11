package com.waigiesolutions.proxyhosts.domain.dns

interface ExternalResolver {
    suspend fun resolve(host: String): String?
}
