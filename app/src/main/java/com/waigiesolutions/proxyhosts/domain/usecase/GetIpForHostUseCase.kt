package com.waigiesolutions.proxyhosts.domain.usecase

import com.waigiesolutions.proxyhosts.domain.repository.HostEntryRepository
import javax.inject.Inject

class GetIpForHostUseCase @Inject constructor(
    private val repository: HostEntryRepository
) {
    suspend operator fun invoke(host: String): String? {
        return repository.getIpForHost(host)
    }
}
