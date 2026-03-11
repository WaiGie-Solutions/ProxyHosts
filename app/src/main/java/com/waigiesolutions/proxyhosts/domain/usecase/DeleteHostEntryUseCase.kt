package com.waigiesolutions.proxyhosts.domain.usecase

import com.waigiesolutions.proxyhosts.domain.model.HostEntry
import com.waigiesolutions.proxyhosts.domain.repository.HostEntryRepository
import javax.inject.Inject

class DeleteHostEntryUseCase @Inject constructor(
    private val repository: HostEntryRepository
) {
    suspend operator fun invoke(entry: HostEntry) {
        repository.deleteHostEntry(entry)
    }
}
