package com.waigiesolutions.proxyhosts.domain.dns

import com.waigiesolutions.proxyhosts.domain.usecase.GetIpForHostUseCase
import java.util.Locale
import javax.inject.Inject

class DnsResolver @Inject constructor(
    private val getIpForHostUseCase: GetIpForHostUseCase,
    private val airGapDetector: AirGapDetector,
    private val externalResolver: ExternalResolver
) {
    suspend fun resolve(host: String): String? {
        val normalizedHost = host.lowercase(Locale.ROOT).removeSuffix(".")
        val localIp = getIpForHostUseCase(normalizedHost)
        if (localIp != null) return localIp

        return if (airGapDetector.isAirGapped()) null else externalResolver.resolve(normalizedHost)
    }
}
