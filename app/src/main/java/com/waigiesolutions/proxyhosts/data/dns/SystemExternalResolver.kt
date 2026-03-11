package com.waigiesolutions.proxyhosts.data.dns

import android.util.Log
import com.waigiesolutions.proxyhosts.domain.dns.ExternalResolver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetAddress
import java.net.UnknownHostException
import javax.inject.Inject

class SystemExternalResolver @Inject constructor() : ExternalResolver {
    override suspend fun resolve(host: String): String? = withContext(Dispatchers.IO) {
        try {
            val addresses = InetAddress.getAllByName(host)
            addresses.firstOrNull()?.hostAddress
        } catch (e: UnknownHostException) {
            Log.e("SystemExternalResolver", "Failed to resolve external host: $host", e)
            null
        }
    }
}
