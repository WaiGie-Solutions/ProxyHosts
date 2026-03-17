package com.waigiesolutions.proxyhosts.domain.repository

import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import kotlinx.coroutines.flow.Flow

interface HostEntryRepository {
    fun getAllHostEntries(): Flow<List<HostEntry>>
    suspend fun saveHostEntry(entry: HostEntry)
    suspend fun deleteHostEntry(entry: HostEntry)
    suspend fun deleteAllHostEntries()
    suspend fun getIpForHost(host: String): String?
}
