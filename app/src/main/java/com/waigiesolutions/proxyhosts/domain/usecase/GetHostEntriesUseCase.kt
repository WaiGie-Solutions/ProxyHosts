package com.waigiesolutions.proxyhosts.domain.usecase

import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import com.waigiesolutions.proxyhosts.domain.repository.HostEntryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHostEntriesUseCase @Inject constructor(
    private val repository: HostEntryRepository
) {
    operator fun invoke(): Flow<List<HostEntry>> {
        return repository.getAllHostEntries()
    }
}
