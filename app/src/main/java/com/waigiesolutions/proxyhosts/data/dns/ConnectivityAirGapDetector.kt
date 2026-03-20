package com.waigiesolutions.proxyhosts.data.dns

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.waigiesolutions.proxyhosts.domain.dns.AirGapDetector
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class ConnectivityAirGapDetector @Inject constructor(
    @param:ApplicationContext private val context: Context
) : AirGapDetector {

    override fun isAirGapped(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork
        val capabilities = network?.let { cm.getNetworkCapabilities(it) }
        
        return if (capabilities == null) {
            true
        } else {
            !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) ||
                    !capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        }
    }
}
