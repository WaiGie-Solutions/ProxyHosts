package com.waigiesolutions.proxyhosts.domain.dns

import com.waigiesolutions.proxyhosts.domain.usecase.GetIpForHostUseCase
import javax.inject.Inject

class DnsResolver @Inject constructor(
    private val getIpForHostUseCase: GetIpForHostUseCase,
    private val airGapDetector: AirGapDetector
) {
    suspend fun resolve(host: String): String? {
        val localIp = getIpForHostUseCase(host)
        if (localIp != null) return localIp

        return if (airGapDetector.isAirGapped()) null else null
    }
}
