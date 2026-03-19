package com.waigiesolutions.proxyhosts.data.repository

import com.waigiesolutions.proxyhosts.data.local.dao.HostEntryDao
import com.waigiesolutions.proxyhosts.data.local.entity.toDomain
import com.waigiesolutions.proxyhosts.data.local.entity.toEntity
import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import com.waigiesolutions.proxyhosts.domain.repository.HostEntryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class HostEntryRepositoryImpl @Inject constructor(
    private val hostEntryDao: HostEntryDao
) : HostEntryRepository {

    override fun getAllHostEntries(): Flow<List<HostEntry>> {
        return hostEntryDao.getAllHostEntries().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun saveHostEntry(entry: HostEntry) {
        hostEntryDao.insertHostEntry(entry.toEntity())
    }

    override suspend fun deleteHostEntry(entry: HostEntry) {
        hostEntryDao.deleteHostEntry(entry.toEntity())
    }

    override suspend fun getIpForHost(host: String): String? {
        val entity = hostEntryDao.getHostEntryByHost(host)
        return if (entity?.enabled == true) entity.ip else null
    }

    override suspend fun deleteAllHostEntries() {
        hostEntryDao.deleteAllHostEntries()
    }
}
